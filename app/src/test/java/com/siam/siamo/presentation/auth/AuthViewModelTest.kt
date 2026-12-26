package com.siam.siamo.presentation.auth

import com.siam.siamo.domain.model.AuthError
import com.siam.siamo.domain.model.AuthResult
import com.siam.siamo.domain.model.AuthUser
import com.siam.siamo.domain.repository.AuthRepository
import com.siam.siamo.domain.usecase.auth.ObserveAuthStateUseCase
import com.siam.siamo.domain.usecase.auth.RegisterWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignInWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignOutUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @Test
    fun restoredSessionIsEmittedAndClearsCheckingState() {
        val persisted = AuthUser(uid = "uid-1", email = "user@example.com")
        val repo = FakeAuthRepository(initialUser = persisted)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = createViewModel(repo, scope)
            assertFalse(vm.uiState.value.isCheckingSession)
            assertEquals(persisted, vm.uiState.value.currentUser)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun loginSuccessUpdatesUserAndClearsPassword() {
        val repo = FakeAuthRepository()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = createViewModel(repo, scope)
            vm.onEmailChanged("User@Example.com")
            vm.onPasswordChanged("secret123")
            vm.onSubmit()

            assertEquals("user@example.com", vm.uiState.value.currentUser?.email)
            assertEquals("", vm.uiState.value.password)
            assertNull(vm.uiState.value.error)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun loginFailureExposesErrorAndKeepsSignedOut() {
        val repo = FakeAuthRepository(signInError = AuthError.INVALID_CREDENTIALS)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = createViewModel(repo, scope)
            vm.onEmailChanged("user@example.com")
            vm.onPasswordChanged("wrongpass")
            vm.onSubmit()

            assertNull(vm.uiState.value.currentUser)
            assertEquals(AuthError.INVALID_CREDENTIALS, vm.uiState.value.error)
            assertFalse(vm.uiState.value.isSubmitting)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun registerValidatesConfirmPasswordAndRegistersSuccessfully() {
        val repo = FakeAuthRepository()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = createViewModel(repo, scope)
            vm.onModeChanged(AuthMode.REGISTER)
            vm.onEmailChanged("new@example.com")
            vm.onPasswordChanged("secret123")
            vm.onConfirmPasswordChanged("mismatch")
            vm.onSubmit()

            assertEquals(AuthError.PASSWORD_MISMATCH, vm.uiState.value.error)
            assertNull(vm.uiState.value.currentUser)

            vm.onConfirmPasswordChanged("secret123")
            vm.onSubmit()

            assertEquals("new@example.com", vm.uiState.value.currentUser?.email)
            assertEquals("", vm.uiState.value.password)
            assertEquals("", vm.uiState.value.confirmPassword)
            assertNull(vm.uiState.value.error)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun signOutClearsCurrentUserAndResetsModeToLogin() {
        val repo = FakeAuthRepository(
            initialUser = AuthUser(uid = "uid-2", email = "user@example.com")
        )
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = createViewModel(repo, scope)
            vm.signOut()

            assertNull(vm.uiState.value.currentUser)
            assertEquals(AuthMode.LOGIN, vm.uiState.value.mode)
            assertEquals(1, repo.signOutCalls)
        } finally {
            scope.cancel()
        }
    }

    private fun createViewModel(repo: AuthRepository, scope: CoroutineScope): AuthViewModel =
        AuthViewModel(
            observeAuthStateUseCase = ObserveAuthStateUseCase(repo),
            signInWithEmailUseCase = SignInWithEmailUseCase(repo),
            registerWithEmailUseCase = RegisterWithEmailUseCase(repo),
            signOutUseCase = SignOutUseCase(repo),
            externalScope = scope
        )

    private class FakeAuthRepository(
        initialUser: AuthUser? = null,
        private val signInError: AuthError? = null,
        private val registerError: AuthError? = null
    ) : AuthRepository {
        private val state = MutableStateFlow(initialUser)
        var signOutCalls = 0

        override val currentUser: AuthUser?
            get() = state.value

        override fun observeAuthState(): Flow<AuthUser?> = state

        override suspend fun signInWithEmail(email: String, password: String): AuthResult<AuthUser> {
            if (signInError != null) return AuthResult.Failure(signInError)
            val user = AuthUser(uid = "uid-login", email = email)
            state.value = user
            return AuthResult.Success(user)
        }

        override suspend fun registerWithEmail(email: String, password: String): AuthResult<AuthUser> {
            if (registerError != null) return AuthResult.Failure(registerError)
            val user = AuthUser(uid = "uid-register", email = email)
            state.value = user
            return AuthResult.Success(user)
        }

        override fun signOut() {
            signOutCalls++
            state.value = null
        }
    }
}
