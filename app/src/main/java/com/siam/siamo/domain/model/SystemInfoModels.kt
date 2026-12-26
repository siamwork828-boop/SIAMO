package com.siam.siamo.domain.model

/**
 * Read-only breakdown of real local storage consumed by SIAMO.
 */
data class StorageBreakdown(
    val mediaBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val otherBytes: Long = 0L
) {
    val totalBytes: Long
        get() = mediaBytes + cacheBytes + otherBytes
}

/**
 * Honest backup status contract. Never reports success unless a real backup
 * operation actually completed.
 */
enum class BackupStatus {
    NOT_CONFIGURED,
    IDLE,
    IN_PROGRESS,
    FAILED
}

data class BackupSummary(
    val status: BackupStatus = BackupStatus.NOT_CONFIGURED,
    val lastBackupTimestampMillis: Long? = null,
    val lastBackupSizeBytes: Long? = null,
    val isGoogleDriveConnected: Boolean = false,
    val isEncryptionKeyConfigured: Boolean = false,
    val excludesExpiredMessages: Boolean = true
)

/**
 * Result of session cleanup or account lifecycle actions.
 */
sealed interface AccountActionResult {
    data object LocalSessionCleared : AccountActionResult
    data object BackendNotConnected : AccountActionResult
}

/**
 * Read-only account metadata distinct from user-editable profile fields.
 */
data class AccountDetails(
    val phoneNumber: String? = null,
    val createdAtTimestampMillis: Long? = null,
    val statusLabel: AccountStatus = AccountStatus.NOT_SIGNED_IN
)

enum class AccountStatus {
    NOT_SIGNED_IN,
    ACTIVE
}
