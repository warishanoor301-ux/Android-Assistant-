package com.androidassistant.commands

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandExecutorTest {
    private class FakeDevice(var battery: Int? = 42) : LocalDeviceInfo {
        override fun currentTime() = "10:30"
        override fun currentDate() = "Monday, January 1, 2024"
        override fun batteryPercent() = battery
    }

    @Test fun formatsLocalAnswers() {
        val executor = CommandExecutor(CommandRouter(), FakeDevice())
        assertEquals(CommandResult(ResultKind.LOCAL_RESULT, "The time is 10:30."), executor.execute("time"))
        assertEquals(CommandResult(ResultKind.LOCAL_RESULT, "Today is Monday, January 1, 2024."), executor.execute("date"))
        assertEquals(CommandResult(ResultKind.LOCAL_RESULT, "The battery is at 42 percent."), executor.execute("battery"))
    }

    @Test fun handlesMissingBatteryAndUnknownCommands() {
        val executor = CommandExecutor(CommandRouter(), FakeDevice(null))
        assertEquals(ResultKind.UNAVAILABLE, executor.execute("battery").kind)
        assertEquals(ResultKind.UNSUPPORTED, executor.execute("turn on the flashlight").kind)
        assertEquals(ResultKind.CLARIFICATION, executor.execute("date and time").kind)
    }

    @Test fun handlesDeviceErrorsWithoutClaimingSuccess() {
        val failing = object : LocalDeviceInfo {
            override fun currentTime(): String = throw IllegalStateException("not available")
            override fun currentDate() = ""
            override fun batteryPercent(): Int? = null
        }
        assertEquals(ResultKind.UNAVAILABLE, CommandExecutor(CommandRouter(), failing).execute("time").kind)
    }
}
