package com.example.rowex.data.timer

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.rowex.MainActivity
import com.example.rowex.R
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class CardioTimerState(
    val isRunning: Boolean = false,
    val startedAtMs: Long = 0L,
    val accumulatedSecs: Int = 0
) {
    fun currentElapsedSecs(nowMs: Long = System.currentTimeMillis()): Int {
        return if (isRunning) {
            accumulatedSecs + ((nowMs - startedAtMs) / 1000L).toInt().coerceAtLeast(0)
        } else {
            accumulatedSecs
        }
    }
}

data class GlobalTimerState(
    val restExerciseName: String = "",
    val restDurationSecs: Int = 90,
    val restRemainingSecs: Int = 0,
    val restRunning: Boolean = false,
    val restStartedAtMs: Long = 0L,

    val swRunning: Boolean = false,
    val swStartTimeMs: Long = 0L,
    val swAccumulatedMs: Long = 0L,

    val timerTargetSecs: Int = 180,
    val timerRemainingSecs: Int = 180,
    val timerRunning: Boolean = false,
    val timerStartedAtMs: Long = 0L,

    val cardioTimers: Map<String, CardioTimerState> = emptyMap(),
    val tickEpochMs: Long = System.currentTimeMillis()
)

@Singleton
class WorkoutTimerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _timerState = MutableStateFlow(GlobalTimerState())
    val timerState: StateFlow<GlobalTimerState> = _timerState.asStateFlow()

    @Volatile
    private var latestProfile: UserProfile = UserProfile()

    init {
        createRestCompleteChannel()

        scope.launch {
            userPreferencesRepository.userProfile.collect { profile ->
                latestProfile = profile
            }
        }

        scope.launch {
            while (true) {
                val current = _timerState.value
                val now = System.currentTimeMillis()

                var newRestRem = current.restRemainingSecs
                var newRestRun = current.restRunning
                var restJustFinished = false
                if (current.restRunning) {
                    val elapsed = ((now - current.restStartedAtMs) / 1000).toInt()
                    newRestRem = (current.restDurationSecs - elapsed).coerceAtLeast(0)
                    if (newRestRem == 0) {
                        newRestRun = false
                        restJustFinished = true
                    }
                }

                var newTimerRem = current.timerRemainingSecs
                var newTimerRun = current.timerRunning
                var countdownJustFinished = false
                if (current.timerRunning) {
                    val elapsed = ((now - current.timerStartedAtMs) / 1000).toInt()
                    newTimerRem = (current.timerTargetSecs - elapsed).coerceAtLeast(0)
                    if (newTimerRem == 0) {
                        newTimerRun = false
                        countdownJustFinished = true
                    }
                }

                val hasRunningCardio = current.cardioTimers.values.any { it.isRunning }

                if (
                    newRestRem != current.restRemainingSecs ||
                    newRestRun != current.restRunning ||
                    newTimerRem != current.timerRemainingSecs ||
                    newTimerRun != current.timerRunning ||
                    hasRunningCardio ||
                    current.swRunning
                ) {
                    _timerState.value = current.copy(
                        restRemainingSecs = newRestRem,
                        restRunning = newRestRun,
                        timerRemainingSecs = newTimerRem,
                        timerRunning = newTimerRun,
                        tickEpochMs = now
                    )
                }

                if (restJustFinished) {
                    onTimerComplete(
                        title = "Rest Complete",
                        body = if (current.restExerciseName.isNotBlank()) {
                            "Time for your next set of ${current.restExerciseName}"
                        } else {
                            "Time for your next set!"
                        }
                    )
                } else if (countdownJustFinished) {
                    onTimerComplete(
                        title = "Timer Complete",
                        body = "Your workout countdown timer has finished."
                    )
                }

                delay(250)
            }
        }
    }

    private fun createRestCompleteChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                REST_ALERT_CHANNEL_ID,
                "Rest Timer Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a rest or workout timer reaches zero"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun onTimerComplete(title: String, body: String) {
        val profile = latestProfile
        if (profile.soundAndHapticsEnabled) {
            playAlertTone()
            triggerVibration()
        }
        if (profile.notificationsEnabled && profile.restTimerNotification) {
            postCompletionNotification(title, body)
        }
    }

    private fun playAlertTone() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            if (ringtone != null) {
                ringtone.play()
                return
            }
        } catch (_: Exception) {
        }
        try {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
        } catch (_: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerVibration() {
        try {
            val pattern = longArrayOf(0, 220, 120, 220)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    v?.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun postCompletionNotification(title: String, body: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val contentIntent = PendingIntent.getActivity(
                context,
                10,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, REST_ALERT_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build()
            nm.notify(REST_ALERT_NOTIFICATION_ID, notif)
        } catch (_: Exception) {
        }
    }

    fun setRestDuration(durationSecs: Int) {
        val current = _timerState.value
        _timerState.value = current.copy(
            restDurationSecs = durationSecs,
            restRemainingSecs = durationSecs
        )
    }

    fun startRestTimer(exerciseName: String, durationSecs: Int) {
        val safeDuration = durationSecs.coerceAtLeast(1)
        val now = System.currentTimeMillis()
        _timerState.value = _timerState.value.copy(
            restExerciseName = exerciseName,
            restDurationSecs = safeDuration,
            restRemainingSecs = safeDuration,
            restStartedAtMs = now,
            restRunning = true
        )
    }

    fun adjustRestTimer(seconds: Int) {
        val current = _timerState.value
        val now = System.currentTimeMillis()
        val newRem = (current.restRemainingSecs + seconds).coerceAtLeast(0)
        val newDur = current.restDurationSecs.coerceAtLeast(newRem)
        val newStarted = now - ((newDur - newRem) * 1000L)

        _timerState.value = current.copy(
            restDurationSecs = newDur,
            restRemainingSecs = newRem,
            restStartedAtMs = newStarted,
            restRunning = newRem > 0
        )
    }

    fun toggleRestTimer() {
        val current = _timerState.value
        val now = System.currentTimeMillis()
        val nextRunning = !current.restRunning
        val newStarted = if (nextRunning) now - ((current.restDurationSecs - current.restRemainingSecs) * 1000L) else current.restStartedAtMs

        _timerState.value = current.copy(
            restRunning = nextRunning,
            restStartedAtMs = newStarted
        )
    }

    fun skipRestTimer() {
        _timerState.value = _timerState.value.copy(
            restRemainingSecs = 0,
            restRunning = false
        )
    }

    fun toggleStopwatch() {
        val current = _timerState.value
        val now = System.currentTimeMillis()
        if (current.swRunning) {
            val acc = current.swAccumulatedMs + (now - current.swStartTimeMs)
            _timerState.value = current.copy(swRunning = false, swAccumulatedMs = acc)
        } else {
            _timerState.value = current.copy(swRunning = true, swStartTimeMs = now)
        }
    }

    fun resetStopwatch() {
        _timerState.value = _timerState.value.copy(
            swRunning = false,
            swStartTimeMs = 0L,
            swAccumulatedMs = 0L
        )
    }

    fun setTimerTarget(secs: Int) {
        _timerState.value = _timerState.value.copy(
            timerTargetSecs = secs,
            timerRemainingSecs = secs,
            timerRunning = false
        )
    }

    fun toggleTimer() {
        val current = _timerState.value
        val now = System.currentTimeMillis()
        if (current.timerRunning) {
            _timerState.value = current.copy(timerRunning = false)
        } else {
            val rem = if (current.timerRemainingSecs <= 0) current.timerTargetSecs else current.timerRemainingSecs
            val started = now - ((current.timerTargetSecs - rem) * 1000L)
            _timerState.value = current.copy(
                timerRemainingSecs = rem,
                timerStartedAtMs = started,
                timerRunning = true
            )
        }
    }

    fun resetTimer() {
        val current = _timerState.value
        _timerState.value = current.copy(
            timerRunning = false,
            timerRemainingSecs = current.timerTargetSecs
        )
    }

    fun syncCardioTimers(exercises: List<Pair<String, Int>>) {
        val currentMap = _timerState.value.cardioTimers.toMutableMap()
        var changed = false
        for ((exerciseId, persistedSecs) in exercises) {
            if (!currentMap.containsKey(exerciseId)) {
                currentMap[exerciseId] = CardioTimerState(
                    isRunning = false,
                    startedAtMs = 0L,
                    accumulatedSecs = persistedSecs.coerceAtLeast(0)
                )
                changed = true
            }
        }
        if (changed) {
            _timerState.value = _timerState.value.copy(cardioTimers = currentMap)
        }
    }

    fun toggleCardioTimer(workoutExerciseId: String): Int {
        val now = System.currentTimeMillis()
        val currentMap = _timerState.value.cardioTimers.toMutableMap()
        val existing = currentMap[workoutExerciseId] ?: CardioTimerState()
        val updated = if (existing.isRunning) {
            val totalSecs = existing.currentElapsedSecs(now)
            CardioTimerState(isRunning = false, startedAtMs = 0L, accumulatedSecs = totalSecs)
        } else {
            CardioTimerState(isRunning = true, startedAtMs = now, accumulatedSecs = existing.accumulatedSecs)
        }
        currentMap[workoutExerciseId] = updated
        _timerState.value = _timerState.value.copy(cardioTimers = currentMap, tickEpochMs = now)
        return updated.accumulatedSecs
    }

    fun setCardioSeconds(workoutExerciseId: String, seconds: Int) {
        val now = System.currentTimeMillis()
        val currentMap = _timerState.value.cardioTimers.toMutableMap()
        val existing = currentMap[workoutExerciseId] ?: CardioTimerState()
        currentMap[workoutExerciseId] = existing.copy(
            startedAtMs = if (existing.isRunning) now else 0L,
            accumulatedSecs = seconds.coerceAtLeast(0)
        )
        _timerState.value = _timerState.value.copy(cardioTimers = currentMap, tickEpochMs = now)
    }

    fun getCardioElapsedSecs(workoutExerciseId: String): Int {
        return _timerState.value.cardioTimers[workoutExerciseId]?.currentElapsedSecs() ?: 0
    }

    fun clearCardioTimers() {
        _timerState.value = _timerState.value.copy(cardioTimers = emptyMap())
    }

    companion object {
        const val REST_ALERT_CHANNEL_ID = "rowex_rest_alerts"
        const val REST_ALERT_NOTIFICATION_ID = 9002
    }
}
