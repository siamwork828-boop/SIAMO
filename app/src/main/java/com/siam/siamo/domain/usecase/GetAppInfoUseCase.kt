package com.siam.siamo.domain.usecase

import com.siam.siamo.domain.model.AppInfo
import com.siam.siamo.domain.repository.AppInfoRepository

/**
 * Returns the current [AppInfo] from the configured [AppInfoRepository].
 */
class GetAppInfoUseCase(
    private val appInfoRepository: AppInfoRepository
) {
    operator fun invoke(): AppInfo = appInfoRepository.getAppInfo()
}
