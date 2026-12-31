package com.example.rowex.domain.repository

import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.domain.model.Exercise
import kotlinx.coroutines.flow.Flow

interface WorkoutSessionRepository {
    fun getAllSessions(): Flow<List<WorkoutSession>>
    fun observeActiveSession(): Flow<WorkoutSession?>
    suspend fun getSessionById(sessionId: String): WorkoutSession?
    suspend fun getActiveSession(): WorkoutSession?
    suspend fun startSession(name: String, templateId: String?, exercises: List<WorkoutExercise>): String
    suspend fun restoreSession(session: WorkoutSession): String
    suspend fun addExercises(sessionId: String, exercises: List<Exercise>)
    suspend fun addSet(exerciseId: String, set: WorkoutSet)
    suspend fun updateSet(set: WorkoutSet)
    suspend fun updateExerciseNotes(exerciseId: String, notes: String)
    suspend fun updateSessionDetails(sessionId: String, name: String, notes: String)
    suspend fun updateSessionStatus(sessionId: String, status: SessionStatus)
    suspend fun reorderExercises(exercises: List<WorkoutExercise>)
    suspend fun removeSet(setId: String)
    suspend fun removeExercise(exerciseId: String)
    suspend fun deleteSession(sessionId: String)
    suspend fun deleteAllSessions()
    suspend fun getPreviousCompletedSets(exerciseId: String, currentSessionId: String? = null): List<WorkoutSet>
}
