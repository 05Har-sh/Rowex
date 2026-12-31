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
            val exercisesByPlanId = workoutPlanDao.getAllTemplateExercises().groupBy { it.planId }
            planEntities.map { planEntity ->
                WorkoutPlan(
                    id = planEntity.id,
                    name = planEntity.name,
                    description = planEntity.description,
                    isArchived = planEntity.isArchived,
                    createdAt = planEntity.createdAt,
                    exercises = exercisesByPlanId[planEntity.id].orEmpty().map { it.toDomain() }
                )
            }
        }
    }

    override suspend fun getWorkoutPlanById(planId: String): WorkoutPlan? {
        val planEntity = workoutPlanDao.getWorkoutPlanById(planId)
        if (planEntity != null) {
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
        return getStarterPlanById(planId)
    }

    private fun getStarterPlanById(planId: String): WorkoutPlan? {
        return when (planId) {
            "starter_push" -> WorkoutPlan(
                id = "starter_push",
                name = "Push Day",
                description = "Chest, Shoulders & Triceps focus",
                exercises = listOf(
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "barbell_bench_press",
                        exerciseName = "Barbell Bench Press",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.CHEST,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 4, targetRepsMin = 8, targetRepsMax = 12, orderIndex = 0
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "overhead_barbell_press",
                        exerciseName = "Overhead Barbell Press",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.SHOULDERS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 8, targetRepsMax = 10, orderIndex = 1
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "incline_db_press",
                        exerciseName = "Incline Dumbbell Press",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.CHEST,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS_EACH,
                        targetSets = 3, targetRepsMin = 10, targetRepsMax = 12, orderIndex = 2
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "triceps_cable_pushdown",
                        exerciseName = "Triceps Cable Pushdown",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.TRICEPS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 12, targetRepsMax = 15, orderIndex = 3
                    )
                )
            )
            "starter_pull" -> WorkoutPlan(
                id = "starter_pull",
                name = "Pull Day",
                description = "Back & Biceps focus",
                exercises = listOf(
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "conventional_deadlift",
                        exerciseName = "Conventional Deadlift",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BACK,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 5, targetRepsMax = 5, orderIndex = 0
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "pull_up",
                        exerciseName = "Pull-Up",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BACK,
                        trackingType = com.example.rowex.domain.model.TrackingType.BW_REPS,
                        targetSets = 3, targetRepsMin = 8, targetRepsMax = 12, orderIndex = 1
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "barbell_row",
                        exerciseName = "Barbell Bent-Over Row",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BACK,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 8, targetRepsMax = 12, orderIndex = 2
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "barbell_ez_curl",
                        exerciseName = "Barbell / EZ-Bar Curl",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BICEPS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 10, targetRepsMax = 12, orderIndex = 3
                    )
                )
            )
            "starter_legs" -> WorkoutPlan(
                id = "starter_legs",
                name = "Legs & Core",
                description = "Quads, Hamstrings & Calves",
                exercises = listOf(
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "barbell_back_squat",
                        exerciseName = "Barbell Back Squat",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.LEGS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 4, targetRepsMin = 8, targetRepsMax = 10, orderIndex = 0
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "romanian_deadlift",
                        exerciseName = "Romanian Deadlift (RDL)",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.GLUTES,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 10, targetRepsMax = 12, orderIndex = 1
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "leg_extension",
                        exerciseName = "Leg Extension",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.LEGS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 12, targetRepsMax = 15, orderIndex = 2
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "standing_calf_raise",
                        exerciseName = "Standing Calf Raise",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.LEGS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 4, targetRepsMin = 12, targetRepsMax = 15, orderIndex = 3
                    )
                )
            )
            "starter_upper" -> WorkoutPlan(
                id = "starter_upper",
                name = "Upper Body",
                description = "Chest, Back & Arms Hypertrophy",
                exercises = listOf(
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "barbell_bench_press",
                        exerciseName = "Barbell Bench Press",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.CHEST,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 4, targetRepsMin = 8, targetRepsMax = 12, orderIndex = 0
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "pull_up",
                        exerciseName = "Pull-Up",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BACK,
                        trackingType = com.example.rowex.domain.model.TrackingType.BW_REPS,
                        targetSets = 4, targetRepsMin = 8, targetRepsMax = 12, orderIndex = 1
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "overhead_barbell_press",
                        exerciseName = "Overhead Barbell Press",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.SHOULDERS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS,
                        targetSets = 3, targetRepsMin = 8, targetRepsMax = 10, orderIndex = 2
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "single_arm_db_row",
                        exerciseName = "Single-Arm Dumbbell Row",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BACK,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS_EACH,
                        targetSets = 3, targetRepsMin = 10, targetRepsMax = 12, orderIndex = 3
                    ),
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = "db_bicep_curl",
                        exerciseName = "Dumbbell Bicep Curl",
                        primaryMuscleGroup = com.example.rowex.domain.model.MuscleGroup.BICEPS,
                        trackingType = com.example.rowex.domain.model.TrackingType.WEIGHT_REPS_EACH,
                        targetSets = 3, targetRepsMin = 10, targetRepsMax = 12, orderIndex = 4
                    )
                )
            )
            else -> null
        }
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
                primaryMuscleGroup = ex.primaryMuscleGroup.name,
                trackingType = ex.trackingType.name,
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

    override suspend fun deleteAllPlans() {
        workoutPlanDao.deleteAllPlans()
    }

    private fun TemplateExerciseEntity.toDomain(): TemplateExercise {
        return TemplateExercise(
            id = id,
            exerciseId = exerciseId,
            exerciseName = exerciseNameSnapshot,
            primaryMuscleGroup = try {
                com.example.rowex.domain.model.MuscleGroup.valueOf(primaryMuscleGroup)
            } catch (e: Exception) {
                com.example.rowex.domain.model.MuscleGroup.CHEST
            },
            trackingType = try {
                com.example.rowex.domain.model.TrackingType.valueOf(trackingType)
            } catch (e: Exception) {
                com.example.rowex.domain.model.TrackingType.WEIGHT_REPS
            },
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
