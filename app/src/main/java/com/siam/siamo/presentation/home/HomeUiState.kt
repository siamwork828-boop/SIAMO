package com.siam.siamo.presentation.home

import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.UsernameAvailability

/**
 * Immutable UI state for the SIAMO Home screen and Profile Identity system.
 */
data class HomeUiState(
    val appName: String = "SIAMO",
    val versionLabel: String = "",
    val packageName: String = "",
    val selectedDestination: HomeDestination = HomeDestination.CHATS,
    val userIdentity: UserIdentity? = null,
    // Username edit dialog state
    val isEditUsernameDialogVisible: Boolean = false,
    val draftUsername: String = "",
    val usernameAvailability: UsernameAvailability = UsernameAvailability.Idle,
    val isUpdatingIdentity: Boolean = false,
    // Display name edit dialog state
    val isEditDisplayNameDialogVisible: Boolean = false,
    val draftDisplayName: String = "",
    val isDisplayNameInvalid: Boolean = false,
    val isDisplayNameBackendPending: Boolean = false
)
