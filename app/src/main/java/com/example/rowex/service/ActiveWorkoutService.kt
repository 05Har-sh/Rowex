package com.example.rowex.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.rowex.MainActivity
import com.example.rowex.R
import com.example.rowex.data.timer.WorkoutTimerManager
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import com.example.rowex.ui.utils.kgToDisplayWeight
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject

private data class RestTimerNotificationState(
    val isRunning: Boolean,
    val remainingSecs: Int
)

@AndroidEntryPoint
class ActiveWorkoutService : Service() {

    @Inject
    lateinit var sessionRepository: WorkoutSessionRepository

    @Inject
    lateinit var timerManager: WorkoutTimerManager

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
        startObservingSessionAndTimer()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Active Workout",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live active workout progress and rest timer"
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startObservingSessionAndTimer() {
        serviceScope.launch {
            combine(
                sessionRepository.observeActiveSession(),
                timerManager.timerState
                    .map { RestTimerNotificationState(it.restRunning, it.restRemainingSecs) }
                    .distinctUntilChanged(),
                userPreferencesRepository.userProfile.map { it.weightUnit }.distinctUntilChanged()
            ) { session, restTimerState, weightUnit ->
                Triple(session, restTimerState, weightUnit)
            }.collect { (session, restTimerState, weightUnit) ->
                if (session == null) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                } else {
                    val notification = buildWorkoutNotification(session, restTimerState, weightUnit)
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        }
    }

    private fun buildWorkoutNotification(
        session: WorkoutSession,
        restTimerState: RestTimerNotificationState,
        weightUnit: String
    ): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val workoutName = if (session.name.isBlank() || session.name == "Empty Workout" || session.name == "Log Workout") {
            "Log Workout"
        } else {
            session.name
        }

        val totalSets = session.exercises.sumOf { it.sets.size }
        val completedSets = session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }

        // Find the current active exercise (first exercise with uncompleted set)
        val activeExercise: WorkoutExercise? = session.exercises.firstOrNull { ex ->
            ex.sets.any { !it.isCompleted }
        } ?: session.exercises.lastOrNull()

        val activeSet = activeExercise?.sets?.firstOrNull { !it.isCompleted }
            ?: activeExercise?.sets?.lastOrNull()

        val activeExerciseName = activeExercise?.exerciseName ?: "General Exercise"
        val setNumberStr = activeSet?.let { "Set ${it.setNumber}" } ?: "Set 1"
        val displayUnit = if (weightUnit == "lbs") "lbs" else "kg"
        val weightStr = activeSet?.weightKg?.let {
            val displayWeight = kgToDisplayWeight(it, displayUnit)
            val formattedWeight = if (displayWeight % 1.0 == 0.0) {
                displayWeight.toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", displayWeight)
            }
            "$formattedWeight $displayUnit"
        } ?: "0 $displayUnit"
        val repsStr = activeSet?.reps?.let { "${it} reps" } ?: "0 reps"

        val title: String
        val contentText: String

        if (restTimerState.isRunning && restTimerState.remainingSecs > 0) {
            val mins = restTimerState.remainingSecs / 60
            val secs = restTimerState.remainingSecs % 60
            title = String.format(Locale.US, "Rest: %02d:%02d — %s", mins, secs, activeExerciseName)
            contentText = "$setNumberStr: $weightStr × $repsStr · Sets: $completedSets/$totalSets"
        } else {
            title = "$workoutName — $activeExerciseName"
            contentText = "$setNumberStr: $weightStr × $repsStr · Sets: $completedSets/$totalSets"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSubText("Set $completedSets/$totalSets")
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        // Add Rest Timer Action Buttons
        if (restTimerState.isRunning && restTimerState.remainingSecs > 0) {
            val minus15Intent = PendingIntent.getBroadcast(
                this, 1, Intent(this, WorkoutNotificationReceiver::class.java).apply { action = WorkoutNotificationReceiver.ACTION_REST_MINUS_15 },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val plus15Intent = PendingIntent.getBroadcast(
                this, 2, Intent(this, WorkoutNotificationReceiver::class.java).apply { action = WorkoutNotificationReceiver.ACTION_REST_PLUS_15 },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val skipIntent = PendingIntent.getBroadcast(
                this, 3, Intent(this, WorkoutNotificationReceiver::class.java).apply { action = WorkoutNotificationReceiver.ACTION_REST_SKIP },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(0, "-15s", minus15Intent)
            builder.addAction(0, "+15s", plus15Intent)
            builder.addAction(0, "Skip", skipIntent)
        }

        return builder.build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val CHANNEL_ID = "rowex_active_workout"
        const val NOTIFICATION_ID = 9001

        fun startService(context: Context) {
            val intent = Intent(context, ActiveWorkoutService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, ActiveWorkoutService::class.java)
            context.stopService(intent)
        }
    }
}
