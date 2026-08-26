package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CreatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SimulationDetailScreen
import com.example.ui.theme.LifeSandboxTheme
import com.example.ui.viewmodel.SandboxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifeSandboxTheme {
                MainApp()
            }
        }
    }
}

sealed class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    object Home : NavItem("home", "Home", Icons.Default.Home)
    object Community : NavItem("community", "Community", Icons.Default.Group)
    object Creator : NavItem("creator", "Simulate", Icons.Default.AddCircle)
    object History : NavItem("history", "Vault", Icons.Default.History)
    object Profile : NavItem("profile", "Profile", Icons.Default.Person)
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val viewModel: SandboxViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = listOf(
        NavItem.Home,
        NavItem.Community,
        NavItem.Creator,
        NavItem.History,
        NavItem.Profile
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentRoute != "detail") {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag("nav_item_${item.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavItem.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToCreator = { navController.navigate(NavItem.Creator.route) },
                    onNavigateToDetail = { navController.navigate("detail") },
                    onNavigateToCommunity = { navController.navigate(NavItem.Community.route) }
                )
            }

            composable(NavItem.Community.route) {
                CommunityScreen(
                    viewModel = viewModel,
                    onNavigateToCreator = { navController.navigate(NavItem.Creator.route) }
                )
            }

            composable(NavItem.Creator.route) {
                CreatorScreen(
                    viewModel = viewModel,
                    onSimulationSuccess = {
                        navController.navigate("detail")
                    }
                )
            }

            composable(NavItem.History.route) {
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateToDetail = { navController.navigate("detail") }
                )
            }

            composable(NavItem.Profile.route) {
                ProfileScreen(viewModel = viewModel)
            }

            composable("detail") {
                SimulationDetailScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
