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

@Composable
fun HomeScreen(onSettings: () -> Unit, onVoice: () -> Unit, onDevice: () -> Unit, onCommand: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Android Assistant", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Your Voice. Your Control.", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.width(8.dp))
                StatusChip("Ready")
            }
            Spacer(Modifier.height(24.dp))
            Surface(shape = RoundedCornerShape(28.dp), border = BorderStroke(1.dp, Outline), color = Surface) {
                Column(Modifier.fillMaxWidth().background(HeroBrush).padding(horizontal = 20.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AssistantOrb(Modifier.size(160.dp))
                    Text("What can I do for you today?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text("Your assistant, ready to help.", color = Muted, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    PrimaryAction("Talk to Assistant", onClick = onVoice, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("Phone control", "Settings & utilities", Icons.Default.Call, onDevice, Modifier.weight(1f))
                FeatureCard("App control", "Open apps", Icons.Default.Apps, onDevice, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            SectionLabel("QUICK COMMANDS")
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(onClick = { onCommand("call ") }, label = { Text("Call") })
                SuggestionChip(onClick = onDevice, label = { Text("Apps") })
                SuggestionChip(onClick = { onCommand("open settings") }, label = { Text("Settings") })
                SuggestionChip(onClick = { onCommand("text ") }, label = { Text("Messages") })
                SuggestionChip(onClick = { onCommand("set alarm for ") }, label = { Text("Alarm") })
            }
            Spacer(Modifier.height(20.dp))
            SectionLabel("TRY A COMMAND")
            Spacer(Modifier.height(10.dp))
            SuggestionRow("Call a number", "Review it in the dialer", onClick = { onCommand("call ") })
            Spacer(Modifier.height(8.dp))
            SuggestionRow("Open an app", "Search your available apps", onClick = onDevice)
            Spacer(Modifier.height(20.dp))
            SectionLabel("RECENT COMMANDS")
            Spacer(Modifier.height(10.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Text("History isn't available yet", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text("Commands are not saved on this device.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            BottomPill("Home", onHome = {}, onVoice = onVoice, onApps = onDevice, onSettings = onSettings)
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick), shape = RoundedCornerShape(24.dp), color = Surface, border = BorderStroke(1.dp, Outline)) {
        Column(Modifier.padding(16.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SuggestionRow(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick), color = Surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Outline)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Muted)
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit, onShowOnboarding: () -> Unit, onPrivacy: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.width(8.dp))
            Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(32.dp))
        SectionLabel("ABOUT")
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Android Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Offline tasks preview · Version 0.6.0\nYour Voice. Your Control.", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(24.dp))
        SectionLabel("PRIVACY")
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(24.dp)) { Text("Permissions & privacy") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onShowOnboarding, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(24.dp)) { Text("Show introduction") }
        Spacer(Modifier.height(16.dp))
        Text("Microphone access is requested only for voice. The device speech service may use the internet.", color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}
