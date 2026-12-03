package com.androidassistant.floating

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.androidassistant.MainActivity
import com.androidassistant.R

/** A user-started floating shortcut, NOT a background wake-word or microphone service. */
class FloatingAssistantService : Service() {
    private var window: LinearLayout? = null
    private val manager by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) { stopSelf(); return START_NOT_STICKY }
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        val channel = NotificationChannel(CHANNEL, "Floating assistant", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1, Intent(this, FloatingAssistantService::class.java).setAction(STOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher).setContentTitle("Floating assistant is active")
            .setContentText("Tap to open. No background listening.").setContentIntent(open).setOngoing(true)
            .addAction(0, "Stop", stop).build()
        try {
            startForeground(19, notification)
            if (window == null) showWindow()
        } catch (_: RuntimeException) { stopSelf() }
        return START_NOT_STICKY
    }

    private fun showWindow() {
        val density = resources.displayMetrics.density
        fun dp(n: Int) = (n * density).toInt()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.rgb(15, 40, 45)); cornerRadius = dp(22).toFloat(); setStroke(dp(1), Color.rgb(0, 229, 199))
            }
            contentDescription = "Floating assistant shortcut"
        }
        val orb = ImageView(this).apply { setImageResource(R.drawable.assistant_orb); contentDescription = null }
        panel.addView(orb, LinearLayout.LayoutParams(dp(46), dp(46)))
        val label = TextView(this).apply {
            text = "Android Assistant\nTap to open"; setTextColor(Color.WHITE); textSize = 13f
            setPadding(dp(8), 0, dp(8), 0)
        }
        panel.addView(label, LinearLayout.LayoutParams(0, dp(48), 1f))
        val close = TextView(this).apply {
            text = "×"; textSize = 25f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            contentDescription = "Close floating assistant"
            setOnClickListener { stopSelf() }
        }
        panel.addView(close, LinearLayout.LayoutParams(dp(48), dp(48)))
        panel.setOnClickListener {
            try {
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            } catch (_: RuntimeException) { /* Notification provides the supported fallback. */ }
        }
        val params = WindowManager.LayoutParams(dp(270), WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = dp(12); y = dp(100) }
        manager.addView(panel, params)
        window = panel
    }

    override fun onDestroy() {
        window?.let { try { manager.removeView(it) } catch (_: IllegalArgumentException) {} }
        window = null
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "floating_assistant"
        private const val STOP = "com.androidassistant.STOP_FLOATING"
    }
}
