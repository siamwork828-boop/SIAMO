package com.siam.siamo.presentation.home

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.siam.siamo.R
import com.siam.siamo.presentation.components.SiamoIcons

/**
 * Primary top-level destinations for the SIAMO Home navigation graph.
 */
enum class HomeDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val searchPlaceholderRes: Int?,
    val icon: ImageVector
) {
    CHATS(
        route = "chats",
        labelRes = R.string.nav_chats,
        subtitleRes = R.string.top_bar_subtitle_chats,
        searchPlaceholderRes = R.string.search_placeholder_chats,
        icon = SiamoIcons.Chats
    ),
    CALLS(
        route = "calls",
        labelRes = R.string.nav_calls,
        subtitleRes = R.string.top_bar_subtitle_calls,
        searchPlaceholderRes = R.string.search_placeholder_calls,
        icon = SiamoIcons.Calls
    ),
    STATUS(
        route = "status",
        labelRes = R.string.nav_status,
        subtitleRes = R.string.top_bar_subtitle_status,
        searchPlaceholderRes = R.string.search_placeholder_status,
        icon = SiamoIcons.Status
    ),
    PROFILE(
        route = "profile",
        labelRes = R.string.nav_profile,
        subtitleRes = R.string.top_bar_subtitle_profile,
        searchPlaceholderRes = null,
        icon = SiamoIcons.Profile
    );

    companion object {
        fun fromRoute(route: String?): HomeDestination =
            entries.firstOrNull { it.route == route } ?: CHATS
    }
}
