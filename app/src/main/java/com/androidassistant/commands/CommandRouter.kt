package com.androidassistant.commands

import java.util.Locale

/** Supported locally. No commands are forwarded to a remote service. */
sealed interface LocalCommand {
    data object Time : LocalCommand
    data object Date : LocalCommand
    data object Battery : LocalCommand
    data object Clarify : LocalCommand
    data object Unsupported : LocalCommand
}

/** Deliberately conservative, full-phrase matching: never guess at extra qualifiers or actions. */
class CommandRouter {
    fun classify(input: String): LocalCommand {
        if (input.length > 512) return LocalCommand.Unsupported
        val normalized = input.lowercase(Locale.ROOT)
            .replace(Regex("[’']"), "")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return LocalCommand.Clarify
        val terms = normalized.split(' ').toSet()
        val categories = listOf("time" in terms, "date" in terms || "today" in terms, "battery" in terms).count { it }
        if (categories > 1) return LocalCommand.Clarify
        return when (normalized) {
            in TIME_PHRASES -> LocalCommand.Time
            in DATE_PHRASES -> LocalCommand.Date
            in BATTERY_PHRASES -> LocalCommand.Battery
            else -> LocalCommand.Unsupported
        }
    }

    companion object {
        private val TIME_PHRASES = setOf(
            "time", "current time", "the time", "what time is it", "what is the time",
            "whats the time", "tell me the time", "tell me what time it is", "what time is it now",
        )
        private val DATE_PHRASES = setOf(
            "date", "today", "todays date", "the date", "current date", "what is the date",
            "whats the date", "what is todays date", "whats todays date", "tell me the date",
            "what is the date today", "what day is it", "what day is it today",
        )
        private val BATTERY_PHRASES = setOf(
            "battery", "battery level", "battery percentage", "check battery", "check battery level",
            "what is my battery", "whats my battery", "what is my battery level", "whats my battery level",
            "what is the battery level", "whats the battery level", "how much battery is left",
            "how much battery do i have", "tell me the battery level",
        )
    }
}
