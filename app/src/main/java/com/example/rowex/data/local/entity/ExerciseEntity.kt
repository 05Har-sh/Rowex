package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val primaryMuscleGroup: String,
    val secondaryMuscles: String, // comma-separated
    val equipment: String,
    val category: String,
    val instructions: String,
    val trackingType: String,
    val isFavorite: Boolean = false,
    val isRecentlyUsed: Boolean = false
)
