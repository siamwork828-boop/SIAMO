package com.siam.siamo.domain.model

/**
 * Supported application languages. English is the default.
 */
enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    BANGLA("bn");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}

/**
 * Supported application theme modes.
 */
enum class AppThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

/**
 * Standard visibility options for user profile and activity fields.
 */
enum class PrivacyVisibility(val storageKey: String) {
    EVERYONE("everyone"),
    MY_CONTACTS("my_contacts"),
    NOBODY("nobody");

    companion object {
        fun fromKey(key: String?): PrivacyVisibility =
            entries.firstOrNull { it.storageKey == key } ?: MY_CONTACTS
    }
}

/**
 * Online status visibility rules.
 */
enum class OnlineVisibility(val storageKey: String) {
    EVERYONE("everyone"),
    SAME_AS_LAST_SEEN("same_as_last_seen");

    companion object {
        fun fromKey(key: String?): OnlineVisibility =
            entries.firstOrNull { it.storageKey == key } ?: SAME_AS_LAST_SEEN
    }
}

/**
 * Auto-lock delay when app lock is enabled.
 */
enum class LockTimeout(val storageKey: String, val seconds: Int) {
    IMMEDIATELY("immediately", 0),
    ONE_MINUTE("one_minute", 60),
    FIVE_MINUTES("five_minutes", 300),
    FIFTEEN_MINUTES("fifteen_minutes", 900);

    companion object {
        fun fromKey(key: String?): LockTimeout =
            entries.firstOrNull { it.storageKey == key } ?: ONE_MINUTE
    }
}

/**
 * Complete locally persisted privacy and security preferences.
 */
data class PrivacySettings(
    val lastSeenVisibility: PrivacyVisibility = PrivacyVisibility.MY_CONTACTS,
    val onlineVisibility: OnlineVisibility = OnlineVisibility.SAME_AS_LAST_SEEN,
    val profilePhotoVisibility: PrivacyVisibility = PrivacyVisibility.EVERYONE,
    val aboutVisibility: PrivacyVisibility = PrivacyVisibility.MY_CONTACTS,
    val statusPrivacy: PrivacyVisibility = PrivacyVisibility.MY_CONTACTS,
    val readReceiptsEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val biometricUnlockEnabled: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.ONE_MINUTE
)

/**
 * Root persisted user settings model.
 */
data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val privacy: PrivacySettings = PrivacySettings(),
    val localProfilePhotoPath: String? = null
)
