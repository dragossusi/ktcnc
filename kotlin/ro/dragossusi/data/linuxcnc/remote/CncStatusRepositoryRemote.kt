package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.proto.linuxcnc.CncStatus
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.StreamStatusRequest

/** Implementation for [CncStatusRepository] backed by gRPC server streaming. */
class CncStatusRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
    private val intervalMs: Int = DEFAULT_INTERVAL_MS,
    private val initialBackoffMs: Long = INITIAL_BACKOFF_MS,
    private val maxBackoffMs: Long = MAX_BACKOFF_MS,
) : CncStatusRepository {

    private val logger = KotlinLogging.logger("CncStatusRepositoryRemote")

    private val grpcStatusFlow = flow {
        val request = StreamStatusRequest.newBuilder()
            .setIntervalMs(intervalMs)
            .build()
        var backoffMs = initialBackoffMs
        while (true) {
            try {
                linuxCncGrpc.streamStatus(request).collect { status ->
                    backoffMs = initialBackoffMs
                    emit(status)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logger.error(e) { "Status stream failed, reconnecting in ${backoffMs}ms" }
            }
            delay(backoffMs)
            backoffMs = (backoffMs * 2).coerceAtMost(maxBackoffMs)
        }
    }

    override val cncStatusFlow: Flow<CncStatus> = grpcStatusFlow

    companion object {
        private const val DEFAULT_INTERVAL_MS = 100
        private const val INITIAL_BACKOFF_MS = 500L
        private const val MAX_BACKOFF_MS = 5_000L
    }
}
