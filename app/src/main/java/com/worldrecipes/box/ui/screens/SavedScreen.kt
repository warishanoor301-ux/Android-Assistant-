package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.DishCard
import com.worldrecipes.box.ui.components.SectionHeader

@Composable
fun SavedScreen(onOpenRecipe: (String) -> Unit) {
    val saved by RecipeRepository.savedRecipes.collectAsState()
    val savedIds by RecipeRepository.savedIds.collectAsState()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SectionHeader("Saved Recipes")
        if (saved.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No saved recipes yet.\nTap the heart on any dish to save it.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().height((saved.size / 2 + 1) * 250.dp)
            ) {
                items(saved) { r ->
                    DishCard(
                        recipe = r,
                        saved = savedIds.contains(r.id),
                        onClick = { onOpenRecipe(r.id) },
                        onToggleSave = { RecipeRepository.toggleSave(it) }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
