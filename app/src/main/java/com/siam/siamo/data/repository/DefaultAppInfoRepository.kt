package com.siam.siamo.data.repository

import com.siam.siamo.BuildConfig
import com.siam.siamo.domain.model.AppInfo
import com.siam.siamo.domain.repository.AppInfoRepository

/**
 * Default [AppInfoRepository] backed by generated [BuildConfig] constants.
 */
class DefaultAppInfoRepository : AppInfoRepository {
    override fun getAppInfo(): AppInfo = AppInfo(
        name = "SIAMO",
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        packageName = BuildConfig.APPLICATION_ID
    )
}
