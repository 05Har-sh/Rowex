package com.example.rowex.domain.repository

import com.example.rowex.domain.model.BodyMetric
import kotlinx.coroutines.flow.Flow

interface BodyMetricRepository {
    fun getAllMetrics(): Flow<List<BodyMetric>>
    suspend fun saveMetric(metricType: String, value: Double, unit: String)
    suspend fun restoreMetric(metric: BodyMetric)
    suspend fun deleteMetric(id: String)
    suspend fun deleteAllMetrics()
}
