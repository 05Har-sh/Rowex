package com.example.rowex.ui.active

import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.WorkoutSet
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSetEntryTest {

    @Test
    fun `cardio extension data makes a set a non-empty entry`() {
        val emptySet = WorkoutSet(id = "empty", workoutExerciseId = "exercise", setNumber = 1)
        val cardioSet = emptySet.copy(elevationMeters = 12.0, avgWatts = 180)

        assertFalse(emptySet.hasEntryData(TrackingType.CARDIO_RUN))
        assertTrue(cardioSet.hasEntryData(TrackingType.CARDIO_RUN))
    }
}
