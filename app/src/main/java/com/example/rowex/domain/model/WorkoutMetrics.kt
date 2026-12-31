package com.example.rowex.domain.model

fun calculateSetVolumeKg(exercise: WorkoutExercise, set: WorkoutSet): Double {
    if (!set.isCompleted || set.setType == SetType.WARMUP) return 0.0
    val weightKg = set.weightKg?.takeIf { it > 0.0 } ?: return 0.0
    val reps = set.reps?.takeIf { it > 0 } ?: return 0.0
    return weightKg * reps * exercise.volumeMultiplier.coerceAtLeast(1)
}

fun estimateEpley1RmKg(set: WorkoutSet, supports1RM: Boolean): Double? {
    if (!supports1RM || !set.isCompleted || set.setType == SetType.WARMUP) return null
    val weightKg = set.weightKg?.takeIf { it > 0.0 } ?: return null
    val reps = set.reps?.takeIf { it > 0 } ?: return null
    return weightKg * (1.0 + reps.toDouble() / 30.0)
}
