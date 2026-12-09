package com.example.rowex.data.repository

import com.example.rowex.data.local.dao.ExerciseDao
import com.example.rowex.data.local.entity.ExerciseEntity
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExerciseRepositoryImpl @Inject constructor(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun getAllExercises(): Flow<List<Exercise>> {
        return exerciseDao.getAllExercises().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getExerciseById(id: String): Exercise? {
        return exerciseDao.getExerciseById(id)?.toDomain()
    }

    override fun searchExercises(query: String): Flow<List<Exercise>> {
        return exerciseDao.searchExercises(query).map { entities -> entities.map { it.toDomain() } }
    }

    override fun getExercisesByMuscleGroup(muscleGroup: String): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByMuscleGroup(muscleGroup).map { entities -> entities.map { it.toDomain() } }
    }

    override fun getExercisesByEquipment(equipment: String): Flow<List<Exercise>> {
        return exerciseDao.getExercisesByEquipment(equipment).map { entities -> entities.map { it.toDomain() } }
    }

    override fun getFavoriteExercises(): Flow<List<Exercise>> {
        return exerciseDao.getFavoriteExercises().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun toggleFavorite(exerciseId: String, isFavorite: Boolean) {
        exerciseDao.updateFavoriteStatus(exerciseId, isFavorite)
    }

    private fun ExerciseEntity.toDomain(): Exercise {
        val secondaryList = if (secondaryMuscles.isBlank()) emptyList() else secondaryMuscles.split(",").mapNotNull {
            try { MuscleGroup.valueOf(it.uppercase().replace(" ", "_")) } catch (e: Exception) { null }
        }
        val primary = try { MuscleGroup.valueOf(primaryMuscleGroup.uppercase().replace(" ", "_")) } catch (e: Exception) { MuscleGroup.CHEST }
        val eq = try { EquipmentCategory.valueOf(equipment.uppercase().replace(" ", "_")) } catch (e: Exception) { EquipmentCategory.BARBELL }
        val cat = try { ExerciseCategory.valueOf(category.uppercase().replace(" ", "_")) } catch (e: Exception) { ExerciseCategory.CHEST }
        val track = try { TrackingType.valueOf(trackingType.uppercase().replace(" & ", "_").replace(" ", "_")) } catch (e: Exception) { TrackingType.WEIGHT_REPS }

        return Exercise(
            id = id,
            name = name,
            primaryMuscleGroup = primary,
            secondaryMuscles = secondaryList,
            equipment = eq,
            category = cat,
            instructions = instructions,
            trackingType = track,
            isFavorite = isFavorite,
            isRecentlyUsed = isRecentlyUsed
        )
    }
}
