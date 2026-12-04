package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenCountry: (String) -> Unit,
    onOpenRecipe: (String) -> Unit,
    onViewAll: () -> Unit,
    homeVm: HomeViewModel = viewModel()
) {
    val savedIds by RecipeRepository.savedIds.collectAsState()
    val randomDishes by homeVm.random.collectAsState()

    var query by remember { mutableStateOf("") }
    var diff by remember { mutableStateOf<Difficulty?>(null) }
    var maxTime by remember { mutableStateOf<Int?>(null) }

    val countries = RecipeRepository.countries()

    val difficultyOptions = listOf(null to "All", Difficulty.EASY to "Easy", Difficulty.MEDIUM to "Medium", Difficulty.HARD to "Hard")
    val timeOptions = listOf(null to "Any", 15 to "15m", 30 to "30m", 60 to "60m")

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(8.dp))
        Text("World Recipes", style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp))
        Text("Cook the world", modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search recipes...") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        )

        // Countries
        SectionHeader("Explore by Country")
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(countries) { CountryChip(it) { onOpenCountry(it.id) } }
        }

        // Filters
        SectionHeader("Filters")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            difficultyOptions.forEach { (d, label) ->
                AppFilterChip(label, diff == d) { diff = if (diff == d) null else d }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            timeOptions.forEach { (t, label) ->
                AppFilterChip(label, maxTime == t) { maxTime = if (maxTime == t) null else t }
            }
        }

        Spacer(Modifier.height(8.dp))
        InfoBanner(onViewAll = onViewAll)

        // Random / live dishes (respect filters)
        val filtered = RecipeRepository.filter(query, diff, maxTime)
        val list = if (query.isBlank() && diff == null && maxTime == null) randomDishes else filtered
        SectionHeader("Random Dishes", onViewAll = onViewAll)
        if (list.isEmpty()) {
            Text("No recipes match your filters.", modifier = Modifier.padding(16.dp))
        } else {
            HorizontalDishRow(list, savedIds, onOpenRecipe) { RecipeRepository.toggleSave(it) }
        }
        Spacer(Modifier.height(16.dp))
    }
}
