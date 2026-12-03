package com.androidassistant.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "assistant_preferences")

class OnboardingPreferences(private val context: Context) {
    private val onDeviceOnlyKey = booleanPreferencesKey("on_device_only")
    private val historyKey = booleanPreferencesKey("history_enabled")
    private val completedKey = booleanPreferencesKey("onboarding_completed")

    val completed: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { preferences -> preferences[completedKey] ?: false }

    val onDeviceOnly: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }.map { it[onDeviceOnlyKey] ?: true }

    suspend fun setOnDeviceOnly(enabled: Boolean) {
        context.dataStore.edit { it[onDeviceOnlyKey] = enabled }
    }

    val historyEnabled: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }
        .map { it[historyKey] ?: false }

    suspend fun setHistoryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[historyKey] = enabled }
    }

    suspend fun setCompleted(completed: Boolean) {
        context.dataStore.edit { preferences -> preferences[completedKey] = completed }
    }
}
