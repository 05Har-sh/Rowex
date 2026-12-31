package com.example.rowex.ui.exercises

import com.example.rowex.domain.model.EquipmentCategory
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.ExerciseCategory
import com.example.rowex.domain.model.MuscleGroup
import com.example.rowex.domain.model.TrackingType
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomExerciseEditingTest {

    @Test
    fun `custom exercise maps to an edit form with its values and id`() {
        val exercise = Exercise(
            id = "custom_pull_up",
            name = "Band-Assisted Pull-Up",
            primaryMuscleGroup = MuscleGroup.BACK,
            equipment = EquipmentCategory.PULL_UP_BAR,
            category = ExerciseCategory.BACK,
            instructions = "Lats, Upper Back",
            trackingType = TrackingType.BW_REPS,
            aliases = listOf("banded"),
            isCustom = true
        )

        val state = exercise.toCustomBuilderState()

        assertEquals(exercise.id, state.editingId)
        assertEquals(exercise.name, state.name)
        assertEquals("Pull-up Bar", state.selectedEquipment)
        assertEquals(listOf("banded"), state.customMetrics)
        assertEquals(setOf("Lats", "Upper Back"), state.subgroups)
    }

    @Test
    fun `custom equipment label is retained when opening edit form`() {
        val exercise = Exercise(
            id = "custom_cable",
            name = "Cable Variation",
            primaryMuscleGroup = MuscleGroup.BACK,
            equipment = EquipmentCategory.OTHER,
            equipmentLabel = "Suspension Trainer",
            category = ExerciseCategory.BACK,
            instructions = "",
            isCustom = true
        )

        val state = exercise.toCustomBuilderState()

        assertEquals("Suspension Trainer", state.selectedEquipment)
        assertEquals(true, state.equipmentOptions.contains("Suspension Trainer"))
    }
}
