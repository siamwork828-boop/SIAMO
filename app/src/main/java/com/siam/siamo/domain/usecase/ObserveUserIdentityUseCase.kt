package com.siam.siamo.domain.usecase

import com.siam.siamo.domain.model.UserIdentity
import com.siam.siamo.domain.repository.IdentityRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserIdentityUseCase(
    private val identityRepository: IdentityRepository
) {
    operator fun invoke(): Flow<UserIdentity?> = identityRepository.observeCurrentIdentity()
}
