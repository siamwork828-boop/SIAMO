package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant
import java.util.UUID

/**
 * Forwards an active (non-expired, non-deleted) message into another conversation
 * using a new unique client message ID and fresh 24-hour UTC lifetime.
 */
class ForwardMessageUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() },
    private val idGenerator: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(
        sourceMessage: Message,
        targetConversationId: String,
        senderSiamoId: SiamoId,
        newClientMessageId: String = idGenerator()
    ): ChatResult<Message> {
        val nowUtc = utcNowMillis()
        if (sourceMessage.isDeletedForEveryone) {
            return ChatResult.Failure(ChatError.AlreadyDeleted)
        }
        if (MessagePolicy.isExpired(sourceMessage, nowUtc)) {
            return ChatResult.Failure(ChatError.MessageExpired)
        }
        return chatRepository.forwardMessage(
            sourceMessage = sourceMessage,
            targetConversationId = targetConversationId,
            newClientMessageId = newClientMessageId,
            senderSiamoId = senderSiamoId,
            createdAtUtcMillis = nowUtc
        )
    }
}
