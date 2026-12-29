package com.example.leapboost

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class AudioBoostService : Service() {

    /** True once the user opened the app; only then is the 50 % boost forced. */
    private var applyStartBoost = false

    lateinit var audioController: AudioController
        private set

    var boostLevel: Float = START_BOOST
        private set

    companion object {
        const val CHANNEL_ID = "leapboost_service"
        const val NOTIFICATION_ID = 1
        const val ACTION_STOP = "com.example.leapboost.STOP"
        const val EXTRA_FROM_LAUNCH = "from_launch"

        /** Boost applied every time the app is opened, on the 0–10 (10 %) boost scale. */
        const val START_BOOST = 5f
        const val START_ENHANCE = true

        const val PREFS = "LeapBoostPrefs"
        const val KEY_BOOST = "boost_value"
    }

    override fun onCreate() {
        super.onCreate()
        audioController = AudioController(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val savedPrefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        applyStartBoost = intent?.getBooleanExtra(EXTRA_FROM_LAUNCH, false) == true
        boostLevel = if (applyStartBoost) START_BOOST else savedPrefs.getFloat(KEY_BOOST, START_BOOST)
        if (applyStartBoost) savedPrefs.edit().putFloat(KEY_BOOST, START_BOOST).apply()

        startForegroundCompat()

        // Volume is deliberately left untouched: AudioController.applyVolume() is never called.
        audioController.setEnhanceEnabled(START_ENHANCE)
        audioController.applyPreset(AudioController.Preset.BALANCED)
        audioController.applyBoost(boostLevel)
        boostLevel = audioController.boostLevel
        updateNotification()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null


    /**
     * From Android 10 the foreground type has to be named at start time as well as in the
     * manifest, and from Android 14 a mismatch is a hard [IllegalArgumentException].
     */
    private fun startForegroundCompat() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(),
            0
        )
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AudioBoostService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )

        val boostText = getString(R.string.service_boost_active, boostLevel)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(boostText)
            .setSmallIcon(R.drawable.ic_boost)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.service_stop), stopIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.service_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.service_channel_desc)
            setShowBadge(false)
        }
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(channel)
    }

    override fun onDestroy() {
        audioController.release()
        super.onDestroy()
    }
}
