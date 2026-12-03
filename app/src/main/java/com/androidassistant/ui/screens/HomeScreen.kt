package com.androidassistant.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidassistant.commands.CommandViewModel
import com.androidassistant.commands.DeviceCommand
import com.androidassistant.commands.ResultKind
import com.androidassistant.commands.classifyDeviceCommand
import com.androidassistant.ui.components.*
import com.androidassistant.ui.theme.*
import com.androidassistant.voice.RecognitionPhase
import com.androidassistant.voice.VoiceViewModel
import java.util.Locale

@Composable
fun HomeScreen(voice: VoiceViewModel, commands: CommandViewModel, onDeviceOnly: Boolean, onSettings: () -> Unit, onChat: () -> Unit, onHistory: () -> Unit, onProfile: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val state by voice.uiState.collectAsStateWithLifecycle()
    val command by commands.uiState.collectAsStateWithLifecycle()
    var showExplanation by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    var confirmation by remember { mutableStateOf<String?>(null) }
    var processedSequence by remember { mutableLongStateOf(state.resultSequence) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted && lifecycle.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) voice.startListening(onDeviceOnly)
        else if (!granted) voice.permissionDenied()
    }
    DisposableEffect(lifecycle, voice) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) voice.stopForBackground() }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer); voice.stopForBackground() }
    }
    LaunchedEffect(state.resultSequence) {
        if (state.resultSequence > processedSequence) {
            processedSequence = state.resultSequence
            if (state.isFinal && state.transcript.isNotBlank()) {
                commands.setInput(state.transcript)
                when (val action = classifyDeviceCommand(state.transcript)) {
                    is DeviceCommand.SetAlarm -> confirmation = "Request an alarm at ${String.format(Locale.ROOT, "%02d:%02d", action.hour, action.minute)}?"
                    is DeviceCommand.SetTimer -> confirmation = "Request a timer for ${action.seconds} seconds?"
                    else -> {
                        commands.execute()
                        val result = commands.uiState.value.result
                        if (result != null && result.kind != ResultKind.DEVICE_ACTION) voice.speakText(result.response)
                    }
                }
            }
        }
    }
    if (showExplanation) AlertDialog(onDismissRequest = { showExplanation = false }, title = { Text("Use microphone?") }, text = { Text("For voice commands. Your device speech service may use the internet.") }, confirmButton = { TextButton(onClick = { showExplanation = false; launcher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Continue") } }, dismissButton = { TextButton(onClick = { showExplanation = false }) { Text("Not now") } })
    confirmation?.let { text -> AlertDialog(onDismissRequest = { confirmation = null }, title = { Text("Confirm") }, text = { Text("$text The clock app may set it immediately.") }, confirmButton = { TextButton(onClick = { confirmation = null; commands.execute() }) { Text("Continue") } }, dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancel") } }) }
    val active = state.phase != RecognitionPhase.IDLE
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Android Assistant", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
            }
            Spacer(Modifier.height(18.dp))
            Surface(shape = RoundedCornerShape(28.dp), border = BorderStroke(1.dp, Outline), color = Surface) {
                Column(Modifier.fillMaxWidth().background(HeroBrush).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AssistantOrb(Modifier.size(200.dp), active = state.phase == RecognitionPhase.LISTENING || state.speaking)
                    Text(if (state.phase == RecognitionPhase.LISTENING) "Listening…" else if (state.phase == RecognitionPhase.PROCESSING) "Processing…" else if (state.phase == RecognitionPhase.STARTING) "Starting…" else if (state.speaking) "Speaking…" else "How can I help you?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (state.transcript.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(state.transcript, color = Muted, textAlign = TextAlign.Center) }
                    Spacer(Modifier.height(16.dp))
                    PrimaryAction(if (active) "Cancel listening" else "Talk to Assistant", onClick = {
                        if (active) voice.cancelListening()
                        else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) { denied = false; voice.startListening(onDeviceOnly) }
                        else showExplanation = true
                    }, modifier = Modifier.fillMaxWidth())
                    if (state.speaking) TextButton(onClick = voice::stopSpeaking) { Text("Stop speaking") }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (denied) TextButton(onClick = { context.startActivity(Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))) }) { Text("Open app settings") }
            if (!active && state.message != "Tap Start listening when you are ready.") Text(state.message, color = Muted, style = MaterialTheme.typography.bodySmall)
            command.result?.let { result ->
                Spacer(Modifier.height(14.dp)); GlassCard(Modifier.fillMaxWidth()) {
                    Text("Assistant", color = Accent, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp)); Text(result.response, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            BottomPill("Home", onHome = {}, onChat = onChat, onHistory = onHistory, onProfile = onProfile)
        }
    }
}
