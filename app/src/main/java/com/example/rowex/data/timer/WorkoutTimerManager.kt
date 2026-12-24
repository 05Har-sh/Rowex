package com.example.rowex.data.timer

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

data class GlobalTimerState(
    val restExerciseName: String = "",
    val restDurationSecs: Int = 60,
    val restRemainingSecs: Int = 0,
    val restRunning: Boolean = false,
    val restStartedAtMs: Long = 0L,

    val swRunning: Boolean = false,
    val swStartTimeMs: Long = 0L,
    val swAccumulatedMs: Long = 0L,

    val timerTargetSecs: Int = 180,
    val timerRemainingSecs: Int = 180,
    val timerRunning: Boolean = false,
    val timerStartedAtMs: Long = 0L
)

@Singleton
class WorkoutTimerManager @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _timerState = MutableStateFlow(GlobalTimerState())
    val timerState: StateFlow<GlobalTimerState> = _timerState.asStateFlow()

    init {
        scope.launch {
            while (true) {
                val current = _timerState.value
                val now = System.currentTimeMillis()

                var newRestRem = current.restRemainingSecs
                var newRestRun = current.restRunning
                if (current.restRunning) {
                    val elapsed = ((now - current.restStartedAtMs) / 1000).toInt()
                    newRestRem = (current.restDurationSecs - elapsed).coerceAtLeast(0)
                    if (newRestRem == 0) {
                        newRestRun = false
                    }
                }

                var newTimerRem = current.timerRemainingSecs
                var newTimerRun = current.timerRunning
                if (current.timerRunning) {
                    val elapsed = ((now - current.timerStartedAtMs) / 1000).toInt()
                    newTimerRem = (current.timerTargetSecs - elapsed).coerceAtLeast(0)
                    if (newTimerRem == 0) {
                        newTimerRun = false
                    }
                }

                _timerState.value = current.copy(
                    restRemainingSecs = newRestRem,
                    restRunning = newRestRun,
                    timerRemainingSecs = newTimerRem,
                    timerRunning = newTimerRun
                )

                delay(250)
            }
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
        val now = System.currentTimeMillis()
        _timerState.value = _timerState.value.copy(
            restExerciseName = exerciseName,
            restDurationSecs = durationSecs,
            restRemainingSecs = durationSecs,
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
}
