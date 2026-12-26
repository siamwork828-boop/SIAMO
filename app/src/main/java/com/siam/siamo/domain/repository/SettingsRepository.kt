package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppSettings
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacyVisibility
import kotlinx.coroutines.flow.StateFlow

/**
 * Locally persisted application, appearance, language, and privacy preferences.
 */
interface SettingsRepository {
    val settings: StateFlow<AppSettings>

    fun setLanguage(language: AppLanguage)
    fun setThemeMode(themeMode: AppThemeMode)
    fun setLastSeenVisibility(visibility: PrivacyVisibility)
    fun setOnlineVisibility(visibility: OnlineVisibility)
    fun setProfilePhotoVisibility(visibility: PrivacyVisibility)
    fun setAboutVisibility(visibility: PrivacyVisibility)
    fun setStatusPrivacy(visibility: PrivacyVisibility)
    fun setReadReceiptsEnabled(enabled: Boolean)
    fun setAppLockEnabled(enabled: Boolean)
    fun setBiometricUnlockEnabled(enabled: Boolean)
    fun setLockTimeout(timeout: LockTimeout)
    fun setLocalProfilePhotoPath(path: String?)
    fun clearSessionPreferences()
}
