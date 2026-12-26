package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.repository.ChatRepository

/**
 * Deletes a message according to explicit [DeleteScope] semantics:
 * - [DeleteScope.FOR_SENDER_ONLY]: hides for caller only.
 * - [DeleteScope.FOR_EVERYONE]: permitted only for the original sender.
 */
class DeleteMessageUseCase(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        message: Message,
        actorSiamoId: SiamoId,
        scope: DeleteScope
    ): ChatResult<Unit> {
        val error = MessagePolicy.validateDelete(message, actorSiamoId, scope)
        if (error != null) {
            return ChatResult.Failure(error)
        }
        return chatRepository.deleteMessage(
            conversationId = message.conversationId,
            messageId = message.messageId,
            actorSiamoId = actorSiamoId,
            scope = scope
        )
    }
}
