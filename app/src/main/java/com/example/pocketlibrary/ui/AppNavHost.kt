package com.example.pocketlibrary.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook   //  Fixed deprecated icon
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "search",
            modifier = Modifier.padding(padding)
        ) {
            // 🔹 Search Screen
            composable("search") { SearchScreen(navController) }

            // 🔹 Library Screen
            composable("library") { LibraryScreen(navController) }

            // 🔹 Detail Screen with four parameters
            composable(
                "detail/{title}/{author}/{imageUrl}/{year}",
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType },
                    navArgument("author") { type = NavType.StringType },
                    navArgument("imageUrl") { type = NavType.StringType },
                    navArgument("year") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val title = backStackEntry.arguments?.getString("title") ?: ""
                val author = backStackEntry.arguments?.getString("author") ?: ""
                val imageUrl = backStackEntry.arguments?.getString("imageUrl") ?: ""
                val year = backStackEntry.arguments?.getString("year") ?: ""

                DetailScreen(title, author, imageUrl, year)
            }

            // 🔹 Manual Entry Screen
            composable("manual") { ManualEntryScreen(navController) }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val items = listOf(
        NavItem("search", "Search", Icons.Filled.Search),
        NavItem("library", "Library", Icons.AutoMirrored.Filled.MenuBook),  // ✅ Fixed icon
        NavItem("manual", "Manual", Icons.Filled.Edit)
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute?.startsWith(item.route) == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo("search") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}

// 🔹 Reusable data class for bottom navigation items
data class NavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
