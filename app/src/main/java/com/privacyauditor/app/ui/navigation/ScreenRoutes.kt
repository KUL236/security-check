package com.privacyauditor.app.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface ScreenRoute : NavKey {
    @Serializable
    data object Dashboard : ScreenRoute

    @Serializable
    data class AppDetail(val packageName: String) : ScreenRoute

    @Serializable
    data object TrackerMonitor : ScreenRoute

    @Serializable
    data object Settings : ScreenRoute
}
