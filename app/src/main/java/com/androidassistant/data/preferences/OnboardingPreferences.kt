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
    private val completedKey = booleanPreferencesKey("onboarding_completed")

    val completed: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { preferences -> preferences[completedKey] ?: false }

    suspend fun setCompleted(completed: Boolean) {
        context.dataStore.edit { preferences -> preferences[completedKey] = completed }
    }
}
