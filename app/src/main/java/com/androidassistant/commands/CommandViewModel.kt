package com.androidassistant.commands

import android.app.Application
import com.androidassistant.device.DeviceActions
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CommandState(val input: String = "", val result: CommandResult? = null)

/** No history or command text is persisted. */
class CommandViewModel(application: Application) : AndroidViewModel(application) {
    private val deviceActions = DeviceActions(application)
    private val executor = CommandExecutor(CommandRouter(), AndroidDeviceInfo(application))
    private val state = MutableStateFlow(CommandState())
    val uiState: StateFlow<CommandState> = state.asStateFlow()

    fun setInput(input: String) {
        state.update { it.copy(input = input, result = null) }
    }

    fun execute() {
        val input = state.value.input
        val action = classifyDeviceCommand(input)
        val result = if (action == null) executor.execute(input) else if (action is DeviceCommand.Clarify) {
            CommandResult(ResultKind.CLARIFICATION, action.message)
        } else {
            try {
                val message = when (action) {
                    DeviceCommand.Settings -> deviceActions.openSettings()
                    DeviceCommand.Wifi -> deviceActions.openWifiSettings()
                    DeviceCommand.Bluetooth -> deviceActions.openBluetoothSettings()
                    DeviceCommand.AirplaneSettings -> deviceActions.openAirplaneSettings()
                    DeviceCommand.DisplaySettings -> deviceActions.openDisplaySettings()
                    DeviceCommand.SoundSettings -> deviceActions.openSoundSettings()
                    DeviceCommand.LocationSettings -> deviceActions.openLocationSettings()
                    DeviceCommand.Dialer -> deviceActions.openDialer()
                    DeviceCommand.Messages -> deviceActions.openMessages()
                    DeviceCommand.AlarmScreen -> deviceActions.openAlarmScreen()
                    DeviceCommand.TimerScreen -> deviceActions.openTimerScreen()
                    DeviceCommand.FlashlightOn -> deviceActions.setFlashlight(true)
                    DeviceCommand.FlashlightOff -> deviceActions.setFlashlight(false)
                    is DeviceCommand.Dial -> deviceActions.prepareDial(action.number)
                    is DeviceCommand.ComposeMessage -> deviceActions.prepareMessage(action.number)
                    is DeviceCommand.SetAlarm -> deviceActions.setAlarm(action.hour, action.minute)
                    is DeviceCommand.SetTimer -> deviceActions.setTimer(action.seconds)
                    is DeviceCommand.Clarify -> action.message
                    DeviceCommand.VolumeUp -> deviceActions.adjustMediaVolume(true)
                    DeviceCommand.VolumeDown -> deviceActions.adjustMediaVolume(false)
                    is DeviceCommand.OpenApp -> deviceActions.openAppByName(action.name)
                }
                CommandResult(ResultKind.DEVICE_ACTION, message)
            } catch (_: RuntimeException) {
                CommandResult(ResultKind.UNAVAILABLE, "That action is unavailable on this device.")
            }
        }
        state.update { it.copy(result = result) }
    }

    fun clear() { state.value = CommandState() }
}
