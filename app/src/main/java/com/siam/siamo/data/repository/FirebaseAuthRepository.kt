package com.siam.siamo.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.siam.siamo.domain.model.AuthError
import com.siam.siamo.domain.model.AuthResult
import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Real Firebase Authentication implementation (Email/Password) using the
 * free Spark Plan `siamo-app` project.
 *
 * Firebase Auth persists the signed-in session securely on device across
 * app restarts and emits state updates immediately via [AuthStateListener].
 * Passwords are never logged, persisted in app prefs, or embedded in errors.
 */
class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override val currentUser: AuthUser?
        get() = firebaseAuth.currentUser?.toDomain()

    override fun observeAuthState(): Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDomain())
        }
        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser?.toDomain())
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult<AuthUser> =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        val user = task.result?.user?.toDomain() ?: firebaseAuth.currentUser?.toDomain()
                        if (user != null) {
                            continuation.resume(AuthResult.Success(user))
                        } else {
                            continuation.resume(AuthResult.Failure(AuthError.UNKNOWN))
                        }
                    } else {
                        continuation.resume(AuthResult.Failure(mapException(task.exception)))
                    }
                }
        }

    override suspend fun registerWithEmail(email: String, password: String): AuthResult<AuthUser> =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        val user = task.result?.user?.toDomain() ?: firebaseAuth.currentUser?.toDomain()
                        if (user != null) {
                            continuation.resume(AuthResult.Success(user))
                        } else {
                            continuation.resume(AuthResult.Failure(AuthError.UNKNOWN))
                        }
                    } else {
                        continuation.resume(AuthResult.Failure(mapException(task.exception)))
                    }
                }
        }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    private fun FirebaseUser.toDomain(): AuthUser = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        isEmailVerified = isEmailVerified,
        createdAtTimestampMillis = metadata?.creationTimestamp
    )

    private fun mapException(exception: Exception?): AuthError = when (exception) {
        is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_IN_USE
        is FirebaseAuthInvalidCredentialsException -> {
            when (exception.errorCode) {
                "ERROR_INVALID_EMAIL" -> AuthError.INVALID_EMAIL
                "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> AuthError.INVALID_CREDENTIALS
                else -> AuthError.INVALID_CREDENTIALS
            }
        }
        is FirebaseAuthInvalidUserException -> {
            when (exception.errorCode) {
                "ERROR_USER_DISABLED" -> AuthError.USER_DISABLED
                else -> AuthError.INVALID_CREDENTIALS
            }
        }
        is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
        is FirebaseNetworkException -> AuthError.NETWORK_ERROR
        else -> AuthError.UNKNOWN
    }
}
