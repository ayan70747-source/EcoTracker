package com.example.ecotracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.EmojiNature
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

/** Top-level destinations shown in the bottom navigation bar. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME("home", "Home", Icons.Default.Home),
    LOGS("logs", "Logs", Icons.AutoMirrored.Filled.ListAlt),
    CHALLENGES("challenges", "Challenges", Icons.Default.EmojiNature),
}

/** Routes that are not part of the bottom bar. */
object Routes {
    const val ADD_LOG = "add_log"
    const val EDIT_LOG = "edit_log/{logId}"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"

    fun editLog(id: Long) = "edit_log/$id"
}

/** Human-readable title for the top app bar by route. */
fun titleForRoute(route: String?): String = when (route) {
    TopLevelDestination.HOME.route -> "EcoTrack"
    TopLevelDestination.LOGS.route -> "Activity Log"
    TopLevelDestination.CHALLENGES.route -> "Green Challenges"
    Routes.ADD_LOG -> "Add Activity"
    Routes.EDIT_LOG -> "Edit Activity"
    Routes.ACHIEVEMENTS -> "Achievements"
    Routes.SETTINGS -> "Settings"
    else -> "EcoTrack"
}
