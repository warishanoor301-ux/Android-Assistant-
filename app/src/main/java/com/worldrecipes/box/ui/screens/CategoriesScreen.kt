package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(onOpenCategory: (String) -> Unit) {
    val categories = RecipeRepository.categories()
    val counts = categories.associate { it.id to RecipeRepository.recipesByCategory(it.id).size }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SectionHeader("All Categories")
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().height((categories.size / 3 + 1) * 140.dp)
        ) {
            items(categories) { cat ->
                CategoryTile(cat, counts[cat.id] ?: 0) { onOpenCategory(cat.id) }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(categoryId: String, onOpenRecipe: (String) -> Unit, onBack: () -> Unit) {
    val savedIds by RecipeRepository.savedIds.collectAsState()
    val cat = RecipeRepository.categories().find { it.id == categoryId }
    val list = RecipeRepository.recipesByCategory(categoryId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cat?.name ?: "Category") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(pad)
        ) {
            items(list) { r ->
                DishCard(
                    recipe = r,
                    saved = savedIds.contains(r.id),
                    onClick = { onOpenRecipe(r.id) },
                    onToggleSave = { RecipeRepository.toggleSave(it) }
                )
            }
        }
    }
}
