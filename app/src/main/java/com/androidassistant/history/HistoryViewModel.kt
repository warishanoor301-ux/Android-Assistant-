package com.androidassistant.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.androidassistant.data.preferences.OnboardingPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = HistoryDatabase.get(application).history()
    private val preferences = OnboardingPreferences(application)
    val entries = dao.entries().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val enabled = preferences.historyEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun enable(enabled: Boolean) { viewModelScope.launch { preferences.setHistoryEnabled(enabled) } }
    fun delete(id: Long) { viewModelScope.launch { dao.delete(id) } }
    fun clear() { viewModelScope.launch { dao.clear() } }
}
