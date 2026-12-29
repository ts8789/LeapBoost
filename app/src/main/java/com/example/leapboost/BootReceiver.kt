package com.example.leapboost

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Starts the boost service after the device has finished booting. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON" -> {
                context.startForegroundService(Intent(context, AudioBoostService::class.java))
            }
        }
    }
}
