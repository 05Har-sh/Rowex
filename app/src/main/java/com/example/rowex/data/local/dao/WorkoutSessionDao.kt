package com.example.rowex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.rowex.data.local.entity.WorkoutExerciseEntity
import com.example.rowex.data.local.entity.WorkoutSessionEntity
import com.example.rowex.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {
    @Query(
        """
        SELECT DISTINCT s.* FROM workout_sessions AS s
        LEFT JOIN workout_exercises AS we ON we.sessionId = s.id
        LEFT JOIN workout_sets AS ws ON ws.workoutExerciseId = we.id
        LEFT JOIN exercises AS e ON e.id = we.exerciseId
        ORDER BY s.startTimeEpochMs DESC
        """
    )
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' LIMIT 1")
    suspend fun getActiveSession(): WorkoutSessionEntity?

    @Query(
        """
        SELECT DISTINCT s.* FROM workout_sessions AS s
        LEFT JOIN workout_exercises AS we ON we.sessionId = s.id
        LEFT JOIN workout_sets AS ws ON ws.workoutExerciseId = we.id
        LEFT JOIN exercises AS e ON e.id = we.exerciseId
        WHERE s.status = 'IN_PROGRESS'
        ORDER BY s.startTimeEpochMs DESC
        LIMIT 1
        """
    )
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_exercises ORDER BY sessionId, orderIndex")
    suspend fun getAllWorkoutExercises(): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getExercisesForSession(sessionId: String): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercises WHERE id = :exerciseId")
    suspend fun getExerciseById(exerciseId: String): WorkoutExerciseEntity?

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId = :workoutExerciseId ORDER BY setNumber ASC")
    suspend fun getSetsForExercise(workoutExerciseId: String): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY workoutExerciseId, setNumber")
    suspend fun getAllWorkoutSets(): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId IN (:workoutExerciseIds) ORDER BY workoutExerciseId, setNumber")
    suspend fun getSetsForExercises(workoutExerciseIds: List<String>): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: WorkoutExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Update
    suspend fun updateExercise(exercise: WorkoutExerciseEntity)

    @Query("UPDATE workout_exercises SET orderIndex = :orderIndex WHERE id = :exerciseId")
    suspend fun updateExerciseOrderIndex(exerciseId: String, orderIndex: Int)

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteSet(setId: String)

    @Query("DELETE FROM workout_exercises WHERE id = :workoutExerciseId")
    suspend fun deleteExercise(workoutExerciseId: String)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAllSessions()

    @Query(
        """
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_exercises we ON ws.workoutExerciseId = we.id
        WHERE we.exerciseId = :exerciseId
          AND we.sessionId = (
              SELECT s2.id FROM workout_sessions s2
              INNER JOIN workout_exercises we2 ON we2.sessionId = s2.id
              INNER JOIN workout_sets ws2 ON ws2.workoutExerciseId = we2.id
              WHERE we2.exerciseId = :exerciseId
                AND s2.status = 'COMPLETED'
                AND (:currentSessionId IS NULL OR s2.id != :currentSessionId)
                AND ws2.isCompleted = 1
              ORDER BY s2.startTimeEpochMs DESC
              LIMIT 1
          )
          AND ws.isCompleted = 1
        ORDER BY ws.setNumber ASC
        """
    )
    suspend fun getLastCompletedSetsForExercise(
        exerciseId: String,
        currentSessionId: String? = null
    ): List<WorkoutSetEntity>
}
