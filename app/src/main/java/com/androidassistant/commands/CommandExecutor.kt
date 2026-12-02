package com.androidassistant.commands

interface LocalDeviceInfo {
    fun currentTime(): String
    fun currentDate(): String
    /** Null means Android did not provide a valid battery level. */
    fun batteryPercent(): Int?
}

enum class ResultKind { LOCAL_RESULT, DEVICE_ACTION, CLARIFICATION, UNSUPPORTED, UNAVAILABLE }

data class CommandResult(val kind: ResultKind, val response: String)

/** Separates routing and response formatting from the Android platform implementation. */
class CommandExecutor(private val router: CommandRouter, private val device: LocalDeviceInfo) {
    fun execute(input: String): CommandResult = try {
        when (router.classify(input)) {
            LocalCommand.Time -> CommandResult(ResultKind.LOCAL_RESULT, "The time is ${device.currentTime()}.")
            LocalCommand.Date -> CommandResult(ResultKind.LOCAL_RESULT, "Today is ${device.currentDate()}.")
            LocalCommand.Battery -> device.batteryPercent()?.let {
                CommandResult(ResultKind.LOCAL_RESULT, "The battery is at $it percent.")
            } ?: CommandResult(ResultKind.UNAVAILABLE, "Battery level is unavailable on this device.")
            LocalCommand.Clarify -> CommandResult(ResultKind.CLARIFICATION, "Please ask for just the time, today's date, or the battery level.")
            LocalCommand.Unsupported -> CommandResult(ResultKind.UNSUPPORTED, "I can't handle that request yet. Try asking for the time, today's date, or the battery level.")
        }
    } catch (_: RuntimeException) {
        CommandResult(ResultKind.UNAVAILABLE, "That device information is unavailable right now.")
    }
}
