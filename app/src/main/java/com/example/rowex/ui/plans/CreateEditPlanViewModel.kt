package com.example.rowex.ui.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.TemplateExercise
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CreateEditPlanUiState(
    val planId: String? = null,
    val name: String = "",
    val description: String = "",
    val exercises: List<TemplateExercise> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@HiltViewModel
class CreateEditPlanViewModel @Inject constructor(
    private val planRepository: WorkoutPlanRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEditPlanUiState())
    val uiState: StateFlow<CreateEditPlanUiState> = _uiState.asStateFlow()
    private var loadedPlanId: String? = null
    private var hasLoaded = false

    fun loadPlan(planId: String?) {
        if (hasLoaded && loadedPlanId == planId) return
        loadedPlanId = planId
        hasLoaded = true

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val plan = planId?.let { planRepository.getWorkoutPlanById(it) }
            if (planId != null && plan == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "This routine could not be found.")
                }
                return@launch
            }
            _uiState.value = if (plan != null) {
                CreateEditPlanUiState(
                    planId = plan.id,
                    name = plan.name,
                    description = plan.description,
                    exercises = plan.exercises,
                    isLoading = false,
                    createdAt = plan.createdAt
                )
            } else {
                CreateEditPlanUiState(isLoading = false)
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun addExercises(exerciseIds: List<String>) {
        if (exerciseIds.isEmpty()) return
        viewModelScope.launch {
            val state = _uiState.value
            val existingIds = state.exercises.mapTo(mutableSetOf()) { it.exerciseId }
            val addedExercises = exerciseIds.distinct()
                .filterNot { it in existingIds }
                .mapNotNull { exerciseId ->
                    val exercise = exerciseRepository.getExerciseById(exerciseId) ?: return@mapNotNull null
                    TemplateExercise(
                        id = UUID.randomUUID().toString(),
                        exerciseId = exercise.id,
                        exerciseName = exercise.name,
                        primaryMuscleGroup = exercise.primaryMuscleGroup,
                        trackingType = exercise.trackingType,
                        restDurationSeconds = exercise.defaultRestSec,
                        orderIndex = state.exercises.size
                    )
                }
            _uiState.update {
                it.copy(
                    exercises = (it.exercises + addedExercises).mapIndexed { index, exercise ->
                        exercise.copy(orderIndex = index)
                    },
                    errorMessage = null
                )
            }
        }
    }

    fun removeExercise(exerciseId: String) {
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.filterNot { it.id == exerciseId }
                    .mapIndexed { index, exercise -> exercise.copy(orderIndex = index) }
            )
        }
    }

    fun adjustTargetSets(exerciseId: String, amount: Int) {
        updateExercise(exerciseId) { it.copy(targetSets = (it.targetSets + amount).coerceIn(1, 20)) }
    }

    fun adjustTargetReps(exerciseId: String, amount: Int) {
        updateExercise(exerciseId) { exercise ->
            val min = (exercise.targetRepsMin + amount).coerceIn(1, 100)
            val max = (exercise.targetRepsMax + amount).coerceIn(min, 100)
            exercise.copy(targetRepsMin = min, targetRepsMax = max)
        }
    }

    fun savePlan(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter a routine name before saving.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val plan = WorkoutPlan(
                    id = state.planId ?: UUID.randomUUID().toString(),
                    name = state.name.trim(),
                    description = state.description.trim(),
                    exercises = state.exercises.mapIndexed { index, exercise ->
                        exercise.copy(orderIndex = index)
                    },
                    createdAt = state.createdAt
                )
                planRepository.saveWorkoutPlan(plan)
                onSaved()
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = exception.message ?: "Could not save the routine."
                    )
                }
            }
        }
    }

    private fun updateExercise(
        exerciseId: String,
        transform: (TemplateExercise) -> TemplateExercise
    ) {
        _uiState.update { state ->
            state.copy(exercises = state.exercises.map { exercise ->
                if (exercise.id == exerciseId) transform(exercise) else exercise
            })
        }
    }
}
