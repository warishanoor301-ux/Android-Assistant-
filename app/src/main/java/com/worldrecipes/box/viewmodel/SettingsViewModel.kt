package com.worldrecipes.box.viewmodel

import androidx.lifecycle.ViewModel
import com.worldrecipes.box.ui.theme.ThemeColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel : ViewModel() {
    private val _themeColor = MutableStateFlow(ThemeColor.TERRA)
    val themeColor: StateFlow<ThemeColor> = _themeColor

    private val _dark = MutableStateFlow(false)
    val dark: StateFlow<Boolean> = _dark

    private val _language = MutableStateFlow("en") // en | ur
    val language: StateFlow<String> = _language

    fun setTheme(c: ThemeColor) { _themeColor.value = c }
    fun setDark(v: Boolean) { _dark.value = v }
    fun setLanguage(l: String) { _language.value = l }
}
