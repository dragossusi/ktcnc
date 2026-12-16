package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.api.model.ParametersState
import ro.dragossusi.ktcnc.rpc.toDomain

/** Remote implementation for [VarFileRepository] backed by kRPC streaming. */
class VarFileRepositoryRemote(
    private val rpcClient: LinuxCncFilesRpcClient,
) : VarFileRepository {

    override fun getParametersState(): Flow<ParametersState> = flow {
        var backoffMs = INITIAL_BACKOFF_MS
        while (true) {
            try {
                rpcClient.getService().getParametersState().collect { dto ->
                    backoffMs = INITIAL_BACKOFF_MS
                    emit(dto.toDomain())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LOG.error(e) { "Var file stream failed, reconnecting in ${backoffMs}ms" }
                rpcClient.reset()
            }
            delay(backoffMs)
            backoffMs = (backoffMs * 2).coerceAtMost(MAX_BACKOFF_MS)
        }
    }

    companion object {
        private const val INITIAL_BACKOFF_MS = 500L
        private const val MAX_BACKOFF_MS = 5_000L
        private val LOG = KotlinLogging.logger("VarFileRepositoryRemote")
    }
}
