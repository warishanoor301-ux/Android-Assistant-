package com.worldrecipes.box

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.worldrecipes.box.data.AppSettings
import com.worldrecipes.box.ui.navigation.AppNavigation
import com.worldrecipes.box.ui.theme.LocalLanguage
import com.worldrecipes.box.ui.theme.WorldRecipesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark by AppSettings.dark.collectAsState()
            val language by AppSettings.language.collectAsState()
            CompositionLocalProvider(LocalLanguage provides language) {
                WorldRecipesTheme(darkTheme = dark) {
                    AppNavigation()
                }
            }
        }
    }
}
