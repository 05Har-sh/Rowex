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
    val selectedMuscleGroup: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseLibraryViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedMuscleGroup = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExerciseLibraryUiState> = combine(
        exerciseRepository.getAllExercises(),
        _searchQuery,
        _selectedMuscleGroup
    ) { exercises, query, muscle ->
        val filtered = exercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.primaryMuscleGroup.name.contains(query, ignoreCase = true)
            val matchesMuscle = muscle == null || ex.primaryMuscleGroup.displayName.equals(muscle, ignoreCase = true)
            matchesQuery && matchesMuscle
        }
        ExerciseLibraryUiState(
            exercises = filtered,
            searchQuery = query,
            selectedMuscleGroup = muscle,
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

    fun onMuscleGroupSelected(muscle: String?) {
        _selectedMuscleGroup.value = muscle
    }

    fun toggleFavorite(exerciseId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            exerciseRepository.toggleFavorite(exerciseId, !currentFavorite)
        }
    }
}
