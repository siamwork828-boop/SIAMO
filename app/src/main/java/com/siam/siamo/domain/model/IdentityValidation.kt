package com.siam.siamo.domain.model

/**
 * Client-side format validation errors for custom SIAMO usernames.
 * Authoritative availability and uniqueness checks always run on the backend.
 */
enum class UsernameValidationError {
    EMPTY,
    TOO_SHORT,
    TOO_LONG,
    INVALID_CHARACTERS,
    INVALID_BOUNDARY,
    RESERVED
}

/**
 * Outcome of checking whether a [Username] can be claimed.
 */
sealed interface UsernameAvailability {
    data object Idle : UsernameAvailability
    data object Checking : UsernameAvailability
    data object Available : UsernameAvailability
    data object Taken : UsernameAvailability
    data class Invalid(val error: UsernameValidationError) : UsernameAvailability
    data object BackendNotConnected : UsernameAvailability
}

/**
 * Generic result wrapper for identity mutations backed by a remote service.
 */
sealed interface IdentityResult<out T> {
    data class Success<T>(val data: T) : IdentityResult<T>
    data object Unavailable : IdentityResult<Nothing>
    data object BackendNotConnected : IdentityResult<Nothing>
    data class Invalid(val reason: UsernameValidationError? = null) : IdentityResult<Nothing>
}

/**
 * Shared format rules for custom SIAMO usernames.
 * Keeps client UX feedback consistent with future backend validation rules.
 */
object UsernamePolicy {
    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 24
    const val MAX_DISPLAY_NAME_LENGTH = 50

    private val allowedPattern = Regex("^[a-z0-9._]+$")
    private val reservedNames = setOf(
        "admin",
        "administrator",
        "official",
        "siam",
        "siamo",
        "support",
        "system",
        "security",
        "help"
    )

    fun normalize(raw: String): String = raw.trim().removePrefix("@").lowercase()

    fun validate(raw: String): UsernameValidationError? {
        val normalized = normalize(raw)
        return when {
            normalized.isEmpty() -> UsernameValidationError.EMPTY
            normalized.length < MIN_LENGTH -> UsernameValidationError.TOO_SHORT
            normalized.length > MAX_LENGTH -> UsernameValidationError.TOO_LONG
            !allowedPattern.matches(normalized) -> UsernameValidationError.INVALID_CHARACTERS
            normalized.startsWith('.') || normalized.endsWith('.') || normalized.contains("..") ->
                UsernameValidationError.INVALID_BOUNDARY
            normalized in reservedNames -> UsernameValidationError.RESERVED
            else -> null
        }
    }
}
