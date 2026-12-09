package com.example.rowex.data.repository

import com.example.rowex.data.local.dao.WorkoutSessionDao
import com.example.rowex.data.local.entity.WorkoutExerciseEntity
import com.example.rowex.data.local.entity.WorkoutSessionEntity
import com.example.rowex.data.local.entity.WorkoutSetEntity
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class WorkoutSessionRepositoryImpl @Inject constructor(
    private val sessionDao: WorkoutSessionDao
) : WorkoutSessionRepository {

    override fun getAllSessions(): Flow<List<WorkoutSession>> {
        return sessionDao.getAllSessions().map { sessionEntities ->
            sessionEntities.map { sessionEntity ->
                getSessionWithExercises(sessionEntity)
            }
        }
    }

    override suspend fun getSessionById(sessionId: String): WorkoutSession? {
        val sessionEntity = sessionDao.getSessionById(sessionId) ?: return null
        return getSessionWithExercises(sessionEntity)
    }

    override suspend fun getActiveSession(): WorkoutSession? {
        val sessionEntity = sessionDao.getActiveSession() ?: return null
        return getSessionWithExercises(sessionEntity)
    }

    override suspend fun startSession(
        name: String,
        templateId: String?,
        exercises: List<WorkoutExercise>
    ): String {
        val sessionId = UUID.randomUUID().toString()
        val sessionEntity = WorkoutSessionEntity(
            id = sessionId,
            name = name,
            templateId = templateId,
            startTimeEpochMs = System.currentTimeMillis(),
            status = SessionStatus.IN_PROGRESS.name
        )
        sessionDao.insertSession(sessionEntity)

        exercises.forEachIndexed { exIndex, exercise ->
            val workoutExId = UUID.randomUUID().toString()
            val exEntity = WorkoutExerciseEntity(
                id = workoutExId,
                sessionId = sessionId,
                exerciseId = exercise.exerciseId,
                exerciseNameSnapshot = exercise.exerciseName,
                primaryMuscleGroup = exercise.primaryMuscleGroup.name,
                trackingType = exercise.trackingType.name,
                orderIndex = exIndex
            )
            sessionDao.insertExercise(exEntity)

            exercise.sets.forEach { set ->
                val setEntity = WorkoutSetEntity(
                    id = set.id,
                    workoutExerciseId = workoutExId,
                    setNumber = set.setNumber,
                    weightKg = set.weightKg,
                    reps = set.reps,
                    durationSeconds = set.durationSeconds,
                    distanceMeters = set.distanceMeters,
                    setType = set.setType.name,
                    isCompleted = set.isCompleted,
                    completedAtMs = set.completedAtMs,
                    notes = set.notes
                )
                sessionDao.insertSet(setEntity)
            }
        }
        return sessionId
    }

    override suspend fun updateSet(set: WorkoutSet) {
        val setEntity = WorkoutSetEntity(
            id = set.id,
            workoutExerciseId = set.workoutExerciseId,
            setNumber = set.setNumber,
            weightKg = set.weightKg,
            reps = set.reps,
            durationSeconds = set.durationSeconds,
            distanceMeters = set.distanceMeters,
            setType = set.setType.name,
            isCompleted = set.isCompleted,
            completedAtMs = set.completedAtMs,
            notes = set.notes
        )
        sessionDao.updateSet(setEntity)
    }

    override suspend fun updateSessionStatus(sessionId: String, status: SessionStatus) {
        val session = sessionDao.getSessionById(sessionId) ?: return
        val updated = session.copy(
            status = status.name,
            endTimeEpochMs = if (status == SessionStatus.COMPLETED || status == SessionStatus.CANCELLED) System.currentTimeMillis() else null
        )
        sessionDao.updateSession(updated)
    }

    override suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteSession(sessionId)
    }

    private suspend fun getSessionWithExercises(sessionEntity: WorkoutSessionEntity): WorkoutSession {
        val exerciseEntities = sessionDao.getExercisesForSession(sessionEntity.id)
        val workoutExercises = exerciseEntities.map { exEntity ->
            val setEntities = sessionDao.getSetsForExercise(exEntity.id)
            WorkoutExercise(
                id = exEntity.id,
                sessionId = exEntity.sessionId,
                exerciseId = exEntity.exerciseId,
                exerciseName = exEntity.exerciseNameSnapshot,
                primaryMuscleGroup = try { MuscleGroup.valueOf(exEntity.primaryMuscleGroup) } catch (e: Exception) { MuscleGroup.CHEST },
                trackingType = try { TrackingType.valueOf(exEntity.trackingType) } catch (e: Exception) { TrackingType.WEIGHT_REPS },
                orderIndex = exEntity.orderIndex,
                sets = setEntities.map { setEntity ->
                    WorkoutSet(
                        id = setEntity.id,
                        workoutExerciseId = setEntity.workoutExerciseId,
                        setNumber = setEntity.setNumber,
                        weightKg = setEntity.weightKg,
                        reps = setEntity.reps,
                        durationSeconds = setEntity.durationSeconds,
                        distanceMeters = setEntity.distanceMeters,
                        setType = try { SetType.valueOf(setEntity.setType) } catch (e: Exception) { SetType.WORKING },
                        isCompleted = setEntity.isCompleted,
                        completedAtMs = setEntity.completedAtMs,
                        notes = setEntity.notes
                    )
                }
            )
        }

        val statusEnum = try { SessionStatus.valueOf(sessionEntity.status) } catch (e: Exception) { SessionStatus.IN_PROGRESS }

        return WorkoutSession(
            id = sessionEntity.id,
            name = sessionEntity.name,
            templateId = sessionEntity.templateId,
            startTimeEpochMs = sessionEntity.startTimeEpochMs,
            endTimeEpochMs = sessionEntity.endTimeEpochMs,
            status = statusEnum,
            exercises = workoutExercises,
            notes = sessionEntity.notes
        )
    }
}
