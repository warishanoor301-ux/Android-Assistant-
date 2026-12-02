package com.androidassistant.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceCommandTest {
    @Test fun matchesExplicitActionsAndAppNames() {
        assertEquals(DeviceCommand.Wifi, classifyDeviceCommand("Open Wi-Fi settings!"))
        assertEquals(DeviceCommand.Dialer, classifyDeviceCommand("open dialer"))
        assertEquals(DeviceCommand.VolumeUp, classifyDeviceCommand("media volume up"))
        assertEquals(DeviceCommand.FlashlightOn, classifyDeviceCommand("turn on flashlight"))
        assertEquals(DeviceCommand.OpenApp("YouTube"), classifyDeviceCommand("open YouTube"))
    }
    @Test fun preparesOnlyValidTelephoneNumbers() {
        assertEquals(DeviceCommand.Dial("+923001234567"), classifyDeviceCommand("call +92 300 1234567"))
        assertEquals(DeviceCommand.ComposeMessage("03001234567"), classifyDeviceCommand("text 03001234567"))
        assertTrue(classifyDeviceCommand("call mom") is DeviceCommand.Clarify)
        assertTrue(classifyDeviceCommand("call *123#") is DeviceCommand.Clarify)
        assertTrue(classifyDeviceCommand("text 123 hello") is DeviceCommand.Clarify)
    }
    @Test fun parsesTimesWithoutGuessingAmOrPm() {
        assertEquals(DeviceCommand.SetAlarm(7, 30), classifyDeviceCommand("set alarm for 7:30 am"))
        assertEquals(DeviceCommand.SetAlarm(0, 0), classifyDeviceCommand("set alarm for 12 am"))
        assertEquals(DeviceCommand.SetAlarm(19, 30), classifyDeviceCommand("set alarm for 19:30"))
        assertTrue(classifyDeviceCommand("set alarm for 7:30") is DeviceCommand.Clarify)
        assertTrue(classifyDeviceCommand("set alarm for 25:00") is DeviceCommand.Clarify)
        assertTrue(classifyDeviceCommand("set alarm for tomorrow at 7 am") is DeviceCommand.Clarify)
    }
    @Test fun parsesTimersAndRejectsUnsafeOrUnknownRequests() {
        assertEquals(DeviceCommand.SetTimer(600), classifyDeviceCommand("set timer for 10 minutes"))
        assertTrue(classifyDeviceCommand("set timer for 25 hours") is DeviceCommand.Clarify)
        assertTrue(classifyDeviceCommand("set timer for 0 seconds") is DeviceCommand.Clarify)
        assertNull(classifyDeviceCommand("turn on wifi"))
        assertNull(classifyDeviceCommand("open app "))
    }
}
