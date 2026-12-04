package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.AppSettings
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.MascotAvatar
import com.worldrecipes.box.ui.components.Pill
import com.worldrecipes.box.ui.components.StatBox
import com.worldrecipes.box.ui.theme.Cream
import com.worldrecipes.box.ui.theme.tr

@Composable
fun ProfileScreen() {
    val dark by AppSettings.dark.collectAsState()
    val language by AppSettings.language.collectAsState()
    val saved by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())
    val planned by remember { RecipeRepository.plannedCount() }.collectAsState(initial = 0)
    val recent by remember { RecipeRepository.recent() }.collectAsState(initial = emptyList())

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
        item {
            Text(tr("Profile", "پروفائل"), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 18.dp, bottom = 14.dp))
        }

        // ---------- mascot card ----------
        item {
            Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    MascotAvatar(84.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Hi, I'm Chef Zaiqa", "سلام، میں شیف ذائقہ ہوں"), color = Cream, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr("Your cooking buddy. Save dishes, plan your week and cook the world with me.",
                                "آپ کا کچن دوست۔ ڈشز محفوظ کریں، ہفتے کا پلان بنائیں اور دنیا کے کھانے پکائیں۔"),
                            color = Cream.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // ---------- stats ----------
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(Icons.Rounded.Bookmark, "${saved.size}", tr("Saved", "محفوظ"), Modifier.weight(1f))
                StatBox(Icons.Rounded.CalendarMonth, "$planned", tr("Planned", "پلان"), Modifier.weight(1f))
                StatBox(Icons.Rounded.History, "${recent.size}", tr("Viewed", "دیکھی"), Modifier.weight(1f))
            }
        }

        // ---------- theme section ----------
        item {
            SettingsCard(Icons.Rounded.Palette, tr("Theme", "تھیم")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Dark mode", "ڈارک موڈ"), style = MaterialTheme.typography.titleSmall)
                        Text(tr("Easy on the eyes at night", "رات کو آنکھوں کے لیے آرام دہ"), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = dark, onCheckedChange = { AppSettings.setDark(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // ---------- language ----------
        item {
            Spacer(Modifier.height(12.dp))
            SettingsCard(Icons.Rounded.Translate, tr("Language", "زبان")) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pill("English", language == "en", { AppSettings.setLanguage("en") })
                    Pill("اردو", language == "ur", { AppSettings.setLanguage("ur") })
                }
                Spacer(Modifier.height(6.dp))
                Text(tr("Menus and headings switch language. Dish names stay in English.",
                    "مینو اور عنوانات بدل جاتے ہیں، ڈشز کے نام انگریزی میں رہتے ہیں۔"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // ---------- about ----------
        item {
            Spacer(Modifier.height(12.dp))
            SettingsCard(Icons.Rounded.Info, tr("About", "ایپ کے بارے میں")) {
                Text("World Recipes 2.0", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${RecipeRepository.all.size} dishes from ${RecipeRepository.countries.size} countries.\n" +
                        "Photos and descriptions: Wikipedia. Recipes: TheMealDB (where available). Flags: flagcdn.com.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
