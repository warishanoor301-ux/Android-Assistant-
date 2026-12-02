package com.androidassistant.commands

import java.util.Locale

sealed interface DeviceCommand {
    data object Settings : DeviceCommand
    data object Wifi : DeviceCommand
    data object Bluetooth : DeviceCommand
    data object AirplaneSettings : DeviceCommand
    data object DisplaySettings : DeviceCommand
    data object SoundSettings : DeviceCommand
    data object LocationSettings : DeviceCommand
    data object Dialer : DeviceCommand
    data object Messages : DeviceCommand
    data object AlarmScreen : DeviceCommand
    data object TimerScreen : DeviceCommand
    data object VolumeUp : DeviceCommand
    data object VolumeDown : DeviceCommand
    data object FlashlightOn : DeviceCommand
    data object FlashlightOff : DeviceCommand
    data class Dial(val number: String) : DeviceCommand
    data class ComposeMessage(val number: String) : DeviceCommand
    data class SetAlarm(val hour: Int, val minute: Int) : DeviceCommand
    data class SetTimer(val seconds: Int) : DeviceCommand
    data class OpenApp(val name: String) : DeviceCommand
    data class Clarify(val message: String) : DeviceCommand
}

/** Conservative English rules. Extra or ambiguous information must not be silently discarded. */
fun classifyDeviceCommand(input: String): DeviceCommand? {
    if (input.length > 512) return null
    val clean = input.trim().replace(Regex("\\s+"), " ").trimEnd('?', '.', '!')
    val text = clean.lowercase(Locale.ROOT)
    when (text) {
        "open settings", "open system settings" -> return DeviceCommand.Settings
        "open wifi settings", "open wi-fi settings", "wifi settings", "wi-fi settings" -> return DeviceCommand.Wifi
        "open bluetooth settings", "bluetooth settings" -> return DeviceCommand.Bluetooth
        "open airplane mode settings", "open flight mode settings" -> return DeviceCommand.AirplaneSettings
        "open display settings", "open brightness settings" -> return DeviceCommand.DisplaySettings
        "open sound settings", "open volume settings" -> return DeviceCommand.SoundSettings
        "open location settings" -> return DeviceCommand.LocationSettings
        "open dialer", "open phone dialer" -> return DeviceCommand.Dialer
        "open messages", "open messaging" -> return DeviceCommand.Messages
        "set alarm", "set an alarm", "open alarm", "open alarms" -> return DeviceCommand.AlarmScreen
        "set timer", "set a timer", "open timer" -> return DeviceCommand.TimerScreen
        "media volume up", "turn media volume up" -> return DeviceCommand.VolumeUp
        "media volume down", "turn media volume down" -> return DeviceCommand.VolumeDown
        "turn on flashlight", "flashlight on", "turn on torch", "torch on" -> return DeviceCommand.FlashlightOn
        "turn off flashlight", "flashlight off", "turn off torch", "torch off" -> return DeviceCommand.FlashlightOff
    }
    if (text == "call" || text == "dial" || text.startsWith("call ") || text.startsWith("dial ")) {
        val number = clean.substringAfter(' ', "").let(::normalizePhoneNumber)
        return number?.let { DeviceCommand.Dial(it) }
            ?: DeviceCommand.Clarify("Say or type a phone number, for example: call 03001234567. Contacts are not supported yet.")
    }
    if (text == "text" || text == "message" || text.startsWith("text ") || text.startsWith("message ")) {
        val number = clean.substringAfter(' ', "").let(::normalizePhoneNumber)
        return number?.let { DeviceCommand.ComposeMessage(it) }
            ?: DeviceCommand.Clarify("Provide only a phone number, for example: text 03001234567. Write and send the message in your messaging app.")
    }
    if (text.startsWith("set alarm ") || text.startsWith("set an alarm ")) {
        val match = Regex("^set (?:an )?alarm (?:for |at )?(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?$").matchEntire(text)
        if (match != null) {
            val hour = match.groupValues[1].toInt()
            val minute = match.groupValues[2].ifEmpty { "0" }.toInt()
            val meridiem = match.groupValues[3]
            val isClear24Hour = match.groupValues[2].isNotEmpty() && (hour >= 13 || match.groupValues[1].startsWith("0"))
            if (minute in 0..59 && ((meridiem.isNotEmpty() && hour in 1..12) || (meridiem.isEmpty() && isClear24Hour && hour in 0..23))) {
                val h24 = if (meridiem == "am") hour % 12 else if (meridiem == "pm") (hour % 12) + 12 else hour
                return DeviceCommand.SetAlarm(h24, minute)
            }
        }
        return DeviceCommand.Clarify("Use a clear time, such as set alarm for 7:30 am or set alarm for 19:30. Dates and repeating alarms are not supported yet.")
    }
    if (text.startsWith("set timer ") || text.startsWith("set a timer ")) {
        val match = Regex("^set (?:a )?timer (?:for )?(\\d+) (second|seconds|minute|minutes|hour|hours)$").matchEntire(text)
        val amount = match?.groupValues?.get(1)?.toLongOrNull()
        val multiplier = when (match?.groupValues?.get(2)) {
            "second", "seconds" -> 1L
            "minute", "minutes" -> 60L
            "hour", "hours" -> 3600L
            else -> 0L
        }
        if (amount != null && multiplier > 0 && amount in 1L..(86400L / multiplier)) {
            return DeviceCommand.SetTimer((amount * multiplier).toInt())
        }
        return DeviceCommand.Clarify("Use a duration from 1 second to 24 hours, for example: set timer for 10 minutes.")
    }
    if (text == "open app") return null
    if (text.startsWith("open ")) {
        val name = clean.substring(5).removePrefixIgnoreCase("app ").trim()
        return if (name.isNotEmpty() && name.length <= 80) DeviceCommand.OpenApp(name) else null
    }
    return null
}

private fun String.removePrefixIgnoreCase(prefix: String): String =
    if (startsWith(prefix, ignoreCase = true)) substring(prefix.length) else this

private fun normalizePhoneNumber(raw: String): String? {
    if (!Regex("^\\+?[0-9][0-9 ()-]*$").matches(raw)) return null
    val digits = raw.filter { it in '0'..'9' }
    if (digits.length !in 3..15) return null
    return (if (raw.startsWith('+')) "+" else "") + digits
}
