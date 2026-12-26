package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.ChatSearchResult
import com.siam.siamo.domain.model.chat.Conversation
import com.siam.siamo.domain.model.chat.DeleteScope
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePage
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.PendingOutboundMessage
import kotlinx.coroutines.flow.Flow

/**
 * Pure-Kotlin messaging contract decoupled from Firebase Firestore or any concrete backend.
 *
 * Implementations must guarantee:
 * - Idempotent writes keyed by [Message.messageId] / [PendingOutboundMessage.clientMessageId].
 * - UTC timestamps for creation, edit, delivery, read, and expiry.
 * - Expired messages (`nowUtcMillis >= expiresAtUtcMillis`) are purged and never restored.
 * - Offline queued items stay strictly in pending state until server acknowledgement.
 */
interface ChatRepository {

    fun observeConversations(currentUserId: SiamoId): Flow<List<Conversation>>

    fun observeMessages(
        conversationId: String,
        pageSize: Int = MessagePolicy.DEFAULT_PAGE_SIZE,
        cursor: String? = null
    ): Flow<MessagePage>

    suspend fun sendMessage(message: Message): ChatResult<Message>

    suspend fun editMessage(
        conversationId: String,
        messageId: String,
        actorSiamoId: SiamoId,
        newText: String,
        editedAtUtcMillis: Long
    ): ChatResult<Message>

    suspend fun deleteMessage(
        conversationId: String,
        messageId: String,
        actorSiamoId: SiamoId,
        scope: DeleteScope
    ): ChatResult<Unit>

    suspend fun forwardMessage(
        sourceMessage: Message,
        targetConversationId: String,
        newClientMessageId: String,
        senderSiamoId: SiamoId,
        createdAtUtcMillis: Long
    ): ChatResult<Message>

    suspend fun markMessagesDelivered(
        conversationId: String,
        messageIds: List<String>,
        recipientSiamoId: SiamoId,
        deliveredAtUtcMillis: Long
    ): ChatResult<Unit>

    suspend fun markMessagesRead(
        conversationId: String,
        messageIds: List<String>,
        readerSiamoId: SiamoId,
        readAtUtcMillis: Long
    ): ChatResult<Unit>

    suspend fun search(
        currentUserId: SiamoId,
        query: String
    ): ChatResult<ChatSearchResult>

    fun observePendingOutboundMessages(): Flow<List<PendingOutboundMessage>>

    suspend fun enqueuePendingMessage(pending: PendingOutboundMessage): ChatResult<Unit>

    suspend fun removePendingMessage(clientMessageId: String): ChatResult<Unit>

    suspend fun deleteExpiredMessages(nowUtcMillis: Long): ChatResult<Int>
}
