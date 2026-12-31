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
    val isRecentlyUsed: Boolean = false,
    val aliases: List<String> = emptyList(),
    val primaryMuscles: List<String> = emptyList(),
    val mechanics: Mechanics = Mechanics.COMPOUND,
    val difficulty: Difficulty = Difficulty.BEG,
    val isUnilateral: Boolean = false,
    val volumeMultiplier: Int = 1,
    val supports1RM: Boolean = false,
    val defaultRestSec: Int = 90,
    val howTo: String = "",
    val commonMistakes: String = "",
    val breathingCue: String = "",
    val alternativeIds: List<String> = emptyList(),
    val isCustom: Boolean = false,
    val equipmentLabel: String? = null
)
