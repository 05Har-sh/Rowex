package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutExerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey
    val id: String,
    val workoutExerciseId: String,
    val setNumber: Int,
    val weightKg: Double? = null,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Double? = null,
    val setType: String = "WORKING",
    val isCompleted: Boolean = false,
    val completedAtMs: Long? = null,
    val notes: String = "",
    val rpe: Float? = null,
    val elevationMeters: Double? = null,
    val inclinePct: Float? = null,
    val resistanceLevel: Int? = null,
    val avgHr: Int? = null,
    val cadence: Int? = null,
    val avgWatts: Int? = null,
    val poolLengthMeters: Int? = null,
    val laps: Int? = null,
    val strokeType: String? = null,
    val damper: Int? = null,
    val floors: Int? = null,
    val jumps: Int? = null,
    val rounds: Int? = null,
    val restSec: Int? = null,
    val cardioMode: String? = null
)
