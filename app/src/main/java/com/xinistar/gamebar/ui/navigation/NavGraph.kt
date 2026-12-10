package com.xinistar.gamebar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xinistar.gamebar.ui.dashboard.DashboardScreen
import com.xinistar.gamebar.ui.history.HistoryScreen
import com.xinistar.gamebar.ui.permission.PermissionOnboardingScreen
import com.xinistar.gamebar.ui.profile.GameProfileScreen

object Routes {
    const val PERMISSIONS = "permissions"
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val PROFILE = "profile/{pkg}"
    fun profile(packageName: String) = "profile/$packageName"
}

@Composable
fun XinistarNavHost(startDestination: String) {
    val nav = rememberNavController()
    NavHost(nav, startDestination) {
        composable(Routes.PERMISSIONS) {
            PermissionOnboardingScreen(onContinue = {
                if (nav.previousBackStackEntry != null) {
                    nav.popBackStack()
                } else {
                    nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.PERMISSIONS) { inclusive = true } }
                }
            })
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onOpenPermissions = { nav.navigate(Routes.PERMISSIONS) },
                onOpenHistory = { nav.navigate(Routes.HISTORY) },
                onOpenProfile = { nav.navigate(Routes.profile(it)) },
            )
        }
        composable(Routes.HISTORY) { HistoryScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.PROFILE, arguments = listOf(navArgument("pkg") { type = NavType.StringType })) {
            GameProfileScreen(onDone = { nav.popBackStack() })
        }
    }
}
