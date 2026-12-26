package com.siam.siamo.domain.model

/**
 * Authenticated SIAMO user backed by Firebase Authentication.
 * Distinct from the permanent [SiamoId] and editable [Username] profile fields.
 */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String? = null,
    val isEmailVerified: Boolean = false,
    val createdAtTimestampMillis: Long? = null
)

/**
 * Typed domain errors for authentication validation and Firebase Auth responses.
 * Never embeds passwords or raw credentials.
 */
enum class AuthError {
    EMPTY_EMAIL,
    INVALID_EMAIL,
    EMPTY_PASSWORD,
    PASSWORD_TOO_SHORT,
    PASSWORD_MISMATCH,
    INVALID_CREDENTIALS,
    EMAIL_ALREADY_IN_USE,
    WEAK_PASSWORD,
    USER_DISABLED,
    TOO_MANY_REQUESTS,
    NETWORK_ERROR,
    UNKNOWN
}

/**
 * Explicit outcome wrapper for authentication operations.
 */
sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Failure(val error: AuthError) : AuthResult<Nothing>
}

/**
 * Pure-Kotlin input validation for email/password authentication.
 */
object AuthValidation {
    const val MIN_PASSWORD_LENGTH = 6

    private val emailRegex = Regex(
        "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$"
    )

    fun normalizeEmail(raw: String): String = raw.trim().lowercase()

    fun validateEmail(raw: String): AuthError? {
        val normalized = normalizeEmail(raw)
        return when {
            normalized.isEmpty() -> AuthError.EMPTY_EMAIL
            !emailRegex.matches(normalized) -> AuthError.INVALID_EMAIL
            else -> null
        }
    }

    fun validateSignIn(email: String, password: String): AuthError? =
        validateEmail(email) ?: when {
            password.isEmpty() -> AuthError.EMPTY_PASSWORD
            else -> null
        }

    fun validateRegistration(
        email: String,
        password: String,
        confirmPassword: String
    ): AuthError? = validateEmail(email) ?: when {
        password.isEmpty() -> AuthError.EMPTY_PASSWORD
        password.length < MIN_PASSWORD_LENGTH -> AuthError.PASSWORD_TOO_SHORT
        password != confirmPassword -> AuthError.PASSWORD_MISMATCH
        else -> null
    }
}
