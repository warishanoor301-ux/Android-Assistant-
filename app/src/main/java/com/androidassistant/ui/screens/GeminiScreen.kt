package com.androidassistant.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidassistant.ai.GeminiViewModel
import com.androidassistant.ui.theme.Accent
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import com.androidassistant.ui.theme.Surface
import com.androidassistant.voice.VoiceViewModel

@Composable
fun GeminiScreen(viewModel: GeminiViewModel, voice: VoiceViewModel, initialPrompt: String, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by voice.uiState.collectAsStateWithLifecycle()
    var showConsent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (initialPrompt.isNotBlank()) viewModel.setPrompt(initialPrompt) }
    DisposableEffect(Unit) {
        onDispose { viewModel.clearSession(); voice.stopForBackground() }
    }
    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text("Send to Google?") },
            text = { Text("Your prompt and up to four previous exchanges will be sent to Google's Gemini API with your key. Google may use free-tier content to improve its products. Do not send sensitive information. Check Google's terms, quota and billing first.") },
            confirmButton = { TextButton(onClick = { showConsent = false; viewModel.sendAfterConsent() }) { Text("Send") } },
            dismissButton = { TextButton(onClick = { showConsent = false }) { Text("Cancel") } },
        )
    }
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.width(8.dp))
            Text("Gemini conversation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(16.dp))
        Text("Online · optional", color = Accent, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(8.dp))
        Text("Your key and conversation stay in app memory only and are cleared when you leave this screen, including on rotation. An app-side key is less secure than a server.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = state.key, onValueChange = viewModel::setKey, enabled = !state.loading, modifier = Modifier.fillMaxWidth(), label = { Text("Gemini API key") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(Modifier.height(8.dp))
        Text("Uses gemini-3.5-flash-lite. Free-tier access, quota and billing depend on your Google project and region.", color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))
        state.turns.forEach { turn ->
            Text(if (turn.role == "user") "YOU" else "GEMINI · AI-GENERATED", color = Accent, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Surface(color = Surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Text(turn.text, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
            if (turn.role == "model") {
                if (voiceState.speaking) {
                    TextButton(onClick = voice::stopSpeaking) { Text("Stop speaking") }
                } else {
                    TextButton(onClick = { voice.speakText(turn.text.take((TextToSpeech.getMaxSpeechInputLength() - 1).coerceAtLeast(1))) }, enabled = voiceState.ttsReady) { Text("Read response aloud") }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        OutlinedTextField(value = state.prompt, onValueChange = viewModel::setPrompt, enabled = !state.loading, modifier = Modifier.fillMaxWidth(), label = { Text("Your question") }, minLines = 2, maxLines = 6)
        Spacer(Modifier.height(12.dp))
        if (state.loading) {
            OutlinedButton(onClick = viewModel::cancelRequest, modifier = Modifier.fillMaxWidth()) { Text("Cancel request") }
        } else {
            Button(onClick = { showConsent = true }, enabled = state.key.isNotBlank() && state.prompt.isNotBlank(), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Review & send") }
        }
        if (state.error.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
        TextButton(onClick = { voice.stopSpeaking(); viewModel.clearSession() }, modifier = Modifier.fillMaxWidth()) { Text("Clear key & conversation") }
        Text("Answers can be incorrect or out of date. Gemini cannot control your phone from this chat. Long answers may be shortened when read aloud.", color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(24.dp))
    }
}
