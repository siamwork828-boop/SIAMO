package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.Username
import com.siam.siamo.domain.model.UsernameAvailability
import kotlinx.coroutines.flow.Flow

/**
 * Contract for reading and updating SIAMO profile identity data.
 *
 * Notice there is intentionally no method to modify [com.siam.siamo.domain.model.SiamoId]:
 * the SIAMO ID is generated automatically on account creation and remains permanent.
 *
 * Uniqueness enforcement for both SIAMO ID and [Username] must be performed
 * atomically in the backend (e.g., Firestore transaction / Cloud Function) once
 * Firebase services are enabled.
 */
interface IdentityRepository {
    fun observeCurrentIdentity(): Flow<UserIdentity?>
    suspend fun checkUsernameAvailability(username: Username): UsernameAvailability
    suspend fun updateUsername(username: Username): IdentityResult<UserIdentity>
    suspend fun updateDisplayName(displayName: String): IdentityResult<UserIdentity>
}
