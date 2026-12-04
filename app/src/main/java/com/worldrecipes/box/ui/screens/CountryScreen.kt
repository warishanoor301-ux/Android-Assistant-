package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.ui.components.*

@Composable
fun CountryScreen(countryId: String, onOpenRecipe: (String) -> Unit) {
    val savedIds by RecipeRepository.savedIds.collectAsState()
    val country = RecipeRepository.countries().find { it.id == countryId } ?: return
    val grouped = RecipeRepository.recipesByCountry(countryId)
    val cats = RecipeRepository.categories().filter { grouped.containsKey(it.id) }

    var live by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    LaunchedEffect(countryId) { live = RecipeRepository.loadCountryLive(countryId) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AsyncImage(
            model = country.bannerUrl,
            contentDescription = country.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp)
        )
        Text(
            "${country.flag} ${country.name}",
            fontWeight = FontWeight.Bold, fontSize = 22.sp,
            modifier = Modifier.padding(16.dp)
        )

        // Category tabs (left-to-right scroll)
        Text("Categories", fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cats.forEach { cat -> AppFilterChip(cat.name, false) {} }
        }

        // Each category = a horizontally scrollable row of dishes
        cats.forEach { cat ->
            SectionHeader("${cat.icon} ${cat.name}")
            HorizontalDishRow(
                recipes = grouped[cat.id] ?: emptyList(),
                savedIds = savedIds,
                onOpen = onOpenRecipe
            ) { RecipeRepository.toggleSave(it) }
            Spacer(Modifier.height(8.dp))
        }

        // Live real-photo section from TheMealDB (supported countries only)
        if (live.isNotEmpty()) {
            SectionHeader("${country.flag} Live — real photos")
            HorizontalDishRow(live, savedIds, onOpenRecipe) { RecipeRepository.toggleSave(it) }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(16.dp))
    }
}
