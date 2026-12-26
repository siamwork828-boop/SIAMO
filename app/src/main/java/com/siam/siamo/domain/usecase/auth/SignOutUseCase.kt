package com.siam.siamo.domain.usecase.auth

import com.siam.siamo.domain.repository.AuthRepository

class SignOutUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke() = authRepository.signOut()
}
