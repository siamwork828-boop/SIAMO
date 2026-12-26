package com.siam.siamo.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.siam.siamo.domain.model.AppLanguage
import com.siam.siamo.domain.model.AppSettings
import com.siam.siamo.domain.model.AppThemeMode
import com.siam.siamo.domain.model.LockTimeout
import com.siam.siamo.domain.model.OnlineVisibility
import com.siam.siamo.domain.model.PrivacySettings
import com.siam.siamo.domain.model.PrivacyVisibility
import com.siam.siamo.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * [SharedPreferences]-backed local settings store for SIAMO.
 * Keeps all preferences persisted across app restarts with zero external dependencies.
 */
class LocalSettingsRepository(context: Context) : SettingsRepository {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    override fun setThemeMode(themeMode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, themeMode.storageKey).apply()
        _settings.value = _settings.value.copy(themeMode = themeMode)
    }

    override fun setLastSeenVisibility(visibility: PrivacyVisibility) {
        prefs.edit().putString(KEY_LAST_SEEN, visibility.storageKey).apply()
        updatePrivacy { copy(lastSeenVisibility = visibility) }
    }

    override fun setOnlineVisibility(visibility: OnlineVisibility) {
        prefs.edit().putString(KEY_ONLINE_STATUS, visibility.storageKey).apply()
        updatePrivacy { copy(onlineVisibility = visibility) }
    }

    override fun setProfilePhotoVisibility(visibility: PrivacyVisibility) {
        prefs.edit().putString(KEY_PROFILE_PHOTO_VIS, visibility.storageKey).apply()
        updatePrivacy { copy(profilePhotoVisibility = visibility) }
    }

    override fun setAboutVisibility(visibility: PrivacyVisibility) {
        prefs.edit().putString(KEY_ABOUT_VIS, visibility.storageKey).apply()
        updatePrivacy { copy(aboutVisibility = visibility) }
    }

    override fun setStatusPrivacy(visibility: PrivacyVisibility) {
        prefs.edit().putString(KEY_STATUS_PRIVACY, visibility.storageKey).apply()
        updatePrivacy { copy(statusPrivacy = visibility) }
    }

    override fun setReadReceiptsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_READ_RECEIPTS, enabled).apply()
        updatePrivacy { copy(readReceiptsEnabled = enabled) }
    }

    override fun setAppLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_APP_LOCK, enabled).apply()
        updatePrivacy {
            copy(
                appLockEnabled = enabled,
                biometricUnlockEnabled = if (!enabled) false else biometricUnlockEnabled
            )
        }
    }

    override fun setBiometricUnlockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_UNLOCK, enabled).apply()
        updatePrivacy { copy(biometricUnlockEnabled = enabled) }
    }

    override fun setLockTimeout(timeout: LockTimeout) {
        prefs.edit().putString(KEY_LOCK_TIMEOUT, timeout.storageKey).apply()
        updatePrivacy { copy(lockTimeout = timeout) }
    }

    override fun setLocalProfilePhotoPath(path: String?) {
        prefs.edit().apply {
            if (path == null) remove(KEY_LOCAL_PHOTO_PATH) else putString(KEY_LOCAL_PHOTO_PATH, path)
        }.apply()
        _settings.value = _settings.value.copy(localProfilePhotoPath = path)
    }

    override fun clearSessionPreferences() {
        // Safe logout: clears session-specific state while preserving user language & theme
        // and NEVER deletes account data or local profile photo.
        prefs.edit()
            .putBoolean(KEY_APP_LOCK, false)
            .putBoolean(KEY_BIOMETRIC_UNLOCK, false)
            .apply()
        updatePrivacy {
            copy(
                appLockEnabled = false,
                biometricUnlockEnabled = false
            )
        }
    }

    private inline fun updatePrivacy(transform: PrivacySettings.() -> PrivacySettings) {
        val current = _settings.value
        _settings.value = current.copy(privacy = current.privacy.transform())
    }

    private fun readSettings(): AppSettings = AppSettings(
        language = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.tag)),
        themeMode = AppThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.storageKey)),
        privacy = PrivacySettings(
            lastSeenVisibility = PrivacyVisibility.fromKey(prefs.getString(KEY_LAST_SEEN, null)),
            onlineVisibility = OnlineVisibility.fromKey(prefs.getString(KEY_ONLINE_STATUS, null)),
            profilePhotoVisibility = PrivacyVisibility.fromKey(
                prefs.getString(KEY_PROFILE_PHOTO_VIS, PrivacyVisibility.EVERYONE.storageKey)
            ),
            aboutVisibility = PrivacyVisibility.fromKey(prefs.getString(KEY_ABOUT_VIS, null)),
            statusPrivacy = PrivacyVisibility.fromKey(prefs.getString(KEY_STATUS_PRIVACY, null)),
            readReceiptsEnabled = prefs.getBoolean(KEY_READ_RECEIPTS, true),
            appLockEnabled = prefs.getBoolean(KEY_APP_LOCK, false),
            biometricUnlockEnabled = prefs.getBoolean(KEY_BIOMETRIC_UNLOCK, false),
            lockTimeout = LockTimeout.fromKey(prefs.getString(KEY_LOCK_TIMEOUT, null))
        ),
        localProfilePhotoPath = prefs.getString(KEY_LOCAL_PHOTO_PATH, null)
    )

    companion object {
        const val PREFS_NAME = "siamo_settings"
        const val KEY_LANGUAGE = "language"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LAST_SEEN = "privacy_last_seen"
        private const val KEY_ONLINE_STATUS = "privacy_online_status"
        private const val KEY_PROFILE_PHOTO_VIS = "privacy_profile_photo"
        private const val KEY_ABOUT_VIS = "privacy_about"
        private const val KEY_STATUS_PRIVACY = "privacy_status"
        private const val KEY_READ_RECEIPTS = "privacy_read_receipts"
        private const val KEY_APP_LOCK = "security_app_lock"
        private const val KEY_BIOMETRIC_UNLOCK = "security_biometric"
        private const val KEY_LOCK_TIMEOUT = "security_lock_timeout"
        private const val KEY_LOCAL_PHOTO_PATH = "local_profile_photo_path"
    }
}
