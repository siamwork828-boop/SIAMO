package com.siam.siamo.domain.model

/**
 * Core metadata describing the running SIAMO application instance.
 */
data class AppInfo(
    val name: String,
    val versionName: String,
    val versionCode: Int,
    val packageName: String
)
