package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.readString
import kotlinx.io.writeString
import ro.dragossusi.ktcnc.rpc.FileResponse
import ro.dragossusi.ktcnc.rpc.FileSystemService
import java.nio.file.Paths

/** Implementation for [FileSystemService]. */
class FileSystemServiceImpl(
    root: Path,
    private val fileSystem: FileSystem,
) : FileSystemService {

    private val normalizedRoot: Path = root.normalizedPath()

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
                    val effectiveMeta =
                        if (!metadata.isDirectory && !metadata.isRegularFile) {
                            runCatching { fileSystem.metadataOrNull(fileSystem.resolve(entry)) }
                                .getOrNull() ?: metadata
                        } else {
                            metadata
                        }
                    if (!effectiveMeta.isDirectory && !entry.extension.equals("ngc", true)) {
                        return@mapNotNull null
                    }
                    FileResponse(
                        name = name,
                        isDirectory = effectiveMeta.isDirectory,
                        path = entry.toString(),
                    )
                }
        }

    override suspend fun readFileLines(path: String): List<String> = withContext(Dispatchers.IO) {
        val target = resolveWithinRoot(path)
        fileSystem.source(target).buffered().use {
            it.readString().lines()
        }
    }

    override suspend fun writeProgramLines(lines: List<String>, programName: String) {
        val sanitizedName = Path(programName).name
        require(sanitizedName.isNotBlank() && sanitizedName != "." && sanitizedName != "..") {
            "Invalid program name: $programName"
        }
        val conversationalFolder = Path(normalizedRoot, "conversational")
        if (!fileSystem.exists(conversationalFolder)) {
            fileSystem.createDirectories(conversationalFolder)
        }
        val programFile = resolveWithinRoot(Path(conversationalFolder, sanitizedName).toString())
        fileSystem.sink(programFile).buffered().use { sink ->
            lines.forEach { line -> sink.writeString(line) }
        }
    }

    private fun resolveWithinRoot(rawPath: String): Path {
        val candidate = Path(rawPath)
        val resolved = if (candidate.isAbsolute) {
            candidate.normalizedPath()
        } else {
            Path(normalizedRoot, rawPath).normalizedPath()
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
        val metadata = requireNotNull(fileSystem.metadataOrNull(this)) { "Path not found: $this" }
        return FileResponse(
            name = name,
            isDirectory = metadata.isDirectory,
            path = toString()
        )
    }

    private fun Path.normalizedPath(): Path =
        Path(Paths.get(toString()).normalize().toString())

    private val Path.extension: String
        get() = name.substringAfterLast('.', "")
}
