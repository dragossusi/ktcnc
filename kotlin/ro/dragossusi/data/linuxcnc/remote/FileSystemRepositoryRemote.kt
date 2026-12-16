package ro.dragossusi.data.linuxcnc.remote

import io.ktor.client.*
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

    private suspend fun createService() = httpClient.rpc {
        url {
            host = endpoint.host
            port = endpoint.rpcPort
        }
        rpcConfig {
            serialization {
                json()
            }
        }
    }.withService<FileSystemService>()

    override suspend fun getFile(path: String): FileResponse {
        return createService().getFile(path)
    }

    override suspend fun getNcRootAppFile(): FileResponse {
        return createService().getRoot()
    }

    override suspend fun getFilesInPath(path: String): List<FileResponse> {
        return createService().getFilesInPath(path)
    }

    override suspend fun writeProgramLines(lines: List<String>, programName: String) {
        LOG.warn { "Invoked writeProgramLines" }
    }

    companion object {
        private val LOG = KotlinLogging.logger("FileSystemRepositoryRemote")
    }
}
