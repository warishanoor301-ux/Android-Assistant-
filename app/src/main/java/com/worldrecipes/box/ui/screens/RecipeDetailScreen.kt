package com.worldrecipes.box.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.MealSlot
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.Cream
import com.worldrecipes.box.ui.theme.Terracotta
import com.worldrecipes.box.ui.theme.tr
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBack: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onOpenCountry: (String) -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val recipe = RecipeRepository.recipe(recipeId)
    if (recipe == null) {
        EmptyState("Recipe not found", "Please go back and try again.")
        return
    }
    val country = RecipeRepository.country(recipe.countryId)
    val savedIds by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())
    val saved = recipe.id in savedIds
    val detail by produceState(RecipeRepository.basicDetail(recipe), recipe.id) {
        value = RecipeRepository.detail(recipe)
    }
    val more = remember(recipe.id) { RecipeRepository.recipesOfCountry(recipe.countryId).filter { it.id != recipe.id }.shuffled().take(8) }
    var checked by rememberSaveable(recipe.id) { mutableStateOf(setOf<Int>()) }
    var showPlanDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(recipe.id) { RecipeRepository.markViewed(recipe.id) }

    fun share() {
        val text = buildString {
            append(recipe.name)
            if (country != null) append(" (${country.name})")
            append("\n\nIngredients:\n")
            detail.ingredients.forEach { append("- ").append(it).append('\n') }
            append("\nShared from World Recipes")
        }
        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        context.startActivity(Intent.createChooser(intent, "Share recipe"))
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        // ---------- REAL photo ----------
        item {
            Box(Modifier.fillMaxWidth().height(310.dp)) {
                DishImage(recipe, Modifier.fillMaxSize(), width = 960)
                Row(Modifier.fillMaxWidth().padding(14.dp)) {
                    RoundIcon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBack)
                    Spacer(Modifier.weight(1f))
                    RoundIcon(Icons.Rounded.Share, "Share") { share() }
                    Spacer(Modifier.width(10.dp))
                    RoundIcon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Save") {
                        RecipeRepository.toggleSave(recipe.id)
                    }
                }
            }
        }

        // ---------- title + country ----------
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                if (country != null) {
                    Surface(
                        onClick = { onOpenCountry(country.id) },
                        shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            FlagImage(country.iso, height = 14.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(tr("From ${country.name}", "${country.name} سے"), style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Text(recipe.name, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recipe.categories.toList()) { id ->
                        val c = RecipeRepository.category(id)
                        if (c != null) Pill(c.name, false, { onOpenCategory(id) }, icon = categoryIcon(id))
                    }
                }
            }
        }

        // ---------- stats ----------
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(Icons.Rounded.Timer, formatTime(recipe.cookingTimeMinutes), tr("Time", "وقت"), Modifier.weight(1f))
                StatBox(Icons.Rounded.SignalCellularAlt, recipe.difficulty.label, tr("Level", "مشکل"), Modifier.weight(1f))
                StatBox(Icons.Rounded.LocalFireDepartment, "${recipe.calories}", "kcal", Modifier.weight(1f))
                StatBox(Icons.Rounded.ShoppingBasket, "${detail.ingredients.size}", tr("Items", "اجزاء"), Modifier.weight(1f))
            }
        }

        // ---------- actions ----------
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { showPlanDialog = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Add to planner", "پلانر میں شامل کریں"))
                }
                OutlinedButton(
                    onClick = { RecipeRepository.toggleSave(recipe.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (saved) tr("Saved", "محفوظ") else tr("Save", "محفوظ کریں"))
                }
            }
        }

        // ---------- about ----------
        detail.about?.let { about ->
            item {
                InfoCard(Icons.Rounded.Info, tr("About this dish", "اس ڈش کے بارے میں")) {
                    Text(about, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(tr("Source: Wikipedia", "ماخذ: ویکیپیڈیا"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // ---------- ingredients ----------
        item {
            InfoCard(Icons.Rounded.ShoppingBasket, tr("Ingredients", "اجزاء")) {
                detail.ingredients.forEachIndexed { i, ing ->
                    val done = i in checked
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
                            .clickable { checked = if (done) checked - i else checked + i }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            ing, style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (done) TextDecoration.LineThrough else null,
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // ---------- method ----------
        item {
            InfoCard(Icons.Rounded.Restaurant, tr("Method", "طریقہ")) {
                Text(detail.methodSource, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                detail.steps.forEachIndexed { i, step ->
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) { Text("${i + 1}", color = Cream, style = MaterialTheme.typography.labelLarge) }
                        Spacer(Modifier.width(12.dp))
                        Text(step, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(top = 3.dp))
                    }
                }
            }
        }

        // ---------- tips ----------
        item {
            InfoCard(Icons.Rounded.Lightbulb, tr("Tips & tricks", "ٹپس اور ٹرکس")) {
                detail.tips.forEach { BulletLine(it) }
            }
        }

        // ---------- healthy ----------
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Spa, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(tr("How to make it healthy", "اسے صحت مند کیسے بنائیں"), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    detail.healthy.forEach { BulletLine(it) }
                }
            }
        }

        // ---------- more from this country ----------
        if (more.isNotEmpty() && country != null) {
            item {
                SectionHeader(tr("More from ${country.name}", "${country.name} کی مزید ڈشز"))
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(more, key = { it.id }) { r ->
                        DishCard(r, r.id in savedIds, { onOpenRecipe(r.id) }, { RecipeRepository.toggleSave(r.id) })
                    }
                }
            }
        }
    }

    if (showPlanDialog) {
        AddToPlanDialog(
            dishName = recipe.name,
            onDismiss = { showPlanDialog = false },
            onConfirm = { day, slot ->
                RecipeRepository.addToPlan(day, slot, recipe.id)
                showPlanDialog = false
            }
        )
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = Cream.copy(alpha = 0.95f), modifier = Modifier.size(42.dp)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, desc, tint = Terracotta) }
    }
}

@Composable
private fun InfoCard(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(Modifier.padding(vertical = 5.dp)) {
        Box(Modifier.padding(top = 8.dp).size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Choose a day (today, tomorrow or any date) and a meal slot. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlanDialog(
    dishName: String,
    onDismiss: () -> Unit,
    onConfirm: (epochDay: Long, slot: MealSlot) -> Unit,
    initialDay: LocalDate = LocalDate.now()
) {
    var day by remember { mutableStateOf(initialDay) }
    var slot by remember { mutableStateOf(MealSlot.LUNCH) }
    var showPicker by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val fmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM yyyy") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(tr("Add to planner", "پلانر میں شامل کریں")) },
        text = {
            Column {
                Text(dishName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Text(tr("Day", "دن"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(tr("Today", "آج"), day == today, { day = today })
                    Pill(tr("Tomorrow", "کل"), day == today.plusDays(1), { day = today.plusDays(1) })
                    Pill(tr("Pick", "چنیں"), day != today && day != today.plusDays(1), { showPicker = true }, icon = Icons.Rounded.Event)
                }
                Spacer(Modifier.height(6.dp))
                Text(day.format(fmt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(14.dp))
                Text(tr("Meal", "کھانا"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(MealSlot.BREAKFAST.label, slot == MealSlot.BREAKFAST, { slot = MealSlot.BREAKFAST })
                        Pill(MealSlot.LUNCH.label, slot == MealSlot.LUNCH, { slot = MealSlot.LUNCH })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(MealSlot.DINNER.label, slot == MealSlot.DINNER, { slot = MealSlot.DINNER })
                        Pill(MealSlot.SNACK.label, slot == MealSlot.SNACK, { slot = MealSlot.SNACK })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onConfirm(day.toEpochDay(), slot) }) { Text(tr("Add", "شامل کریں")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "منسوخ")) } }
    )

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        day = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(tr("Cancel", "منسوخ")) } }
        ) {
            DatePicker(state = state)
        }
    }
}
