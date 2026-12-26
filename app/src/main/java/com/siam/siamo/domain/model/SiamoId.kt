package com.siam.siamo.domain.model

/**
 * Permanent, system-assigned SIAMO identifier generated when an account is created.
 * Intentionally immutable and separate from user-editable [Username] and display name.
 */
@JvmInline
value class SiamoId(val value: String)
