package com.siam.siamo.domain.model.chat

import com.siam.siamo.domain.model.SiamoId

/**
 * Represents a locally queued outbound message waiting to be delivered to the backend.
 * Queued messages are strictly local and must NEVER be presented as [MessageStatus.SENT]
 * until acknowledged by the server.
 */
data class PendingOutboundMessage(
    val clientMessageId: String,
    val conversationId: String,
    val senderSiamoId: SiamoId,
    val type: MessageType,
    val text: String? = null,
    val attachment: MessageAttachment? = null,
    val replyTo: MessageReply? = null,
    val forwardedFromMessageId: String? = null,
    val queuedAtUtcMillis: Long,
    val attemptCount: Int = 0,
    val lastFailureReason: String? = null
)

/**
 * Paginated slice of messages returned by a repository query.
 */
data class MessagePage(
    val messages: List<Message>,
    val nextCursor: String? = null,
    val hasMore: Boolean = false
)

/**
 * Combined search results for conversations and active (non-expired) messages.
 */
data class ChatSearchResult(
    val conversations: List<Conversation> = emptyList(),
    val messages: List<Message> = emptyList()
)

/**
 * Typed domain errors for messaging operations.
 */
sealed interface ChatError {
    data object EmptyContent : ChatError
    data object TextTooLong : ChatError
    data object MissingAttachment : ChatError
    data object InvalidAttachmentSize : ChatError
    data object NotMessageOwner : ChatError
    data object MessageNotEditable : ChatError
    data object MessageExpired : ChatError
    data object AlreadyDeleted : ChatError
    data class InvalidStatusTransition(
        val from: MessageStatus,
        val to: MessageStatus
    ) : ChatError
    data object BackendNotConnected : ChatError
    data object NotFound : ChatError
    data class Unknown(val detail: String? = null) : ChatError
}

/**
 * Explicit outcome wrapper for messaging operations.
 */
sealed interface ChatResult<out T> {
    data class Success<T>(val data: T) : ChatResult<T>
    data class Failure(val error: ChatError) : ChatResult<Nothing>
}
