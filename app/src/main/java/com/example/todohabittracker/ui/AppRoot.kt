package com.example.todohabittracker.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Today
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.ui.screens.calendar.CalendarScreen
import com.example.todohabittracker.ui.screens.stats.StatsScreen
import com.example.todohabittracker.ui.screens.today.TodosByDateScreen
import com.example.todohabittracker.util.DateUtils
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomTab(val label: String, val route: String) {
    TODAY("오늘", "today"),
    STATS("성과", "stats"),
    CALENDAR("캘린더", "calendar"),
}

private fun BottomTab.icon(): ImageVector =
    when (this) {
        BottomTab.TODAY -> Icons.Filled.Today
        BottomTab.STATS -> Icons.Filled.GridOn
        BottomTab.CALENDAR -> Icons.Filled.CalendarMonth
    }

@Composable
fun AppRoot(
    repository: TodoRepository,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                BottomTab.entries.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = tab.icon(), contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.TODAY.route,
        ) {
            composable(BottomTab.TODAY.route) {
                val today = DateUtils.todayEpochDay()
                TodosByDateScreen(
                    repository = repository,
                    dateEpochDay = today,
                    onOpenDate = { epochDay ->
                        navController.navigate("today/$epochDay") {
                            launchSingleTop = true
                        }
                    },
                    contentPadding = padding,
                )
            }
            composable("today/{epochDay}") { entry ->
                val epochDay = entry.arguments?.getString("epochDay")?.toLongOrNull()
                    ?: DateUtils.todayEpochDay()
                TodosByDateScreen(
                    repository = repository,
                    dateEpochDay = epochDay,
                    onOpenDate = { nextEpochDay ->
                        navController.navigate("today/$nextEpochDay") {
                            launchSingleTop = true
                        }
                    },
                    contentPadding = padding,
                )
            }
            composable(BottomTab.STATS.route) {
                StatsScreen(
                    repository = repository,
                    onOpenDate = { epochDay ->
                        navController.navigate("today/$epochDay")
                    },
                    contentPadding = padding,
                )
            }
            composable(BottomTab.CALENDAR.route) {
                CalendarScreen(
                    repository = repository,
                    onOpenDate = { epochDay ->
                        navController.navigate("today/$epochDay")
                    },
                    contentPadding = padding,
                )
            }
        }
    }
}
