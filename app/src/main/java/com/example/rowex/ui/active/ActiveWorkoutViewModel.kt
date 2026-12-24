package com.example.rowex.ui.active

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.timer.GlobalTimerState
import com.example.rowex.data.timer.WorkoutTimerManager
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import com.example.rowex.service.ActiveWorkoutService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ActiveWorkoutUiState(
    val session: WorkoutSession? = null,
    val isLoading: Boolean = false,
    val isFinished: Boolean = false,
    val timerState: GlobalTimerState = GlobalTimerState()
)

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: WorkoutPlanRepository,
    private val exerciseRepository: ExerciseRepository,
    val timerManager: WorkoutTimerManager,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val templateId: String? = savedStateHandle.get<String>("templateId")?.takeIf { it.isNotBlank() }
    private val sessionId: String? = savedStateHandle.get<String>("sessionId")?.takeIf { it.isNotBlank() }

    private val _sessionState = MutableStateFlow<WorkoutSession?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _isFinished = MutableStateFlow(false)

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        _sessionState,
        _isLoading,
        _isFinished,
        timerManager.timerState
    ) { session, isLoading, isFinished, timerState ->
        ActiveWorkoutUiState(
            session = session,
            isLoading = isLoading,
            isFinished = isFinished,
            timerState = timerState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ActiveWorkoutUiState(isLoading = true)
    )

    init {
        loadOrStartSession()
    }

    private fun loadOrStartSession() {
        viewModelScope.launch {
            if (sessionId != null) {
                val existing = sessionRepository.getSessionById(sessionId)
                if (existing != null) {
                    _sessionState.value = existing
                    _isLoading.value = false
                    ActiveWorkoutService.startService(context)
                    return@launch
                }
            }

            val active = sessionRepository.getActiveSession()
            if (active != null) {
                _sessionState.value = active
                _isLoading.value = false
                ActiveWorkoutService.startService(context)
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
                sessionName = "Log Workout"
                exercises = emptyList()
            }

            val newId = sessionRepository.startSession(sessionName, templateId, exercises)
            val startedSession = sessionRepository.getSessionById(newId)
            _sessionState.value = startedSession
            _isLoading.value = false
            ActiveWorkoutService.startService(context)
        }
    }

    fun startRestTimer(exerciseName: String, durationSecs: Int) {
        timerManager.startRestTimer(exerciseName, durationSecs)
    }

    fun setRestDuration(durationSecs: Int) {
        timerManager.setRestDuration(durationSecs)
    }

    fun adjustRestTimer(seconds: Int) {
        timerManager.adjustRestTimer(seconds)
    }

    fun toggleRestTimerRunning() {
        timerManager.toggleRestTimer()
    }

    fun skipRestTimer() {
        timerManager.skipRestTimer()
    }

    fun toggleStopwatch() {
        timerManager.toggleStopwatch()
    }

    fun resetStopwatch() {
        timerManager.resetStopwatch()
    }

    fun setTimerTarget(secs: Int) {
        timerManager.setTimerTarget(secs)
    }

    fun toggleTimer() {
        timerManager.toggleTimer()
    }

    fun resetTimer() {
        timerManager.resetTimer()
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

    fun updateSetValues(set: WorkoutSet, weight: Double?, reps: Int?, setType: SetType = set.setType) {
        viewModelScope.launch {
            val updated = set.copy(
                weightKg = weight,
                reps = reps,
                setType = setType
            )
            sessionRepository.updateSet(updated)
            _sessionState.value?.let { session ->
                val updatedExercises = session.exercises.map { exercise ->
                    if (exercise.id == set.workoutExerciseId) {
                        exercise.copy(
                            sets = exercise.sets.map { s -> if (s.id == set.id) updated else s }
                        )
                    } else exercise
                }
                _sessionState.value = session.copy(exercises = updatedExercises)
            }
        }
    }

    fun addExercises(exerciseIds: List<String>) {
        viewModelScope.launch {
            val currentSessionId = _sessionState.value?.id ?: return@launch
            val exercises = exerciseRepository.getAllExercises().firstOrNull().orEmpty()
                .filter { it.id in exerciseIds }
            sessionRepository.addExercises(currentSessionId, exercises)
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

    fun reorderExercises(reorderedList: List<WorkoutExercise>) {
        viewModelScope.launch {
            _sessionState.value?.let { session ->
                _sessionState.value = session.copy(exercises = reorderedList)
            }
            sessionRepository.reorderExercises(reorderedList)
        }
    }

    fun removeExercise(exerciseId: String) {
        viewModelScope.launch {
            sessionRepository.removeExercise(exerciseId)
            refreshSession()
        }
    }

    fun saveWorkout(name: String, notes: String) {
        viewModelScope.launch {
            val currentSessionId = _sessionState.value?.id ?: return@launch
            sessionRepository.updateSessionDetails(currentSessionId, name.trim(), notes.trim())
            sessionRepository.updateSessionStatus(currentSessionId, SessionStatus.COMPLETED)
            refreshSession()
            ActiveWorkoutService.stopService(context)
            _isFinished.value = true
        }
    }

    fun finishWorkout() {
        viewModelScope.launch {
            _sessionState.value?.id?.let { id ->
                sessionRepository.updateSessionStatus(id, SessionStatus.COMPLETED)
                ActiveWorkoutService.stopService(context)
                _isFinished.value = true
            }
        }
    }

    fun discardWorkout() {
        viewModelScope.launch {
            _sessionState.value?.id?.let { id ->
                sessionRepository.deleteSession(id)
                _sessionState.value = null
                ActiveWorkoutService.stopService(context)
                _isFinished.value = true
            }
        }
    }

    private suspend fun refreshSession() {
        _sessionState.value?.id?.let { id ->
            _sessionState.value = sessionRepository.getSessionById(id)
        }
    }
}
