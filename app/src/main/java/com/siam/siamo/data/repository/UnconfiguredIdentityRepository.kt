package com.siam.siamo.data.repository

import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.Username
import com.siam.siamo.domain.model.UsernameAvailability
import com.siam.siamo.domain.repository.IdentityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Honest placeholder [IdentityRepository] used before Firebase Authentication
 * and Cloud Firestore are enabled.
 *
 * Intentionally does NOT fabricate user accounts, SIAMO IDs, or fake username
 * availability results. Replace this binding in [com.siam.siamo.core.di.AppContainer]
 * with a Firebase-backed implementation that enforces uniqueness via atomic
 * transactions/Cloud Functions:
 * - Assign permanent `siamoId` on account creation (`siamoIds/{siamoId}` lock doc)
 * - Reserve/swap custom usernames (`usernames/{username}` lock doc)
 */
class UnconfiguredIdentityRepository : IdentityRepository {

    override fun observeCurrentIdentity(): Flow<UserIdentity?> = flowOf(null)

    override suspend fun checkUsernameAvailability(username: Username): UsernameAvailability =
        UsernameAvailability.BackendNotConnected

    override suspend fun updateUsername(username: Username): IdentityResult<UserIdentity> =
        IdentityResult.BackendNotConnected

    override suspend fun updateDisplayName(displayName: String): IdentityResult<UserIdentity> =
        IdentityResult.BackendNotConnected
}
