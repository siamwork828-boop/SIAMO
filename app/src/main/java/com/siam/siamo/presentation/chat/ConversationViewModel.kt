package com.siam.siamo.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.model.chat.Message
import com.siam.siamo.domain.model.chat.MessagePolicy
import com.siam.siamo.domain.model.chat.MessageType
import com.siam.siamo.domain.usecase.ObserveUserIdentityUseCase
import com.siam.siamo.domain.usecase.chat.ObserveMessagesUseCase
import com.siam.siamo.domain.usecase.chat.ReplyToMessageUseCase
import com.siam.siamo.domain.usecase.chat.SendMessageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates the one-to-one Conversation UI using Phase 2 domain use cases.
 * Never simulates sent messages, delivery ticks, or read receipts when the
 * backend is unconfigured.
 */
class ConversationViewModel(
    private val conversationId: String,
    observeUserIdentityUseCase: ObserveUserIdentityUseCase,
    private val observeMessagesUseCase: ObserveMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val replyToMessageUseCase: ReplyToMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ConversationUiState(
            conversationId = conversationId,
            isLoading = false
        )
    )
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    init {
        observeUserIdentityUseCase()
            .onEach { identity ->
                _uiState.update { it.copy(currentUserSiamoId = identity?.siamoId) }
            }
            .launchIn(viewModelScope)

        observeMessages()
    }

    fun observeMessages() {
        _uiState.update { it.copy(isLoading = true, hasLoadError = false) }
        observeMessagesUseCase(conversationId)
            .catch {
                _uiState.update { it.copy(isLoading = false, hasLoadError = true) }
            }
            .onEach { page ->
                _uiState.update {
                    it.copy(
                        messages = page.messages,
                        isLoading = false,
                        hasLoadError = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onDraftChanged(text: String) {
        _uiState.update { it.copy(draftText = text, feedback = null) }
    }

    fun onInsertEmoji(emoji: String) {
        _uiState.update { it.copy(draftText = it.draftText + emoji, feedback = null) }
    }

    fun onToggleEmojiPicker() {
        _uiState.update {
            it.copy(
                isEmojiPickerVisible = !it.isEmojiPickerVisible,
                isAttachmentSheetVisible = false
            )
        }
    }

    fun onOpenAttachmentSheet() {
        _uiState.update {
            it.copy(
                isAttachmentSheetVisible = true,
                isEmojiPickerVisible = false
            )
        }
    }

    fun onDismissAttachmentSheet() {
        _uiState.update { it.copy(isAttachmentSheetVisible = false) }
    }

    fun onAttachmentOptionSelected() {
        _uiState.update {
            it.copy(
                isAttachmentSheetVisible = false,
                feedback = ConversationFeedback.AttachmentBackendUnavailable
            )
        }
    }

    fun onVoiceClick() {
        _uiState.update { it.copy(feedback = ConversationFeedback.VoiceBackendUnavailable) }
    }

    fun onSendClick() {
        val state = _uiState.value
        val validationError = MessagePolicy.validateText(state.draftText)
        if (validationError != null) {
            val feedback = if (validationError == ChatError.TextTooLong) {
                ConversationFeedback.MessageTooLong
            } else {
                ConversationFeedback.EmptyMessage
            }
            _uiState.update { it.copy(feedback = feedback) }
            return
        }

        val senderId = state.currentUserSiamoId
        if (senderId == null) {
            _uiState.update { it.copy(feedback = ConversationFeedback.SendBackendUnavailable) }
            return
        }

        viewModelScope.launch {
            val result = if (state.replyTarget != null) {
                replyToMessageUseCase(
                    conversationId = conversationId,
                    senderSiamoId = senderId,
                    targetMessage = state.replyTarget,
                    type = MessageType.TEXT,
                    text = state.draftText
                )
            } else {
                sendMessageUseCase(
                    conversationId = conversationId,
                    senderSiamoId = senderId,
                    type = MessageType.TEXT,
                    text = state.draftText
                )
            }
            when (result) {
                is ChatResult.Success -> _uiState.update {
                    it.copy(draftText = "", replyTarget = null, feedback = null)
                }
                is ChatResult.Failure -> _uiState.update {
                    it.copy(
                        feedback = when (result.error) {
                            ChatError.EmptyContent -> ConversationFeedback.EmptyMessage
                            ChatError.TextTooLong -> ConversationFeedback.MessageTooLong
                            else -> ConversationFeedback.SendBackendUnavailable
                        }
                    )
                }
            }
        }
    }

    fun onMessageLongPressed(message: Message) {
        _uiState.update { it.copy(selectedMessageForActions = message) }
    }

    fun onDismissMessageActions() {
        _uiState.update { it.copy(selectedMessageForActions = null) }
    }

    fun onSelectReply(message: Message) {
        _uiState.update {
            it.copy(
                replyTarget = message,
                selectedMessageForActions = null
            )
        }
    }

    fun onCancelReply() {
        _uiState.update { it.copy(replyTarget = null) }
    }

    fun onSelectForward() {
        _uiState.update {
            it.copy(
                selectedMessageForActions = null,
                feedback = ConversationFeedback.ForwardBackendUnavailable
            )
        }
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedback = null) }
    }

    companion object {
        fun factory(
            conversationId: String,
            observeUserIdentityUseCase: ObserveUserIdentityUseCase,
            observeMessagesUseCase: ObserveMessagesUseCase,
            sendMessageUseCase: SendMessageUseCase,
            replyToMessageUseCase: ReplyToMessageUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ConversationViewModel(
                    conversationId = conversationId,
                    observeUserIdentityUseCase = observeUserIdentityUseCase,
                    observeMessagesUseCase = observeMessagesUseCase,
                    sendMessageUseCase = sendMessageUseCase,
                    replyToMessageUseCase = replyToMessageUseCase
                ) as T
            }
        }
    }
}
