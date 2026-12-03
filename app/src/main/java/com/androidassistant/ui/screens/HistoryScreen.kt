package com.androidassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidassistant.history.HistoryViewModel
import com.androidassistant.ui.components.GlassCard
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(viewModel: HistoryViewModel, onBack: () -> Unit) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showClear by remember { mutableStateOf(false) }
    val visible = entries.filter { it.command.contains(query, true) || it.response.contains(query, true) }
    if (showClear) AlertDialog(onDismissRequest = { showClear = false }, title = { Text("Clear history?") }, text = { Text("This deletes all saved commands on this device.") }, confirmButton = { TextButton(onClick = { viewModel.clear(); showClear = false }) { Text("Delete") } }, dismissButton = { TextButton(onClick = { showClear = false }) { Text("Cancel") } })
    LazyColumn(Modifier.fillMaxSize().background(Background).safeDrawingPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        } }
        item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Save history"); Text("Off by default · stored locally", color = Muted, style = MaterialTheme.typography.bodySmall) }
            Switch(checked = enabled, onCheckedChange = viewModel::enable)
        } }
        item { OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search history") }, singleLine = true, shape = RoundedCornerShape(20.dp)) }
        if (visible.isEmpty()) item { GlassCard(Modifier.fillMaxWidth()) { Text(if (!enabled && entries.isEmpty()) "History is off." else "No commands found.") } }
        items(visible, key = { it.id }) { entry ->
            GlassCard(Modifier.fillMaxWidth()) {
                Text(entry.command, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(entry.response, style = MaterialTheme.typography.bodyMedium)
                Text("${entry.category.replace('_', ' ')} · ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.timestamp))}", color = Muted, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { viewModel.delete(entry.id) }) { Text("Delete") }
            }
        }
        if (entries.isNotEmpty()) item { OutlinedButton(onClick = { showClear = true }, modifier = Modifier.fillMaxWidth()) { Text("Clear history") } }
    }
}
