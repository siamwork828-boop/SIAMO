package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.AuthResult
import com.siam.siamo.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

/**
 * Contract for real authentication operations backed by Firebase Authentication.
 */
interface AuthRepository {
    val currentUser: AuthUser?
    fun observeAuthState(): Flow<AuthUser?>
    suspend fun signInWithEmail(email: String, password: String): AuthResult<AuthUser>
    suspend fun registerWithEmail(email: String, password: String): AuthResult<AuthUser>
    fun signOut()
}
