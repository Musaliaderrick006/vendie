package com.musalia.vendie.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musalia.vendie.feature.activity.ActivityScreen
import com.musalia.vendie.feature.business.BusinessScreen
import com.musalia.vendie.feature.home.HomeScreen
import com.musalia.vendie.feature.insights.InsightsScreen
import com.musalia.vendie.feature.more.MoreScreen

enum class VendieTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Outlined.Home),
    BUSINESS("business", "Business", Icons.Outlined.Storefront),
    ACTIVITY("activity", "Activity", Icons.AutoMirrored.Outlined.ReceiptLong),
    INSIGHTS("insights", "Insights", Icons.Outlined.Analytics),
    MORE("more", "More", Icons.Outlined.MoreHoriz)
}

@Composable
fun VendieNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                VendieTab.entries.forEach { tab ->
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
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(text = tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = VendieTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(VendieTab.HOME.route) { HomeScreen() }
            composable(VendieTab.BUSINESS.route) { BusinessScreen() }
            composable(VendieTab.ACTIVITY.route) { ActivityScreen() }
            composable(VendieTab.INSIGHTS.route) { InsightsScreen() }
            composable(VendieTab.MORE.route) { MoreScreen() }
        }
    }
}