package com.blinkbreak.app.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.blinkbreak.app.ui.screens.AnalyticsScreen
import com.blinkbreak.app.ui.screens.HomeScreen
import com.blinkbreak.app.ui.screens.SettingsScreen
import com.blinkbreak.app.ui.screens.NotificationPreview

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) { HomeScreen(navController) }

        composable(Screen.Analytics.route) { AnalyticsScreen() }
        composable(Screen.Settings.route) { SettingsScreen() }
        composable(Screen.Settings.route) { NotificationPreview() }
    }
}
