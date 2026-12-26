package com.siam.siamo.data.repository

import com.siam.siamo.domain.model.BackupStatus
import com.siam.siamo.domain.model.BackupSummary
import com.siam.siamo.domain.repository.BackupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Honest unconfigured [BackupRepository] used until encrypted local storage
 * and Google Drive OAuth / Firebase backend integration are enabled.
 * Never reports simulated backup success.
 */
class UnconfiguredBackupRepository : BackupRepository {

    override fun observeBackupSummary(): Flow<BackupSummary> = flowOf(
        BackupSummary(
            status = BackupStatus.NOT_CONFIGURED,
            lastBackupTimestampMillis = null,
            lastBackupSizeBytes = null,
            isGoogleDriveConnected = false,
            isEncryptionKeyConfigured = false,
            excludesExpiredMessages = true
        )
    )

    override suspend fun createLocalBackup(): Result<Unit> =
        Result.failure(IllegalStateException("Local encrypted backup is not configured yet."))

    override suspend fun restoreLocalBackup(): Result<Unit> =
        Result.failure(IllegalStateException("Local encrypted restore is not configured yet."))

    override suspend fun backupToGoogleDrive(): Result<Unit> =
        Result.failure(IllegalStateException("Google Drive backup is not configured yet."))
}
