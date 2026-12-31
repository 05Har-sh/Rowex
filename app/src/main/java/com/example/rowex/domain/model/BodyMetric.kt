package com.example.rowex.domain.model

data class BodyMetric(
    val id: String,
    val metricType: String,
    val value: Double,
    val unit: String,
    val timestampMs: Long
)
