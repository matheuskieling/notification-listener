package com.notificationlistener.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.notificationlistener.R
import com.notificationlistener.ui.screens.charts.ChartsScreen
import com.notificationlistener.ui.screens.notificationdetail.NotificationDetailScreen
import com.notificationlistener.ui.screens.notificationlist.NotificationListScreen
import com.notificationlistener.ui.screens.settings.SettingsScreen

private data class BottomTab(
    val route: Any,
    val labelResId: Int,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(NotificationList, R.string.tab_notifications, Icons.Default.Notifications),
    BottomTab(Charts, R.string.tab_charts, Icons.Default.BarChart),
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.let { dest ->
        bottomTabs.any { tab ->
            when (tab.route) {
                is NotificationList -> dest.hasRoute<NotificationList>()
                is Charts -> dest.hasRoute<Charts>()
                else -> false
            }
        }
    } ?: true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.let {
                            when (tab.route) {
                                is NotificationList -> it.hasRoute<NotificationList>()
                                is Charts -> it.hasRoute<Charts>()
                                else -> false
                            }
                        } ?: false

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
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = stringResource(tab.labelResId)
                                )
                            },
                            label = { Text(stringResource(tab.labelResId)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NotificationList,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<NotificationList> {
                NotificationListScreen(
                    onNotificationClick = { id ->
                        navController.navigate(NotificationDetail(notificationId = id))
                    },
                    onSettingsClick = {
                        navController.navigate(Settings)
                    }
                )
            }

            composable<Charts> {
                ChartsScreen()
            }

            composable<NotificationDetail> {
                NotificationDetailScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Settings> {
                SettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
