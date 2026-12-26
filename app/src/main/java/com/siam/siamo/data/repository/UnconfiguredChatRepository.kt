package com.siam.siamo.data.repository

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.ChatSearchResult
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePage
import com.siam.siamo.domain.model.chat.PendingOutboundMessage
import com.siam.siamo.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Honest unconfigured [ChatRepository] used before Firebase Auth & Cloud Firestore
 * are enabled. Emits empty real streams and explicitly returns
 * [ChatError.BackendNotConnected] for every mutation and search operation.
 *
 * Intentionally contains ZERO fake conversations, messages, or users.
 */
class UnconfiguredChatRepository : ChatRepository {

    override fun observeConversations(currentUserId: SiamoId): Flow<List<Conversation>> =
        flowOf(emptyList())

    override fun observeMessages(
        conversationId: String,
        pageSize: Int,
        cursor: String?
    ): Flow<MessagePage> = flowOf(MessagePage(messages = emptyList(), nextCursor = null, hasMore = false))

    override suspend fun sendMessage(message: Message): ChatResult<Message> =
        ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun editMessage(
        conversationId: String,
        messageId: String,
        actorSiamoId: SiamoId,
        newText: String,
        editedAtUtcMillis: Long
    ): ChatResult<Message> = ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun deleteMessage(
        conversationId: String,
        messageId: String,
        actorSiamoId: SiamoId,
        scope: DeleteScope
    ): ChatResult<Unit> = ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun forwardMessage(
        sourceMessage: Message,
        targetConversationId: String,
        newClientMessageId: String,
        senderSiamoId: SiamoId,
        createdAtUtcMillis: Long
    ): ChatResult<Message> = ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun markMessagesDelivered(
        conversationId: String,
        messageIds: List<String>,
        recipientSiamoId: SiamoId,
        deliveredAtUtcMillis: Long
    ): ChatResult<Unit> = ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun markMessagesRead(
        conversationId: String,
        messageIds: List<String>,
        readerSiamoId: SiamoId,
        readAtUtcMillis: Long
    ): ChatResult<Unit> = ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun search(
        currentUserId: SiamoId,
        query: String
    ): ChatResult<ChatSearchResult> = ChatResult.Failure(ChatError.BackendNotConnected)

    override fun observePendingOutboundMessages(): Flow<List<PendingOutboundMessage>> =
        flowOf(emptyList())

    override suspend fun enqueuePendingMessage(pending: PendingOutboundMessage): ChatResult<Unit> =
        ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun removePendingMessage(clientMessageId: String): ChatResult<Unit> =
        ChatResult.Failure(ChatError.BackendNotConnected)

    override suspend fun deleteExpiredMessages(nowUtcMillis: Long): ChatResult<Int> =
        ChatResult.Failure(ChatError.BackendNotConnected)
}
