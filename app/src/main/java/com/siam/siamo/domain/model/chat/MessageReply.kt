package com.siam.siamo.domain.model.chat

import com.siam.siamo.domain.model.SiamoId

/**
 * Lightweight quoted snapshot embedded when replying to another message.
 */
data class MessageReply(
    val messageId: String,
    val senderSiamoId: SiamoId,
    val messageType: MessageType,
    val previewText: String?
)
