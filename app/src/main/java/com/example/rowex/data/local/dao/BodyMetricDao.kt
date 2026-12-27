package com.example.rowex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.rowex.data.local.entity.BodyMetricEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyMetricDao {
    @Query("SELECT * FROM body_metrics ORDER BY timestampMs DESC")
    fun getAllMetrics(): Flow<List<BodyMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: BodyMetricEntity)

    @Query("DELETE FROM body_metrics WHERE id = :id")
    suspend fun deleteMetric(id: String)

    @Query("DELETE FROM body_metrics")
    suspend fun deleteAllMetrics()
}
