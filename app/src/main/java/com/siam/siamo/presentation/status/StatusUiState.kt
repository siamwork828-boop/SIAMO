package com.siam.siamo.presentation.status

/**
 * Immutable UI state for the Status feature host.
 * Real status updates will be populated once backend services are implemented.
 */
data class StatusUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = false
)
