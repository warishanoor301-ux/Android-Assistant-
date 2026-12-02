package com.androidassistant.commands

import java.util.Locale

sealed interface DeviceCommand {
    data object Settings : DeviceCommand
    data object Wifi : DeviceCommand
    data object Bluetooth : DeviceCommand
    data object Dialer : DeviceCommand
    data object VolumeUp : DeviceCommand
    data object VolumeDown : DeviceCommand
    data class OpenApp(val name: String) : DeviceCommand
}

/** Only explicit requests to open screens/apps; never makes a call or changes a setting. */
fun classifyDeviceCommand(input: String): DeviceCommand? {
    if (input.length > 512) return null
    val clean = input.trim().replace(Regex("\\s+"), " ")
    val normalized = clean.lowercase(Locale.ROOT).trimEnd('?', '.', '!')
    return when (normalized) {
        "open settings", "open system settings" -> DeviceCommand.Settings
        "open wifi settings", "open wi-fi settings", "wifi settings", "wi-fi settings" -> DeviceCommand.Wifi
        "open bluetooth settings", "bluetooth settings" -> DeviceCommand.Bluetooth
        "open dialer", "open phone dialer" -> DeviceCommand.Dialer
        "media volume up", "turn media volume up" -> DeviceCommand.VolumeUp
        "media volume down", "turn media volume down" -> DeviceCommand.VolumeDown
        else -> {
            val prefix = "open app "
            if (normalized.startsWith(prefix) && clean.length > prefix.length) {
                val name = clean.substring(prefix.length).trim().trimEnd('?', '.', '!').trim()
                if (name.isNotEmpty() && name.length <= 80) DeviceCommand.OpenApp(name) else null
            } else null
        }
    }
}
