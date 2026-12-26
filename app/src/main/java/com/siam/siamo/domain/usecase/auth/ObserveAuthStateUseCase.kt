package com.siam.siamo.domain.usecase.auth

import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveAuthStateUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<AuthUser?> = authRepository.observeAuthState()
}
