package com.siam.siamo.domain.usecase

import com.siam.siamo.domain.model.Username
import com.siam.siamo.domain.model.UsernameAvailability
import com.siam.siamo.domain.model.UsernamePolicy
import com.siam.siamo.domain.repository.IdentityRepository

/**
 * Validates username format locally and delegates availability checks to [IdentityRepository].
 */
class CheckUsernameAvailabilityUseCase(
    private val identityRepository: IdentityRepository
) {
    suspend operator fun invoke(rawUsername: String): UsernameAvailability {
        val validationError = UsernamePolicy.validate(rawUsername)
        if (validationError != null) {
            return UsernameAvailability.Invalid(validationError)
        }
        val normalized = Username(UsernamePolicy.normalize(rawUsername))
        return identityRepository.checkUsernameAvailability(normalized)
    }
}
