package com.siam.siamo.presentation.chat

import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.Message

/**
 * Immutable UI state for a one-to-one SIAMO conversation screen.
 */
data class ConversationUiState(
    val conversationId: String = "",
    val participantName: String = "",
    val participantSiamoId: String = "",
    val currentUserSiamoId: SiamoId? = null,
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val hasLoadError: Boolean = false,
    val draftText: String = "",
    val replyTarget: Message? = null,
    val selectedMessageForActions: Message? = null,
    val isEmojiPickerVisible: Boolean = false,
    val isAttachmentSheetVisible: Boolean = false,
    val feedback: ConversationFeedback? = null
)

sealed interface ConversationFeedback {
    data object EmptyMessage : ConversationFeedback
    data object MessageTooLong : ConversationFeedback
    data object SendBackendUnavailable : ConversationFeedback
    data object ForwardBackendUnavailable : ConversationFeedback
    data object AttachmentBackendUnavailable : ConversationFeedback
    data object VoiceBackendUnavailable : ConversationFeedback
}
