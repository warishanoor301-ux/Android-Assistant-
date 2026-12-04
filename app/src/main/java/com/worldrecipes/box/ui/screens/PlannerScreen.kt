package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.MealSlot
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.tr
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private fun slotIcon(slot: MealSlot): ImageVector = when (slot) {
    MealSlot.BREAKFAST -> Icons.Rounded.FreeBreakfast
    MealSlot.LUNCH -> Icons.Rounded.LunchDining
    MealSlot.DINNER -> Icons.Rounded.DinnerDining
    MealSlot.SNACK -> Icons.Rounded.BakeryDining
}

private fun slotCategory(slot: MealSlot): String? = when (slot) {
    MealSlot.BREAKFAST -> "breakfast"
    MealSlot.LUNCH -> "lunch"
    MealSlot.DINNER -> "dinner"
    MealSlot.SNACK -> null
}

@Composable
fun PlannerScreen(onOpenRecipe: (String) -> Unit) {
    val today = remember { LocalDate.now() }
    var selectedDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    var monthIndex by rememberSaveable { mutableStateOf(today.year * 12 + today.monthValue - 1) }
    var pickerSlot by remember { mutableStateOf<MealSlot?>(null) }

    val selected = LocalDate.ofEpochDay(selectedDay)
    val ym = YearMonth.of(monthIndex / 12, monthIndex % 12 + 1)
    val gridStart = ym.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val gridEnd = gridStart.plusDays(41)
    val weekStart = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val from = minOf(gridStart.toEpochDay(), weekStart.toEpochDay())
    val to = maxOf(gridEnd.toEpochDay(), weekStart.plusDays(6).toEpochDay())

    val plans by remember(from, to) { RecipeRepository.plans(from, to) }.collectAsState(initial = emptyList())
    val byDay = remember(plans) { plans.groupBy { it.epochDay } }
    val dayPlans = byDay[selectedDay].orEmpty()

    fun select(date: LocalDate) {
        selectedDay = date.toEpochDay()
        monthIndex = date.year * 12 + date.monthValue - 1
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // ---------- header ----------
        item {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Meal Planner", "میل پلانر"), style = MaterialTheme.typography.headlineMedium)
                    Text(tr("Plan any day or your whole week ahead", "کسی بھی دن یا پورے ہفتے کا مینو بنائیں"),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { select(today) }) { Text(tr("Today", "آج")) }
            }
        }

        // ---------- calendar ----------
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { monthIndex -= 1 }) { Icon(Icons.Rounded.ChevronLeft, "Previous month") }
                        Text(
                            ym.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + ym.year,
                            style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { monthIndex += 1 }) { Icon(Icons.Rounded.ChevronRight, "Next month") }
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        DayOfWeek.values().forEach { d ->
                            Text(
                                d.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    for (w in 0 until 6) {
                        Row(Modifier.fillMaxWidth()) {
                            for (d in 0 until 7) {
                                val date = gridStart.plusDays((w * 7 + d).toLong())
                                DayCell(
                                    date = date,
                                    inMonth = date.monthValue == ym.monthValue,
                                    isSelected = date.toEpochDay() == selectedDay,
                                    isToday = date == today,
                                    hasPlans = byDay.containsKey(date.toEpochDay()),
                                    onClick = { select(date) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------- week overview ----------
        item {
            Text(tr("This week", "یہ ہفتہ"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0..6).toList()) { i ->
                    val date = weekStart.plusDays(i.toLong())
                    val count = byDay[date.toEpochDay()].orEmpty().size
                    val sel = date.toEpochDay() == selectedDay
                    Surface(
                        onClick = { select(date) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(76.dp)
                    ) {
                        Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()), style = MaterialTheme.typography.labelMedium)
                            Text("${date.dayOfMonth}", style = MaterialTheme.typography.titleLarge)
                            Text(if (count == 0) "-" else "$count " + tr("meals", "کھانے"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // ---------- actions ----------
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { RecipeRepository.autoPlanWeek(weekStart.toEpochDay()) },
                    shape = MaterialTheme.shapes.medium, modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Auto-plan week", "ہفتہ خودکار پلان"))
                }
                OutlinedButton(
                    onClick = { RecipeRepository.clearDay(selectedDay) },
                    enabled = dayPlans.isNotEmpty(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Rounded.DeleteSweep, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Clear day", "دن صاف کریں"))
                }
            }
        }

        // ---------- selected day ----------
        item {
            Text(
                selected.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }
        MealSlot.values().forEach { slot ->
            item(key = "slot_${slot.name}") {
                val slotPlans = dayPlans.filter { it.slot == slot }
                Surface(
                    color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) { Icon(slotIcon(slot), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                            Spacer(Modifier.width(10.dp))
                            Text(slot.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            FilledTonalButton(onClick = { pickerSlot = slot }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Add", "شامل"))
                            }
                        }
                        if (slotPlans.isEmpty()) {
                            Text(tr("No dish yet", "ابھی کوئی ڈش نہیں"), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 48.dp, top = 4.dp))
                        } else {
                            Spacer(Modifier.height(8.dp))
                            slotPlans.forEach { p ->
                                DishRow(p.recipe, onClick = { onOpenRecipe(p.recipe.id) }, trailing = {
                                    IconButton(onClick = { RecipeRepository.removeFromPlan(p.id) }) {
                                        Icon(Icons.Rounded.Close, "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }

    pickerSlot?.let { slot ->
        DishPickerDialog(
            title = "${slot.label} · " + selected.format(DateTimeFormatter.ofPattern("EEE d MMM")),
            initialCategory = slotCategory(slot),
            onDismiss = { pickerSlot = null },
            onPick = { id ->
                RecipeRepository.addToPlan(selectedDay, slot, id)
                pickerSlot = null
            }
        )
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    inMonth: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    hasPlans: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.padding(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) scheme.primary else Color.Transparent)
                .then(if (isToday && !isSelected) Modifier.border(BorderStroke(1.5.dp, scheme.primary), CircleShape) else Modifier)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${date.dayOfMonth}",
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    isSelected -> scheme.onPrimary
                    inMonth -> scheme.onSurface
                    else -> scheme.onSurfaceVariant.copy(alpha = 0.4f)
                }
            )
        }
        Box(
            Modifier.padding(top = 2.dp).size(5.dp).clip(CircleShape)
                .background(if (hasPlans) scheme.primary else Color.Transparent)
        )
    }
}

/** Full-screen picker to add a dish to a meal slot. */
@Composable
fun DishPickerDialog(
    title: String,
    initialCategory: String?,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(initialCategory) }
    val results = remember(query, categoryId) { RecipeRepository.search(query, categoryId, null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column {
                Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Close") }
                    Text(title, style = MaterialTheme.typography.titleLarge)
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text(tr("Search a dish", "ڈش تلاش کریں")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
                    singleLine = true, shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
                )
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Pill(tr("All", "سب"), categoryId == null, { categoryId = null }, icon = Icons.Rounded.Apps) }
                    items(RecipeRepository.categories, key = { it.id }) { c ->
                        Pill(c.name, categoryId == c.id, { categoryId = c.id }, icon = categoryIcon(c.id))
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.id }) { r ->
                        DishRow(r, onClick = { onPick(r.id) }, trailing = {
                            Icon(Icons.Rounded.AddCircle, "Add", tint = MaterialTheme.colorScheme.primary)
                        })
                    }
                }
            }
        }
    }
}
