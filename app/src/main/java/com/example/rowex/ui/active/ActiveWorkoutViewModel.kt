package com.example.rowex.ui.active

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ActiveWorkoutUiState(
    val session: WorkoutSession? = null,
    val isLoading: Boolean = false,
    val isFinished: Boolean = false
)

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: WorkoutPlanRepository,
    private val exerciseRepository: ExerciseRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val templateId: String? = savedStateHandle.get<String>("templateId")?.takeIf { it.isNotBlank() }
    private val sessionId: String? = savedStateHandle.get<String>("sessionId")?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(ActiveWorkoutUiState(isLoading = true))
    val uiState: StateFlow<ActiveWorkoutUiState> = _uiState.asStateFlow()

    init {
        loadOrStartSession()
    }

    private fun loadOrStartSession() {
        viewModelScope.launch {
            if (sessionId != null) {
                val existing = sessionRepository.getSessionById(sessionId)
                if (existing != null) {
                    _uiState.value = ActiveWorkoutUiState(session = existing)
                    return@launch
                }
            }

            val active = sessionRepository.getActiveSession()
            if (active != null) {
                _uiState.value = ActiveWorkoutUiState(session = active)
                return@launch
            }

            val sessionName: String
            val exercises: List<WorkoutExercise>

            if (templateId != null) {
                val plan = planRepository.getWorkoutPlanById(templateId)
                sessionName = plan?.name ?: "Workout"
                exercises = plan?.exercises?.mapIndexed { index, templateEx ->
                    WorkoutExercise(
                        id = UUID.randomUUID().toString(),
                        sessionId = "",
                        exerciseId = templateEx.exerciseId,
                        exerciseName = templateEx.exerciseName,
                        primaryMuscleGroup = MuscleGroup.CHEST,
                        trackingType = TrackingType.WEIGHT_REPS,
                        orderIndex = index,
                        sets = (1..templateEx.targetSets).map { setNum ->
                            WorkoutSet(
                                id = UUID.randomUUID().toString(),
                                workoutExerciseId = "",
                                setNumber = setNum,
                                weightKg = templateEx.suggestedWeightKg,
                                reps = templateEx.targetRepsMin,
                                setType = SetType.WORKING,
                                isCompleted = false
                            )
                        }
                    )
                } ?: emptyList()
            } else {
                sessionName = "Empty Workout"
                exercises = emptyList()
            }

            val newId = sessionRepository.startSession(sessionName, templateId, exercises)
            val startedSession = sessionRepository.getSessionById(newId)
            _uiState.value = ActiveWorkoutUiState(session = startedSession)
        }
    }

    fun toggleSetCompletion(set: WorkoutSet, weight: Double?, reps: Int?) {
        viewModelScope.launch {
            val updated = set.copy(
                isCompleted = !set.isCompleted,
                weightKg = weight ?: set.weightKg,
                reps = reps ?: set.reps,
                completedAtMs = if (!set.isCompleted) System.currentTimeMillis() else null
            )
            sessionRepository.updateSet(updated)
            refreshSession()
        }
    }

    fun addExercises(exerciseIds: List<String>) {
        viewModelScope.launch {
            val sessionId = _uiState.value.session?.id ?: return@launch
            val exercises = exerciseRepository.getAllExercises().firstOrNull().orEmpty()
                .filter { it.id in exerciseIds }
            sessionRepository.addExercises(sessionId, exercises)
            refreshSession()
        }
    }

    fun addSet(exercise: WorkoutExercise) {
        viewModelScope.launch {
            val previousSet = exercise.sets.lastOrNull()
            sessionRepository.addSet(
                exercise.id,
                WorkoutSet(
                    id = UUID.randomUUID().toString(),
                    workoutExerciseId = exercise.id,
                    setNumber = (exercise.sets.maxOfOrNull { it.setNumber } ?: 0) + 1,
                    weightKg = previousSet?.weightKg,
                    reps = previousSet?.reps,
                    setType = SetType.WORKING
                )
            )
            refreshSession()
        }
    }

    fun updateExerciseNotes(exerciseId: String, notes: String) {
        viewModelScope.launch {
            sessionRepository.updateExerciseNotes(exerciseId, notes)
            refreshSession()
        }
    }

    fun saveWorkout(name: String, notes: String) {
        viewModelScope.launch {
            val sessionId = _uiState.value.session?.id ?: return@launch
            sessionRepository.updateSessionDetails(sessionId, name.trim(), notes.trim())
            sessionRepository.updateSessionStatus(sessionId, SessionStatus.COMPLETED)
            refreshSession()
            _uiState.value = _uiState.value.copy(isFinished = true)
        }
    }

    fun finishWorkout() {
        viewModelScope.launch {
            _uiState.value.session?.id?.let { id ->
                sessionRepository.updateSessionStatus(id, SessionStatus.COMPLETED)
                _uiState.value = _uiState.value.copy(isFinished = true)
            }
        }
    }

    fun discardWorkout() {
        viewModelScope.launch {
            _uiState.value.session?.id?.let { id ->
                sessionRepository.deleteSession(id)
                _uiState.value = _uiState.value.copy(session = null, isFinished = true)
            }
        }
    }

    private suspend fun refreshSession() {
        _uiState.value.session?.id?.let { id ->
            _uiState.value = _uiState.value.copy(
                session = sessionRepository.getSessionById(id)
            )
        }
    }
}
