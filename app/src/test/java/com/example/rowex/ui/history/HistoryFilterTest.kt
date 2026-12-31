package com.example.rowex.ui.history

import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFilterTest {

    @Test
    fun `history filter matches session and exercise names and date range`() {
        val sessions = listOf(
            session("squat-session", "Squat Day", "Back Squat", 200L),
            session("run-session", "Cardio", "Treadmill Run", 100L)
        )

        assertEquals(listOf("squat-session"), filterHistorySessions(sessions, "back").map { it.id })
        assertEquals(listOf("run-session"), filterHistorySessions(sessions, "Cardio").map { it.id })
        assertEquals(listOf("squat-session"), filterHistorySessions(sessions, "", fromEpochMs = 150L).map { it.id })
    }

    private fun session(id: String, name: String, exerciseName: String, startMs: Long) =
        WorkoutSession(
            id = id,
            name = name,
            startTimeEpochMs = startMs,
            status = SessionStatus.COMPLETED,
            exercises = listOf(
                WorkoutExercise(
                    id = "$id-exercise",
                    sessionId = id,
                    exerciseId = exerciseName,
                    exerciseName = exerciseName,
                    primaryMuscleGroup = MuscleGroup.BACK,
                    trackingType = TrackingType.WEIGHT_REPS
                )
            )
        )
}
