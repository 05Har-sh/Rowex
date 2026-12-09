package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val templateId: String? = null,
    val startTimeEpochMs: Long,
    val endTimeEpochMs: Long? = null,
    val status: String,
    val notes: String = ""
)
