package com.androidassistant.ui.screens

import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.androidassistant.floating.FloatingAssistantService
import com.androidassistant.ui.components.GlassCard
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted

@Composable
fun SettingsScreen(onBack: () -> Unit, onShowOnboarding: () -> Unit, onPrivacy: () -> Unit, onApps: () -> Unit, onDeviceOnly: Boolean, setDeviceOnly: (Boolean) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var explainOverlay by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var explainNotification by remember { mutableStateOf(false) }
    fun startOverlay() {
        try {
            ContextCompat.startForegroundService(context, Intent(context, FloatingAssistantService::class.java))
            message = "Floating shortcut requested."
        } catch (_: RuntimeException) { message = "Could not start the floating shortcut." }
    }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (lifecycle.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) startOverlay()
    }
    if (explainNotification) AlertDialog(onDismissRequest = { explainNotification = false }, title = { Text("Show a notification?") }, text = { Text("The notification offers a way to open or stop the floating shortcut.") }, confirmButton = { TextButton(onClick = { explainNotification = false; notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Continue") } }, dismissButton = { TextButton(onClick = { explainNotification = false; startOverlay() }) { Text("Not now") } })
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) overlayAllowed = Settings.canDrawOverlays(context) }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    if (explainOverlay) AlertDialog(onDismissRequest = { explainOverlay = false }, title = { Text("Display over apps?") }, text = { Text("A small shortcut appears above other apps. It does not listen for a wake word.") }, confirmButton = { TextButton(onClick = {
        explainOverlay = false
        try { context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))) }
        catch (_: RuntimeException) { message = "Overlay settings are unavailable on this device." }
    }) { Text("Open settings") } }, dismissButton = { TextButton(onClick = { explainOverlay = false }) { Text("Not now") } })
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("On-device voice"); Text("Android 12+ when supported", color = Muted, style = MaterialTheme.typography.bodySmall) }
                Switch(checked = onDeviceOnly, onCheckedChange = setDeviceOnly)
            }
            if (!onDeviceOnly) Text("The device speech service may use internet.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) { Text("Permissions & privacy") }
        OutlinedButton(onClick = onApps, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) { Text("Phone control & apps") }
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Floating shortcut", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("Manual only · wake word unavailable", color = Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {
                if (!overlayAllowed) explainOverlay = true
                else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) explainNotification = true
                else startOverlay()
            }, modifier = Modifier.fillMaxWidth()) { Text(if (overlayAllowed) "Show floating shortcut" else "Allow floating shortcut") }
            TextButton(onClick = { context.stopService(Intent(context, FloatingAssistantService::class.java)); message = "Floating shortcut stopped." }) { Text("Stop floating shortcut") }
            if (message.isNotBlank()) Text(message, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onShowOnboarding, modifier = Modifier.fillMaxWidth()) { Text("Show introduction") }
        Spacer(Modifier.height(24.dp))
    }
}
