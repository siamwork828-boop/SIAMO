package com.siam.siamo.presentation.auth

import com.siam.siamo.domain.model.AuthError
import com.siam.siamo.domain.model.AuthUser

enum class AuthMode {
    LOGIN,
    REGISTER
}

/**
 * Immutable UI state for SIAMO Firebase Email/Password authentication.
 * Passwords live only in active input state while submitting and are cleared on success/logout.
 */
data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isCheckingSession: Boolean = true,
    val isSubmitting: Boolean = false,
    val error: AuthError? = null,
    val currentUser: AuthUser? = null
)
