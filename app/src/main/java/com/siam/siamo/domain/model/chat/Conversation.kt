package com.siam.siamo.domain.model.chat

/**
 * Pure-Kotlin conversation summary entity.
 * All timestamps are stored strictly in UTC epoch milliseconds.
 */
data class Conversation(
    val conversationId: String,
    val participants: List<ConversationParticipant>,
    val lastMessage: Message? = null,
    val unreadCount: Int = 0,
    val updatedAtUtcMillis: Long,
    val isArchived: Boolean = false,
    val isPinned: Boolean = false
)
