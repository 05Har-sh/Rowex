package com.example.rowex.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutMetricsTest {

    @Test
    fun `volume counts completed working sets and applies exercise multiplier`() {
        val exercise = workoutExercise(volumeMultiplier = 2)

        assertEquals(800.0, calculateSetVolumeKg(exercise, set(weightKg = 40.0, reps = 10)), 0.0)
        assertEquals(0.0, calculateSetVolumeKg(exercise, set(weightKg = 40.0, reps = 10, isCompleted = false)), 0.0)
        assertEquals(0.0, calculateSetVolumeKg(exercise, set(weightKg = 40.0, reps = 10, setType = SetType.WARMUP)), 0.0)
    }

    @Test
    fun `epley estimate requires a supported completed working set`() {
        val workingSet = set(weightKg = 60.0, reps = 5)

        assertEquals(70.0, estimateEpley1RmKg(workingSet, supports1RM = true)!!, 0.0)
        assertNull(estimateEpley1RmKg(workingSet, supports1RM = false))
        assertNull(estimateEpley1RmKg(workingSet.copy(setType = SetType.WARMUP), supports1RM = true))
        assertNull(estimateEpley1RmKg(workingSet.copy(isCompleted = false), supports1RM = true))
    }

    private fun workoutExercise(volumeMultiplier: Int) = WorkoutExercise(
        id = "exercise",
        sessionId = "session",
        exerciseId = "catalog-exercise",
        exerciseName = "Test Exercise",
        primaryMuscleGroup = MuscleGroup.CHEST,
        volumeMultiplier = volumeMultiplier
    )

    private fun set(
        weightKg: Double,
        reps: Int,
        isCompleted: Boolean = true,
        setType: SetType = SetType.WORKING
    ) = WorkoutSet(
        id = "set",
        workoutExerciseId = "exercise",
        setNumber = 1,
        weightKg = weightKg,
        reps = reps,
        isCompleted = isCompleted,
        setType = setType
    )
}
