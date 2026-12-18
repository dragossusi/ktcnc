package ro.dragossusi.data.linuxcnc.local

import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.writeString
import ro.dragossusi.data.linuxcnc.api.FileSystemRepository
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.ktcnc.rpc.FileResponse
import ro.dragossusi.model.extension

/** Implementation for [FileSystemRepository]. */
class FileSystemRepositoryLocal(
    ioDispatcher: IoDispatcher,
    private val ncProgramsDir: Path,
    private val fileSystem: FileSystem
) : FileSystemRepository {

    override suspend fun getNcRootAppFile(): FileResponse {
        return ncProgramsDir.toFileResponse()
    }

    override suspend fun getFile(path: String): FileResponse {
        return Path(path).toFileResponse()
    }

    override suspend fun getFilesInPath(path: String): List<FileResponse> {
        return fileSystem
            .list(Path(path))
            .filter { it.isDisplayable() }
            .map { item ->
                val metadata = fileSystem.metadataOrNull(item)
                FileResponse(
                    name = item.name,
                    isDirectory = metadata?.isDirectory == true,
                    path = item.toString()
                )
            }
    }

    override suspend fun writeProgramLines(lines: List<String>, programName: String) {
        val conversationalFolder = Path(ncProgramsDir, "conversational")
        if (!fileSystem.exists(conversationalFolder)) {
            fileSystem.createDirectories(conversationalFolder)
        }
        val programFile = Path(conversationalFolder, programName)

        fileSystem.sink(programFile).buffered().use { sink ->
            lines.forEach { line -> sink.writeString(line) }
        }
    }

    private fun Path.toFileResponse(): FileResponse {
        val metadata = fileSystem.metadataOrNull(this)
        return FileResponse(
            name = name,
            isDirectory = metadata?.isDirectory == true,
            path = toString()
        )
    }

    private fun Path.isDisplayable(): Boolean {
        val metadata = fileSystem.metadataOrNull(this) ?: return false
        val isHidden = name.startsWith(".")
        return if (metadata.isDirectory) {
            !isHidden
        } else {
            !isHidden && extension.equals("ngc", true)
        }
    }
}
