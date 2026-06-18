package com.fyp.eventlens.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.fyp.eventlens.ui.screens.auth.AuthScreen
import com.fyp.eventlens.ui.screens.calendar.CalendarScreen
import com.fyp.eventlens.ui.screens.dashboard.DashboardScreen
import com.fyp.eventlens.ui.screens.emailscan.EmailScanScreen
import com.fyp.eventlens.ui.screens.eventdetail.EventDetailScreen
import com.fyp.eventlens.ui.screens.profile.ProfileScreen
import com.fyp.eventlens.ui.screens.reminders.RemindersScreen
import com.fyp.eventlens.ui.screens.settings.SettingsScreen

@Composable
fun EventLensNavHost(
    isSignedIn: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in TopLevelDestination.entries.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val destination = backStackEntry?.destination
                    TopLevelDestination.entries.forEach { item ->
                        val selected = destination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (isSignedIn) Routes.DASHBOARD else Routes.AUTH,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(180)) },
        ) {
            composable(Routes.AUTH) {
                AuthScreen(onSignedIn = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                })
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onOpenEvent = { navController.navigate(Routes.eventDetail(it)) },
                    onSeeAllScans = { navController.navigate(Routes.SCAN) },
                )
            }
            composable(Routes.SCAN) {
                EmailScanScreen(onOpenEvent = { navController.navigate(Routes.eventDetail(it)) })
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(onOpenEvent = { navController.navigate(Routes.eventDetail(it)) })
            }
            composable(Routes.REMINDERS) { RemindersScreen() }
            composable(Routes.SETTINGS) {
                SettingsScreen(onOpenProfile = { navController.navigate(Routes.PROFILE) })
            }
            composable(Routes.PROFILE) {
                ProfileScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.EVENT_DETAIL,
                arguments = listOf(navArgument("eventId") { type = NavType.LongType }),
            ) {
                EventDetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
