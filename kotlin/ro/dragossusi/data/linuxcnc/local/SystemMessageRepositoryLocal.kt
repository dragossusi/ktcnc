package ro.dragossusi.data.linuxcnc.local

import ro.dragossusi.data.linuxcnc.api.SystemMessageRepository
import ro.dragossusi.dispatcher.NewSingleThreadDispatcher
import ro.dragossusi.dispatcher.createScope
import com.mindovercnc.linuxcnc.ErrorReader
import kotlinx.coroutines.flow.*
import mu.KotlinLogging
import ro.dragossusi.proto.linuxcnc.status.MessageType
import ro.dragossusi.proto.linuxcnc.status.SystemMessage
import com.mindovercnc.linuxcnc.model.SystemMessage.MessageType as KtlCncMessageType

/** Local implementation for [SystemMessageRepository]. */
class SystemMessageRepositoryLocal(
    errorReader: ErrorReader,
    newSingleThreadDispatcher: NewSingleThreadDispatcher
) : SystemMessageRepository {

    private val scope = newSingleThreadDispatcher.createScope()

    override val systemMessageFlow: Flow<SystemMessage> =
        errorReader.refresh(10L)
            .filterNotNull()
            .map { message ->
                SystemMessage.newBuilder()
                    .setMessage(message.message)
                    .setType(message.type.toProtoType())
                    .setTimestampMillis(message.time.time)
                    .build()
            }
            .onEach { message ->
                LOG.info { "New message received: $message" }
            }
            .shareIn(scope, started = SharingStarted.Lazily, replay = 1)

    private fun KtlCncMessageType.toProtoType() = when (this) {
        KtlCncMessageType.NMLError -> MessageType.MESSAGE_TYPE_NML_ERROR
        KtlCncMessageType.NMLText -> MessageType.MESSAGE_TYPE_NML_TEXT
        KtlCncMessageType.NMLDisplay -> MessageType.MESSAGE_TYPE_NML_DISPLAY
        KtlCncMessageType.CommandLog -> MessageType.MESSAGE_TYPE_COMMAND_LOG
        KtlCncMessageType.OperatorError -> MessageType.MESSAGE_TYPE_OPERATOR_ERROR
        KtlCncMessageType.OperatorText -> MessageType.MESSAGE_TYPE_OPERATOR_TEXT
        KtlCncMessageType.OperatorDisplay -> MessageType.MESSAGE_TYPE_OPERATOR_DISPLAY
    }

    companion object {
        private val LOG = KotlinLogging.logger("SystemMessageRepositoryLocal")
    }
}
