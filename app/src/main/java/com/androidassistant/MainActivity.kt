package com.androidassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidassistant.data.preferences.OnboardingPreferences
import com.androidassistant.ui.screens.HomeScreen
import com.androidassistant.ui.screens.OnboardingScreen
import com.androidassistant.ui.screens.SettingsScreen
import com.androidassistant.ui.screens.SplashScreen
import com.androidassistant.ui.theme.AndroidAssistantTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = OnboardingPreferences(applicationContext)
        setContent {
            AndroidAssistantTheme {
                val completed by preferences.completed.collectAsStateWithLifecycle(initialValue = null)
                val scope = rememberCoroutineScope()
                var showSettings by rememberSaveable { mutableStateOf(false) }
                BackHandler(enabled = showSettings) { showSettings = false }
                when (completed) {
                    null -> SplashScreen()
                    false -> OnboardingScreen(onGetStarted = {
                        scope.launch { preferences.setCompleted(true) }
                    })
                    true -> if (showSettings) {
                        SettingsScreen(
                            onBack = { showSettings = false },
                            onShowOnboarding = {
                                scope.launch {
                                    preferences.setCompleted(false)
                                    showSettings = false
                                }
                            },
                        )
                    } else {
                        HomeScreen(onSettings = { showSettings = true })
                    }
                }
            }
        }
    }
}
