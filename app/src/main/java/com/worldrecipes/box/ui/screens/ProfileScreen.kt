package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.theme.*
import com.worldrecipes.box.viewmodel.SettingsViewModel

@Composable
fun ProfileScreen(settings: SettingsViewModel) {
    val themeColor by settings.themeColor.collectAsState()
    val dark by settings.dark.collectAsState()
    val language by settings.language.collectAsState()
    val savedCount by RecipeRepository.savedIds.collectAsState()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Header
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            AsyncImage(
                model = "https://source.unsplash.com/200x200/?chef,avatar",
                contentDescription = "Avatar",
                modifier = Modifier.size(64.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Food Lover", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("${savedCount.size} recipes saved", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Appearance / Theme section
        Card(Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Appearance / Theme", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))

                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dark Mode")
                    Switch(checked = dark, onCheckedChange = { settings.setDark(it) })
                }

                Spacer(Modifier.height(8.dp))
                Text("Theme Color", fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemeColor.values().forEach { tc ->
                        val color = when (tc) {
                            ThemeColor.TERRA -> Terracotta
                            ThemeColor.SAGE -> SageGreen
                            ThemeColor.OLIVE -> DeepOlive
                        }
                        val selected = themeColor == tc
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).clickable { settings.setTheme(tc) },
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            Surface(color = color, shape = CircleShape,
                                modifier = Modifier.size(if (selected) 38.dp else 30.dp),
                                border = if (selected) androidx.compose.foundation.BorderStroke(3.dp, Color.Black) else null) {}
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Language
        Card(Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Language", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { settings.setLanguage("en") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (language == "en") Terracotta else MaterialTheme.colorScheme.surface)) {
                        Text("English")
                    }
                    Button(onClick = { settings.setLanguage("ur") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (language == "ur") Terracotta else MaterialTheme.colorScheme.surface)) {
                        Text("اردو")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("About", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
                Text("World Recipes Box — cook the world with real photos, ingredients and healthy tips.")
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
