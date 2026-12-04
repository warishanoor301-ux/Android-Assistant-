package com.worldrecipes.box

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.worldrecipes.box.ui.navigation.AppNavigation
import com.worldrecipes.box.ui.theme.WorldRecipesTheme
import com.worldrecipes.box.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings: SettingsViewModel = viewModel()
            val themeColor by settings.themeColor.collectAsState()
            val dark by settings.dark.collectAsState()

            WorldRecipesTheme(darkTheme = dark, themeColor = themeColor) {
                AppNavigation(settings)
            }
        }
    }
}
