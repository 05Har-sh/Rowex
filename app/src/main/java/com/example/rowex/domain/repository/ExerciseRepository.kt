package com.example.rowex.domain.repository

import com.example.rowex.domain.model.Exercise
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun getAllExercises(): Flow<List<Exercise>>
    suspend fun getExerciseById(id: String): Exercise?
    fun searchExercises(query: String): Flow<List<Exercise>>
    fun getExercisesByMuscleGroup(muscleGroup: String): Flow<List<Exercise>>
    fun getExercisesByEquipment(equipment: String): Flow<List<Exercise>>
    fun getFavoriteExercises(): Flow<List<Exercise>>
    suspend fun toggleFavorite(exerciseId: String, isFavorite: Boolean)
    suspend fun insertExercise(exercise: Exercise)
    suspend fun deleteCustomExercise(exerciseId: String)
    suspend fun deleteCustomExercises()
    suspend fun resetExerciseUserFlags()
}
