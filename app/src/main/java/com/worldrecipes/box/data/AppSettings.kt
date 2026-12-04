package com.worldrecipes.box.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persistent user settings (theme + language). */
object AppSettings {
    private var prefs: SharedPreferences? = null

    private val _dark = MutableStateFlow(false)
    val dark: StateFlow<Boolean> = _dark.asStateFlow()

    private val _language = MutableStateFlow("en") // "en" | "ur"
    val language: StateFlow<String> = _language.asStateFlow()

    fun init(context: Context) {
        val p = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        prefs = p
        _dark.value = p.getBoolean("dark", false)
        _language.value = p.getString("language", "en") ?: "en"
    }

    fun setDark(v: Boolean) {
        _dark.value = v
        prefs?.edit()?.putBoolean("dark", v)?.apply()
    }

    fun setLanguage(l: String) {
        _language.value = l
        prefs?.edit()?.putString("language", l)?.apply()
    }
}
