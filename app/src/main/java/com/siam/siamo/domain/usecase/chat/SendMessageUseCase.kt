package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessageAttachment
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageReply
import com.siam.siamo.domain.model.chat.MessageStatus
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant
import java.util.UUID

/**
 * Validates and submits a message with a unique idempotent [clientMessageId],
 * canonical UTC creation timestamp, and exact 24-hour expiry timestamp.
 */
class SendMessageUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() },
    private val idGenerator: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(
        conversationId: String,
        senderSiamoId: SiamoId,
        type: MessageType,
        text: String? = null,
        attachment: MessageAttachment? = null,
        replyTo: MessageReply? = null,
        forwardedFromMessageId: String? = null,
        clientMessageId: String = idGenerator()
    ): ChatResult<Message> {
        val validationError = MessagePolicy.validateSend(type, text, attachment)
        if (validationError != null) {
            return ChatResult.Failure(validationError)
        }

        val createdAtUtc = utcNowMillis()
        val message = Message(
            messageId = clientMessageId,
            conversationId = conversationId,
            senderSiamoId = senderSiamoId,
            type = type,
            text = text?.trim(),
            attachment = attachment,
            replyTo = replyTo,
            forwardedFromMessageId = forwardedFromMessageId,
            createdAtUtcMillis = createdAtUtc,
            expiresAtUtcMillis = MessagePolicy.computeExpiresAtUtcMillis(createdAtUtc),
            status = MessageStatus.SENDING
        )
        return chatRepository.sendMessage(message)
    }
}
