package com.example.rowex.domain.repository

import com.example.rowex.data.local.entity.BodyMetricEntity
import kotlinx.coroutines.flow.Flow

interface BodyMetricRepository {
    fun getAllMetrics(): Flow<List<BodyMetricEntity>>
    suspend fun saveMetric(metricType: String, value: Double, unit: String)
    suspend fun deleteMetric(id: String)
    suspend fun deleteAllMetrics()
}
