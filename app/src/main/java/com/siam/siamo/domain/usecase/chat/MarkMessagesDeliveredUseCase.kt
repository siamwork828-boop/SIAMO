package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant

class MarkMessagesDeliveredUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    suspend operator fun invoke(
        conversationId: String,
        messageIds: List<String>,
        recipientSiamoId: SiamoId
    ): ChatResult<Unit> {
        if (messageIds.isEmpty()) return ChatResult.Success(Unit)
        return chatRepository.markMessagesDelivered(
            conversationId = conversationId,
            messageIds = messageIds.distinct(),
            recipientSiamoId = recipientSiamoId,
            deliveredAtUtcMillis = utcNowMillis()
        )
    }
}
