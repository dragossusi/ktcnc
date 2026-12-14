package ro.dragossusi.data.linuxcnc.remote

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
import ro.dragossusi.proto.linuxcnc.ReadErrorRequest
import ro.dragossusi.proto.linuxcnc.status.SystemMessage

/** Remote implementation for [SystemMessageRepository]. */
class SystemMessageRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
    newSingleThreadDispatcher: NewSingleThreadDispatcher
) : SystemMessageRepository {

    private val scope = newSingleThreadDispatcher.createScope()

    override val systemMessageFlow: Flow<SystemMessage> = flow {
        val request = ReadErrorRequest.getDefaultInstance()
        while (true) {
            try {
                val systemMessage = linuxCncGrpc.readError(request)
                emit(systemMessage)
            } catch (e: Exception) {
                LOG.error(e) { "Failed to get error" }
            }
            delay(100L)
        }
    }.shareIn(scope, started = SharingStarted.Lazily, replay = 1)

    companion object {
        private val LOG = KotlinLogging.logger("SystemMessageRepositoryRemote")
    }
}
