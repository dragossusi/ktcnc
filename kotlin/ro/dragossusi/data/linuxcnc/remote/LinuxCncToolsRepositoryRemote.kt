package ro.dragossusi.data.linuxcnc.remote

import io.grpc.StatusException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.LinuxCncToolsRepository
import ro.dragossusi.data.linuxcnc.api.model.LinuxCncTool
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.LoadToolTableRequest

/** Remote implementation for [LinuxCncToolsRepository] backed by kRPC + gRPC LoadToolTable. */
class LinuxCncToolsRepositoryRemote(
    private val rpcClient: LinuxCncFilesRpcClient,
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
) : LinuxCncToolsRepository {

    override fun getTools(): Flow<List<LinuxCncTool>> = flow {
        var backoffMs = INITIAL_BACKOFF_MS
        while (true) {
            try {
                rpcClient.getService().getTools().collect { tools ->
                    backoffMs = INITIAL_BACKOFF_MS
                    emit(tools)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LOG.error(e) { "Tool table stream failed, reconnecting in ${backoffMs}ms" }
                rpcClient.reset()
            }
            delay(backoffMs)
            backoffMs = (backoffMs * 2).coerceAtMost(MAX_BACKOFF_MS)
        }
    }

    override fun addOrUpdateTool(latheTool: LinuxCncTool) {
        runBlocking {
            rpcClient.call { it.addOrUpdateTool(latheTool) }
            reloadToolTable()
        }
    }

    override fun removeTool(toolNo: Int) {
        runBlocking {
            rpcClient.call { it.removeTool(toolNo) }
            reloadToolTable()
        }
    }

    private suspend fun reloadToolTable() {
        try {
            linuxCncGrpc.loadToolTable(LoadToolTableRequest.getDefaultInstance())
        } catch (e: StatusException) {
            LOG.error(e) { "Failed to reload tool table via gRPC: ${e.status}" }
        }
    }

    companion object {
        private const val INITIAL_BACKOFF_MS = 500L
        private const val MAX_BACKOFF_MS = 5_000L
        private val LOG = KotlinLogging.logger("LinuxCncToolsRepositoryRemote")
    }
}
