package ro.dragossusi.data.settings.remote

import io.ktor.client.HttpClient
import io.ktor.http.encodedPath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.rpc.krpc.ktor.client.rpc
import kotlinx.rpc.krpc.ktor.client.rpcConfig
import kotlinx.rpc.krpc.serialization.json.json
import kotlinx.rpc.withService
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.remote.RemoteEndpoint
import ro.dragossusi.ktcnc.rpc.SettingsService

/** Manages a shared kRPC [SettingsService] client session with single-retry reconnection. */
class SettingsRpcClient(
    private val httpClient: HttpClient,
    private val endpoint: RemoteEndpoint,
) {
    private val mutex = Mutex()
    private var cachedService: SettingsService? = null

    private suspend fun getService(): SettingsService = mutex.withLock {
        cachedService ?: httpClient.rpc {
            url {
                host = endpoint.host
                port = endpoint.rpcPort
                encodedPath = "/settings"
            }
            rpcConfig {
                serialization {
                    json()
                }
            }
        }.withService<SettingsService>().also { cachedService = it }
    }

    suspend fun <T> call(block: suspend (SettingsService) -> T): T {
        return try {
            block(getService())
        } catch (e: Exception) {
            LOG.warn(e) { "kRPC SettingsService call failed, resetting client and retrying once" }
            mutex.withLock { cachedService = null }
            block(getService())
        }
    }

    fun <T> stream(block: (SettingsService) -> Flow<T>): Flow<T> = flow {
        try {
            emitAll(block(getService()))
        } catch (e: Exception) {
            mutex.withLock { cachedService = null }
            throw e
        }
    }

    companion object {
        private val LOG = KotlinLogging.logger("SettingsRpcClient")
    }
}
