package com.siam.siamo.presentation.chat

import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.Username
import com.siam.siamo.domain.model.UsernameAvailability
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.ChatSearchResult
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.model.chat.ConversationParticipant
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePage
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.domain.model.chat.PendingOutboundMessage
import com.siam.siamo.domain.repository.ChatRepository
import com.siam.siamo.domain.repository.IdentityRepository
import com.siam.siamo.domain.usecase.ObserveUserIdentityUseCase
import com.siam.siamo.domain.usecase.chat.ObserveConversationsUseCase
import com.siam.siamo.domain.usecase.chat.SearchChatUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ChatListViewModelTest {

    private val baseUtc = Instant.parse("2026-12-26T12:00:00Z").toEpochMilli()
    private val me = UserIdentity(
        siamoId = SiamoId("SM-1000-AAAA"),
        username = Username("me"),
        displayName = "Me"
    )
    private val alice = conversation("c1", "SM-2000-BBBB", "Alice", "alice", "Hello")
    private val bob = conversation("c2", "SM-3000-CCCC", "Bob", "bob", "See you")

    @Test
    fun clearingSearchRestoresFullConversationList() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val chatRepo = FakeChatRepository(initialConversations = listOf(alice, bob))
            val vm = ChatListViewModel(
                observeUserIdentityUseCase = ObserveUserIdentityUseCase(FakeIdentityRepository(me)),
                observeConversationsUseCase = ObserveConversationsUseCase(chatRepo),
                searchChatUseCase = SearchChatUseCase(chatRepo, utcNowMillis = { baseUtc }),
                externalScope = scope
            )

            assertEquals(listOf("c1", "c2"), vm.uiState.value.conversations.map { it.conversationId })

            vm.onSearchQueryChanged("alice")
            assertEquals(listOf("c1"), vm.uiState.value.conversations.map { it.conversationId })

            vm.onSearchCleared()
            assertEquals("", vm.uiState.value.searchQuery)
            assertEquals(listOf("c1", "c2"), vm.uiState.value.conversations.map { it.conversationId })
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun retryResubscribesAndRecoversFromError() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val chatRepo = FakeChatRepository(
                initialConversations = listOf(alice, bob),
                failFirstObservation = true
            )
            val vm = ChatListViewModel(
                observeUserIdentityUseCase = ObserveUserIdentityUseCase(FakeIdentityRepository(me)),
                observeConversationsUseCase = ObserveConversationsUseCase(chatRepo),
                searchChatUseCase = SearchChatUseCase(chatRepo, utcNowMillis = { baseUtc }),
                externalScope = scope
            )

            assertEquals(1, chatRepo.observeCalls)
            assertEquals(ChatListError.LOAD_FAILED, vm.uiState.value.error)
            assertEquals(emptyList<Conversation>(), vm.uiState.value.conversations)

            vm.onRetry()
            assertEquals(2, chatRepo.observeCalls)
            assertNull(vm.uiState.value.error)
            assertEquals(listOf("c1", "c2"), vm.uiState.value.conversations.map { it.conversationId })
        } finally {
            scope.cancel()
        }
    }

    private fun conversation(
        id: String,
        siamoId: String,
        displayName: String,
        username: String,
        lastText: String
    ): Conversation = Conversation(
        conversationId = id,
        participants = listOf(
            ConversationParticipant(
                siamoId = SiamoId(siamoId),
                displayName = displayName,
                username = Username(username),
                joinedAtUtcMillis = baseUtc
            )
        ),
        lastMessage = Message(
            messageId = "m-$id",
            conversationId = id,
            senderSiamoId = SiamoId(siamoId),
            type = MessageType.TEXT,
            text = lastText,
            createdAtUtcMillis = baseUtc
        ),
        updatedAtUtcMillis = baseUtc
    )

    private class FakeIdentityRepository(private val identity: UserIdentity?) : IdentityRepository {
        override fun observeCurrentIdentity(): Flow<UserIdentity?> = flowOf(identity)
        override suspend fun checkUsernameAvailability(username: Username): UsernameAvailability =
            UsernameAvailability.BackendNotConnected
        override suspend fun updateUsername(username: Username): IdentityResult<UserIdentity> =
            IdentityResult.BackendNotConnected
        override suspend fun updateDisplayName(displayName: String): IdentityResult<UserIdentity> =
            IdentityResult.BackendNotConnected
    }

    private class FakeChatRepository(
        private val initialConversations: List<Conversation>,
        private var failFirstObservation: Boolean = false
    ) : ChatRepository {
        var observeCalls = 0

        override fun observeConversations(currentUserId: SiamoId): Flow<List<Conversation>> = flow {
            observeCalls++
            if (failFirstObservation) {
                failFirstObservation = false
                throw IllegalStateException("Simulated failure")
            }
            emit(initialConversations)
        }

        override fun observeMessages(conversationId: String, pageSize: Int, cursor: String?): Flow<MessagePage> =
            flowOf(MessagePage(emptyList()))
        override suspend fun sendMessage(message: Message): ChatResult<Message> = ChatResult.Success(message)
        override suspend fun editMessage(
            conversationId: String,
            messageId: String,
            actorSiamoId: SiamoId,
            newText: String,
            editedAtUtcMillis: Long
        ): ChatResult<Message> = throw UnsupportedOperationException()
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
        ): ChatResult<Message> = throw UnsupportedOperationException()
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
        ): ChatResult<Unit> = ChatResult.Success(Unit)
        override suspend fun search(currentUserId: SiamoId, query: String): ChatResult<ChatSearchResult> {
            val needle = query.trim().lowercase()
            val matches = initialConversations.filter { convo ->
                convo.participants.any {
                    it.displayName.lowercase().contains(needle) ||
                        it.username?.value?.lowercase()?.contains(needle) == true
                }
            }
            return ChatResult.Success(ChatSearchResult(conversations = matches))
        }
        override fun observePendingOutboundMessages(): Flow<List<PendingOutboundMessage>> = flowOf(emptyList())
        override suspend fun enqueuePendingMessage(pending: PendingOutboundMessage): ChatResult<Unit> =
            ChatResult.Success(Unit)
        override suspend fun removePendingMessage(clientMessageId: String): ChatResult<Unit> =
            ChatResult.Success(Unit)
        override suspend fun deleteExpiredMessages(nowUtcMillis: Long): ChatResult<Int> = ChatResult.Success(0)
    }
}
