package com.siam.siamo.presentation.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siam.siamo.data.local.LocalProfilePhotoStore
import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacyVisibility
import com.siam.siamo.domain.repository.BackupRepository
import com.siam.siamo.domain.repository.SettingsRepository
import com.siam.siamo.domain.repository.StorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel coordinating all locally persisted SIAMO settings, privacy choices,
 * appearance/language preferences, profile photo storage, real cache cleanup,
 * and honest backend-pending backup/account actions.
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val storageRepository: StorageRepository,
    private val backupRepository: BackupRepository,
    private val profilePhotoStore: LocalProfilePhotoStore,
    isBiometricSupported: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            settings = settingsRepository.settings.value,
            isBiometricSupported = isBiometricSupported
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        settingsRepository.settings
            .onEach { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
            .launchIn(viewModelScope)

        backupRepository.observeBackupSummary()
            .onEach { summary ->
                _uiState.update { it.copy(backupSummary = summary) }
            }
            .launchIn(viewModelScope)
    }

    fun openRoute(route: SettingsRoute) {
        _uiState.update { it.copy(activeRoute = route, statusMessage = null) }
        if (route == SettingsRoute.STORAGE) {
            refreshStorage()
        }
    }

    fun navigateBack() {
        _uiState.update { it.copy(activeRoute = SettingsRoute.HUB, statusMessage = null) }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    // ---- Language & Appearance ----

    fun setLanguage(language: AppLanguage) {
        settingsRepository.setLanguage(language)
    }

    fun setThemeMode(themeMode: AppThemeMode) {
        settingsRepository.setThemeMode(themeMode)
    }

    // ---- Profile Photo ----

    fun onProfilePhotoSelected(uri: Uri) {
        viewModelScope.launch {
            profilePhotoStore.saveFromUri(uri)
                .onSuccess { path ->
                    settingsRepository.setLocalProfilePhotoPath(path)
                    _uiState.update { it.copy(statusMessage = StatusFeedback.PhotoSaved) }
                    refreshStorage()
                }
                .onFailure {
                    _uiState.update { it.copy(statusMessage = StatusFeedback.PhotoError) }
                }
        }
    }

    fun onRemoveProfilePhoto() {
        viewModelScope.launch {
            profilePhotoStore.deletePhoto()
            settingsRepository.setLocalProfilePhotoPath(null)
            refreshStorage()
        }
    }

    // ---- Privacy & Security ----

    fun setLastSeenVisibility(visibility: PrivacyVisibility) =
        settingsRepository.setLastSeenVisibility(visibility)

    fun setOnlineVisibility(visibility: OnlineVisibility) =
        settingsRepository.setOnlineVisibility(visibility)

    fun setProfilePhotoVisibility(visibility: PrivacyVisibility) =
        settingsRepository.setProfilePhotoVisibility(visibility)

    fun setAboutVisibility(visibility: PrivacyVisibility) =
        settingsRepository.setAboutVisibility(visibility)

    fun setStatusPrivacy(visibility: PrivacyVisibility) =
        settingsRepository.setStatusPrivacy(visibility)

    fun setReadReceiptsEnabled(enabled: Boolean) =
        settingsRepository.setReadReceiptsEnabled(enabled)

    fun setAppLockEnabled(enabled: Boolean) =
        settingsRepository.setAppLockEnabled(enabled)

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        if (enabled && !_uiState.value.isBiometricSupported) {
            _uiState.update { it.copy(statusMessage = StatusFeedback.BiometricUnavailable) }
            return
        }
        settingsRepository.setBiometricUnlockEnabled(enabled)
    }

    fun setLockTimeout(timeout: LockTimeout) =
        settingsRepository.setLockTimeout(timeout)

    // ---- Storage Management ----

    fun refreshStorage() {
        viewModelScope.launch {
            _uiState.update { it.copy(isMeasuringStorage = true) }
            val breakdown = storageRepository.measureStorage()
            _uiState.update {
                it.copy(
                    storageBreakdown = breakdown,
                    isMeasuringStorage = false
                )
            }
        }
    }

    fun showClearCacheDialog() = _uiState.update { it.copy(isClearCacheDialogVisible = true) }
    fun dismissClearCacheDialog() = _uiState.update { it.copy(isClearCacheDialogVisible = false) }

    fun confirmClearCache() {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearCacheDialogVisible = false, isMeasuringStorage = true) }
            val freed = storageRepository.clearCache()
            val updated = storageRepository.measureStorage()
            _uiState.update {
                it.copy(
                    storageBreakdown = updated,
                    isMeasuringStorage = false,
                    statusMessage = StatusFeedback.CacheCleared(freed)
                )
            }
        }
    }

    // ---- Logout & Account Management ----

    fun showLogoutDialog() = _uiState.update { it.copy(isLogoutDialogVisible = true) }
    fun dismissLogoutDialog() = _uiState.update { it.copy(isLogoutDialogVisible = false) }

    fun confirmLogout() {
        settingsRepository.clearSessionPreferences()
        _uiState.update {
            it.copy(
                isLogoutDialogVisible = false,
                statusMessage = StatusFeedback.LoggedOut
            )
        }
    }

    fun showDeleteAccountDialog() = _uiState.update { it.copy(isDeleteAccountDialogVisible = true) }
    fun dismissDeleteAccountDialog() = _uiState.update { it.copy(isDeleteAccountDialogVisible = false) }

    fun confirmDeleteAccount() {
        _uiState.update {
            it.copy(
                isDeleteAccountDialogVisible = false,
                statusMessage = StatusFeedback.DeleteAccountUnavailable
            )
        }
    }

    companion object {
        fun factory(
            settingsRepository: SettingsRepository,
            storageRepository: StorageRepository,
            backupRepository: BackupRepository,
            profilePhotoStore: LocalProfilePhotoStore,
            isBiometricSupported: Boolean
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    settingsRepository = settingsRepository,
                    storageRepository = storageRepository,
                    backupRepository = backupRepository,
                    profilePhotoStore = profilePhotoStore,
                    isBiometricSupported = isBiometricSupported
                ) as T
            }
        }
    }
}
