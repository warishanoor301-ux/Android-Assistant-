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
import com.androidassistant.device.DeviceViewModel
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted

@Composable
fun DeviceScreen(viewModel: DeviceViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val visibleApps = remember(state.apps, state.query) { state.apps.filter { it.label.contains(state.query.trim(), ignoreCase = true) } }
    LazyColumn(Modifier.fillMaxSize().background(Background).safeDrawingPadding(), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Spacer(Modifier.width(8.dp))
                Text("Phone & apps", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
        }
        item { Text("Open system screens to make changes yourself. Calls and messages are confirmed in your phone apps.", color = Muted, style = MaterialTheme.typography.bodyMedium) }
        item { OutlinedButton(onClick = viewModel::openSettings, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("System settings") } }
        item { OutlinedButton(onClick = viewModel::openWifi, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Wi-Fi settings") } }
        item { OutlinedButton(onClick = viewModel::openBluetooth, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Bluetooth settings") } }
        item { OutlinedButton(onClick = viewModel::openDialer, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Open dialer") } }
        item { OutlinedButton(onClick = viewModel::openMessages, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Compose message") } }
        item { OutlinedButton(onClick = viewModel::openAlarm, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Open alarm setup") } }
        item { OutlinedButton(onClick = viewModel::openTimer, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Open timer setup") } }
        item { OutlinedButton(onClick = viewModel::openAirplane, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Airplane mode settings") } }
        item { OutlinedButton(onClick = viewModel::openDisplay, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Display & brightness settings") } }
        item { OutlinedButton(onClick = viewModel::openSound, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Sound settings") } }
        item { OutlinedButton(onClick = viewModel::openLocation, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Location settings") } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = viewModel::flashlightOn, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp)) { Text("Flashlight on") }
            OutlinedButton(onClick = viewModel::flashlightOff, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp)) { Text("Flashlight off") }
        } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = viewModel::volumeDown, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp)) { Text("Media −") }
            OutlinedButton(onClick = viewModel::volumeUp, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp)) { Text("Media +") }
        } }
        if (state.message.isNotBlank()) item { Text(state.message, color = Muted, style = MaterialTheme.typography.bodyMedium) }
        item { Spacer(Modifier.height(12.dp)); Text("LAUNCHABLE APPS", style = MaterialTheme.typography.labelMedium) }
        item { Text("Android may limit which apps are visible. Tap an app to open it.", color = Muted, style = MaterialTheme.typography.bodySmall) }
        item { OutlinedTextField(value = state.query, onValueChange = viewModel::search, modifier = Modifier.fillMaxWidth(), label = { Text("Search apps") }, singleLine = true) }
        item { TextButton(onClick = viewModel::refresh) { Text("Refresh apps") } }
        if (visibleApps.isEmpty()) item { Text("No matching launchable apps.", color = Muted) }
        items(visibleApps, key = { it.packageName + "/" + it.activityName }) { app ->
            OutlinedButton(onClick = { viewModel.openApp(app) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Text(app.label)
                    Text(app.packageName, color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
