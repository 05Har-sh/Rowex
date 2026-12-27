package com.example.rowex.domain.model

data class WorkoutPlan(
    val id: String,
    val name: String,
    val description: String = "",
    val exercises: List<TemplateExercise> = emptyList(),
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class TemplateExercise(
    val id: String,
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscleGroup: MuscleGroup = MuscleGroup.CHEST,
    val trackingType: TrackingType = TrackingType.WEIGHT_REPS,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val suggestedWeightKg: Double? = null,
    val restDurationSeconds: Int = 90,
    val notes: String = "",
    val orderIndex: Int = 0
)
