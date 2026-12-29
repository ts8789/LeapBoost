package com.example.leapboost

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat

/**
 * Starts the boost engine after the device boots, regardless of the in-app switch, so
 * LeapBoost is always active after a restart. Listens for BOOT_COMPLETED and the
 * QUICKBOOT_POWERON some vendors send after a fast boot.
 */
class BootReceiver : BroadcastReceiver() {
    private companion object {
        const val ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
        const val TAG = "LeapBoost/Boot"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != ACTION_QUICKBOOT_POWERON
        ) return

        // The service restores every saved setting itself (50 % boost, modes, volume untouched).
        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, AudioBoostService::class.java).putExtra(
                    AudioBoostService.EXTRA_START_AT_HALF, true
                )
            )
        } catch (e: Exception) {
            // ForegroundServiceStartNotAllowedException and friends: a refused start must
            // not crash the app at boot.
            Log.w(TAG, "could not start the engine at boot", e)
        }
    }
}
