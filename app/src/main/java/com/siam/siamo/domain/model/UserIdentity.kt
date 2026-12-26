package com.siam.siamo.domain.model

/**
 * Complete profile identity for a SIAMO user.
 *
 * - [siamoId] is assigned automatically on account creation and is permanent.
 * - [username] is optional until claimed, unique across all accounts, and editable.
 * - [displayName] is freely editable and independent of [siamoId] and [username].
 */
data class UserIdentity(
    val siamoId: SiamoId,
    val username: Username?,
    val displayName: String,
    val photoUrl: String? = null
)
