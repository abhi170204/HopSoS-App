package com.example.hopsos

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Radar : Screen("radar")
    object Profile : Screen("profile")
}
