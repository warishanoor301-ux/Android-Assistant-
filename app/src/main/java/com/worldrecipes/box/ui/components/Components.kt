package com.worldrecipes.box.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.data.model.FoodCategory
import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.ui.theme.Terracotta

@Composable
fun SectionHeader(title: String, onViewAll: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (onViewAll != null) {
            TextButton(onClick = onViewAll) { Text("View All", color = Terracotta) }
        }
    }
}

@Composable
fun InfoBanner(onViewAll: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Terracotta)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Discover 13 cuisines", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Real photos, real recipes", color = Color.White.copy(alpha = 0.9f))
            }
            Button(onClick = onViewAll, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                Text("View All", color = Terracotta)
            }
        }
    }
}

@Composable
fun AppFilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) Terracotta else MaterialTheme.colorScheme.surface,
            labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun DifficultyBadge(difficulty: Difficulty) {
    val label = when (difficulty) {
        Difficulty.EASY -> "Easy"; Difficulty.MEDIUM -> "Medium"; Difficulty.HARD -> "Hard"
    }
    val color = when (difficulty) {
        Difficulty.EASY -> Color(0xFF5B8C5A); Difficulty.MEDIUM -> Color(0xFFE0A458); Difficulty.HARD -> Color(0xFFC0504D)
    }
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
        Text(label, color = color, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

@Composable
fun DishCard(
    recipe: Recipe,
    saved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    RecipeRepository.remember(recipe)
    Card(
        modifier = Modifier.width(160.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.height(120.dp).fillMaxWidth()
            )
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
            ) {
                Icon(
                    imageVector = if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Save",
                    tint = if (saved) Terracotta else Color.White
                )
            }
        }
        Column(Modifier.padding(8.dp)) {
            Text(recipe.name, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⏱️ ${recipe.cookingTimeMinutes}m", fontSize = 12.sp)
                Spacer(Modifier.width(6.dp))
                DifficultyBadge(recipe.difficulty)
            }
        }
    }
}

@Composable
fun HorizontalDishRow(
    recipes: List<Recipe>,
    savedIds: Set<String>,
    onOpen: (String) -> Unit,
    onToggleSave: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        recipes.forEach { recipe ->
            DishCard(
                recipe = recipe,
                saved = savedIds.contains(recipe.id),
                onClick = { onOpen(recipe.id) },
                onToggleSave = { onToggleSave(recipe.id) }
            )
        }
    }
}

@Composable
fun CountryChip(country: com.worldrecipes.box.data.model.Country, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(96.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            AsyncImage(
                model = country.bannerUrl,
                contentDescription = country.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.height(4.dp))
            Text(country.flag + " " + country.name, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
fun CategoryTile(category: FoodCategory, count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(category.icon, fontSize = 28.sp)
            Spacer(Modifier.height(4.dp))
            Text(category.name, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("$count dishes", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}
