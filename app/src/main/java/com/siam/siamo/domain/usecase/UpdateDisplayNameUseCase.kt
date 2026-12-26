package com.siam.siamo.domain.usecase

import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.UsernamePolicy
import com.siam.siamo.domain.repository.IdentityRepository

/**
 * Updates the user's freely editable display name independently of SIAMO ID and username.
 */
class UpdateDisplayNameUseCase(
    private val identityRepository: IdentityRepository
) {
    suspend operator fun invoke(rawDisplayName: String): IdentityResult<UserIdentity> {
        val trimmed = rawDisplayName.trim()
        if (trimmed.isEmpty() || trimmed.length > UsernamePolicy.MAX_DISPLAY_NAME_LENGTH) {
            return IdentityResult.Invalid()
        }
        return identityRepository.updateDisplayName(trimmed)
    }
}
