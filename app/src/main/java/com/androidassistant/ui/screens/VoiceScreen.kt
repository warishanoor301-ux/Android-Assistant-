package com.androidassistant.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidassistant.commands.CommandViewModel
import com.androidassistant.commands.ResultKind
import com.androidassistant.ui.theme.Accent
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import com.androidassistant.ui.theme.Outline
import com.androidassistant.ui.theme.Surface
import com.androidassistant.voice.RecognitionPhase
import com.androidassistant.voice.VoiceViewModel

@Composable
fun VoiceScreen(viewModel: VoiceViewModel, onBack: () -> Unit, onAskGemini: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val commandViewModel: CommandViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val command by commandViewModel.uiState.collectAsStateWithLifecycle()
    var showExplanation by remember { mutableStateOf(false) }
    var showSettingsLink by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        showSettingsLink = !granted
        if (granted) viewModel.permissionGranted() else viewModel.permissionDenied()
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.stopForBackground()
        }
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
            text = { Text("Android Assistant uses the microphone only when you start a voice session. Your device's speech recognition service processes the audio and may send it over the internet. The app does not save audio. You can cancel or revoke access in system settings.") },
            confirmButton = {
                TextButton(onClick = {
                    showExplanation = false
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { showExplanation = false }) { Text("Not now") } },
        )
    }

    val active = state.phase != RecognitionPhase.IDLE
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.width(8.dp))
            Text("Voice", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(32.dp))
        Text(if (active) "VOICE SESSION ACTIVE" else "MANUAL VOICE", color = Accent, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(12.dp))
        Text(state.message, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Text("One session at a time. The device speech service may send audio online. No wake word or background listening yet.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(28.dp))
        if (active) {
            OutlinedButton(onClick = viewModel::cancelListening, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Outline)) {
                Text("Cancel listening")
            }
        } else {
            Button(onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    showSettingsLink = false
                    viewModel.startListening()
                } else {
                    showExplanation = true
                }
            }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                Text("Start listening")
            }
        }
        if (showSettingsLink) {
            TextButton(onClick = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                context.startActivity(intent)
            }) { Text("Open app settings") }
        }
        Spacer(Modifier.height(28.dp))
        Text("TRANSCRIPT", color = Muted, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(12.dp))
        Surface(color = Surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                if (state.transcript.isBlank()) "Your words will appear here." else state.transcript,
                modifier = Modifier.padding(20.dp),
                color = if (state.transcript.isBlank()) Muted else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (state.transcript.isNotBlank() && !state.isFinal) {
            Spacer(Modifier.height(8.dp))
            Text("Not a final transcript", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        if (state.speaking) {
            OutlinedButton(onClick = viewModel::stopSpeaking, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Stop speaking") }
        } else {
            OutlinedButton(onClick = viewModel::speakTranscript, enabled = state.isFinal && state.ttsReady && !active, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Read transcript aloud") }
        }
        if (state.transcript.isNotBlank() && !active) {
            TextButton(onClick = viewModel::clearTranscript, modifier = Modifier.fillMaxWidth()) { Text("Clear transcript") }
        }
        if (!state.ttsReady) {
            Text("Speech output may be initializing or unavailable for your device language.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(28.dp))
        Text("LOCAL COMMANDS", color = Muted, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(8.dp))
        Text("Try “what time is it”, “battery level”, “open Wi-Fi settings”, “open dialer”, “open app YouTube”, or “media volume up”. Typed commands work offline; recognition may need internet.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        if (state.isFinal && !active) {
            OutlinedButton(onClick = { commandViewModel.setInput(state.transcript) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text("Use transcript as command")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { onAskGemini(state.transcript) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text("Ask Gemini about transcript")
            }
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = command.input,
            onValueChange = commandViewModel::setInput,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Type a command") },
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = commandViewModel::execute, enabled = !active && command.input.isNotBlank(), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Run locally")
        }
        command.result?.let { result ->
            Spacer(Modifier.height(20.dp))
            val label = when (result.kind) {
                ResultKind.LOCAL_RESULT -> "LOCAL RESULT"
                ResultKind.DEVICE_ACTION -> "DEVICE ACTION"
                ResultKind.CLARIFICATION -> "CLARIFICATION"
                ResultKind.UNSUPPORTED -> "NOT SUPPORTED"
                ResultKind.UNAVAILABLE -> "UNAVAILABLE"
            }
            Text(label, color = Accent, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Surface(color = Surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(result.response, modifier = Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(8.dp))
            if (state.speaking) {
                OutlinedButton(onClick = viewModel::stopSpeaking, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Stop speaking") }
            } else {
                OutlinedButton(onClick = { viewModel.speakText(result.response) }, enabled = state.ttsReady && !active, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Read response aloud") }
            }
        }
        if (command.input.isNotEmpty() || command.result != null) {
            TextButton(onClick = { viewModel.stopSpeaking(); commandViewModel.clear() }, modifier = Modifier.fillMaxWidth()) { Text("Clear command and response") }
        }
        Spacer(Modifier.height(16.dp))
        Text("Only listed local actions are supported. Wi-Fi and Bluetooth changes are made in system settings.", color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(24.dp))
    }
}
