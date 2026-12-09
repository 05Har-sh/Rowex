package com.example.rowex.data.repository

import com.example.rowex.data.local.dao.WorkoutPlanDao
import com.example.rowex.data.local.entity.TemplateExerciseEntity
import com.example.rowex.data.local.entity.WorkoutPlanEntity
import com.example.rowex.domain.model.TemplateExercise
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.repository.WorkoutPlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class WorkoutPlanRepositoryImpl @Inject constructor(
    private val workoutPlanDao: WorkoutPlanDao
) : WorkoutPlanRepository {

    override fun getAllWorkoutPlans(): Flow<List<WorkoutPlan>> {
        return workoutPlanDao.getAllWorkoutPlans().map { planEntities ->
            planEntities.map { planEntity ->
                val templateExercises = workoutPlanDao.getTemplateExercisesForPlan(planEntity.id)
                WorkoutPlan(
                    id = planEntity.id,
                    name = planEntity.name,
                    description = planEntity.description,
                    isArchived = planEntity.isArchived,
                    createdAt = planEntity.createdAt,
                    exercises = templateExercises.map { it.toDomain() }
                )
            }
        }
    }

    override suspend fun getWorkoutPlanById(planId: String): WorkoutPlan? {
        val planEntity = workoutPlanDao.getWorkoutPlanById(planId) ?: return null
        val templateExercises = workoutPlanDao.getTemplateExercisesForPlan(planId)
        return WorkoutPlan(
            id = planEntity.id,
            name = planEntity.name,
            description = planEntity.description,
            isArchived = planEntity.isArchived,
            createdAt = planEntity.createdAt,
            exercises = templateExercises.map { it.toDomain() }
        )
    }

    override suspend fun saveWorkoutPlan(plan: WorkoutPlan) {
        val planEntity = WorkoutPlanEntity(
            id = plan.id,
            name = plan.name,
            description = plan.description,
            isArchived = plan.isArchived,
            createdAt = plan.createdAt
        )
        workoutPlanDao.insertWorkoutPlan(planEntity)
        workoutPlanDao.deleteTemplateExercisesForPlan(plan.id)
        val exerciseEntities = plan.exercises.mapIndexed { index, ex ->
            TemplateExerciseEntity(
                id = ex.id,
                planId = plan.id,
                exerciseId = ex.exerciseId,
                exerciseNameSnapshot = ex.exerciseName,
                targetSets = ex.targetSets,
                targetRepsMin = ex.targetRepsMin,
                targetRepsMax = ex.targetRepsMax,
                suggestedWeightKg = ex.suggestedWeightKg,
                restDurationSeconds = ex.restDurationSeconds,
                notes = ex.notes,
                orderIndex = index
            )
        }
        workoutPlanDao.insertTemplateExercises(exerciseEntities)
    }

    override suspend fun duplicatePlan(planId: String) {
        val original = getWorkoutPlanById(planId) ?: return
        val newPlanId = UUID.randomUUID().toString()
        val duplicatedPlan = original.copy(
            id = newPlanId,
            name = "${original.name} (Copy)",
            createdAt = System.currentTimeMillis(),
            exercises = original.exercises.map { it.copy(id = UUID.randomUUID().toString()) }
        )
        saveWorkoutPlan(duplicatedPlan)
    }

    override suspend fun archivePlan(planId: String, isArchived: Boolean) {
        workoutPlanDao.updateArchivedStatus(planId, isArchived)
    }

    override suspend fun deletePlan(planId: String) {
        workoutPlanDao.deleteWorkoutPlan(planId)
    }

    private fun TemplateExerciseEntity.toDomain(): TemplateExercise {
        return TemplateExercise(
            id = id,
            exerciseId = exerciseId,
            exerciseName = exerciseNameSnapshot,
            targetSets = targetSets,
            targetRepsMin = targetRepsMin,
            targetRepsMax = targetRepsMax,
            suggestedWeightKg = suggestedWeightKg,
            restDurationSeconds = restDurationSeconds,
            notes = notes,
            orderIndex = orderIndex
        )
    }
}
