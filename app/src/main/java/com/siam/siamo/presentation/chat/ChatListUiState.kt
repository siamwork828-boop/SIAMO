package com.siam.siamo.presentation.chat

import com.siam.siamo.domain.model.chat.Conversation

/**
 * Immutable UI state for the Chats list screen.
 * [conversations] comes strictly from real repository emissions (empty until Firebase is wired).
 */
data class ChatListUiState(
    val searchQuery: String = "",
    val conversations: List<Conversation> = emptyList(),
    val isLoading: Boolean = false,
    val error: ChatListError? = null
)

enum class ChatListError {
    BACKEND_NOT_CONNECTED,
    LOAD_FAILED
}
