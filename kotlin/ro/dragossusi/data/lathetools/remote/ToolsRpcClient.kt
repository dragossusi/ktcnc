package ro.dragossusi.data.lathetools.remote

import io.ktor.client.HttpClient
import io.ktor.http.encodedPath
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.rpc.krpc.ktor.client.rpc
import kotlinx.rpc.krpc.ktor.client.rpcConfig
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.rpc.withService
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.remote.RemoteEndpoint
import ro.dragossusi.ktcnc.rpc.ToolsService

/** Manages a shared kRPC [ToolsService] client session with single-retry reconnection. */
class ToolsRpcClient(
    private val httpClient: HttpClient,
    private val endpoint: RemoteEndpoint,
) {
    private val mutex = Mutex()
    private var cachedService: ToolsService? = null

    private suspend fun getService(): ToolsService = mutex.withLock {
        cachedService ?: httpClient.rpc {
            url {
                host = endpoint.host
                port = endpoint.rpcPort
                encodedPath = "/tools"
            }
            rpcConfig {
                serialization {
                    json()
                }
            }
        }.withService<ToolsService>().also { cachedService = it }
    }

    suspend fun <T> call(block: suspend (ToolsService) -> T): T {
        return try {
            block(getService())
        } catch (e: Exception) {
            LOG.warn(e) { "kRPC ToolsService call failed, resetting client and retrying once" }
            mutex.withLock { cachedService = null }
            block(getService())
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("ToolsRpcClient")
    }
}
