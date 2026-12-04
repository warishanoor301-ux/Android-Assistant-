package com.worldrecipes.box.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.worldrecipes.box.R
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Country
import com.worldrecipes.box.data.model.FoodCategory
import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.data.remote.Network

// ---------------------------------------------------------------- icons (graphics, no emoji)

fun categoryIcon(id: String): ImageVector = when (id) {
    "breakfast" -> Icons.Rounded.FreeBreakfast
    "lunch" -> Icons.Rounded.LunchDining
    "dinner" -> Icons.Rounded.DinnerDining
    "healthy" -> Icons.Rounded.Spa
    "fastfood" -> Icons.Rounded.Fastfood
    "sweets" -> Icons.Rounded.Cake
    "icecream" -> Icons.Rounded.Icecream
    "lazy" -> Icons.Rounded.Weekend
    "street" -> Icons.Rounded.Storefront
    "bbq" -> Icons.Rounded.OutdoorGrill
    "beverages" -> Icons.Rounded.LocalCafe
    else -> Icons.Rounded.RamenDining
}

// ---------------------------------------------------------------- photos

@Composable
fun PhotoBox(url: String?, description: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Rounded.Restaurant, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            modifier = Modifier.size(28.dp)
        )
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

/** REAL photo of the dish (Wikipedia / TheMealDB), resolved lazily and cached. */
@Composable
fun DishImage(recipe: Recipe, modifier: Modifier = Modifier, width: Int = 500) {
    val url by produceState<String?>(initialValue = null, recipe.id, width) {
        value = RecipeRepository.dishImage(recipe, width)
    }
    PhotoBox(url, recipe.name, modifier)
}

@Composable
fun WikiPhoto(title: String, description: String, modifier: Modifier = Modifier, width: Int = 500) {
    val url by produceState<String?>(initialValue = null, title, width) {
        value = RecipeRepository.wikiImage(title, width)
    }
    PhotoBox(url, description, modifier)
}

@Composable
fun FlagImage(iso: String, modifier: Modifier = Modifier, height: Dp = 14.dp) {
    AsyncImage(
        model = Network.flagUrl(iso),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .height(height)
            .width(height * 1.45f)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

@Composable
fun MascotAvatar(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(com.worldrecipes.box.ui.theme.Cream),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.mascot),
            contentDescription = "Chef Zaiqa",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ---------------------------------------------------------------- small building blocks

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(action, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun Pill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) scheme.primary else scheme.surface,
        contentColor = if (selected) scheme.onPrimary else scheme.onSurface,
        border = if (selected) null else BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading(); Spacer(Modifier.width(6.dp))
            } else if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
fun MetaRow(recipe: Recipe, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Timer, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(3.dp))
        Text(formatTime(recipe.cookingTimeMinutes), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Icon(Icons.Rounded.SignalCellularAlt, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(3.dp))
        Text(recipe.difficulty.label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CountryLabel(countryId: String, modifier: Modifier = Modifier) {
    val c = RecipeRepository.country(countryId) ?: return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        FlagImage(c.iso, height = 11.dp)
        Spacer(Modifier.width(6.dp))
        Text(c.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1)
    }
}

fun formatTime(min: Int): String = when {
    min >= 1440 -> "${min / 1440} day"
    min >= 60 && min % 60 == 0 -> "${min / 60} h"
    min >= 60 -> "${min / 60} h ${min % 60} m"
    else -> "$min min"
}

@Composable
fun BookmarkButton(saved: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = com.worldrecipes.box.ui.theme.Cream.copy(alpha = 0.95f),
        modifier = modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = if (saved) "Remove from saved" else "Save",
                tint = com.worldrecipes.box.ui.theme.Terracotta,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

// ---------------------------------------------------------------- cards

/** Vertical card used in horizontal rows and grids. Shows the dish country. */
@Composable
fun DishCard(
    recipe: Recipe,
    saved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier.width(168.dp)
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box {
            DishImage(recipe, Modifier.fillMaxWidth().height(124.dp))
            BookmarkButton(saved, onToggleSave, Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            CountryLabel(recipe.countryId)
            Spacer(Modifier.height(6.dp))
            MetaRow(recipe)
        }
    }
}

/** Horizontal list row (search results, saved, planner picker). */
@Composable
fun DishRow(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            DishImage(recipe, Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)), width = 330)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(recipe.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                CountryLabel(recipe.countryId)
                Spacer(Modifier.height(5.dp))
                MetaRow(recipe)
            }
            if (trailing != null) trailing()
        }
    }
}

/** Country card with a REAL photo of its signature dish. */
@Composable
fun CountryCard(country: Country, dishCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.width(150.dp).height(196.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Box(Modifier.fillMaxSize()) {
            WikiPhoto(country.signatureWiki, country.signatureDish, Modifier.fillMaxSize())
            // Solid scrim (no gradient) for readable text
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FlagImage(country.iso, height = 13.dp)
                    Spacer(Modifier.width(7.dp))
                    Text(country.name, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
                Text("$dishCount dishes", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun CategoryTile(category: FoodCategory, count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(category.id), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(category.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text("$count dishes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MascotAvatar(120.dp)
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun StatBox(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
