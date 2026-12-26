package com.siam.siamo.domain.model

/**
 * Normalized custom username stored without the leading `@` symbol.
 * Uniqueness is enforced authoritatively by the backend when Firebase is enabled.
 */
@JvmInline
value class Username(val value: String) {
    val formatted: String
        get() = "@$value"
}
