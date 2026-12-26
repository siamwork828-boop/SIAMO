package com.siam.siamo.domain.usecase

import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.model.Username
import com.siam.siamo.domain.model.UsernamePolicy
import com.siam.siamo.domain.repository.IdentityRepository

/**
 * Requests a custom username update. Format is validated locally first;
 * uniqueness and collision prevention are enforced by the backend repository.
 */
class UpdateUsernameUseCase(
    private val identityRepository: IdentityRepository
) {
    suspend operator fun invoke(rawUsername: String): IdentityResult<UserIdentity> {
        val validationError = UsernamePolicy.validate(rawUsername)
        if (validationError != null) {
            return IdentityResult.Invalid(validationError)
        }
        val normalized = Username(UsernamePolicy.normalize(rawUsername))
        return identityRepository.updateUsername(normalized)
    }
}
