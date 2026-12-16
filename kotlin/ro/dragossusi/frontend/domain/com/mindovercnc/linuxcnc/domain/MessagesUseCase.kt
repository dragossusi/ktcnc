package com.mindovercnc.linuxcnc.domain

import com.mindovercnc.linuxcnc.domain.model.Message
import ro.dragossusi.model.CncStateMessage
import ro.dragossusi.data.common.api.CncMessagesRepository
import ro.dragossusi.data.common.api.EmcMessagesRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import mu.KotlinLogging
import ro.dragossusi.proto.linuxcnc.status.MessageType
import kotlin.time.ExperimentalTime

class MessagesUseCase(
    private val emcMessagesRepository: EmcMessagesRepository,
    private val cncMessagesRepository: CncMessagesRepository,
) {
    @OptIn(ExperimentalTime::class)
    fun getAllMessages() =
        combine(
            emcMessagesRepository.messagesFlow,
            cncMessagesRepository.messagesFlow,
        ) { emcMessages, uiMessages ->
            buildList {
                emcMessages.forEach { emcMsg ->
                    this.add(Message(emcMsg.message, emcMsg.type.toMessageLevel()))
                }
                uiMessages.forEach { uiMsg ->
                    this.add(Message(uiMsg.key.name, uiMsg.key.level.toMessageLevel()))
                }
            }
        }
            .onEach { LOG.debug { "Message list is: $it" } }

    private fun CncStateMessage.Level.toMessageLevel() =
        when (this) {
            CncStateMessage.Level.Error -> Message.Level.ERROR
            CncStateMessage.Level.Warning -> Message.Level.WARNING
            CncStateMessage.Level.Info -> Message.Level.INFO
        }

    private fun MessageType.toMessageLevel() =
        when (this) {
            MessageType.MESSAGE_TYPE_NML_ERROR,
            MessageType.MESSAGE_TYPE_OPERATOR_ERROR -> {
                Message.Level.ERROR
            }

            else -> {
                Message.Level.INFO
            }
        }

    companion object {
        private val LOG = KotlinLogging.logger("MessagesUseCase")
    }
}
