package ro.dragossusi.data.linuxcnc.remote

import io.ktor.client.HttpClient
import io.ktor.http.encodedPath
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.rpc.krpc.ktor.client.rpc
import kotlinx.rpc.krpc.ktor.client.rpcConfig
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.rpc.withService
import mu.KotlinLogging
import ro.dragossusi.ktcnc.rpc.LinuxCncFilesService

/** Manages a shared kRPC [LinuxCncFilesService] client session with single-retry reconnection. */
class LinuxCncFilesRpcClient(
    private val httpClient: HttpClient,
    private val endpoint: RemoteEndpoint,
) {
    private val mutex = Mutex()
    private var cachedService: LinuxCncFilesService? = null

    suspend fun getService(): LinuxCncFilesService = mutex.withLock {
        cachedService ?: httpClient.rpc {
            url {
                host = endpoint.host
                port = endpoint.rpcPort
                encodedPath = "/linuxcnc-files"
            }
            rpcConfig {
                serialization {
                    json()
                }
            }
        }.withService<LinuxCncFilesService>().also { cachedService = it }
    }

    suspend fun reset() = mutex.withLock {
        cachedService = null
    }

    suspend fun <T> call(block: suspend (LinuxCncFilesService) -> T): T {
        return try {
            block(getService())
        } catch (e: Exception) {
            LOG.warn(e) { "kRPC LinuxCncFilesService call failed, resetting client and retrying once" }
            reset()
            block(getService())
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("LinuxCncFilesRpcClient")
    }
}
