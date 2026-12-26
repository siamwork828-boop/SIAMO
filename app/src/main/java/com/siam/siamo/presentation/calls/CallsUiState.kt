package com.siam.siamo.presentation.calls

/**
 * Immutable UI state for the Calls feature host.
 * Real call history will be populated once calling services are implemented.
 */
data class CallsUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = false
)
