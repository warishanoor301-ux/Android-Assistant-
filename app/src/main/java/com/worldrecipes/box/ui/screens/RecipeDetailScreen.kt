package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.DifficultyBadge
import com.worldrecipes.box.ui.components.SectionHeader
import com.worldrecipes.box.ui.theme.SageGreen
import com.worldrecipes.box.ui.theme.Terracotta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(recipeId: String, onBack: () -> Unit) {
    val savedIds by RecipeRepository.savedIds.collectAsState()
    var recipe by remember { mutableStateOf(RecipeRepository.recipeById(recipeId)) }
    LaunchedEffect(recipeId) { RecipeRepository.loadFullRecipe(recipeId)?.let { recipe = it } }

    val r = recipe
    if (r == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val saved = savedIds.contains(r.id)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(r.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { RecipeRepository.toggleSave(r.id) }) {
                        Icon(
                            if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Save",
                            tint = if (saved) Terracotta else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { /* share */ }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
        ) {
            // REAL food photo (Coil loads from internet)
            AsyncImage(
                model = r.imageUrl,
                contentDescription = r.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(240.dp)
            )

            Column(Modifier.padding(16.dp)) {
                Text(r.name, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val country = RecipeRepository.countries().find { it.id == r.countryId }
                    Text(country?.flag ?: "🌍", fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("⏱️ ${r.cookingTimeMinutes} min", fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    DifficultyBadge(r.difficulty)
                    Spacer(Modifier.width(8.dp))
                    Text("🔥 ${r.calories} kcal", fontSize = 14.sp)
                }

                Spacer(Modifier.height(16.dp))
                SectionHeader("Ingredients")
                r.ingredients.forEach { Text("• $it", fontSize = 15.sp) }

                Spacer(Modifier.height(16.dp))
                SectionHeader("Procedure")
                r.procedure.forEachIndexed { i, step ->
                    Text("${i + 1}. $step", fontSize = 15.sp, modifier = Modifier.padding(vertical = 2.dp))
                }

                Spacer(Modifier.height(16.dp))
                SectionHeader("Tips & Tricks")
                r.tips.forEach { Text("💡 $it", fontSize = 15.sp) }

                Spacer(Modifier.height(16.dp))
                Card(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SageGreen.copy(alpha = 0.15f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("🥗 How to Make It Healthy", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(r.makeHealthy, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
