package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.tr

@Composable
fun CategoriesScreen(onOpenCategory: (String) -> Unit, onSearch: () -> Unit) {
    val counts = remember { RecipeRepository.categories.associate { it.id to RecipeRepository.recipesOfCategory(it.id).size } }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.padding(top = 18.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Categories", "کیٹیگریز"), style = MaterialTheme.typography.headlineMedium)
                    Text(tr("Pick a category, then filter by time, difficulty and country",
                        "کیٹیگری چنیں، پھر وقت، مشکل اور ملک سے فلٹر کریں"),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalIconButton(onClick = onSearch) { Icon(Icons.Rounded.Search, "Search") }
            }
        }
        items(RecipeRepository.categories, key = { it.id }) { c ->
            CategoryTile(c, counts[c.id] ?: 0, onClick = { onOpenCategory(c.id) })
        }
    }
}

private enum class SortBy(val label: String) { POPULAR("Popular"), QUICK("Quickest"), LIGHT("Lightest"), AZ("A-Z") }

/** One category with its own filters (difficulty, time, country, sort). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(categoryId: String, onBack: () -> Unit, onOpenRecipe: (String) -> Unit) {
    val category = RecipeRepository.category(categoryId)
    val base = remember(categoryId) { RecipeRepository.recipesOfCategory(categoryId) }
    val savedIds by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())

    var difficulty by rememberSaveable { mutableStateOf<String?>(null) }
    var maxTime by rememberSaveable { mutableStateOf<Int?>(null) }
    var countryId by rememberSaveable { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf(SortBy.POPULAR.name) }

    val list = remember(base, difficulty, maxTime, countryId, sort) {
        base.filter { r ->
            (difficulty == null || r.difficulty.name == difficulty) &&
            (maxTime == null || (if (maxTime == -1) r.cookingTimeMinutes > 60 else r.cookingTimeMinutes <= maxTime!!)) &&
            (countryId == null || r.countryId == countryId)
        }.let { l ->
            when (SortBy.valueOf(sort)) {
                SortBy.POPULAR -> l
                SortBy.QUICK -> l.sortedBy { it.cookingTimeMinutes }
                SortBy.LIGHT -> l.sortedBy { it.calories }
                SortBy.AZ -> l.sortedBy { it.name }
            }
        }
    }
    val countriesHere = remember(base) { RecipeRepository.countries.filter { c -> base.any { it.countryId == c.id } } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(categoryIcon(categoryId), null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(category?.name ?: "Category")
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(pad)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    FilterLabel(Icons.Rounded.SignalCellularAlt, tr("Difficulty", "مشکل"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Pill(tr("Any", "کوئی بھی"), difficulty == null, { difficulty = null }) }
                        items(Difficulty.values().toList()) { d ->
                            Pill(d.label, difficulty == d.name, { difficulty = if (difficulty == d.name) null else d.name })
                        }
                    }
                    FilterLabel(Icons.Rounded.Timer, tr("Cooking time", "پکانے کا وقت"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val opts = listOf<Pair<Int?, String>>(null to "Any", 15 to "Under 15 min", 30 to "Under 30 min", 60 to "Under 1 h", -1 to "Over 1 h")
                        items(opts) { (v, label) ->
                            Pill(label, maxTime == v, { maxTime = if (maxTime == v) null else v })
                        }
                    }
                    FilterLabel(Icons.Rounded.Public, tr("Country", "ملک"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Pill(tr("All", "سب"), countryId == null, { countryId = null }) }
                        items(countriesHere, key = { it.id }) { c ->
                            Pill(c.name, countryId == c.id, { countryId = if (countryId == c.id) null else c.id },
                                leading = { FlagImage(c.iso, height = 12.dp) })
                        }
                    }
                    FilterLabel(Icons.Rounded.SwapVert, tr("Sort by", "ترتیب"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SortBy.values().toList()) { s ->
                            Pill(s.label, sort == s.name, { sort = s.name })
                        }
                    }
                    Text(
                        "${list.size} " + tr("dishes", "ڈشز"),
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 2.dp)
                    )
                }
            }
            if (list.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(tr("No dishes match", "کوئی ڈش نہیں ملی"), tr("Try removing a filter.", "کوئی فلٹر ہٹا کر دیکھیں۔"))
                }
            }
            items(list, key = { it.id }) { r ->
                DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun FilterLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(Modifier.padding(top = 14.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
