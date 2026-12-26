package com.siam.siamo.domain.chat

import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppSettings
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacySettings
import com.siam.siamo.domain.model.PrivacyVisibility
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.ChatSearchResult
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePage
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.domain.model.chat.PendingOutboundMessage
import com.siam.siamo.domain.repository.ChatRepository
import com.siam.siamo.domain.repository.SettingsRepository
import com.siam.siamo.domain.usecase.chat.DeleteExpiredMessagesUseCase
import com.siam.siamo.domain.usecase.chat.ForwardMessageUseCase
import com.siam.siamo.domain.usecase.chat.MarkMessagesReadUseCase
import com.siam.siamo.domain.usecase.chat.SendMessageUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ChatUseCasesTest {

    private val sender = SiamoId("SM-1000-AAAA")
    private val baseUtc = Instant.parse("2026-12-26T12:00:00Z").toEpochMilli()

    @Test
    fun sendMessageUsesUniqueIdempotentIdAnd24hExpiry() = runBlocking {
        val repo = InMemoryTestChatRepository()
        val useCase = SendMessageUseCase(
            chatRepository = repo,
            utcNowMillis = { baseUtc },
            idGenerator = { "client-id-1" }
        )

        val result = useCase(
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "  Hello world  "
        )
        assertTrue(result is ChatResult.Success)
        val sent = (result as ChatResult.Success).data
        assertEquals("client-id-1", sent.messageId)
        assertEquals("Hello world", sent.text)
        assertEquals(baseUtc, sent.createdAtUtcMillis)
        assertEquals(baseUtc + MessagePolicy.MESSAGE_TTL_MILLIS, sent.expiresAtUtcMillis)
    }

    @Test
    fun markMessagesReadRespectsReadReceiptPrivacySetting() = runBlocking {
        val repo = InMemoryTestChatRepository()
        val settingsRepo = FakeSettingsRepository(readReceiptsEnabled = false)
        val useCase = MarkMessagesReadUseCase(repo, settingsRepo, utcNowMillis = { baseUtc })

        val result = useCase("c1", listOf("m1", "m2"), sender)
        assertTrue(result is ChatResult.Success)
        assertEquals(0, repo.readReceiptCalls)

        settingsRepo.setReadReceiptsEnabled(true)
        useCase("c1", listOf("m1", "m2"), sender)
        assertEquals(1, repo.readReceiptCalls)
    }

    @Test
    fun forwardRejectsExpiredMessages() = runBlocking {
        val repo = InMemoryTestChatRepository()
        val useCase = ForwardMessageUseCase(
            chatRepository = repo,
            utcNowMillis = { baseUtc },
            idGenerator = { "fwd-1" }
        )
        val expired = Message(
            messageId = "old-1",
            conversationId = "c1",
            senderSiamoId = sender,
            type = MessageType.TEXT,
            text = "expired",
            createdAtUtcMillis = baseUtc - MessagePolicy.MESSAGE_TTL_MILLIS
        )
        val result = useCase(expired, "c2", sender)
        assertTrue(result is ChatResult.Failure)
        assertEquals(ChatError.MessageExpired, (result as ChatResult.Failure).error)
    }

    @Test
    fun deleteExpiredMessagesPassesReliableUtcTimestamp() = runBlocking {
        val repo = InMemoryTestChatRepository()
        val useCase = DeleteExpiredMessagesUseCase(repo, utcNowMillis = { baseUtc })
        val result = useCase()
        assertTrue(result is ChatResult.Success)
        assertEquals(baseUtc, repo.lastPurgeUtcMillis)
    }

    private class FakeSettingsRepository(readReceiptsEnabled: Boolean) : SettingsRepository {
        override val settings: StateFlow<AppSettings> = MutableStateFlow(
            AppSettings(privacy = PrivacySettings(readReceiptsEnabled = readReceiptsEnabled))
        )

        override fun setReadReceiptsEnabled(enabled: Boolean) {
            val flow = settings as MutableStateFlow<AppSettings>
            flow.value = flow.value.copy(privacy = flow.value.privacy.copy(readReceiptsEnabled = enabled))
        }

        override fun setLanguage(language: AppLanguage) = Unit
        override fun setThemeMode(themeMode: AppThemeMode) = Unit
        override fun setLastSeenVisibility(visibility: PrivacyVisibility) = Unit
        override fun setOnlineVisibility(visibility: OnlineVisibility) = Unit
        override fun setProfilePhotoVisibility(visibility: PrivacyVisibility) = Unit
        override fun setAboutVisibility(visibility: PrivacyVisibility) = Unit
        override fun setStatusPrivacy(visibility: PrivacyVisibility) = Unit
        override fun setAppLockEnabled(enabled: Boolean) = Unit
        override fun setBiometricUnlockEnabled(enabled: Boolean) = Unit
        override fun setLockTimeout(timeout: LockTimeout) = Unit
        override fun setLocalProfilePhotoPath(path: String?) = Unit
        override fun clearSessionPreferences() = Unit
    }

    private class InMemoryTestChatRepository : ChatRepository {
        var readReceiptCalls = 0
        var lastPurgeUtcMillis: Long? = null

        override fun observeConversations(currentUserId: SiamoId): Flow<List<Conversation>> = flowOf(emptyList())
        override fun observeMessages(conversationId: String, pageSize: Int, cursor: String?): Flow<MessagePage> =
            flowOf(MessagePage(emptyList()))
        override suspend fun sendMessage(message: Message): ChatResult<Message> = ChatResult.Success(message)
        override suspend fun editMessage(
            conversationId: String,
            messageId: String,
            actorSiamoId: SiamoId,
            newText: String,
            editedAtUtcMillis: Long
        ): ChatResult<Message> = ChatResult.Failure(ChatError.NotFound)
        override suspend fun deleteMessage(
            conversationId: String,
            messageId: String,
            actorSiamoId: SiamoId,
            scope: DeleteScope
        ): ChatResult<Unit> = ChatResult.Success(Unit)
        override suspend fun forwardMessage(
            sourceMessage: Message,
            targetConversationId: String,
            newClientMessageId: String,
            senderSiamoId: SiamoId,
            createdAtUtcMillis: Long
        ): ChatResult<Message> = ChatResult.Success(
            sourceMessage.copy(
                messageId = newClientMessageId,
                conversationId = targetConversationId,
                senderSiamoId = senderSiamoId,
                forwardedFromMessageId = sourceMessage.messageId,
                createdAtUtcMillis = createdAtUtcMillis
            )
        )
        override suspend fun markMessagesDelivered(
            conversationId: String,
            messageIds: List<String>,
            recipientSiamoId: SiamoId,
            deliveredAtUtcMillis: Long
        ): ChatResult<Unit> = ChatResult.Success(Unit)
        override suspend fun markMessagesRead(
            conversationId: String,
            messageIds: List<String>,
            readerSiamoId: SiamoId,
            readAtUtcMillis: Long
        ): ChatResult<Unit> {
            readReceiptCalls++
            return ChatResult.Success(Unit)
        }
        override suspend fun search(currentUserId: SiamoId, query: String): ChatResult<ChatSearchResult> =
            ChatResult.Success(ChatSearchResult())
        override fun observePendingOutboundMessages(): Flow<List<PendingOutboundMessage>> = flowOf(emptyList())
        override suspend fun enqueuePendingMessage(pending: PendingOutboundMessage): ChatResult<Unit> =
            ChatResult.Success(Unit)
        override suspend fun removePendingMessage(clientMessageId: String): ChatResult<Unit> =
            ChatResult.Success(Unit)
        override suspend fun deleteExpiredMessages(nowUtcMillis: Long): ChatResult<Int> {
            lastPurgeUtcMillis = nowUtcMillis
            return ChatResult.Success(0)
        }
    }
}
