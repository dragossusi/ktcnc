package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.SystemMessageRepository
import ro.dragossusi.dispatcher.NewSingleThreadDispatcher
import ro.dragossusi.dispatcher.createScope
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.StreamErrorsRequest
import ro.dragossusi.proto.linuxcnc.status.SystemMessage

/** Remote implementation for [SystemMessageRepository] backed by gRPC server streaming. */
class SystemMessageRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
    newSingleThreadDispatcher: NewSingleThreadDispatcher,
    private val initialBackoffMs: Long = INITIAL_BACKOFF_MS,
    private val maxBackoffMs: Long = MAX_BACKOFF_MS,
) : SystemMessageRepository {

    private val scope = newSingleThreadDispatcher.createScope()

    override val systemMessageFlow: Flow<SystemMessage> = flow {
        val request = StreamErrorsRequest.getDefaultInstance()
        var backoffMs = initialBackoffMs
        while (true) {
            try {
                linuxCncGrpc.streamErrors(request).collect { systemMessage ->
                    backoffMs = initialBackoffMs
                    emit(systemMessage)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LOG.error(e) { "Error stream failed, reconnecting in ${backoffMs}ms" }
            }
            delay(backoffMs)
            backoffMs = (backoffMs * 2).coerceAtMost(maxBackoffMs)
        }
    }.shareIn(scope, started = SharingStarted.Lazily, replay = 1)

    companion object {
        private const val INITIAL_BACKOFF_MS = 500L
        private const val MAX_BACKOFF_MS = 5_000L
        private val LOG = KotlinLogging.logger("SystemMessageRepositoryRemote")
    }
}
