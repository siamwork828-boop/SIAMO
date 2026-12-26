package com.siam.siamo.domain.usecase.auth

import com.siam.siamo.domain.model.AuthResult
import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.model.AuthValidation
import com.siam.siamo.domain.repository.AuthRepository

class RegisterWithEmailUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult<AuthUser> {
        val error = AuthValidation.validateRegistration(email, password, confirmPassword)
        if (error != null) return AuthResult.Failure(error)
        return authRepository.registerWithEmail(
            email = AuthValidation.normalizeEmail(email),
            password = password
        )
    }
}
