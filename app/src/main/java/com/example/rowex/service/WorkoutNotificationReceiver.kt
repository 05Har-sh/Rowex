package com.example.rowex.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.rowex.data.timer.WorkoutTimerManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WorkoutNotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var timerManager: WorkoutTimerManager

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            ACTION_REST_MINUS_15 -> timerManager.adjustRestTimer(-15)
            ACTION_REST_PLUS_15 -> timerManager.adjustRestTimer(15)
            ACTION_REST_SKIP -> timerManager.skipRestTimer()
            ACTION_REST_TOGGLE -> timerManager.toggleRestTimer()
        }
    }

    companion object {
        const val ACTION_REST_MINUS_15 = "com.example.rowex.ACTION_REST_MINUS_15"
        const val ACTION_REST_PLUS_15 = "com.example.rowex.ACTION_REST_PLUS_15"
        const val ACTION_REST_SKIP = "com.example.rowex.ACTION_REST_SKIP"
        const val ACTION_REST_TOGGLE = "com.example.rowex.ACTION_REST_TOGGLE"
    }
}
