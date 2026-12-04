package com.worldrecipes.box.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.worldrecipes.box.ui.screens.*
import com.worldrecipes.box.viewmodel.SettingsViewModel

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem("home", "Home", Icons.Filled.Home),
    BottomItem("saved", "Saved", Icons.Filled.Favorite),
    BottomItem("categories", "Categories", Icons.Filled.Category),
    BottomItem("profile", "Profile", Icons.Filled.Person)
)

private val mainRoutes = listOf("home", "saved", "categories", "profile")

@Composable
fun currentRoute(nav: NavHostController): String? {
    val entry by nav.currentBackStackEntryAsState()
    return entry?.destination?.route?.substringBefore("/")
}

@Composable
fun AppNavigation(settings: SettingsViewModel = viewModel()) {
    val nav = rememberNavController()
    val route = currentRoute(nav)

    Scaffold(
        bottomBar = {
            if (route in mainRoutes) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = route == item.route,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(pad)
        ) {
            composable("home") {
                HomeScreen(
                    onOpenCountry = { nav.navigate("country/$it") },
                    onOpenRecipe = { nav.navigate("recipe/$it") },
                    onViewAll = { nav.navigate("categories") }
                )
            }
            composable("saved") {
                SavedScreen(onOpenRecipe = { nav.navigate("recipe/$it") })
            }
            composable("categories") {
                CategoriesScreen(onOpenCategory = { nav.navigate("categorylist/$it") })
            }
            composable("profile") {
                ProfileScreen(settings)
            }
            composable(
                "country/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                CountryScreen(it.arguments?.getString("id") ?: "", onOpenRecipe = { nav.navigate("recipe/$it") })
            }
            composable(
                "recipe/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                RecipeDetailScreen(it.arguments?.getString("id") ?: "", onBack = { nav.popBackStack() })
            }
            composable(
                "categorylist/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                CategoryListScreen(
                    it.arguments?.getString("id") ?: "",
                    onOpenRecipe = { nav.navigate("recipe/$it") },
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}
