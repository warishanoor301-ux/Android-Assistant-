package com.androidassistant.device

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DeviceState(val apps: List<LaunchableApp> = emptyList(), val query: String = "", val message: String = "")

class DeviceViewModel(application: Application) : AndroidViewModel(application) {
    private val actions = DeviceActions(application)
    private val state = MutableStateFlow(DeviceState())
    val uiState = state.asStateFlow()

    fun refresh() {
        try {
            val apps = actions.launchableApps()
            state.update { it.copy(apps = apps, message = "") }
        } catch (_: RuntimeException) {
            state.update { it.copy(apps = emptyList(), message = "Could not load the available apps.") }
        }
    }
    fun search(query: String) { state.update { it.copy(query = query) } }
    private fun show(message: String) { state.update { it.copy(message = message) } }
    fun openApp(app: LaunchableApp) = show(actions.openApp(app))
    fun openSettings() = show(actions.openSettings())
    fun openWifi() = show(actions.openWifiSettings())
    fun openBluetooth() = show(actions.openBluetoothSettings())
    fun openDialer() = show(actions.openDialer())
    fun openMessages() = show(actions.openMessages())
    fun openAlarm() = show(actions.openAlarmScreen())
    fun openTimer() = show(actions.openTimerScreen())
    fun openAirplane() = show(actions.openAirplaneSettings())
    fun openDisplay() = show(actions.openDisplaySettings())
    fun openSound() = show(actions.openSoundSettings())
    fun openLocation() = show(actions.openLocationSettings())
    fun flashlightOn() = show(actions.setFlashlight(true))
    fun flashlightOff() = show(actions.setFlashlight(false))
    fun volumeUp() = show(actions.adjustMediaVolume(true))
    fun volumeDown() = show(actions.adjustMediaVolume(false))
}
