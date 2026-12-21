package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val primaryMuscleGroup: String,
    val secondaryMuscles: String = "",
    val equipment: String = "BARBELL",
    val category: String = "",
    val instructions: String = "",
    val trackingType: String = "WEIGHT_REPS",
    val isFavorite: Boolean = false,
    val isRecentlyUsed: Boolean = false,
    val aliases: String = "",
    val primaryMuscles: String = "",
    val mechanics: String = "COMPOUND",
    val difficulty: String = "BEG",
    val isUnilateral: Boolean = false,
    val volumeMultiplier: Int = 1,
    val supports1RM: Boolean = false,
    val defaultRestSec: Int = 90,
    val howTo: String = "",
    val commonMistakes: String = "",
    val breathingCue: String = "",
    val alternativeIds: String = "",
    val isCustom: Boolean = false
)
