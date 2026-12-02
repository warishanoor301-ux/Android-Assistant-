package com.androidassistant.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceCommandTest {
    @Test fun matchesExplicitScreenActions() {
        assertEquals(DeviceCommand.Wifi, classifyDeviceCommand("Open Wi-Fi settings!"))
        assertEquals(DeviceCommand.Dialer, classifyDeviceCommand("open dialer"))
        assertEquals(DeviceCommand.VolumeUp, classifyDeviceCommand("media volume up"))
        assertEquals(DeviceCommand.OpenApp("YouTube"), classifyDeviceCommand("open app YouTube"))
    }
    @Test fun doesNotGuessOrPlaceCalls() {
        assertNull(classifyDeviceCommand("call 123456"))
        assertNull(classifyDeviceCommand("turn on wifi"))
        assertNull(classifyDeviceCommand("open battery settings"))
        assertNull(classifyDeviceCommand("open app "))
    }
}
