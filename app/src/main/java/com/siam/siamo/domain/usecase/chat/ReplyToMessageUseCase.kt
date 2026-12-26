package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessageAttachment
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageReply
import com.siam.siamo.domain.model.chat.MessageType
import java.time.Instant
import java.util.UUID

/**
 * Replies to an active (non-expired, non-deleted) message by embedding a quoted snapshot.
 */
class ReplyToMessageUseCase(
    private val sendMessageUseCase: SendMessageUseCase,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() },
    private val idGenerator: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(
        conversationId: String,
        senderSiamoId: SiamoId,
        targetMessage: Message,
        type: MessageType,
        text: String? = null,
        attachment: MessageAttachment? = null,
        clientMessageId: String = idGenerator()
    ): ChatResult<Message> {
        if (targetMessage.isDeletedForEveryone) {
            return ChatResult.Failure(ChatError.AlreadyDeleted)
        }
        if (MessagePolicy.isExpired(targetMessage, utcNowMillis())) {
            return ChatResult.Failure(ChatError.MessageExpired)
        }

        val reply = MessageReply(
            messageId = targetMessage.messageId,
            senderSiamoId = targetMessage.senderSiamoId,
            messageType = targetMessage.type,
            previewText = targetMessage.text?.take(120)
        )
        return sendMessageUseCase(
            conversationId = conversationId,
            senderSiamoId = senderSiamoId,
            type = type,
            text = text,
            attachment = attachment,
            replyTo = reply,
            clientMessageId = clientMessageId
        )
    }
}
