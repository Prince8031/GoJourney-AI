package com.example.core.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object AIPlanner : Screen("ai_planner")
    object Saved : Screen("saved")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
