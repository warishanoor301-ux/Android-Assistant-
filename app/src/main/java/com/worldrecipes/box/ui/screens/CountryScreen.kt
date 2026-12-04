package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.Cream
import com.worldrecipes.box.ui.theme.Terracotta
import com.worldrecipes.box.ui.theme.tr

@Composable
fun CountryScreen(countryId: String, onBack: () -> Unit, onOpenRecipe: (String) -> Unit) {
    val country = RecipeRepository.country(countryId)
    if (country == null) {
        EmptyState("Country not found", "Please go back and try again.")
        return
    }
    val dishes = remember(countryId) { RecipeRepository.recipesOfCountry(countryId) }
    val cats = remember(countryId) {
        RecipeRepository.categories.mapNotNull { c ->
            val list = dishes.filter { c.id in it.categories }
            if (list.isEmpty()) null else c to list
        }
    }
    var selected by rememberSaveable(countryId) { mutableStateOf<String?>(null) }
    val savedIds by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // ---------- header with REAL photo of the signature dish ----------
        item {
            Box(Modifier.fillMaxWidth().height(270.dp)) {
                WikiPhoto(country.signatureWiki, country.signatureDish, Modifier.fillMaxSize(), width = 960)
                Surface(
                    onClick = onBack, shape = CircleShape, color = Cream.copy(alpha = 0.95f),
                    modifier = Modifier.padding(14.dp).size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Terracotta)
                    }
                }
                Column(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FlagImage(country.iso, height = 22.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(country.name, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    }
                    Text(country.tagline, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // ---------- stats ----------
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(Icons.Rounded.Restaurant, "${dishes.size}", tr("Dishes", "ڈشز"), Modifier.weight(1f))
                StatBox(Icons.Rounded.GridView, "${cats.size}", tr("Categories", "کیٹیگریز"), Modifier.weight(1f))
                StatBox(Icons.Rounded.AutoAwesome, country.signatureDish, tr("Signature", "مشہور"), Modifier.weight(1.4f))
            }
        }

        // ---------- category tabs (scroll left/right) ----------
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Pill(tr("All", "سب"), selected == null, { selected = null }, icon = Icons.Rounded.Apps) }
                items(cats, key = { it.first.id }) { (c, list) ->
                    Pill("${c.name} ${list.size}", selected == c.id, { selected = c.id }, icon = categoryIcon(c.id))
                }
            }
        }

        if (selected == null) {
            // one horizontally scrolling row per category
            cats.forEach { (c, list) ->
                item(key = "row_${c.id}") {
                    SectionHeader(c.name, action = tr("See all", "سب دیکھیں"), onAction = { selected = c.id })
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(list, key = { c.id + it.id }) { r ->
                            DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) })
                        }
                    }
                }
            }
        } else {
            val list = cats.firstOrNull { it.first.id == selected }?.second.orEmpty()
            item { Spacer(Modifier.height(14.dp)) }
            items(list.chunked(2), key = { row -> "g_" + row.first().id }) { row ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { r ->
                        DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) }, Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
