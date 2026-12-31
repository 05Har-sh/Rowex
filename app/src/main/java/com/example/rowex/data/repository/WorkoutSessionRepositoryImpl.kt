package com.example.rowex.data.repository

import com.example.rowex.data.local.dao.ExerciseDao
import com.example.rowex.data.local.dao.WorkoutSessionDao
import com.example.rowex.data.local.entity.WorkoutExerciseEntity
import com.example.rowex.data.local.entity.WorkoutSessionEntity
import com.example.rowex.data.local.entity.WorkoutSetEntity
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class WorkoutSessionRepositoryImpl @Inject constructor(
    private val sessionDao: WorkoutSessionDao,
    private val exerciseDao: ExerciseDao
) : WorkoutSessionRepository {

    override fun getAllSessions(): Flow<List<WorkoutSession>> {
        return sessionDao.getAllSessions().map { sessionEntities ->
            val exerciseEntitiesBySessionId = sessionDao.getAllWorkoutExercises().groupBy { it.sessionId }
            val setEntitiesByExerciseId = sessionDao.getAllWorkoutSets().groupBy { it.workoutExerciseId }
            val exerciseCatalog = exerciseDao.getAllExercises().first().associateBy { it.id }
            sessionEntities.map { sessionEntity ->
                sessionEntity.toDomain(
                    exerciseEntities = exerciseEntitiesBySessionId[sessionEntity.id].orEmpty(),
                    setEntitiesByExerciseId = setEntitiesByExerciseId,
                    exerciseCatalog = exerciseCatalog
                )
            }
        }
    }

    override fun observeActiveSession(): Flow<WorkoutSession?> {
        return sessionDao.observeActiveSession().map { sessionEntity ->
            sessionEntity?.let { getSessionWithExercises(it) }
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
            insertWorkoutExercise(sessionId, exercise, exIndex)
        }
        return sessionId
    }

    override suspend fun restoreSession(session: WorkoutSession): String {
        val sessionId = session.id.ifBlank { UUID.randomUUID().toString() }
        val sessionEntity = WorkoutSessionEntity(
            id = sessionId,
            name = session.name,
            templateId = session.templateId,
            startTimeEpochMs = session.startTimeEpochMs,
            endTimeEpochMs = session.endTimeEpochMs,
            status = session.status.name,
            notes = session.notes
        )
        sessionDao.insertSession(sessionEntity)

        session.exercises.forEachIndexed { exIndex, exercise ->
            val workoutExerciseId = exercise.id.ifBlank { UUID.randomUUID().toString() }
            sessionDao.insertExercise(
                WorkoutExerciseEntity(
                    id = workoutExerciseId,
                    sessionId = sessionId,
                    exerciseId = exercise.exerciseId,
                    exerciseNameSnapshot = exercise.exerciseName,
                    primaryMuscleGroup = exercise.primaryMuscleGroup.name,
                    trackingType = exercise.trackingType.name,
                    orderIndex = exercise.orderIndex.takeIf { it >= 0 } ?: exIndex,
                    notes = exercise.notes
                )
            )
            val sets = exercise.sets.map { set ->
                set.copy(id = set.id.ifBlank { UUID.randomUUID().toString() })
                    .toEntity(workoutExerciseIdOverride = workoutExerciseId)
            }
            if (sets.isNotEmpty()) {
                sessionDao.insertSets(sets)
            }
        }
        return sessionId
    }

    override suspend fun addExercises(sessionId: String, exercises: List<Exercise>) {
        val existing = sessionDao.getExercisesForSession(sessionId)
        exercises.distinctBy { it.id }
            .filterNot { exercise -> existing.any { it.exerciseId == exercise.id } }
            .forEachIndexed { index, exercise ->
                val workoutExercise = WorkoutExercise(
                    id = UUID.randomUUID().toString(),
                    sessionId = sessionId,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    primaryMuscleGroup = exercise.primaryMuscleGroup,
                    trackingType = exercise.trackingType,
                    volumeMultiplier = exercise.volumeMultiplier,
                    orderIndex = existing.size + index,
                    sets = listOf(
                        WorkoutSet(
                            id = UUID.randomUUID().toString(),
                            workoutExerciseId = "",
                            setNumber = 1
                        )
                    )
                )
                insertWorkoutExercise(sessionId, workoutExercise, existing.size + index)
            }
    }

    override suspend fun addSet(exerciseId: String, set: WorkoutSet) {
        sessionDao.insertSet(set.toEntity(workoutExerciseIdOverride = exerciseId))
    }

    override suspend fun updateSet(set: WorkoutSet) {
        sessionDao.updateSet(set.toEntity())

        // Touch parent session so flows observing getAllSessions() emit instantly
        val exercise = sessionDao.getExerciseById(set.workoutExerciseId)
        if (exercise != null) {
            val session = sessionDao.getSessionById(exercise.sessionId)
            if (session != null) {
                sessionDao.updateSession(session)
            }
        }
    }

    override suspend fun updateSessionStatus(sessionId: String, status: SessionStatus) {
        val session = sessionDao.getSessionById(sessionId) ?: return
        val updated = session.copy(
            status = status.name,
            endTimeEpochMs = if (status == SessionStatus.COMPLETED || status == SessionStatus.CANCELLED) System.currentTimeMillis() else null
        )
        sessionDao.updateSession(updated)
    }

    override suspend fun updateExerciseNotes(exerciseId: String, notes: String) {
        val exercise = sessionDao.getExerciseById(exerciseId) ?: return
        sessionDao.updateExercise(exercise.copy(notes = notes))
    }

    override suspend fun updateSessionDetails(sessionId: String, name: String, notes: String) {
        val session = sessionDao.getSessionById(sessionId) ?: return
        sessionDao.updateSession(session.copy(name = name, notes = notes))
    }

    override suspend fun reorderExercises(exercises: List<WorkoutExercise>) {
        exercises.forEachIndexed { index, exercise ->
            sessionDao.updateExerciseOrderIndex(exercise.id, index)
        }
    }

    override suspend fun removeSet(setId: String) {
        sessionDao.deleteSet(setId)
    }

    override suspend fun removeExercise(exerciseId: String) {
        sessionDao.deleteExercise(exerciseId)
    }

    override suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteSession(sessionId)
    }

    override suspend fun deleteAllSessions() {
        sessionDao.deleteAllSessions()
    }

    override suspend fun getPreviousCompletedSets(exerciseId: String, currentSessionId: String?): List<WorkoutSet> {
        return sessionDao.getLastCompletedSetsForExercise(exerciseId, currentSessionId).map { it.toDomain() }
    }

    private suspend fun getSessionWithExercises(sessionEntity: WorkoutSessionEntity): WorkoutSession {
        val exerciseEntities = sessionDao.getExercisesForSession(sessionEntity.id)
        val setEntitiesByExerciseId = if (exerciseEntities.isEmpty()) {
            emptyMap()
        } else {
            sessionDao.getSetsForExercises(exerciseEntities.map { it.id })
                .groupBy { it.workoutExerciseId }
        }
        val exerciseCatalog = exerciseDao.getAllExercises().first().associateBy { it.id }
        return sessionEntity.toDomain(exerciseEntities, setEntitiesByExerciseId, exerciseCatalog)
    }

    private fun WorkoutSessionEntity.toDomain(
        exerciseEntities: List<WorkoutExerciseEntity>,
        setEntitiesByExerciseId: Map<String, List<WorkoutSetEntity>>,
        exerciseCatalog: Map<String, com.example.rowex.data.local.entity.ExerciseEntity>
    ): WorkoutSession {
        val workoutExercises = exerciseEntities.map { exEntity ->
            WorkoutExercise(
                id = exEntity.id,
                sessionId = exEntity.sessionId,
                exerciseId = exEntity.exerciseId,
                exerciseName = exEntity.exerciseNameSnapshot,
                primaryMuscleGroup = try {
                    MuscleGroup.valueOf(exEntity.primaryMuscleGroup)
                } catch (e: Exception) {
                    MuscleGroup.CHEST
                },
                trackingType = try {
                    TrackingType.valueOf(exEntity.trackingType)
                } catch (e: Exception) {
                    TrackingType.WEIGHT_REPS
                },
                volumeMultiplier = exerciseCatalog[exEntity.exerciseId]?.volumeMultiplier ?: 1,
                orderIndex = exEntity.orderIndex,
                notes = exEntity.notes,
                sets = setEntitiesByExerciseId[exEntity.id].orEmpty().map { it.toDomain() }
            )
        }

        val statusEnum = try {
            SessionStatus.valueOf(status)
        } catch (e: Exception) {
            SessionStatus.IN_PROGRESS
        }

        return WorkoutSession(
            id = id,
            name = name,
            templateId = templateId,
            startTimeEpochMs = startTimeEpochMs,
            endTimeEpochMs = endTimeEpochMs,
            status = statusEnum,
            exercises = workoutExercises,
            notes = notes
        )
    }

    private suspend fun insertWorkoutExercise(
        sessionId: String,
        exercise: WorkoutExercise,
        orderIndex: Int
    ) {
        val workoutExerciseId = UUID.randomUUID().toString()
        sessionDao.insertExercise(
            WorkoutExerciseEntity(
                id = workoutExerciseId,
                sessionId = sessionId,
                exerciseId = exercise.exerciseId,
                exerciseNameSnapshot = exercise.exerciseName,
                primaryMuscleGroup = exercise.primaryMuscleGroup.name,
                trackingType = exercise.trackingType.name,
                orderIndex = orderIndex,
                notes = exercise.notes
            )
        )
        val sets = exercise.sets.map { set ->
            set.toEntity(workoutExerciseIdOverride = workoutExerciseId)
        }
        sessionDao.insertSets(sets)
    }

    private fun WorkoutSet.toEntity(workoutExerciseIdOverride: String? = null): WorkoutSetEntity {
        return WorkoutSetEntity(
            id = id,
            workoutExerciseId = workoutExerciseIdOverride ?: workoutExerciseId,
            setNumber = setNumber,
            weightKg = weightKg,
            reps = reps,
            durationSeconds = durationSeconds,
            distanceMeters = distanceMeters,
            setType = setType.name,
            isCompleted = isCompleted,
            completedAtMs = completedAtMs,
            notes = notes,
            rpe = rpe,
            elevationMeters = elevationMeters,
            inclinePct = inclinePct,
            resistanceLevel = resistanceLevel,
            avgHr = avgHr,
            cadence = cadence,
            avgWatts = avgWatts,
            poolLengthMeters = poolLengthMeters,
            laps = laps,
            strokeType = strokeType,
            damper = damper,
            floors = floors,
            jumps = jumps,
            rounds = rounds,
            restSec = restSec,
            cardioMode = cardioMode
        )
    }

    private fun WorkoutSetEntity.toDomain(): WorkoutSet {
        return WorkoutSet(
            id = id,
            workoutExerciseId = workoutExerciseId,
            setNumber = setNumber,
            weightKg = weightKg,
            reps = reps,
            durationSeconds = durationSeconds,
            distanceMeters = distanceMeters,
            setType = try { SetType.valueOf(setType) } catch (e: Exception) { SetType.WORKING },
            isCompleted = isCompleted,
            completedAtMs = completedAtMs,
            notes = notes,
            rpe = rpe,
            elevationMeters = elevationMeters,
            inclinePct = inclinePct,
            resistanceLevel = resistanceLevel,
            avgHr = avgHr,
            cadence = cadence,
            avgWatts = avgWatts,
            poolLengthMeters = poolLengthMeters,
            laps = laps,
            strokeType = strokeType,
            damper = damper,
            floors = floors,
            jumps = jumps,
            rounds = rounds,
            restSec = restSec,
            cardioMode = cardioMode
        )
    }
}
