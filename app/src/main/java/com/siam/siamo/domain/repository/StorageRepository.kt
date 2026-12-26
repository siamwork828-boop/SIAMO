package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.StorageBreakdown

/**
 * Contract for inspecting real on-device storage usage and performing
 * safe, user-confirmed cache cleanup without removing user data.
 */
interface StorageRepository {
    suspend fun measureStorage(): StorageBreakdown
    suspend fun clearCache(): Long
}
