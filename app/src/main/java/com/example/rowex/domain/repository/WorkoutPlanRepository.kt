package com.example.rowex.domain.repository

import com.example.rowex.domain.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow

interface WorkoutPlanRepository {
    fun getAllWorkoutPlans(): Flow<List<WorkoutPlan>>
    suspend fun getWorkoutPlanById(planId: String): WorkoutPlan?
    suspend fun saveWorkoutPlan(plan: WorkoutPlan)
    suspend fun duplicatePlan(planId: String)
    suspend fun archivePlan(planId: String, isArchived: Boolean)
    suspend fun deletePlan(planId: String)
    suspend fun deleteAllPlans()
}
