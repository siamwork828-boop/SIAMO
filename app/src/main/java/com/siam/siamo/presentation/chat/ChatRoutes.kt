package com.siam.siamo.presentation.chat

import android.net.Uri

/**
 * Navigation routes owned by the Chat feature.
 */
object ChatRoutes {
    const val NEW_CHAT = "chat/new"
    const val ARG_CONVERSATION_ID = "conversationId"
    const val CONVERSATION_PATTERN = "chat/conversation/{$ARG_CONVERSATION_ID}"

    fun conversation(conversationId: String): String =
        "chat/conversation/${Uri.encode(conversationId)}"
}
