package com.androidassistant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidassistant.ui.theme.Accent
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import com.androidassistant.ui.theme.Outline
import com.androidassistant.ui.theme.Surface

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AssistantMark()
            Spacer(Modifier.height(24.dp))
            Text("Android Assistant", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Your Voice. Your Control.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun OnboardingScreen(onGetStarted: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(80.dp))
        AssistantMark()
        Spacer(Modifier.height(48.dp))
        Text("Your voice, your control.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text("A practical assistant for your Android phone, designed with privacy in mind.", color = Muted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(36.dp))
        InfoBlock("Built in phases", "Try manual voice, local utilities and supported device actions. Gemini is optional and needs your own key.")
        Spacer(Modifier.height(32.dp))
        Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Get started")
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun HomeScreen(onSettings: () -> Unit, onVoice: () -> Unit, onDevice: () -> Unit, onGemini: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("ANDROID ASSISTANT", color = Accent, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("Good to see you.", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Muted) }
        }
        Spacer(Modifier.height(64.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { AssistantMark() }
        Spacer(Modifier.height(24.dp))
        Text("Ready when you are", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Start a manual voice session", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onVoice, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Open voice") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onDevice, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Phone & apps") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onGemini, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Gemini conversation") }
        Spacer(Modifier.height(64.dp))
        Text("GETTING STARTED", color = Muted, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        InfoBlock("Your assistant", "Use local utilities, open supported phone screens, or choose an optional Gemini conversation.")
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onShowOnboarding: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.width(8.dp))
            Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(32.dp))
        Text("ABOUT", color = Muted, fontSize = 11.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        InfoBlock("Android Assistant", "Phase 4–5 preview · Version 0.4.0\nYour Voice. Your Control.")
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onShowOnboarding, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Outline)) {
            Text("Show introduction", color = Accent)
        }
        Spacer(Modifier.height(16.dp))
        Text("Microphone access is requested only for voice. Internet is used when you choose to send a Gemini request.", color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AssistantMark() {
    Box(
        modifier = Modifier.size(112.dp).clip(CircleShape).background(Surface),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Mic, contentDescription = null, tint = Accent, modifier = Modifier.size(42.dp))
    }
}

@Composable
private fun InfoBlock(title: String, description: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface).padding(20.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}
