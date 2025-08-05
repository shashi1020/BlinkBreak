package com.blinkbreak.app.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Notifications : Screen("notifications")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")

}
