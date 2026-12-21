package com.example.rowex.domain.model

data class WorkoutSession(
    val id: String,
    val name: String,
    val templateId: String? = null,
    val startTimeEpochMs: Long = System.currentTimeMillis(),
    val endTimeEpochMs: Long? = null,
    val status: SessionStatus = SessionStatus.IN_PROGRESS,
    val exercises: List<WorkoutExercise> = emptyList(),
    val notes: String = ""
)

data class WorkoutExercise(
    val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscleGroup: MuscleGroup,
    val trackingType: TrackingType = TrackingType.WEIGHT_REPS,
    val volumeMultiplier: Int = 1,
    val sets: List<WorkoutSet> = emptyList(),
    val orderIndex: Int = 0,
    val notes: String = ""
)

data class WorkoutSet(
    val id: String,
    val workoutExerciseId: String,
    val setNumber: Int,
    val weightKg: Double? = null,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Double? = null,
    val setType: SetType = SetType.WORKING,
    val isCompleted: Boolean = false,
    val completedAtMs: Long? = null,
    val notes: String = ""
)
