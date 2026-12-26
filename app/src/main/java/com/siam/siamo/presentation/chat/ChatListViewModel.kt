package com.siam.siamo.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siam.siamo.domain.model.SiamoId
import com.siam.siamo.domain.model.chat.ChatError
import com.siam.siamo.domain.model.chat.ChatResult
import com.siam.siamo.domain.usecase.ObserveUserIdentityUseCase
import com.siam.siamo.domain.usecase.chat.ObserveConversationsUseCase
import com.siam.siamo.domain.usecase.chat.SearchChatUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the SIAMO Chat List.
 * Keeps the full conversation list separate from search results so clearing
 * search always restores every loaded conversation, and retries actually
 * re-subscribe to [observeConversationsUseCase].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChatListViewModel(
    private val observeUserIdentityUseCase: ObserveUserIdentityUseCase,
    private val observeConversationsUseCase: ObserveConversationsUseCase,
    private val searchChatUseCase: SearchChatUseCase,
    externalScope: CoroutineScope? = null
) : ViewModel() {

    private val workScope: CoroutineScope = externalScope ?: viewModelScope

    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)
    private var currentUserId: SiamoId? = null
    private var allConversations: List<com.siam.siamo.domain.model.chat.Conversation> = emptyList()

    init {
        combine(
            observeUserIdentityUseCase(),
            retryTrigger
        ) { identity, _ -> identity }
            .onEach { identity -> currentUserId = identity?.siamoId }
            .flatMapLatest { identity ->
                val userId = identity?.siamoId ?: run {
                    allConversations = emptyList()
                    _uiState.update { it.copy(isLoading = false) }
                    return@flatMapLatest flowOf(emptyList())
                }
                _uiState.update { it.copy(isLoading = true, error = null) }
                observeConversationsUseCase(userId)
                    .catch {
                        allConversations = emptyList()
                        _uiState.update {
                            it.copy(
                                conversations = emptyList(),
                                isLoading = false,
                                error = ChatListError.LOAD_FAILED
                            )
                        }
                        emit(emptyList())
                    }
            }
            .onEach { conversations ->
                allConversations = conversations
                val activeQuery = _uiState.value.searchQuery
                _uiState.update { state ->
                    state.copy(
                        conversations = if (activeQuery.isBlank()) {
                            conversations
                        } else {
                            filterLocally(conversations, activeQuery)
                        },
                        isLoading = false
                    )
                }
            }
            .launchIn(workScope)
    }

    fun onSearchQueryChanged(query: String) {
        if (query.isBlank()) {
            onSearchCleared()
            return
        }
        _uiState.update {
            it.copy(
                searchQuery = query,
                conversations = filterLocally(allConversations, query),
                error = null
            )
        }
        val userId = currentUserId ?: return

        workScope.launch {
            when (val result = searchChatUseCase(userId, query)) {
                is ChatResult.Success -> {
                    if (_uiState.value.searchQuery == query) {
                        _uiState.update {
                            it.copy(
                                conversations = result.data.conversations,
                                error = null
                            )
                        }
                    }
                }
                is ChatResult.Failure -> {
                    if (_uiState.value.searchQuery == query) {
                        _uiState.update {
                            it.copy(
                                error = if (result.error == ChatError.BackendNotConnected) {
                                    ChatListError.BACKEND_NOT_CONNECTED
                                } else {
                                    ChatListError.LOAD_FAILED
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    fun onSearchCleared() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                conversations = allConversations,
                error = null
            )
        }
    }

    fun onRetry() {
        _uiState.update { it.copy(error = null, isLoading = currentUserId != null) }
        retryTrigger.update { it + 1 }
    }

    private fun filterLocally(
        source: List<com.siam.siamo.domain.model.chat.Conversation>,
        query: String
    ): List<com.siam.siamo.domain.model.chat.Conversation> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return source
        return source.filter { convo ->
            convo.participants.any {
                it.displayName.lowercase().contains(needle) ||
                    it.username?.value?.lowercase()?.contains(needle) == true ||
                    it.siamoId.value.lowercase().contains(needle)
            } || convo.lastMessage?.text?.lowercase()?.contains(needle) == true
        }
    }

    companion object {
        fun factory(
            observeUserIdentityUseCase: ObserveUserIdentityUseCase,
            observeConversationsUseCase: ObserveConversationsUseCase,
            searchChatUseCase: SearchChatUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatListViewModel(
                    observeUserIdentityUseCase = observeUserIdentityUseCase,
                    observeConversationsUseCase = observeConversationsUseCase,
                    searchChatUseCase = searchChatUseCase
                ) as T
            }
        }
    }
}
