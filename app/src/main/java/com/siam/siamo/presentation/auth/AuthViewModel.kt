package com.siam.siamo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siam.siamo.domain.model.AuthResult
import com.siam.siamo.domain.usecase.auth.ObserveAuthStateUseCase
import com.siam.siamo.domain.usecase.auth.RegisterWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignInWithEmailUseCase
import com.siam.siamo.domain.usecase.auth.SignOutUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates real Firebase Email/Password login, registration, logout,
 * and persistent session observation across app restarts.
 */
class AuthViewModel(
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val registerWithEmailUseCase: RegisterWithEmailUseCase,
    private val signOutUseCase: SignOutUseCase,
    externalScope: CoroutineScope? = null
) : ViewModel() {

    private val workScope: CoroutineScope = externalScope ?: viewModelScope

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeAuthStateUseCase()
            .onEach { user ->
                _uiState.update { state ->
                    state.copy(
                        currentUser = user,
                        isCheckingSession = false,
                        isSubmitting = false,
                        password = if (user != null) "" else state.password,
                        confirmPassword = if (user != null) "" else state.confirmPassword
                    )
                }
            }
            .launchIn(workScope)
    }

    fun onModeChanged(mode: AuthMode) {
        if (_uiState.value.mode == mode) return
        _uiState.update {
            it.copy(
                mode = mode,
                password = "",
                confirmPassword = "",
                isPasswordVisible = false,
                isConfirmPasswordVisible = false,
                error = null
            )
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, error = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        workScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = when (state.mode) {
                AuthMode.LOGIN -> signInWithEmailUseCase(state.email, state.password)
                AuthMode.REGISTER -> registerWithEmailUseCase(
                    email = state.email,
                    password = state.password,
                    confirmPassword = state.confirmPassword
                )
            }
            when (result) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(
                        currentUser = result.data,
                        isSubmitting = false,
                        isCheckingSession = false,
                        password = "",
                        confirmPassword = "",
                        error = null
                    )
                }

                is AuthResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = result.error
                    )
                }
            }
        }
    }

    fun signOut() {
        signOutUseCase()
        _uiState.update {
            it.copy(
                currentUser = null,
                mode = AuthMode.LOGIN,
                password = "",
                confirmPassword = "",
                isPasswordVisible = false,
                isConfirmPasswordVisible = false,
                isSubmitting = false,
                error = null
            )
        }
    }

    companion object {
        fun factory(
            observeAuthStateUseCase: ObserveAuthStateUseCase,
            signInWithEmailUseCase: SignInWithEmailUseCase,
            registerWithEmailUseCase: RegisterWithEmailUseCase,
            signOutUseCase: SignOutUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(
                    observeAuthStateUseCase = observeAuthStateUseCase,
                    signInWithEmailUseCase = signInWithEmailUseCase,
                    registerWithEmailUseCase = registerWithEmailUseCase,
                    signOutUseCase = signOutUseCase
                ) as T
            }
        }
    }
}
