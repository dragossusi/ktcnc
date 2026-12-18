package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import ro.dragossusi.ktcnc.rpc.FileResponse
import ro.dragossusi.ktcnc.rpc.FileSystemService

/** Implementation for [FileSystemService]. */
class FileSystemServiceImpl(
    root: Path,
    private val fileSystem: FileSystem,
) : FileSystemService {

    private val normalizedRoot: Path = root.normalized()

    override suspend fun getRoot(): FileResponse = withContext(Dispatchers.IO) {
        normalizedRoot.toFileResponse()
    }

    override suspend fun getFile(path: String): FileResponse = withContext(Dispatchers.IO) {
        resolveWithinRoot(path).toFileResponse()
    }

    override suspend fun getFilesInPath(path: String): List<FileResponse> =
        withContext(Dispatchers.IO) {
            fileSystem
                .list(resolveWithinRoot(path))
                .mapNotNull { entry ->
                    val name = entry.name
                    if (name.startsWith(".")) return@mapNotNull null
                    val metadata = fileSystem.metadataOrNull(entry) ?: return@mapNotNull null
                    if (!metadata.isDirectory && !entry.extension.equals("ngc", true)) {
                        return@mapNotNull null
                    }
                    FileResponse(
                        name = name,
                        isDirectory = metadata.isDirectory,
                        path = entry.toString(),
                    )
                }
        }

    override suspend fun readFileLines(path: String): List<String> = withContext(Dispatchers.IO) {
        val target = resolveWithinRoot(path)
        fileSystem.read(target) {
            readUtf8().lines()
        }
    }

    override suspend fun writeProgramLines(lines: List<String>, programName: String) {
        val sanitizedName = programName.toPath().name
        require(sanitizedName.isNotBlank() && sanitizedName != "." && sanitizedName != "..") {
            "Invalid program name: $programName"
        }
        val conversationalFolder = normalizedRoot.div("conversational")
        if (!fileSystem.exists(conversationalFolder)) {
            fileSystem.createDirectories(conversationalFolder)
        }
        val programFile = resolveWithinRoot(conversationalFolder.div(sanitizedName).toString())
        fileSystem.write(programFile) {
            lines.forEach { line -> writeUtf8(line) }
        }
    }

    private fun resolveWithinRoot(rawPath: String): Path {
        val candidate = rawPath.toPath()
        val resolved = if (candidate.isAbsolute) {
            candidate.normalized()
        } else {
            normalizedRoot.div(candidate).normalized()
        }
        val rootStr = normalizedRoot.toString().trimEnd('/')
        val resolvedStr = resolved.toString()
        val insideRoot = rootStr.isEmpty() ||
            resolvedStr == rootStr ||
            resolvedStr.startsWith("$rootStr/")
        require(insideRoot) { "Path escapes configured root: $rawPath" }
        return resolved
    }

    private fun Path.toFileResponse(): FileResponse {
        val metadata = fileSystem.metadata(this)
        return FileResponse(
            name = name,
            isDirectory = metadata.isDirectory,
            path = toString()
        )
    }

    private fun Path.isDisplayable(): Boolean {
        val metadata = fileSystem.metadata(this)
        val isHidden = name.startsWith(".")
        return if (metadata.isDirectory) {
            !isHidden
        } else {
            !isHidden && extension.equals("ngc", true)
        }
    }

    private val Path.extension: String
        get() = segments.last().substringAfterLast('.', "")
}
