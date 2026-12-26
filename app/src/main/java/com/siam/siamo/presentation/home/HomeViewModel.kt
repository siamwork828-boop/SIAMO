package com.siam.siamo.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siam.siamo.domain.model.IdentityResult
import com.siam.siamo.domain.model.UsernameAvailability
import com.siam.siamo.domain.model.UsernamePolicy
import com.siam.siamo.domain.usecase.CheckUsernameAvailabilityUseCase
import com.siam.siamo.domain.usecase.GetAppInfoUseCase
import com.siam.siamo.domain.usecase.ObserveUserIdentityUseCase
import com.siam.siamo.domain.usecase.UpdateDisplayNameUseCase
import com.siam.siamo.domain.usecase.UpdateUsernameUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel backing [HomeScreen], exposing immutable [HomeUiState] and coordinating
 * tab navigation, search state, and SIAMO Profile Identity validation.
 */
class HomeViewModel(
    getAppInfoUseCase: GetAppInfoUseCase,
    observeUserIdentityUseCase: ObserveUserIdentityUseCase,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
    private val updateUsernameUseCase: UpdateUsernameUseCase,
    private val updateDisplayNameUseCase: UpdateDisplayNameUseCase
) : ViewModel() {

    private val appInfo = getAppInfoUseCase()

    private val _uiState = MutableStateFlow(
        HomeUiState(
            appName = appInfo.name,
            versionLabel = "v${appInfo.versionName} (${appInfo.versionCode})",
            packageName = appInfo.packageName
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeUserIdentityUseCase()
            .onEach { identity ->
                _uiState.update { it.copy(userIdentity = identity) }
            }
            .launchIn(viewModelScope)
    }

    fun onDestinationSelected(destination: HomeDestination) {
        _uiState.update { current ->
            current.copy(selectedDestination = destination)
        }
    }

    // ---- Profile Identity: Username ----

    fun onOpenEditUsername() {
        _uiState.update { current ->
            current.copy(
                isEditUsernameDialogVisible = true,
                draftUsername = current.userIdentity?.username?.value.orEmpty(),
                usernameAvailability = UsernameAvailability.Idle
            )
        }
    }

    fun onDismissEditUsername() {
        _uiState.update {
            it.copy(
                isEditUsernameDialogVisible = false,
                usernameAvailability = UsernameAvailability.Idle,
                isUpdatingIdentity = false
            )
        }
    }

    fun onDraftUsernameChanged(raw: String) {
        val localError = if (raw.isBlank()) null else UsernamePolicy.validate(raw)
        _uiState.update {
            it.copy(
                draftUsername = raw,
                usernameAvailability = if (localError != null) {
                    UsernameAvailability.Invalid(localError)
                } else {
                    UsernameAvailability.Idle
                }
            )
        }
    }

    fun onCheckUsernameAvailability() {
        val draft = _uiState.value.draftUsername
        viewModelScope.launch {
            _uiState.update { it.copy(usernameAvailability = UsernameAvailability.Checking) }
            val result = checkUsernameAvailabilityUseCase(draft)
            _uiState.update { it.copy(usernameAvailability = result) }
        }
    }

    fun onSaveUsername() {
        val draft = _uiState.value.draftUsername
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingIdentity = true) }
            when (val result = updateUsernameUseCase(draft)) {
                is IdentityResult.Success -> _uiState.update {
                    it.copy(
                        userIdentity = result.data,
                        isEditUsernameDialogVisible = false,
                        isUpdatingIdentity = false,
                        usernameAvailability = UsernameAvailability.Idle
                    )
                }

                IdentityResult.Unavailable -> _uiState.update {
                    it.copy(
                        isUpdatingIdentity = false,
                        usernameAvailability = UsernameAvailability.Taken
                    )
                }

                IdentityResult.BackendNotConnected -> _uiState.update {
                    it.copy(
                        isUpdatingIdentity = false,
                        usernameAvailability = UsernameAvailability.BackendNotConnected
                    )
                }

                is IdentityResult.Invalid -> _uiState.update {
                    it.copy(
                        isUpdatingIdentity = false,
                        usernameAvailability = if (result.reason != null) {
                            UsernameAvailability.Invalid(result.reason)
                        } else {
                            UsernameAvailability.Idle
                        }
                    )
                }
            }
        }
    }

    // ---- Profile Identity: Display Name ----

    fun onOpenEditDisplayName() {
        _uiState.update { current ->
            current.copy(
                isEditDisplayNameDialogVisible = true,
                draftDisplayName = current.userIdentity?.displayName.orEmpty(),
                isDisplayNameInvalid = false,
                isDisplayNameBackendPending = false
            )
        }
    }

    fun onDismissEditDisplayName() {
        _uiState.update {
            it.copy(
                isEditDisplayNameDialogVisible = false,
                isDisplayNameInvalid = false,
                isDisplayNameBackendPending = false
            )
        }
    }

    fun onDraftDisplayNameChanged(raw: String) {
        _uiState.update {
            it.copy(
                draftDisplayName = raw,
                isDisplayNameInvalid = false,
                isDisplayNameBackendPending = false
            )
        }
    }

    fun onSaveDisplayName() {
        val draft = _uiState.value.draftDisplayName
        viewModelScope.launch {
            when (val result = updateDisplayNameUseCase(draft)) {
                is IdentityResult.Success -> _uiState.update {
                    it.copy(
                        userIdentity = result.data,
                        isEditDisplayNameDialogVisible = false,
                        isDisplayNameInvalid = false,
                        isDisplayNameBackendPending = false
                    )
                }

                is IdentityResult.Invalid -> _uiState.update {
                    it.copy(isDisplayNameInvalid = true)
                }

                IdentityResult.BackendNotConnected -> _uiState.update {
                    it.copy(isDisplayNameBackendPending = true)
                }

                IdentityResult.Unavailable -> _uiState.update {
                    it.copy(isDisplayNameInvalid = true)
                }
            }
        }
    }

    companion object {
        fun factory(
            getAppInfoUseCase: GetAppInfoUseCase,
            observeUserIdentityUseCase: ObserveUserIdentityUseCase,
            checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
            updateUsernameUseCase: UpdateUsernameUseCase,
            updateDisplayNameUseCase: UpdateDisplayNameUseCase
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    getAppInfoUseCase = getAppInfoUseCase,
                    observeUserIdentityUseCase = observeUserIdentityUseCase,
                    checkUsernameAvailabilityUseCase = checkUsernameAvailabilityUseCase,
                    updateUsernameUseCase = updateUsernameUseCase,
                    updateDisplayNameUseCase = updateDisplayNameUseCase
                ) as T
            }
        }
    }
}
