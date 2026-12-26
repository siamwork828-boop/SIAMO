package com.siam.siamo.domain.model.chat

import com.siam.siamo.domain.model.SiamoId

/**
 * Core pure-Kotlin SIAMO message entity.
 *
 * - [messageId] is a unique client-generated idempotency key so retries never duplicate messages.
 * - All timestamps are stored strictly in UTC epoch milliseconds.
 * - [expiresAtUtcMillis] is always exactly 24 hours after [createdAtUtcMillis].
 */
data class Message(
    val messageId: String,
    val conversationId: String,
    val senderSiamoId: SiamoId,
    val type: MessageType,
    val text: String? = null,
    val attachment: MessageAttachment? = null,
    val replyTo: MessageReply? = null,
    val forwardedFromMessageId: String? = null,
    val createdAtUtcMillis: Long,
    val expiresAtUtcMillis: Long = MessagePolicy.computeExpiresAtUtcMillis(createdAtUtcMillis),
    val editedAtUtcMillis: Long? = null,
    val status: MessageStatus = MessageStatus.SENDING,
    val isDeletedForEveryone: Boolean = false,
    val deletedForUserIds: Set<SiamoId> = emptySet()
) {
    fun isDeletedFor(userId: SiamoId): Boolean =
        isDeletedForEveryone || userId in deletedForUserIds
}
