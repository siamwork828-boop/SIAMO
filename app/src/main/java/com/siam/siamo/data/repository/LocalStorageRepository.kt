package com.siam.siamo.data.repository

import android.content.Context
import com.siam.siamo.domain.model.StorageBreakdown
import com.siam.siamo.domain.repository.StorageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Measures real on-device storage consumed by SIAMO and safely clears only
 * cache files without ever touching user media, preferences, or account data.
 */
class LocalStorageRepository(private val context: Context) : StorageRepository {

    private val appContext = context.applicationContext

    override suspend fun measureStorage(): StorageBreakdown = withContext(Dispatchers.IO) {
        val mediaDir = File(appContext.filesDir, MEDIA_DIR_NAME)
        val mediaBytes = directorySize(mediaDir)
        val cacheBytes = directorySize(appContext.cacheDir) +
            (appContext.externalCacheDir?.let(::directorySize) ?: 0L)
        val totalFilesBytes = directorySize(appContext.filesDir)
        val otherBytes = (totalFilesBytes - mediaBytes).coerceAtLeast(0L)

        StorageBreakdown(
            mediaBytes = mediaBytes,
            cacheBytes = cacheBytes,
            otherBytes = otherBytes
        )
    }

    override suspend fun clearCache(): Long = withContext(Dispatchers.IO) {
        val before = directorySize(appContext.cacheDir) +
            (appContext.externalCacheDir?.let(::directorySize) ?: 0L)
        deleteChildren(appContext.cacheDir)
        appContext.externalCacheDir?.let(::deleteChildren)
        val after = directorySize(appContext.cacheDir) +
            (appContext.externalCacheDir?.let(::directorySize) ?: 0L)
        (before - after).coerceAtLeast(0L)
    }

    private fun directorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { directorySize(it) } ?: 0L
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                child.deleteRecursively()
            } else {
                child.delete()
            }
        }
    }

    companion object {
        const val MEDIA_DIR_NAME = "media"
    }
}
