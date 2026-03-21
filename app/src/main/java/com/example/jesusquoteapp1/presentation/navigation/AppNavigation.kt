package com.example.jesusquoteapp1.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.jesusquoteapp1.presentation.screens.explore.ExploreScreen
import com.example.jesusquoteapp1.presentation.screens.home.HomeScreen
import com.example.jesusquoteapp1.presentation.screens.reading.ReadingScreen
import com.example.jesusquoteapp1.presentation.screens.profile.ProfileScreen

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home    : BottomNavItem("home",    "Home",    Icons.Filled.Home)
    object Explore : BottomNavItem("explore", "Explore", Icons.Filled.Search)
    object Bible   : BottomNavItem("bible",   "Bible",   Icons.Filled.AutoStories)
    object Profile : BottomNavItem("profile", "Profile", Icons.Filled.Person)
}

private val NAV_ITEMS = listOf(
    BottomNavItem.Home,
    BottomNavItem.Explore,
    BottomNavItem.Bible,
    BottomNavItem.Profile,
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStack     by navController.currentBackStackEntryAsState()
    val currentRoute  = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NAV_ITEMS.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick  = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(item.icon, item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        // Padding applied here so no screen needs an innerPadding parameter.
        // ReadingScreen has its own internal Scaffold and handles its own padding.
        Box(Modifier.padding(padding)) {
            NavHost(
                navController    = navController,
                startDestination = BottomNavItem.Home.route,
            ) {
                composable(BottomNavItem.Home.route) {
                    HomeScreen()
                }
                composable(BottomNavItem.Explore.route) {
                    ExploreScreen()
                }
                composable(BottomNavItem.Bible.route) {
                    ReadingScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable(BottomNavItem.Profile.route) {
                    ProfileScreen()
                }
            }
        }
    }
}