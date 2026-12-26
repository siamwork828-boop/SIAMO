package com.siam.siamo.domain.model.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.Username

/**
 * A participant belonging to a [Conversation].
 */
data class ConversationParticipant(
    val siamoId: SiamoId,
    val displayName: String,
    val username: Username? = null,
    val photoUrl: String? = null,
    val joinedAtUtcMillis: Long,
    val lastDeliveredMessageId: String? = null,
    val lastReadMessageId: String? = null,
    val mutedUntilUtcMillis: Long? = null
)
