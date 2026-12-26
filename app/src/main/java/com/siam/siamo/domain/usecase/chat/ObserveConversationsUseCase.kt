package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ObserveConversationsUseCase(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(currentUserId: SiamoId): Flow<List<Conversation>> =
        chatRepository.observeConversations(currentUserId)
}
