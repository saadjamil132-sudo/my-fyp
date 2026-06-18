package com.fyp.eventlens.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** All navigation routes in the app. */
object Routes {
    const val AUTH = "auth"
    const val DASHBOARD = "dashboard"
    const val SCAN = "scan"
    const val CALENDAR = "calendar"
    const val REMINDERS = "reminders"
    const val SETTINGS = "settings"
    const val PROFILE = "profile"
    const val EVENT_DETAIL = "event/{eventId}"

    fun eventDetail(eventId: Long) = "event/$eventId"
}

/** The five primary destinations shown in the bottom navigation bar. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    DASHBOARD(Routes.DASHBOARD, "Home", Icons.Outlined.Dashboard),
    SCAN(Routes.SCAN, "Scan", Icons.Outlined.MarkEmailRead),
    CALENDAR(Routes.CALENDAR, "Calendar", Icons.Outlined.CalendarMonth),
    REMINDERS(Routes.REMINDERS, "Reminders", Icons.Outlined.Notifications),
    SETTINGS(Routes.SETTINGS, "Settings", Icons.Outlined.Settings),
}
