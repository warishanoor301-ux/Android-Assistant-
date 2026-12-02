package com.androidassistant.commands

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** Reads the device clock and Android's sticky battery status; no extra permission required. */
class AndroidDeviceInfo(private val context: Context) : LocalDeviceInfo {
    override fun currentTime(): String = android.text.format.DateFormat.getTimeFormat(context).format(Date())

    override fun currentDate(): String = DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault()).format(Date())

    override fun batteryPercent(): Int? {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
        val level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0 || level > scale) return null
        return (level.toLong() * 100 / scale).toInt()
    }
}
