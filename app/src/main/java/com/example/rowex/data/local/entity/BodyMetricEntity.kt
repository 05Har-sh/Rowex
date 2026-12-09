package com.example.rowex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "body_metrics")
data class BodyMetricEntity(
    @PrimaryKey
    val id: String,
    val metricType: String,
    val value: Double,
    val unit: String,
    val timestampMs: Long
)
