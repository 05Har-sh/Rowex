package com.example.rowex.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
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
