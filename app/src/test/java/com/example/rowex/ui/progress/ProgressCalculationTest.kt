package com.example.rowex.ui.progress

import com.example.rowex.domain.model.EquipmentCategory
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.ExerciseCategory
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressCalculationTest {

    @Test
    fun `progress groups by exercise id excludes warmups and gates epley by catalog support`() {
        val sessions = listOf(
            WorkoutSession(
                id = "session",
                name = "Workout",
                status = SessionStatus.COMPLETED,
                exercises = listOf(
                    workoutExercise(
                        exerciseId = "supported",
                        sets = listOf(
                            set(40.0, 10),
                            set(50.0, 10, setType = SetType.WARMUP),
                            set(100.0, 1, isCompleted = false)
                        ),
                        volumeMultiplier = 2
                    ),
                    workoutExercise(
                        exerciseId = "unsupported",
                        sets = listOf(set(30.0, 5))
                    )
                )
            )
        )
        val catalog = listOf(
            catalogExercise("supported", supports1RM = true),
            catalogExercise("unsupported", supports1RM = false)
        )

        val result = calculateProgress(sessions, catalog, weightUnit = "lbs")

        assertEquals(950.0, result.totalVolumeLiftedKg, 0.0)
        assertEquals("lbs", result.weightUnit)
        assertEquals(2, result.exerciseSummaries.size)
        assertTrue(result.exerciseSummaries.all { it.exerciseName == "Same Name" })
        val supported = result.exerciseSummaries.single { it.exerciseId == "supported" }
        assertEquals(40.0, supported.maxWeightKg, 0.0)
        assertEquals(53.3333333333, supported.maxEstimated1Rm, 0.000001)
        assertTrue(supported.supports1RM)
        assertEquals(1, supported.totalSetsCompleted)
        val unsupported = result.exerciseSummaries.single { it.exerciseId == "unsupported" }
        assertEquals(0.0, unsupported.maxEstimated1Rm, 0.0)
        assertFalse(unsupported.supports1RM)
    }

    private fun workoutExercise(
        exerciseId: String,
        sets: List<WorkoutSet>,
        volumeMultiplier: Int = 1
    ) = WorkoutExercise(
        id = "$exerciseId-workout",
        sessionId = "session",
        exerciseId = exerciseId,
        exerciseName = "Same Name",
        primaryMuscleGroup = MuscleGroup.BACK,
        trackingType = TrackingType.WEIGHT_REPS,
        volumeMultiplier = volumeMultiplier,
        sets = sets
    )

    private fun set(
        weightKg: Double,
        reps: Int,
        isCompleted: Boolean = true,
        setType: SetType = SetType.WORKING
    ) = WorkoutSet(
        id = "set-${weightKg}-${setType.name}",
        workoutExerciseId = "exercise",
        setNumber = 1,
        weightKg = weightKg,
        reps = reps,
        isCompleted = isCompleted,
        setType = setType
    )

    private fun catalogExercise(id: String, supports1RM: Boolean) = Exercise(
        id = id,
        name = "Same Name",
        primaryMuscleGroup = MuscleGroup.BACK,
        equipment = EquipmentCategory.BARBELL,
        category = ExerciseCategory.BACK,
        instructions = "",
        supports1RM = supports1RM
    )
}
