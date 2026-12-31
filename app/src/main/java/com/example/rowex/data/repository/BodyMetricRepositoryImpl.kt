package com.example.rowex.data.repository

import com.example.rowex.data.local.dao.BodyMetricDao
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.domain.model.BodyMetric
import com.example.rowex.domain.repository.BodyMetricRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class BodyMetricRepositoryImpl @Inject constructor(
    private val bodyMetricDao: BodyMetricDao
) : BodyMetricRepository {

    override fun getAllMetrics(): Flow<List<BodyMetric>> {
        return bodyMetricDao.getAllMetrics().map { metrics ->
            metrics.map { it.toDomain() }
        }
    }

    override suspend fun saveMetric(metricType: String, value: Double, unit: String) {
        val entity = BodyMetricEntity(
            id = UUID.randomUUID().toString(),
            metricType = metricType,
            value = value,
            unit = unit,
            timestampMs = System.currentTimeMillis()
        )
        bodyMetricDao.insertMetric(entity)
    }

    override suspend fun restoreMetric(metric: BodyMetric) {
        bodyMetricDao.insertMetric(metric.toEntity())
    }

    override suspend fun deleteMetric(id: String) {
        bodyMetricDao.deleteMetric(id)
    }

    override suspend fun deleteAllMetrics() {
        bodyMetricDao.deleteAllMetrics()
    }

    private fun BodyMetricEntity.toDomain() = BodyMetric(
        id = id,
        metricType = metricType,
        value = value,
        unit = unit,
        timestampMs = timestampMs
    )

    private fun BodyMetric.toEntity() = BodyMetricEntity(
        id = id,
        metricType = metricType,
        value = value,
        unit = unit,
        timestampMs = timestampMs
    )
}
