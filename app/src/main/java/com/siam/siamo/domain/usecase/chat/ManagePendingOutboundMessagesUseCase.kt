package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.PendingOutboundMessage
import com.siam.siamo.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

/**
 * Manages the offline outbound queue contract without claiming messages
 * have reached the server.
 */
class ManagePendingOutboundMessagesUseCase(
    private val chatRepository: ChatRepository
) {
    fun observe(): Flow<List<PendingOutboundMessage>> =
        chatRepository.observePendingOutboundMessages()

    suspend fun enqueue(pending: PendingOutboundMessage): ChatResult<Unit> =
        chatRepository.enqueuePendingMessage(pending)

    suspend fun remove(clientMessageId: String): ChatResult<Unit> =
        chatRepository.removePendingMessage(clientMessageId)
}
