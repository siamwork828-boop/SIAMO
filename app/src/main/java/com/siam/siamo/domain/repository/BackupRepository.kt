package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.BackupSummary
import kotlinx.coroutines.flow.Flow

/**
 * Integration boundary for encrypted local backups and Google Drive backup.
 *
 * Implementations must guarantee:
 * 1. Backups are encrypted with a user-controlled password or recovery key.
 * 2. Expired messages are purged prior to backup and never restored.
 * 3. Status only reflects real completed operations — never simulated success.
 */
interface BackupRepository {
    fun observeBackupSummary(): Flow<BackupSummary>
    suspend fun createLocalBackup(): Result<Unit>
    suspend fun restoreLocalBackup(): Result<Unit>
    suspend fun backupToGoogleDrive(): Result<Unit>
}
