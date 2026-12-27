package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "template_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId"), Index("exerciseId")]
)
data class TemplateExerciseEntity(
    @PrimaryKey
    val id: String,
    val planId: String,
    val exerciseId: String,
    val exerciseNameSnapshot: String,
    val primaryMuscleGroup: String = "CHEST",
    val trackingType: String = "WEIGHT_REPS",
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val suggestedWeightKg: Double? = null,
    val restDurationSeconds: Int = 90,
    val notes: String = "",
    val orderIndex: Int = 0
)
