package com.androidassistant.commands

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandRouterTest {
    private val router = CommandRouter()

    @Test fun acceptsKnownPhrasesAndPunctuation() {
        assertEquals(LocalCommand.Time, router.classify("  What TIME is it?  "))
        assertEquals(LocalCommand.Date, router.classify("What's today's date?"))
        assertEquals(LocalCommand.Battery, router.classify("How much battery is left?"))
        assertEquals(LocalCommand.Time, router.classify("time"))
    }

    @Test fun avoidsGuessingQualifiersOrActions() {
        assertEquals(LocalCommand.Unsupported, router.classify("What time is it in London?"))
        assertEquals(LocalCommand.Unsupported, router.classify("set the time"))
        assertEquals(LocalCommand.Unsupported, router.classify("open battery settings"))
        assertEquals(LocalCommand.Unsupported, router.classify("search for battery tips"))
        assertEquals(LocalCommand.Unsupported, router.classify("a".repeat(513)))
    }

    @Test fun asksForClarificationOnEmptyOrMultipleCategories() {
        assertEquals(LocalCommand.Clarify, router.classify("  "))
        assertEquals(LocalCommand.Clarify, router.classify("time and date"))
        assertEquals(LocalCommand.Clarify, router.classify("battery and time"))
    }
}
