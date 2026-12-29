package com.example.leapboost

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Launch entry point. Starts the boost service while the activity is still in the
 * foreground (required before Android 12) and immediately hides the task, so the app
 * has no visible UI and keeps running in the background.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startForegroundService(
            Intent(this, AudioBoostService::class.java).apply {
                putExtra(AudioBoostService.EXTRA_FROM_LAUNCH, true)
            }
        )

        moveTaskToBack(true)
        finish()
    }
}
