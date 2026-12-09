package com.example.rowex.domain.repository

import com.example.rowex.domain.model.SessionStatus
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import kotlinx.coroutines.flow.Flow

interface WorkoutSessionRepository {
    fun getAllSessions(): Flow<List<WorkoutSession>>
    suspend fun getSessionById(sessionId: String): WorkoutSession?
    suspend fun getActiveSession(): WorkoutSession?
    suspend fun startSession(name: String, templateId: String?, exercises: List<WorkoutExercise>): String
    suspend fun updateSet(set: WorkoutSet)
    suspend fun updateSessionStatus(sessionId: String, status: SessionStatus)
    suspend fun deleteSession(sessionId: String)
}
