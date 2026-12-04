package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.Cream
import com.worldrecipes.box.ui.theme.tr
import com.worldrecipes.box.viewmodel.HomeViewModel
import java.time.LocalDate

@Composable
fun HomeScreen(
    onOpenCountry: (String) -> Unit,
    onOpenRecipe: (String) -> Unit,
    onSearch: (String?) -> Unit,
    onViewAll: () -> Unit,
    onOpenPlanner: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val savedIds by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())
    val recent by remember { RecipeRepository.recent() }.collectAsState(initial = emptyList())
    val random by vm.random.collectAsState()
    val today = remember { LocalDate.now().toEpochDay() }
    val todayPlans by remember(today) { RecipeRepository.plans(today, today) }.collectAsState(initial = emptyList())

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {

        // ---------- header ----------
        item {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Hello, food lover", "خوش آمدید"), style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tr("What's cooking today?", "آج کیا پکائیں؟"), style = MaterialTheme.typography.headlineMedium)
                }
                MascotAvatar(56.dp)
            }
        }

        // ---------- search bar ----------
        item {
            Surface(
                onClick = { onSearch(null) },
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(tr("Search dishes, countries, ingredients", "ڈش، ملک یا اجزاء تلاش کریں"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // ---------- search by category ----------
        item {
            Text(tr("Search by category", "کیٹیگری سے تلاش"), style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(10.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RecipeRepository.categories, key = { it.id }) { cat ->
                    Pill(cat.name, selected = false, onClick = { onSearch(cat.id) }, icon = categoryIcon(cat.id))
                }
            }
        }

        // ---------- dish of the day ----------
        item {
            val d = vm.dishOfTheDay
            val country = RecipeRepository.country(d.countryId)
            Card(
                onClick = { onOpenRecipe(d.id) },
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp).height(230.dp)
            ) {
                Box(Modifier.fillMaxSize()) {
                    DishImage(d, Modifier.fillMaxSize(), width = 960)
                    Surface(
                        color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Cream, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(tr("Dish of the day", "آج کی ڈش"), color = Cream, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Row(
                        Modifier.align(Alignment.BottomStart).fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(d.name, color = Color.White, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                            if (country != null) Row(verticalAlignment = Alignment.CenterVertically) {
                                FlagImage(country.iso, height = 12.dp)
                                Spacer(Modifier.width(6.dp))
                                Text("${country.name}  ·  ${formatTime(d.cookingTimeMinutes)}", color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primary) {
                            Text(tr("Cook now", "ابھی پکائیں"), color = Cream, style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }
            }
        }

        // ---------- mascot banner ----------
        item {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    MascotAvatar(64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Chef Zaiqa says", "شیف ذائقہ کہتے ہیں"), color = Cream.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium)
                        Text(
                            tr("${RecipeRepository.countries.size} cuisines, ${RecipeRepository.all.size}+ real dishes",
                                "${RecipeRepository.countries.size} ممالک، ${RecipeRepository.all.size}+ اصلی ڈشز"),
                            color = Cream, style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Surface(onClick = onViewAll, shape = MaterialTheme.shapes.small, color = Cream) {
                        Text(tr("View all", "سب دیکھیں"), color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }
        }

        // ---------- countries ----------
        item {
            SectionHeader(tr("Explore by country", "ممالک دریافت کریں"))
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(RecipeRepository.countries, key = { it.id }) { c ->
                    CountryCard(c, RecipeRepository.recipesOfCountry(c.id).size, onClick = { onOpenCountry(c.id) })
                }
            }
        }

        // ---------- recently viewed ----------
        if (recent.isNotEmpty()) {
            item {
                SectionHeader(tr("Recently viewed", "حال ہی میں دیکھی گئی"), action = tr("Clear", "صاف کریں"),
                    onAction = { RecipeRepository.clearRecent() })
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recent, key = { "r_" + it.id }) { r ->
                        DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) })
                    }
                }
            }
        }

        // ---------- random dishes ----------
        item {
            SectionHeader(tr("Random dishes", "رینڈم ڈشز"), action = tr("Shuffle", "بدلیں"), onAction = { vm.shuffle() })
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(random, key = { "x_" + it.id }) { r ->
                    DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) })
                }
            }
        }

        // ---------- today's menu ----------
        item {
            SectionHeader(tr("Today's menu", "آج کا مینو"), action = tr("Planner", "پلانر"), onAction = onOpenPlanner)
            if (todayPlans.isEmpty()) {
                Surface(
                    onClick = onOpenPlanner,
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(tr("Nothing planned yet. Plan your meals for today or the whole week.",
                            "ابھی کچھ پلان نہیں۔ آج یا پورے ہفتے کا مینو بنائیں۔"),
                            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todayPlans.take(4).forEach { p ->
                        DishRow(p.recipe, onClick = { onOpenRecipe(p.recipe.id) }, trailing = {
                            Text(p.slot.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        })
                    }
                }
            }
        }
    }
}
