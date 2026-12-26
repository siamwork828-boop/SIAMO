package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.chat.MessagePage
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

/**
 * Observes a paginated message stream and guarantees expired messages are
 * never surfaced (even if returned from a restored backup or local cache).
 */
class ObserveMessagesUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    operator fun invoke(
        conversationId: String,
        pageSize: Int = MessagePolicy.DEFAULT_PAGE_SIZE,
        cursor: String? = null
    ): Flow<MessagePage> = chatRepository.observeMessages(conversationId, pageSize, cursor)
        .map { page ->
            page.copy(messages = MessagePolicy.filterActive(page.messages, utcNowMillis()))
        }
}
