package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.ChatSearchResult
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant

/**
 * Searches conversations and messages while stripping any expired messages from results.
 */
class SearchChatUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    suspend operator fun invoke(
        currentUserId: SiamoId,
        query: String
    ): ChatResult<ChatSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return ChatResult.Success(ChatSearchResult())
        }
        return when (val result = chatRepository.search(currentUserId, trimmed)) {
            is ChatResult.Success -> ChatResult.Success(
                result.data.copy(
                    messages = MessagePolicy.filterActive(result.data.messages, utcNowMillis())
                )
            )
            is ChatResult.Failure -> result
        }
    }
}
