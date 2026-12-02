package com.androidassistant.device

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import java.util.Locale

/** Only launcher-visible activities are listed; this is not a list of all installed packages. */
data class LaunchableApp(val label: String, val packageName: String, val activityName: String)

class DeviceActions(private val context: Context) {
    fun launchableApps(): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        return context.packageManager.queryIntentActivities(intent, 0).mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            if (activity.packageName == context.packageName || !activity.exported) return@mapNotNull null
            LaunchableApp(info.loadLabel(context.packageManager).toString(), activity.packageName, activity.name)
        }.distinctBy { it.packageName to it.activityName }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    fun openApp(app: LaunchableApp): String = open(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.activityName)),
        "Requested Android to open ${app.label}."
    )

    fun openAppByName(name: String): String {
        val matches = launchableApps().filter { it.label.trim().lowercase(Locale.ROOT) == name.trim().lowercase(Locale.ROOT) }
        return when (matches.size) {
            0 -> "No visible launchable app matched that exact name. Check the Apps list."
            1 -> openApp(matches.first())
            else -> "More than one app has that name. Choose one from the Apps list."
        }
    }

    fun adjustMediaVolume(up: Boolean): String {
        return try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                ?: return "Media volume control is unavailable on this device."
            if (audio.isVolumeFixed) return "This device has fixed volume."
            val before = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
            val after = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (after == before) "Media volume did not change; it may already be at its limit."
            else "Media volume changed to $after of ${audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}."
        } catch (_: SecurityException) {
            "Android did not allow the volume change."
        } catch (_: RuntimeException) {
            "Media volume control is unavailable on this device."
        }
    }

    /** Asks the system to set the torch; other apps or camera usage may change it later. */
    fun setFlashlight(enabled: Boolean): String {
        return try {
            val camera = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                ?: return "Flashlight is unavailable on this device."
            val cameras = camera.cameraIdList.filter { id ->
                camera.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            val id = cameras.firstOrNull { id ->
                camera.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameras.firstOrNull() ?: return "No flashlight is available on this device."
            camera.setTorchMode(id, enabled)
            "Requested flashlight ${if (enabled) "on" else "off"}. Other apps or camera use may change it."
        } catch (_: CameraAccessException) {
            "Flashlight is unavailable or the camera is in use."
        } catch (_: SecurityException) {
            "Android did not allow flashlight access on this device."
        } catch (_: RuntimeException) {
            "Flashlight is unavailable on this device."
        }
    }

    fun prepareDial(number: String): String = open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)), "Opened a dial request. Review the number and place the call in the dialer.")
    fun prepareMessage(number: String): String = open(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)), "Opened a message request. Write and send it in your messaging app.")
    fun openMessages(): String = open(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")), "Requested Android to open a messaging app.")
    fun openAlarmScreen(): String = open(Intent(AlarmClock.ACTION_SET_ALARM), "Requested the clock app's alarm screen. No alarm status was returned.")
    fun openTimerScreen(): String = open(Intent(AlarmClock.ACTION_SET_TIMER), "Requested the clock app's timer screen. No timer status was returned.")
    fun setAlarm(hour: Int, minute: Int): String = open(Intent(AlarmClock.ACTION_SET_ALARM)
        .putExtra(AlarmClock.EXTRA_HOUR, hour).putExtra(AlarmClock.EXTRA_MINUTES, minute)
        .putExtra(AlarmClock.EXTRA_SKIP_UI, false), "Alarm request sent to the clock app; check the clock app to verify it was set.")
    fun setTimer(seconds: Int): String = open(Intent(AlarmClock.ACTION_SET_TIMER)
        .putExtra(AlarmClock.EXTRA_LENGTH, seconds).putExtra(AlarmClock.EXTRA_SKIP_UI, false),
        "Timer request sent to the clock app; check the clock app to verify it started.")
    fun openAirplaneSettings(): String = open(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS), "Requested airplane mode settings. Change it there.")
    fun openDisplaySettings(): String = open(Intent(Settings.ACTION_DISPLAY_SETTINGS), "Requested display settings. Change brightness there.")
    fun openSoundSettings(): String = open(Intent(Settings.ACTION_SOUND_SETTINGS), "Requested sound settings.")
    fun openLocationSettings(): String = open(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), "Requested location settings. Change it there.")

    fun openSettings(): String = open(Intent(Settings.ACTION_SETTINGS), "Requested Android to open settings.")
    fun openWifiSettings(): String = open(Intent(Settings.ACTION_WIFI_SETTINGS), "Requested Android to open Wi-Fi settings. Change Wi-Fi there.")
    fun openBluetoothSettings(): String = open(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Requested Android to open Bluetooth settings. Change Bluetooth there.")
    fun openDialer(): String = open(Intent(Intent.ACTION_DIAL), "Requested Android to open the dialer. No call was placed.")

    private fun open(intent: Intent, success: String): String = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        success
    } catch (_: ActivityNotFoundException) {
        "No app is available to handle this action on your device."
    } catch (_: SecurityException) {
        "Android did not allow this action on your device."
    } catch (_: RuntimeException) {
        "This action is not available on your device."
    }
}
