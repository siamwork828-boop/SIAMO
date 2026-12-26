package com.siam.siamo.domain.usecase.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.repository.ChatRepository
import com.siam.siamo.domain.repository.SettingsRepository
import java.time.Instant

/**
 * Marks messages as read ONLY when the user's read-receipt privacy setting is enabled.
 */
class MarkMessagesReadUseCase(
    private val chatRepository: ChatRepository,
    private val settingsRepository: SettingsRepository,
    private val utcNowMillis: () -> Long = { Instant.now().toEpochMilli() }
) {
    suspend operator fun invoke(
        conversationId: String,
        messageIds: List<String>,
        readerSiamoId: SiamoId
    ): ChatResult<Unit> {
        if (messageIds.isEmpty()) return ChatResult.Success(Unit)
        if (!settingsRepository.settings.value.privacy.readReceiptsEnabled) {
            return ChatResult.Success(Unit)
        }
        return chatRepository.markMessagesRead(
            conversationId = conversationId,
            messageIds = messageIds.distinct(),
            readerSiamoId = readerSiamoId,
            readAtUtcMillis = utcNowMillis()
        )
    }
}
