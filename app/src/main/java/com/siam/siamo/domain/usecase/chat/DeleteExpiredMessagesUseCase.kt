package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.repository.ChatRepository
import java.time.Instant

/**
 * Purges messages that have reached or passed their 24-hour UTC expiration timestamp.
 */
class DeleteExpiredMessagesUseCase(
    private val chatRepository: ChatRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    suspend operator fun invoke(nowUtcMillis: Long = utcNowMillis()): ChatResult<Int> =
        chatRepository.deleteExpiredMessages(nowUtcMillis)
}
