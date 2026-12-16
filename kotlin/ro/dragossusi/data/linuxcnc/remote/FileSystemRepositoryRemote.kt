package ro.dragossusi.data.linuxcnc.remote

import io.ktor.client.*
import io.ktor.http.encodedPath
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.rpc.krpc.ktor.client.rpc
import kotlinx.rpc.krpc.ktor.client.rpcConfig
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.rpc.withService
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.FileSystemRepository
import ro.dragossusi.ktcnc.rpc.FileResponse
import ro.dragossusi.ktcnc.rpc.FileSystemService

/** Remote implementation for [FileSystemRepository]. */
class FileSystemRepositoryRemote(
    private val httpClient: HttpClient,
    private val endpoint: RemoteEndpoint,
) : FileSystemRepository {

    private val mutex = Mutex()
    private var cachedService: FileSystemService? = null

    private suspend fun getService(): FileSystemService = mutex.withLock {
        cachedService ?: httpClient.rpc {
            url {
                host = endpoint.host
                port = endpoint.rpcPort
                encodedPath = "/files"
            }
            rpcConfig {
                serialization {
                    json()
                }
            }
        }.withService<FileSystemService>().also { cachedService = it }
    }

    private suspend fun <T> withServiceRetry(block: suspend (FileSystemService) -> T): T {
        return try {
            block(getService())
        } catch (e: Exception) {
            LOG.warn(e) { "kRPC FileSystemService call failed, resetting client and retrying once" }
            mutex.withLock { cachedService = null }
            block(getService())
        }
    }

    override suspend fun getFile(path: String): FileResponse {
        return withServiceRetry { it.getFile(path) }
    }

    override suspend fun getNcRootAppFile(): FileResponse {
        return withServiceRetry { it.getRoot() }
    }

    override suspend fun getFilesInPath(path: String): List<FileResponse> {
        return withServiceRetry { it.getFilesInPath(path) }
    }

    suspend fun readFileLines(path: String): List<String> {
        return withServiceRetry { it.readFileLines(path) }
    }

    override suspend fun writeProgramLines(lines: List<String>, programName: String) {
        withServiceRetry { it.writeProgramLines(lines, programName) }
    }

    companion object {
        private val LOG = KotlinLogging.logger("FileSystemRepositoryRemote")
    }
}
