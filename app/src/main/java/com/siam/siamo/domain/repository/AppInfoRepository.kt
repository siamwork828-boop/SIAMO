package com.siam.siamo.domain.repository

import com.siam.siamo.domain.model.AppInfo

/**
 * Contract for retrieving foundational application metadata.
 */
interface AppInfoRepository {
    fun getAppInfo(): AppInfo
}
