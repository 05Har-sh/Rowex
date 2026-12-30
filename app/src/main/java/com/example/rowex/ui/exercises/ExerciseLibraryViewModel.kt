package com.example.rowex.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.local.entity.ExerciseEntity
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.ui.exercises.builder.BuilderBodyweightMode
import com.example.rowex.ui.exercises.builder.BuilderExerciseType
import com.example.rowex.ui.exercises.builder.BuilderTrackingMetric
import com.example.rowex.ui.exercises.builder.CustomBuilderUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ExerciseLibraryUiState(
    val exercises: List<Exercise> = emptyList(),
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val selectedMuscleGroup: String? = null,
    val selectedEquipment: String? = null,
    val muscleCounts: Map<String, Int> = emptyMap(),
    val equipmentCounts: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _favoritesOnly = MutableStateFlow(false)
    private val _selectedMuscleGroup = MutableStateFlow<String?>(null)
    private val _selectedEquipment = MutableStateFlow<String?>(null)

    val muscleCategories = listOf("All Muscles", "Chest", "Back", "Shoulders", "Arms", "Legs", "Glutes", "Core", "Full Body", "Cardio")
    val equipmentCategories = listOf("All Equipment", "Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight", "Kettlebell", "Other")

    val uiState: StateFlow<ExerciseLibraryUiState> = combine(
        exerciseRepository.getAllExercises(),
        _searchQuery,
        _favoritesOnly,
        _selectedMuscleGroup,
        _selectedEquipment
    ) { rawExercises, query, favs, muscle, equip ->

        // Muscle Counts (query + favs + equipment, ignoring muscle)
        val muscleBase = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesEquip = equip == null || ex.equipment.displayName.equals(equip, ignoreCase = true) || (equip == "Other" && isOtherEquipment(ex.equipment.displayName))
            matchesQuery && matchesFav && matchesEquip
        }
        val mCounts = muscleCategories.associateWith { mCat ->
            if (mCat == "All Muscles") muscleBase.size
            else muscleBase.count { matchesMuscleCategory(it.primaryMuscleGroup.displayName, mCat) }
        }

        // Equipment Counts (query + favs + muscle, ignoring equipment)
        val equipBase = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesMuscle = muscle == null || matchesMuscleCategory(ex.primaryMuscleGroup.displayName, muscle)
            matchesQuery && matchesFav && matchesMuscle
        }
        val eCounts = equipmentCategories.associateWith { eCat ->
            if (eCat == "All Equipment") equipBase.size
            else if (eCat == "Other") equipBase.count { isOtherEquipment(it.equipment.displayName) }
            else equipBase.count { it.equipment.displayName.equals(eCat, ignoreCase = true) }
        }

        // Filtered Exercises (all filters combined)
        val filtered = rawExercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.displayName.contains(query, ignoreCase = true)
            val matchesFav = !favs || ex.isFavorite
            val matchesMuscle = muscle == null || matchesMuscleCategory(ex.primaryMuscleGroup.displayName, muscle)
            val matchesEquip = equip == null || ex.equipment.displayName.equals(equip, ignoreCase = true) || (equip == "Other" && isOtherEquipment(ex.equipment.displayName))
            matchesQuery && matchesFav && matchesMuscle && matchesEquip
        }

        ExerciseLibraryUiState(
            exercises = filtered,
            searchQuery = query,
            favoritesOnly = favs,
            selectedMuscleGroup = muscle,
            selectedEquipment = equip,
            muscleCounts = mCounts,
            equipmentCounts = eCounts,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseLibraryUiState(isLoading = true)
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun onMuscleGroupSelected(muscle: String?) {
        _selectedMuscleGroup.value = muscle
    }

    fun onEquipmentSelected(equip: String?) {
        _selectedEquipment.value = equip
    }

    fun resetAllFilters() {
        _favoritesOnly.value = false
        _selectedMuscleGroup.value = null
        _selectedEquipment.value = null
        _searchQuery.value = ""
    }

    fun toggleFavorite(exerciseId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            exerciseRepository.toggleFavorite(exerciseId, !currentFavorite)
        }
    }

    fun createCustomExercise(builderState: CustomBuilderUiState) {
        viewModelScope.launch {
            val name = builderState.name.trim()
            if (name.isBlank()) return@launch

            val primaryMuscle = builderState.primaryMuscles.firstOrNull()?.name ?: "CHEST"
            val secondaryMusclesStr = builderState.secondaryMuscles.joinToString(",") { it.name }
            val equipmentStr = builderState.selectedEquipment.trim()
            val trackingTypeStr = when (builderState.type) {
                BuilderExerciseType.WEIGHTED -> if (builderState.unilateral) "WEIGHT_REPS_EACH" else "WEIGHT_REPS"
                BuilderExerciseType.BODYWEIGHT -> when (builderState.bodyweightMode) {
                    BuilderBodyweightMode.ADDED -> "WEIGHT_REPS"
                    BuilderBodyweightMode.ASSISTED -> "ASSISTED_BW_REPS"
                    else -> "BW_REPS"
                }
                BuilderExerciseType.TIMED -> "DURATION"
                BuilderExerciseType.DISTANCE -> "CARDIO_RUN"
                BuilderExerciseType.ASSISTED -> "ASSISTED_BW_REPS"
                BuilderExerciseType.OTHER -> if (builderState.metrics.contains(BuilderTrackingMetric.DURATION)) "DURATION" else "WEIGHT_REPS"
            }

            val entity = ExerciseEntity(
                id = "custom_" + UUID.randomUUID().toString(),
                name = name,
                primaryMuscleGroup = primaryMuscle,
                secondaryMuscles = secondaryMusclesStr,
                equipment = equipmentStr,
                category = primaryMuscle,
                instructions = builderState.subgroups.joinToString(", "),
                trackingType = trackingTypeStr,
                isFavorite = false,
                isRecentlyUsed = false,
                aliases = builderState.customMetrics.joinToString(","),
                primaryMuscles = builderState.primaryMuscles.joinToString(",") { it.displayName },
                mechanics = "COMPOUND",
                difficulty = "BEG",
                isUnilateral = builderState.unilateral,
                volumeMultiplier = if (builderState.unilateral) 2 else 1,
                supports1RM = builderState.type == BuilderExerciseType.WEIGHTED,
                defaultRestSec = 90,
                howTo = "",
                commonMistakes = "",
                breathingCue = "",
                alternativeIds = "",
                isCustom = true
            )

            exerciseRepository.insertExercise(entity)
        }
    }

    private fun isOtherEquipment(eqDisplayName: String): Boolean {
        val standard = setOf("Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight", "Kettlebell")
        return !standard.contains(eqDisplayName)
    }

    private fun matchesMuscleCategory(muscleDisplayName: String, selectedCategory: String): Boolean {
        if (selectedCategory.equals("Arms", ignoreCase = true)) {
            return muscleDisplayName.equals("Biceps", ignoreCase = true) ||
                muscleDisplayName.equals("Triceps", ignoreCase = true) ||
                muscleDisplayName.equals("Arms", ignoreCase = true)
        }
        return muscleDisplayName.equals(selectedCategory, ignoreCase = true)
    }
}
