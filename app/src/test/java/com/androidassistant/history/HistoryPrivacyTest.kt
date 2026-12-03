package com.androidassistant.history

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryPrivacyTest {
    @Test fun redactsTypicalPhoneNumbers() {
        assertEquals("call [number]", redactDigitSequences("call 03001234567"))
        assertEquals("text [number]", redactDigitSequences("text +92 300 1234567"))
    }
    @Test fun leavesOrdinaryTextAlone() {
        assertEquals("open settings", redactDigitSequences("open settings"))
    }
}
