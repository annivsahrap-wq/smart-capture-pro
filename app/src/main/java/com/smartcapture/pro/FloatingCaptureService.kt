package com.smartcapture.pro

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView

class FloatingCaptureService : Service() {
    private var windowManager: WindowManager? = null
    private var floatingView: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1042, buildNotification())
        if (Settings.canDrawOverlays(this)) {
            attachFloatingBar()
        }
    }

    private fun buildNotification(): Notification {
        val channelId = "smart_capture_pro_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Smart Capture Pro",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Smart Capture Pro")
            .setContentText("Floating capture bar active")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .build()
    }

    private fun attachFloatingBar() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = LayoutInflater.from(this).inflate(R.layout.floating_capture_bar, null)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 140
        }

        val folderLabel = view.findViewById<TextView>(R.id.tv_target_folder)
        folderLabel.text = "Screenshots/${ForegroundAppTracker.folderNameForCurrentApp()}/"

        view.findViewById<Button>(R.id.btn_mode_full).setOnClickListener {
            folderLabel.text = "Screenshots/${ForegroundAppTracker.folderNameForCurrentApp()}/"
        }
        view.findViewById<Button>(R.id.btn_mode_region).setOnClickListener {
            folderLabel.text = "Region -> ${ForegroundAppTracker.folderNameForCurrentApp()}/"
        }
        view.findViewById<Button>(R.id.btn_mode_scroll).setOnClickListener {
            folderLabel.text = "Scroll Pane -> ${ForegroundAppTracker.folderNameForCurrentApp()}/"
        }
        view.findViewById<Button>(R.id.btn_mode_close).setOnClickListener {
            stopSelf()
        }

        wm.addView(view, params)
        windowManager = wm
        floatingView = view
    }

    override fun onDestroy() {
        floatingView?.let { v ->
            runCatching { windowManager?.removeView(v) }
        }
        floatingView = null
        super.onDestroy()
    }
}
