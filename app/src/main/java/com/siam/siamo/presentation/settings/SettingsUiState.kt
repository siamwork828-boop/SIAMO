package com.siam.siamo.presentation.settings

import androidx.annotation.StringRes
import com.siam.siamo.R
import com.siam.siamo.domain.model.AppSettings
import com.siam.siamo.domain.model.BackupSummary
import com.siam.siamo.domain.model.StorageBreakdown

/**
 * Navigation routes inside the Profile & Settings section.
 */
enum class SettingsRoute(@StringRes val titleRes: Int) {
    HUB(R.string.nav_profile),
    ACCOUNT(R.string.settings_account_title),
    PRIVACY(R.string.settings_privacy_title),
    LANGUAGE(R.string.settings_language_title),
    APPEARANCE(R.string.settings_appearance_title),
    BACKUP(R.string.settings_backup_title),
    STORAGE(R.string.settings_storage_title),
    HELP(R.string.settings_help_title)
}

/**
 * Immutable UI state for the complete SIAMO Profile & Settings system.
 */
data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val activeRoute: SettingsRoute = SettingsRoute.HUB,
    val storageBreakdown: StorageBreakdown = StorageBreakdown(),
    val isMeasuringStorage: Boolean = false,
    val backupSummary: BackupSummary = BackupSummary(),
    val statusMessage: StatusFeedback? = null,
    val isClearCacheDialogVisible: Boolean = false,
    val isLogoutDialogVisible: Boolean = false,
    val isDeleteAccountDialogVisible: Boolean = false,
    val isBiometricSupported: Boolean = false
)

sealed interface StatusFeedback {
    data class CacheCleared(val freedBytes: Long) : StatusFeedback
    data object PhotoSaved : StatusFeedback
    data object PhotoError : StatusFeedback
    data object LoggedOut : StatusFeedback
    data object DeleteAccountUnavailable : StatusFeedback
    data object BiometricUnavailable : StatusFeedback
}
