package com.example.rowex.ui.progress

import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ProgressActivityTest {

    @Test
    fun `last seven day activity counts completed sets on actual workout dates`() {
        val now = Calendar.getInstance().apply {
            set(2025, Calendar.JANUARY, 7, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayStart = (Calendar.getInstance().apply { timeInMillis = now }).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val yesterdayStart = (Calendar.getInstance().apply { timeInMillis = todayStart }).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis

        val activity = buildLastSevenDaysActivity(
            sessions = listOf(
                session("today", todayStart + 60_000, SessionStatus.COMPLETED, completedSetCount = 2),
                session("yesterday", yesterdayStart + 60_000, SessionStatus.COMPLETED, completedSetCount = 1),
                session("cancelled", todayStart + 120_000, SessionStatus.CANCELLED, completedSetCount = 5)
            ),
            nowMs = now
        )

        assertEquals(7, activity.size)
        assertEquals(1, activity[5].completedSetCount)
        assertEquals(2, activity[6].completedSetCount)
        assertEquals(0, activity.take(5).sumOf { it.completedSetCount })
    }

    private fun session(
        id: String,
        startTimeMs: Long,
        status: SessionStatus,
        completedSetCount: Int
    ) = WorkoutSession(
        id = id,
        name = id,
        startTimeEpochMs = startTimeMs,
        status = status,
        exercises = listOf(
            WorkoutExercise(
                id = "$id-exercise",
                sessionId = id,
                exerciseId = "test-exercise",
                exerciseName = "Test Exercise",
                primaryMuscleGroup = MuscleGroup.CHEST,
                trackingType = TrackingType.WEIGHT_REPS,
                sets = List(completedSetCount) { index ->
                    WorkoutSet(
                        id = "$id-set-$index",
                        workoutExerciseId = "$id-exercise",
                        setNumber = index + 1,
                        isCompleted = true
                    )
                }
            )
        )
    )
}
