package com.siam.siamo.presentation.chat

import com.siam.siamo.domain.model.UsernameValidationError

enum class LookupMode {
    USERNAME,
    SIAMO_ID
}

enum class SiamoIdValidationError {
    EMPTY,
    INVALID_FORMAT
}

sealed interface NewChatLookupStatus {
    data object Idle : NewChatLookupStatus
    data class InvalidUsername(val error: UsernameValidationError) : NewChatLookupStatus
    data class InvalidSiamoId(val error: SiamoIdValidationError) : NewChatLookupStatus
    data object BackendUnavailable : NewChatLookupStatus
}

data class NewChatUiState(
    val mode: LookupMode = LookupMode.USERNAME,
    val query: String = "",
    val lookupStatus: NewChatLookupStatus = NewChatLookupStatus.Idle
)
