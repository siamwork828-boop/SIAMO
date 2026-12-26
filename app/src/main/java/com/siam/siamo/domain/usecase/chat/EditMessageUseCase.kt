package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant

/**
 * Enforces that only the original sender can edit a non-expired, non-deleted text message.
 */
class EditMessageUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    suspend operator fun invoke(
        message: Message,
        actorSiamoId: SiamoId,
        newText: String
    ): ChatResult<Message> {
        val nowUtc = utcNowMillis()
        val error = MessagePolicy.validateEdit(message, actorSiamoId, newText, nowUtc)
        if (error != null) {
            return ChatResult.Failure(error)
        }
        return chatRepository.editMessage(
            conversationId = message.conversationId,
            messageId = message.messageId,
            actorSiamoId = actorSiamoId,
            newText = newText.trim(),
            editedAtUtcMillis = nowUtc
        )
    }
}
