package com.worldrecipes.box.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.ui.components.*
import com.worldrecipes.box.ui.theme.tr

@Composable
fun SearchScreen(
    initialCategory: String?,
    onBack: () -> Unit,
    onOpenRecipe: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf(initialCategory) }
    var countryId by rememberSaveable { mutableStateOf<String?>(null) }
    val savedIds by remember { RecipeRepository.savedIds() }.collectAsState(initial = emptySet())
    val results = remember(query, categoryId, countryId) { RecipeRepository.search(query, categoryId, countryId) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        if (initialCategory == null) runCatching { focus.requestFocus() }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(tr("Search dishes, countries, ingredients", "ڈش، ملک یا اجزاء تلاش کریں")) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Clear") }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.weight(1f).focusRequester(focus)
            )
        }

        // category filter
        Text(tr("Category", "کیٹیگری"), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 6.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Pill(tr("All", "سب"), categoryId == null, { categoryId = null }, icon = Icons.Rounded.Apps) }
            items(RecipeRepository.categories, key = { it.id }) { c ->
                Pill(c.name, categoryId == c.id, { categoryId = if (categoryId == c.id) null else c.id }, icon = categoryIcon(c.id))
            }
        }

        // country filter
        Text(tr("Country", "ملک"), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 6.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Pill(tr("All", "سب"), countryId == null, { countryId = null }, icon = Icons.Rounded.Public) }
            items(RecipeRepository.countries, key = { it.id }) { c ->
                Pill(c.name, countryId == c.id, { countryId = if (countryId == c.id) null else c.id },
                    leading = { FlagImage(c.iso, height = 12.dp) })
            }
        }

        Text(
            "${results.size} " + tr("dishes found", "ڈشز ملیں"),
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp)
        )

        if (results.isEmpty()) {
            EmptyState(tr("No dishes found", "کوئی ڈش نہیں ملی"), tr("Try another word or remove a filter.", "کوئی اور لفظ آزمائیں یا فلٹر ہٹائیں۔"))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { r ->
                    DishRow(r, onClick = { onOpenRecipe(r.id) }, trailing = {
                        BookmarkButton(r.id in savedIds, { RecipeRepository.toggleSave(r.id) })
                    })
                }
            }
        }
    }
}
