package com.example.rowex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.rowex.data.local.entity.TemplateExerciseEntity
import com.example.rowex.data.local.entity.WorkoutPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutPlanDao {
    @Query(
        """
        SELECT DISTINCT p.* FROM workout_plans AS p
        LEFT JOIN template_exercises AS te ON te.planId = p.id
        WHERE p.isArchived = 0
        """
    )
    fun getAllWorkoutPlans(): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    suspend fun getWorkoutPlanById(planId: String): WorkoutPlanEntity?

    @Query("SELECT * FROM template_exercises WHERE planId = :planId ORDER BY orderIndex ASC")
    suspend fun getTemplateExercisesForPlan(planId: String): List<TemplateExerciseEntity>

    @Query("SELECT * FROM template_exercises ORDER BY planId, orderIndex")
    suspend fun getAllTemplateExercises(): List<TemplateExerciseEntity>

    @Upsert
    suspend fun insertWorkoutPlan(plan: WorkoutPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplateExercises(exercises: List<TemplateExerciseEntity>)

    @Query("DELETE FROM template_exercises WHERE planId = :planId")
    suspend fun deleteTemplateExercisesForPlan(planId: String)

    @Query("UPDATE workout_plans SET isArchived = :isArchived WHERE id = :planId")
    suspend fun updateArchivedStatus(planId: String, isArchived: Boolean)

    @Query("DELETE FROM workout_plans WHERE id = :planId")
    suspend fun deleteWorkoutPlan(planId: String)

    @Query("DELETE FROM workout_plans")
    suspend fun deleteAllPlans()
}
