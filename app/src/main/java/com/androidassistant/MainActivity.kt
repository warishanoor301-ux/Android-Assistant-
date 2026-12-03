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
import com.androidassistant.history.HistoryViewModel
import com.androidassistant.commands.CommandViewModel
import com.androidassistant.ui.screens.HistoryScreen
import com.androidassistant.ui.screens.ProfileScreen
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
                val onDeviceOnly by preferences.onDeviceOnly.collectAsStateWithLifecycle(initialValue = true)
                var screen by rememberSaveable { mutableStateOf("home") }
                BackHandler(enabled = screen != "home" && completed == true) { screen = if (screen == "privacy" || screen == "device") "settings" else "home" }
                when (completed) {
                    null -> SplashScreen()
                    false -> OnboardingScreen(onGetStarted = {
                        scope.launch { preferences.setCompleted(true) }
                    })
                    true -> when (screen) {
                        "settings" -> SettingsScreen(
                            onBack = { screen = "home" },
                            onPrivacy = { screen = "privacy" },
                            onApps = { screen = "device" },
                            onDeviceOnly = onDeviceOnly,
                            setDeviceOnly = { value -> scope.launch { preferences.setOnDeviceOnly(value) } },
                            onShowOnboarding = {
                                scope.launch {
                                    preferences.setCompleted(false)
                                    screen = "home"
                                }
                            },
                        )
                        "history" -> { val history: HistoryViewModel = viewModel(); HistoryScreen(history, onBack = { screen = "home" }) }
                        "profile" -> ProfileScreen(onBack = { screen = "home" })
                        "privacy" -> PrivacyScreen(onBack = { screen = "settings" })
                        "voice" -> {
                            val voiceViewModel: VoiceViewModel = viewModel()
                            VoiceScreen(viewModel = voiceViewModel, onBack = { screen = "home" }, onDeviceOnly = onDeviceOnly, setDeviceOnly = { value -> scope.launch { preferences.setOnDeviceOnly(value) } })
                        }
                        "device" -> {
                            val deviceViewModel: DeviceViewModel = viewModel()
                            DeviceScreen(viewModel = deviceViewModel, onBack = { screen = "settings" })
                        }
                        else -> {
                            val voice: VoiceViewModel = viewModel()
                            val commands: CommandViewModel = viewModel()
                            HomeScreen(voice = voice, commands = commands, onDeviceOnly = onDeviceOnly, onSettings = { screen = "settings" }, onChat = { screen = "voice" }, onHistory = { screen = "history" }, onProfile = { screen = "profile" })
                        }
                    }
                }
            }
        }
    }
}
