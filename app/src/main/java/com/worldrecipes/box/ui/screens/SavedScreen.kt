package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.tr

@Composable
fun SavedScreen(onOpenRecipe: (String) -> Unit) {
    val saved by remember { RecipeRepository.savedRecipes() }.collectAsState(initial = emptyList())

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(Modifier.padding(top = 18.dp, bottom = 6.dp)) {
                Text(tr("Saved recipes", "محفوظ ترکیبیں"), style = MaterialTheme.typography.headlineMedium)
                Text("${saved.size} " + tr("saved", "محفوظ"), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (saved.isEmpty()) {
            item {
                EmptyState(
                    tr("Nothing saved yet", "ابھی کچھ محفوظ نہیں"),
                    tr("Tap the bookmark on any dish and it will appear here.", "کسی بھی ڈش پر بک مارک دبائیں، وہ یہاں آ جائے گی۔")
                )
            }
        } else {
            items(saved, key = { it.id }) { r ->
                DishRow(r, onClick = { onOpenRecipe(r.id) }, trailing = {
                    BookmarkButton(true, { RecipeRepository.toggleSave(r.id) })
                })
            }
        }
    }
}
