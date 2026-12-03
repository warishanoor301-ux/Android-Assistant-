package com.androidassistant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.androidassistant.ui.components.*
import com.androidassistant.ui.theme.*

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AssistantOrb(Modifier.size(180.dp))
            Text("Android Assistant", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Your Voice. Your Control.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun OnboardingScreen(onGetStarted: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf("Your voice, your control.", "Local tasks, on your terms.", "Access when you need it.", "Ready when you are.")
    val descriptions = listOf(
        "A practical assistant for your Android phone.",
        "Typed commands work locally. Voice recognition depends on your device and language.",
        "Microphone access is requested only when you choose voice. You can keep using typed commands without it.",
        "Start with manual voice or type a command. Wake word and background listening are not available yet.",
    )
    Column(
        Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ANDROID ASSISTANT", color = Accent, style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = onGetStarted) { Text("Skip") }
        }
        Spacer(Modifier.height(34.dp))
        AssistantOrb(Modifier.size(220.dp))
        Spacer(Modifier.height(30.dp))
        Text(titles[step], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(descriptions[step], color = Muted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))
        Text("${step + 1} / 4", color = Accent, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(24.dp))
        PrimaryAction(if (step == 3) "Get started" else "Continue", onClick = { if (step == 3) onGetStarted() else step++ }, modifier = Modifier.fillMaxWidth())
        if (step > 0) TextButton(onClick = { step-- }) { Text("Back") }
        Spacer(Modifier.height(24.dp))
    }
}
