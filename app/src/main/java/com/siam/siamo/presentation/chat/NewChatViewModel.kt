package com.siam.siamo.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.siam.siamo.domain.model.UsernamePolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Validates permanent SIAMO IDs and unique `@username` handles locally.
 * Because Firebase is not configured yet, valid submissions honestly report
 * [NewChatLookupStatus.BackendUnavailable] and never fabricate user results.
 */
class NewChatViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NewChatUiState())
    val uiState: StateFlow<NewChatUiState> = _uiState.asStateFlow()

    private val siamoIdPattern = Regex("^SM-[A-Z0-9]{4}-[A-Z0-9]{4}$")

    fun onModeChanged(mode: LookupMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                query = "",
                lookupStatus = NewChatLookupStatus.Idle
            )
        }
    }

    fun onQueryChanged(raw: String) {
        _uiState.update {
            it.copy(
                query = raw,
                lookupStatus = NewChatLookupStatus.Idle
            )
        }
    }

    fun onFindUser() {
        val state = _uiState.value
        val status = when (state.mode) {
            LookupMode.USERNAME -> {
                val error = UsernamePolicy.validate(state.query)
                if (error != null) NewChatLookupStatus.InvalidUsername(error)
                else NewChatLookupStatus.BackendUnavailable
            }

            LookupMode.SIAMO_ID -> {
                val normalized = state.query.trim().uppercase()
                when {
                    normalized.isEmpty() -> NewChatLookupStatus.InvalidSiamoId(SiamoIdValidationError.EMPTY)
                    !siamoIdPattern.matches(normalized) ->
                        NewChatLookupStatus.InvalidSiamoId(SiamoIdValidationError.INVALID_FORMAT)
                    else -> NewChatLookupStatus.BackendUnavailable
                }
            }
        }
        _uiState.update { it.copy(lookupStatus = status) }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NewChatViewModel() as T
            }
        }
    }
}
