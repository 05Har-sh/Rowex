package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val isArchived: Boolean = false,
    val createdAt: Long
)
