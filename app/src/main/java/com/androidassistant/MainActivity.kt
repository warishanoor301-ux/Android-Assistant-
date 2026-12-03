package com.androidassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.androidassistant.data.preferences.OnboardingPreferences
import com.androidassistant.device.DeviceViewModel
import com.androidassistant.ui.screens.DeviceScreen
import com.androidassistant.ui.screens.HomeScreen
import com.androidassistant.ui.screens.OnboardingScreen
import com.androidassistant.ui.screens.PrivacyScreen
import com.androidassistant.ui.screens.SettingsScreen
import com.androidassistant.ui.screens.SplashScreen
import com.androidassistant.ui.screens.VoiceScreen
import com.androidassistant.ui.theme.AndroidAssistantTheme
import com.androidassistant.voice.VoiceViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = OnboardingPreferences(applicationContext)
        setContent {
            AndroidAssistantTheme {
                val completed by preferences.completed.collectAsStateWithLifecycle(initialValue = null)
                val scope = rememberCoroutineScope()
                var screen by rememberSaveable { mutableStateOf("home") }
                var commandDraft by rememberSaveable { mutableStateOf("") }
                BackHandler(enabled = screen != "home" && completed == true) { screen = if (screen == "privacy") "settings" else "home" }
                when (completed) {
                    null -> SplashScreen()
                    false -> OnboardingScreen(onGetStarted = {
                        scope.launch { preferences.setCompleted(true) }
                    })
                    true -> when (screen) {
                        "settings" -> SettingsScreen(
                            onBack = { screen = "home" },
                            onPrivacy = { screen = "privacy" },
                            onShowOnboarding = {
                                scope.launch {
                                    preferences.setCompleted(false)
                                    screen = "home"
                                }
                            },
                        )
                        "privacy" -> PrivacyScreen(onBack = { screen = "settings" })
                        "voice" -> {
                            val voiceViewModel: VoiceViewModel = viewModel()
                            VoiceScreen(viewModel = voiceViewModel, onBack = { screen = "home" }, initialCommand = commandDraft, onCommandConsumed = { commandDraft = "" })
                        }
                        "device" -> {
                            val deviceViewModel: DeviceViewModel = viewModel()
                            DeviceScreen(viewModel = deviceViewModel, onBack = { screen = "home" })
                        }
                        else -> HomeScreen(onSettings = { screen = "settings" }, onVoice = { screen = "voice" }, onDevice = { screen = "device" }, onCommand = { commandDraft = it; screen = "voice" })
                    }
                }
            }
        }
    }
}
