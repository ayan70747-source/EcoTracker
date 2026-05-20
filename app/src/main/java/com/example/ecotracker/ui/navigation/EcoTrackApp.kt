package com.example.ecotracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecotracker.ui.achievements.AchievementsScreen
import com.example.ecotracker.ui.challenges.ChallengesScreen
import com.example.ecotracker.ui.home.HomeScreen
import com.example.ecotracker.ui.logs.AddLogScreen
import com.example.ecotracker.ui.logs.LogsScreen
import com.example.ecotracker.ui.settings.SettingsScreen

/** Root composable: top app bar, bottom navigation bar, FAB and the NavHost. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoTrackApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(titleForRoute(currentRoute)) },
                navigationIcon = {
                    if (!isTopLevel) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (isTopLevel) {
                        IconButton(onClick = { navController.navigate(Routes.ACHIEVEMENTS) }) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements")
                        }
                        IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (isTopLevel) EcoBottomBar(navController, backStackEntry?.destination)
        },
        floatingActionButton = {
            if (currentRoute == TopLevelDestination.LOGS.route) {
                FloatingActionButton(onClick = { navController.navigate(Routes.ADD_LOG) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add activity")
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.HOME.route) { HomeScreen() }
            composable(TopLevelDestination.LOGS.route) {
                LogsScreen(onEditLog = { id -> navController.navigate(Routes.editLog(id)) })
            }
            composable(TopLevelDestination.CHALLENGES.route) { ChallengesScreen() }
            composable(Routes.ADD_LOG) {
                AddLogScreen(onDone = { navController.popBackStack() })
            }
            composable(
                route = Routes.EDIT_LOG,
                arguments = listOf(navArgument("logId") { type = NavType.LongType }),
            ) { entry ->
                val logId = entry.arguments?.getLong("logId")
                AddLogScreen(onDone = { navController.popBackStack() }, editLogId = logId)
            }
            composable(Routes.ACHIEVEMENTS) { AchievementsScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
        }
    }
}

@Composable
private fun EcoBottomBar(navController: NavHostController, currentDestination: NavDestination?) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
            )
        }
    }
}
