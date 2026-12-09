package com.example.rowex.domain.model

data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscleGroup: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: EquipmentCategory,
    val category: ExerciseCategory,
    val instructions: String,
    val trackingType: TrackingType = TrackingType.WEIGHT_REPS,
    val isFavorite: Boolean = false,
    val isRecentlyUsed: Boolean = false
)
