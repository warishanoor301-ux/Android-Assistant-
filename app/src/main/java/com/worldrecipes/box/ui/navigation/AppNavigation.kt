package com.worldrecipes.box.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.worldrecipes.box.ui.screens.*
import com.worldrecipes.box.ui.theme.tr

private data class Tab(val route: String, val en: String, val ur: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", "ہوم", Icons.Rounded.Home),
    Tab("categories", "Categories", "کیٹیگریز", Icons.Rounded.GridView),
    Tab("planner", "Planner", "پلانر", Icons.Rounded.CalendarMonth),
    Tab("saved", "Saved", "محفوظ", Icons.Rounded.Bookmark),
    Tab("profile", "Profile", "پروفائل", Icons.Rounded.Person)
)

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    val openRecipe: (String) -> Unit = { nav.navigate("recipe/$it") }
    val openCountry: (String) -> Unit = { nav.navigate("country/$it") }
    val openCategory: (String) -> Unit = { nav.navigate("category/$it") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route,
                            onClick = { nav.goTab(t.route) },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(tr(t.en, t.ur), maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") {
                HomeScreen(
                    onOpenCountry = openCountry,
                    onOpenRecipe = openRecipe,
                    onSearch = { cat -> nav.navigate(if (cat == null) "search" else "search?cat=$cat") },
                    onViewAll = { nav.goTab("categories") },
                    onOpenPlanner = { nav.goTab("planner") }
                )
            }
            composable("categories") {
                CategoriesScreen(onOpenCategory = openCategory, onSearch = { nav.navigate("search") })
            }
            composable("planner") { PlannerScreen(onOpenRecipe = openRecipe) }
            composable("saved") { SavedScreen(onOpenRecipe = openRecipe) }
            composable("profile") { ProfileScreen() }

            composable(
                "search?cat={cat}",
                arguments = listOf(navArgument("cat") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { e ->
                SearchScreen(
                    initialCategory = e.arguments?.getString("cat"),
                    onBack = { nav.popBackStack() },
                    onOpenRecipe = openRecipe
                )
            }
            composable("country/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                CountryScreen(e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() }, onOpenRecipe = openRecipe)
            }
            composable("category/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                CategoryDetailScreen(e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() }, onOpenRecipe = openRecipe)
            }
            composable("recipe/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                RecipeDetailScreen(
                    recipeId = e.arguments?.getString("id").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onOpenRecipe = openRecipe,
                    onOpenCountry = openCountry,
                    onOpenCategory = openCategory
                )
            }
        }
    }
}
