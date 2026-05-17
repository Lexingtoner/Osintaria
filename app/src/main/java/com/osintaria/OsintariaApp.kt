package com.osintaria

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.osintaria.ui.history.HistoryScreen
import com.osintaria.ui.scan.ScanScreen
import com.osintaria.ui.system.SystemScreen
import com.osintaria.ui.train.TrainScreen
import com.osintaria.ui.theme.NeonCyan
import com.osintaria.ui.theme.OnSurface

sealed class NavItem(val icon: ImageVector, val label: String) {
    data object Scan : NavItem(Icons.Default.PhotoCamera, "SCAN")
    data object Train : NavItem(Icons.Default.FavoriteBorder, "TRAIN")
    data object History : NavItem(Icons.Default.History, "ARCHIVE")
    data object System : NavItem(Icons.Default.Settings, "SYSTEM")

    val route: String get() = this::class.simpleName?.lowercase() ?: "unknown"
}

@Composable
fun OsintariaApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            OsintariaBottomBar(navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = NavItem.Scan.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(NavItem.Scan.route) {
                ScanScreen(
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(NavItem.Train.route) {
                TrainScreen(
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(NavItem.History.route) {
                HistoryScreen(
                    onNavigate = { route -> navController.navigate(route) },
                    onSubjectClick = { id -> navController.navigate("subject/$id") }
                )
            }
            composable(NavItem.System.route) {
                SystemScreen(
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(
                route = "subject/{subjectId}",
                arguments = listOf(navArgument("subjectId") { type = androidx.navigation.NavType.StringType })
            ) {
                // Placeholder for Subject Detail Screen
                Text("Subject Detail - ID: ${it.arguments?.getString("subjectId")}")
            }
        }
    }
}

@Composable
fun OsintariaBottomBar(navController: NavHostController) {
    val items = listOf(
        NavItem.Scan,
        NavItem.Train,
        NavItem.History,
        NavItem.System
    )

    var selectedItem by remember { mutableStateOf(0) }

    NavigationBar(
        containerColor = com.osintaria.ui.theme.SurfaceContainer
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = { Icon(item.icon, item.label) },
                label = { Text(item.label) },
                selected = selectedItem == index,
                onClick = {
                    selectedItem = index
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonCyan,
                    selectedTextColor = NeonCyan,
                    indicatorColor = com.osintaria.ui.theme.SurfaceContainerHigh,
                    unselectedIconColor = OnSurface.copy(alpha = 0.5f),
                    unselectedTextColor = OnSurface.copy(alpha = 0.5f)
                )
            )
        }
    }
}
