package com.example.proweather.presentation.navigation

/**
 * Sealed class defining all navigation routes in the app.
 *
 * Each screen has a unique route string used by the NavHost.
 */
sealed class Screen(val route: String) {
    /** Main weather screen with search and overview card */
    data object Home : Screen("home")

    /** City search screen for adding new cities */
    data object Search : Screen("search")

    /** Detailed weather information screen */
    data object Detail : Screen("detail")
}
