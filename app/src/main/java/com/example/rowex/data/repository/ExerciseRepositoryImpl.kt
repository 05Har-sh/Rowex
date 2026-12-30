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

    override suspend fun insertExercise(exercise: ExerciseEntity) {
        exerciseDao.insertExercise(exercise)
    }

    private fun ExerciseEntity.toDomain(): Exercise {
        val priMusclesList = if (primaryMuscles.isBlank()) emptyList() else primaryMuscles.split(",").map { it.trim() }
        val secondaryList = if (secondaryMuscles.isBlank()) emptyList() else secondaryMuscles.split(",").mapNotNull {
            val normalized = it.trim().uppercase().replace(" ", "_")
            when {
                normalized == "ARMS" -> MuscleGroup.BICEPS
                normalized == "TRICEPS" -> MuscleGroup.TRICEPS
                normalized == "BICEPS" -> MuscleGroup.BICEPS
                else -> try { MuscleGroup.valueOf(normalized) } catch (e: Exception) { null }
            }
        }
        val primary = parseMuscleGroup(primaryMuscleGroup, priMusclesList)
        val eq = try { EquipmentCategory.valueOf(equipment.trim().uppercase().replace(" ", "_")) } catch (e: Exception) { EquipmentCategory.BARBELL }
        val cat = try { ExerciseCategory.valueOf(category.trim().uppercase().replace(" ", "_")) } catch (e: Exception) { ExerciseCategory.CHEST }
        val track = try { TrackingType.valueOf(trackingType.trim()) } catch (e: Exception) { TrackingType.WEIGHT_REPS }
        val mech = try { Mechanics.valueOf(mechanics.trim()) } catch (e: Exception) { Mechanics.COMPOUND }
        val diff = try { Difficulty.valueOf(difficulty.trim()) } catch (e: Exception) { Difficulty.BEG }

        val aliasList = if (aliases.isBlank()) emptyList() else aliases.split(",").map { it.trim() }
        val altList = if (alternativeIds.isBlank()) emptyList() else alternativeIds.split(",").map { it.trim() }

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
            isRecentlyUsed = isRecentlyUsed,
            aliases = aliasList,
            primaryMuscles = priMusclesList,
            mechanics = mech,
            difficulty = diff,
            isUnilateral = isUnilateral,
            volumeMultiplier = volumeMultiplier,
            supports1RM = supports1RM,
            defaultRestSec = defaultRestSec,
            howTo = howTo,
            commonMistakes = commonMistakes,
            breathingCue = breathingCue,
            alternativeIds = altList,
            isCustom = isCustom
        )
    }

    private fun parseMuscleGroup(rawCategory: String, primaryMuscles: List<String>): MuscleGroup {
        val normalized = rawCategory.trim().uppercase().replace(" ", "_")
        if (normalized == "ARMS") {
            return if (primaryMuscles.any { it.contains("Triceps", ignoreCase = true) }) {
                MuscleGroup.TRICEPS
            } else {
                MuscleGroup.BICEPS
            }
        }
        return try {
            MuscleGroup.valueOf(normalized)
        } catch (e: Exception) {
            MuscleGroup.CHEST
        }
    }
}
