package com.androidassistant.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import com.androidassistant.ui.components.AssistantOrb
import com.androidassistant.ui.components.GlassCard
import com.androidassistant.ui.components.PrimaryAction
import com.androidassistant.ui.components.SectionLabel
import com.androidassistant.ui.components.StatusChip
import com.androidassistant.ui.theme.Accent
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import com.androidassistant.ui.theme.Outline
import com.androidassistant.ui.theme.Surface
import com.androidassistant.voice.RecognitionPhase
import com.androidassistant.voice.VoiceViewModel
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VoiceScreen(viewModel: VoiceViewModel, onBack: () -> Unit, initialCommand: String = "", onCommandConsumed: () -> Unit = {}) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val commandViewModel: CommandViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val command by commandViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val bringIntoView = remember { BringIntoViewRequester() }
    var showExplanation by remember { mutableStateOf(false) }
    var showSettingsLink by remember { mutableStateOf(false) }
    var confirmation by remember { mutableStateOf<String?>(null) }
    var onDeviceOnly by remember { mutableStateOf(true) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        showSettingsLink = !granted
        if (granted) viewModel.permissionGranted() else viewModel.permissionDenied()
    }
    LaunchedEffect(initialCommand) {
        if (initialCommand.isNotEmpty()) {
            commandViewModel.setInput(initialCommand)
            bringIntoView.bringIntoView()
            onCommandConsumed()
        }
    }
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) viewModel.stopForBackground() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopForBackground()
        }
    }
    if (showExplanation) {
        AlertDialog(
            onDismissRequest = { showExplanation = false },
            title = { Text("Use your microphone?") },
            text = { Text("Android Assistant uses the microphone only when you start a voice session. When on-device mode is off, your device's speech service may send audio over the internet. The app does not save audio. You can cancel or revoke access in system settings.") },
            confirmButton = { TextButton(onClick = { showExplanation = false; permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = { showExplanation = false }) { Text("Not now") } },
        )
    }
    confirmation?.let { description ->
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = { Text("Confirm clock request") },
            text = { Text("$description The clock app may set or start it immediately. Continue?") },
            confirmButton = { TextButton(onClick = { confirmation = null; commandViewModel.execute() }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancel") } },
        )
    }
    val active = state.phase != RecognitionPhase.IDLE
    val status = when {
        state.speaking -> "Speaking"
        state.phase == RecognitionPhase.STARTING -> "Starting"
        state.phase == RecognitionPhase.LISTENING -> "Listening"
        state.phase == RecognitionPhase.PROCESSING -> "Processing"
        else -> "Ready"
    }
    val startOrStop = {
        if (active) viewModel.cancelListening()
        else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            showSettingsLink = false
            viewModel.startListening(onDeviceOnly)
        } else showExplanation = true
    }
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Voice", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            StatusChip(status)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AssistantOrb(Modifier.size(250.dp), active = state.phase == RecognitionPhase.LISTENING || state.speaking)
        }
        Text(
            if (state.transcript.isNotBlank()) state.transcript else if (active) "Speak now" else "Ready when you are",
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(8.dp))
        Text(state.message, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Muted, style = MaterialTheme.typography.bodyMedium)
        if (state.transcript.isNotBlank() && !state.isFinal) {
            Spacer(Modifier.height(4.dp))
            Text("Not a final transcript", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { scope.launch { bringIntoView.bringIntoView(); focusRequester.requestFocus() } }, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Default.Keyboard, contentDescription = "Type a command")
            }
            Spacer(Modifier.width(24.dp))
            FilledIconButton(onClick = startOrStop, modifier = Modifier.size(76.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Accent, contentColor = Color(0xFF00332D))) {
                Icon(if (active) Icons.Default.Stop else Icons.Default.Mic, contentDescription = if (active) "Cancel listening" else "Start listening", modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.width(24.dp))
            FilledTonalIconButton(onClick = { if (state.speaking) viewModel.stopSpeaking() else if (active) viewModel.cancelListening() else viewModel.clearTranscript() }, enabled = active || state.speaking || state.transcript.isNotBlank(), modifier = Modifier.size(52.dp)) {
                Icon(Icons.Default.Close, contentDescription = if (state.speaking) "Stop speaking" else if (active) "Cancel listening" else "Clear transcript")
            }
        }
        if (showSettingsLink) {
            TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Open app settings") }
        }
        Spacer(Modifier.height(16.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = onDeviceOnly, onCheckedChange = { onDeviceOnly = it }, enabled = !active)
                Column {
                    Text("On-device recognition only", style = MaterialTheme.typography.titleSmall)
                    Text("Requires a supported Android 12+ service and language.", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("If disabled, your device's speech service may send audio online. No wake word or background listening yet.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        if (state.isFinal && !active) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { commandViewModel.setInput(state.transcript); scope.launch { bringIntoView.bringIntoView() } }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(24.dp)) { Text("Use transcript as command") }
            OutlinedButton(onClick = viewModel::speakTranscript, enabled = state.ttsReady && !state.speaking, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(24.dp)) { Text("Read transcript aloud") }
        }
        if (!state.ttsReady) {
            Text("Speech output may be initializing or unavailable for your device language.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(30.dp))
        SectionLabel("LOCAL COMMANDS")
        Spacer(Modifier.height(8.dp))
        Text("Try “set alarm for 7:30 am”, “call 03001234567”, or “open YouTube”.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = command.input,
            onValueChange = commandViewModel::setInput,
            modifier = Modifier.fillMaxWidth().bringIntoViewRequester(bringIntoView).focusRequester(focusRequester),
            label = { Text("Type a command") },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            when (val action = classifyDeviceCommand(command.input)) {
                is DeviceCommand.SetAlarm -> confirmation = "Request an alarm at ${String.format(Locale.ROOT, "%02d:%02d", action.hour, action.minute)}."
                is DeviceCommand.SetTimer -> confirmation = "Request a timer for ${action.seconds} seconds."
                else -> commandViewModel.execute()
            }
        }, enabled = !active && command.input.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = CircleShape) { Text("Run locally") }
        command.result?.let { result ->
            Spacer(Modifier.height(20.dp))
            Text("YOUR COMMAND", color = Muted, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            GlassCard(Modifier.fillMaxWidth()) { Text(command.input, style = MaterialTheme.typography.bodyLarge) }
            Spacer(Modifier.height(16.dp))
            val label = when (result.kind) {
                ResultKind.LOCAL_RESULT -> "ASSISTANT · LOCAL RESULT"
                ResultKind.DEVICE_ACTION -> "ASSISTANT · DEVICE ACTION"
                ResultKind.CLARIFICATION -> "ASSISTANT · CLARIFICATION"
                ResultKind.UNSUPPORTED -> "ASSISTANT · NOT SUPPORTED"
                ResultKind.UNAVAILABLE -> "ASSISTANT · UNAVAILABLE"
            }
            Text(label, color = Accent, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            GlassCard(Modifier.fillMaxWidth()) { Text(result.response, style = MaterialTheme.typography.bodyLarge) }
            Spacer(Modifier.height(8.dp))
            if (state.speaking) {
                OutlinedButton(onClick = viewModel::stopSpeaking, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Outline)) { Text("Stop speaking") }
            } else {
                OutlinedButton(onClick = { viewModel.speakText(result.response) }, enabled = state.ttsReady && !active, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Text("Read response aloud") }
            }
        }
        if (command.input.isNotEmpty() || command.result != null) {
            TextButton(onClick = { viewModel.stopSpeaking(); commandViewModel.clear() }, modifier = Modifier.fillMaxWidth()) { Text("Clear command and response") }
        }
        Spacer(Modifier.height(16.dp))
        Text("Calls and messages require your action in another app. Alarms and timers are handled by your clock app. Protected settings are changed in system settings.", color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(24.dp))
    }
}
