package com.example.rowex.ui.active

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.timer.GlobalTimerState
import com.example.rowex.data.timer.WorkoutTimerManager
import com.example.rowex.domain.model.*
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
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
    val timerState: GlobalTimerState = GlobalTimerState(),
    val previousSetsByExerciseId: Map<String, List<WorkoutSet>> = emptyMap(),
    val userProfile: UserProfile = UserProfile()
)

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: WorkoutPlanRepository,
    private val exerciseRepository: ExerciseRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    val timerManager: WorkoutTimerManager,
    @param:ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val templateId: String? = savedStateHandle.get<String>("templateId")?.takeIf { it.isNotBlank() }
    private val sessionId: String? = savedStateHandle.get<String>("sessionId")?.takeIf { it.isNotBlank() }

    private val _sessionState = MutableStateFlow<WorkoutSession?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _isFinished = MutableStateFlow(false)
    private val _previousSets = MutableStateFlow<Map<String, List<WorkoutSet>>>(emptyMap())

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        _sessionState,
        _isLoading,
        _isFinished,
        timerManager.timerState,
        _previousSets,
        userPreferencesRepository.userProfile
    ) { values ->
        val session = values[0] as WorkoutSession?
        val isLoading = values[1] as Boolean
        val isFinished = values[2] as Boolean
        val timerState = values[3] as GlobalTimerState
        @Suppress("UNCHECKED_CAST")
        val prevSets = values[4] as Map<String, List<WorkoutSet>>
        val profile = values[5] as UserProfile
        ActiveWorkoutUiState(
            session = session,
            isLoading = isLoading,
            isFinished = isFinished,
            timerState = timerState,
            previousSetsByExerciseId = prevSets,
            userProfile = profile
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
            val profile = userPreferencesRepository.userProfile.first()
            if (sessionId != null) {
                val existing = sessionRepository.getSessionById(sessionId)
                if (existing != null) {
                    _sessionState.value = existing
                    loadPreviousSetsForSession(existing)
                    syncCardioTimersForSession(existing)
                    _isLoading.value = false
                    ActiveWorkoutService.startService(context)
                    return@launch
                }
            }

            val active = sessionRepository.getActiveSession()
            if (active != null) {
                _sessionState.value = active
                loadPreviousSetsForSession(active)
                syncCardioTimersForSession(active)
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
                    val catalogEx = exerciseRepository.getExerciseById(templateEx.exerciseId)
                    val resolvedMuscle = catalogEx?.primaryMuscleGroup ?: MuscleGroup.CHEST
                    val resolvedTracking = catalogEx?.trackingType ?: TrackingType.WEIGHT_REPS
                    val resolvedMultiplier = catalogEx?.volumeMultiplier ?: 1
                    val isCardioOrDuration = resolvedTracking.name.startsWith("CARDIO") ||
                        resolvedTracking == TrackingType.DURATION
                    val prevSets = sessionRepository.getPreviousCompletedSets(templateEx.exerciseId)

                    val sets = if (isCardioOrDuration) {
                        listOf(
                            WorkoutSet(
                                id = UUID.randomUUID().toString(),
                                workoutExerciseId = "",
                                setNumber = 1,
                                durationSeconds = prevSets.firstOrNull()?.durationSeconds,
                                distanceMeters = prevSets.firstOrNull()?.distanceMeters,
                                setType = SetType.WORKING,
                                isCompleted = false
                            )
                        )
                    } else {
                        (1..templateEx.targetSets.coerceAtLeast(1)).map { setNum ->
                            val prevSet = prevSets.firstOrNull { it.setNumber == setNum }
                                ?: prevSets.getOrNull(setNum - 1)
                            val initialWeight = templateEx.suggestedWeightKg
                                ?: if (profile.autoFillPreviousSets) prevSet?.weightKg else null
                            val initialReps = if (templateEx.targetRepsMin > 0) {
                                templateEx.targetRepsMin
                            } else if (profile.autoFillPreviousSets) {
                                prevSet?.reps
                            } else null

                            WorkoutSet(
                                id = UUID.randomUUID().toString(),
                                workoutExerciseId = "",
                                setNumber = setNum,
                                weightKg = initialWeight,
                                reps = initialReps,
                                setType = SetType.WORKING,
                                isCompleted = false
                            )
                        }
                    }

                    WorkoutExercise(
                        id = UUID.randomUUID().toString(),
                        sessionId = "",
                        exerciseId = templateEx.exerciseId,
                        exerciseName = catalogEx?.name ?: templateEx.exerciseName,
                        primaryMuscleGroup = resolvedMuscle,
                        trackingType = resolvedTracking,
                        volumeMultiplier = resolvedMultiplier,
                        orderIndex = index,
                        notes = templateEx.notes,
                        sets = sets
                    )
                } ?: emptyList()
            } else {
                sessionName = "Log Workout"
                exercises = emptyList()
            }

            val newId = sessionRepository.startSession(sessionName, templateId, exercises)
            val startedSession = sessionRepository.getSessionById(newId)
            _sessionState.value = startedSession
            startedSession?.let {
                loadPreviousSetsForSession(it)
                syncCardioTimersForSession(it)
            }
            _isLoading.value = false
            ActiveWorkoutService.startService(context)
        }
    }

    private suspend fun loadPreviousSetsForSession(session: WorkoutSession) {
        val updatedMap = _previousSets.value.toMutableMap()
        for (ex in session.exercises) {
            updatedMap[ex.exerciseId] = sessionRepository.getPreviousCompletedSets(ex.exerciseId, session.id)
        }
        _previousSets.value = updatedMap
    }

    private fun syncCardioTimersForSession(session: WorkoutSession) {
        val cardioPairs = session.exercises
            .filter { it.trackingType.name.startsWith("CARDIO") || it.trackingType == TrackingType.DURATION }
            .map { ex ->
                val persistedSecs = ex.sets.firstOrNull()?.durationSeconds ?: 0
                ex.id to persistedSecs
            }
        if (cardioPairs.isNotEmpty()) {
            timerManager.syncCardioTimers(cardioPairs)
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

    fun toggleCardioTimer(exercise: WorkoutExercise) {
        viewModelScope.launch {
            val newAccumulated = timerManager.toggleCardioTimer(exercise.id)
            val set = exercise.sets.firstOrNull() ?: return@launch
            val updated = set.copy(
                durationSeconds = newAccumulated,
                isCompleted = set.isCompleted || newAccumulated > 0,
                completedAtMs = if (newAccumulated > 0) System.currentTimeMillis() else set.completedAtMs
            )
            sessionRepository.updateSet(updated)
            updateSetInState(updated)
        }
    }

    fun updateCardioSet(
        exerciseId: String,
        set: WorkoutSet,
        durationSeconds: Int? = set.durationSeconds,
        distanceMeters: Double? = set.distanceMeters,
        rpe: Float? = set.rpe,
        inclinePct: Float? = set.inclinePct,
        avgHr: Int? = set.avgHr,
        avgWatts: Int? = set.avgWatts,
        resistanceLevel: Int? = set.resistanceLevel,
        laps: Int? = set.laps,
        floors: Int? = set.floors,
        rounds: Int? = set.rounds,
        isCompleted: Boolean = set.isCompleted
    ) {
        viewModelScope.launch {
            if (durationSeconds != null) {
                timerManager.setCardioSeconds(exerciseId, durationSeconds)
            }
            val updated = set.copy(
                durationSeconds = durationSeconds,
                distanceMeters = distanceMeters,
                rpe = rpe,
                inclinePct = inclinePct,
                avgHr = avgHr,
                avgWatts = avgWatts,
                resistanceLevel = resistanceLevel,
                laps = laps,
                floors = floors,
                rounds = rounds,
                isCompleted = isCompleted,
                completedAtMs = if (isCompleted) (set.completedAtMs ?: System.currentTimeMillis()) else null
            )
            sessionRepository.updateSet(updated)
            updateSetInState(updated)
        }
    }

    fun toggleSetCompletion(
        exercise: WorkoutExercise,
        set: WorkoutSet,
        weightKg: Double?,
        reps: Int?,
        durationSeconds: Int? = set.durationSeconds,
        rpe: Float? = set.rpe
    ) {
        viewModelScope.launch {
            val markingComplete = !set.isCompleted
            val updated = set.copy(
                isCompleted = markingComplete,
                weightKg = weightKg ?: set.weightKg,
                reps = reps ?: set.reps,
                durationSeconds = durationSeconds ?: set.durationSeconds,
                rpe = rpe ?: set.rpe,
                completedAtMs = if (markingComplete) System.currentTimeMillis() else null
            )
            sessionRepository.updateSet(updated)
            updateSetInState(updated)
        }
    }

    fun updateSetValues(
        set: WorkoutSet,
        weightKg: Double?,
        reps: Int?,
        setType: SetType = set.setType,
        durationSeconds: Int? = set.durationSeconds,
        distanceMeters: Double? = set.distanceMeters,
        rpe: Float? = set.rpe
    ) {
        viewModelScope.launch {
            val updated = set.copy(
                weightKg = weightKg,
                reps = reps,
                setType = setType,
                durationSeconds = durationSeconds,
                distanceMeters = distanceMeters,
                rpe = rpe
            )
            sessionRepository.updateSet(updated)
            updateSetInState(updated)
        }
    }

    private fun updateSetInState(updated: WorkoutSet) {
        _sessionState.value?.let { session ->
            val updatedExercises = session.exercises.map { exercise ->
                if (exercise.id == updated.workoutExerciseId) {
                    exercise.copy(
                        sets = exercise.sets.map { s -> if (s.id == updated.id) updated else s }
                    )
                } else exercise
            }
            _sessionState.value = session.copy(exercises = updatedExercises)
        }
    }

    fun addExercises(exerciseIds: List<String>) {
        viewModelScope.launch {
            val currentSessionId = _sessionState.value?.id ?: return@launch
            val profile = userPreferencesRepository.userProfile.first()
            val exercises = exerciseRepository.getAllExercises().firstOrNull().orEmpty()
                .filter { it.id in exerciseIds }
            sessionRepository.addExercises(currentSessionId, exercises)
            val refreshed = sessionRepository.getSessionById(currentSessionId)
            if (refreshed != null) {
                loadPreviousSetsForSession(refreshed)
                if (profile.autoFillPreviousSets) {
                    val prevMap = _previousSets.value
                    for (ex in refreshed.exercises) {
                        if (ex.exerciseId in exerciseIds) {
                            val firstSet = ex.sets.firstOrNull()
                            val prevFirst = prevMap[ex.exerciseId]?.firstOrNull()
                            if (firstSet != null && prevFirst != null &&
                                firstSet.weightKg == null && firstSet.reps == null && firstSet.durationSeconds == null
                            ) {
                                sessionRepository.updateSet(
                                    firstSet.copy(
                                        weightKg = prevFirst.weightKg,
                                        reps = prevFirst.reps,
                                        durationSeconds = prevFirst.durationSeconds,
                                        distanceMeters = prevFirst.distanceMeters
                                    )
                                )
                            }
                        }
                    }
                }
                val latest = sessionRepository.getSessionById(currentSessionId)
                _sessionState.value = latest
                latest?.let(::syncCardioTimersForSession)
            }
        }
    }

    fun addSet(exercise: WorkoutExercise) {
        viewModelScope.launch {
            val nextSetNum = (exercise.sets.maxOfOrNull { it.setNumber } ?: 0) + 1
            val previousSet = exercise.sets.lastOrNull()
            val prevSessionSet = _previousSets.value[exercise.exerciseId]?.let { prevList ->
                prevList.firstOrNull { it.setNumber == nextSetNum } ?: prevList.getOrNull(nextSetNum - 1)
            }
            val profile = userPreferencesRepository.userProfile.first()
            val initialWeight = previousSet?.weightKg
                ?: if (profile.autoFillPreviousSets) prevSessionSet?.weightKg else null
            val initialReps = previousSet?.reps
                ?: if (profile.autoFillPreviousSets) prevSessionSet?.reps else null

            sessionRepository.addSet(
                exercise.id,
                WorkoutSet(
                    id = UUID.randomUUID().toString(),
                    workoutExerciseId = exercise.id,
                    setNumber = nextSetNum,
                    weightKg = initialWeight,
                    reps = initialReps,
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
            val updatedList = reorderedList.mapIndexed { index, ex ->
                ex.copy(orderIndex = index)
            }
            _sessionState.value?.let { session ->
                _sessionState.value = session.copy(exercises = updatedList)
            }
            sessionRepository.reorderExercises(updatedList)
        }
    }

    fun removeExercise(exerciseId: String) {
        viewModelScope.launch {
            sessionRepository.removeExercise(exerciseId)
            refreshSession()
        }
    }

    private suspend fun flushActiveCardioTimers() {
        val session = _sessionState.value ?: return
        for (ex in session.exercises) {
            if (ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION) {
                val elapsed = timerManager.getCardioElapsedSecs(ex.id)
                val firstSet = ex.sets.firstOrNull()
                if (firstSet != null && (elapsed > 0 || (firstSet.distanceMeters ?: 0.0) > 0.0)) {
                    val updated = firstSet.copy(
                        durationSeconds = elapsed.takeIf { it > 0 } ?: firstSet.durationSeconds,
                        isCompleted = true,
                        completedAtMs = firstSet.completedAtMs ?: System.currentTimeMillis()
                    )
                    sessionRepository.updateSet(updated)
                }
            }
        }
    }

    private suspend fun removeEmptyEntriesBeforeSave(sessionId: String) {
        val session = sessionRepository.getSessionById(sessionId) ?: return
        val remainingExercises = mutableListOf<WorkoutExercise>()

        for (exercise in session.exercises) {
            val (validSets, emptySets) = exercise.sets.partition { it.hasEntryData(exercise.trackingType) }
            if (validSets.isEmpty()) {
                sessionRepository.removeExercise(exercise.id)
            } else {
                for (emptySet in emptySets) {
                    sessionRepository.removeSet(emptySet.id)
                }
                validSets.forEachIndexed { idx, set ->
                    val newSetNumber = idx + 1
                    if (set.setNumber != newSetNumber) {
                        sessionRepository.updateSet(set.copy(setNumber = newSetNumber))
                    }
                }
                remainingExercises.add(exercise)
            }
        }

        if (remainingExercises.size != session.exercises.size) {
            sessionRepository.reorderExercises(remainingExercises)
        }
    }

    fun saveWorkout(name: String, notes: String) {
        viewModelScope.launch {
            val currentSessionId = _sessionState.value?.id ?: return@launch
            flushActiveCardioTimers()
            removeEmptyEntriesBeforeSave(currentSessionId)
            sessionRepository.updateSessionDetails(currentSessionId, name.trim(), notes.trim())
            sessionRepository.updateSessionStatus(currentSessionId, SessionStatus.COMPLETED)
            refreshSession()
            timerManager.clearCardioTimers()
            timerManager.skipRestTimer()
            ActiveWorkoutService.stopService(context)
            _isFinished.value = true
        }
    }

    fun finishWorkout() {
        viewModelScope.launch {
            _sessionState.value?.id?.let { id ->
                flushActiveCardioTimers()
                removeEmptyEntriesBeforeSave(id)
                sessionRepository.updateSessionStatus(id, SessionStatus.COMPLETED)
                refreshSession()
                timerManager.clearCardioTimers()
                timerManager.skipRestTimer()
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
                timerManager.clearCardioTimers()
                timerManager.skipRestTimer()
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

internal fun WorkoutSet.hasEntryData(trackingType: TrackingType): Boolean {
    return when (trackingType) {
        TrackingType.WEIGHT_REPS,
        TrackingType.WEIGHT_REPS_EACH,
        TrackingType.ASSISTED_BW_REPS -> {
            (weightKg ?: 0.0) > 0.0 || (reps ?: 0) > 0
        }
        TrackingType.BW_REPS -> {
            (reps ?: 0) > 0 || (weightKg ?: 0.0) > 0.0
        }
        TrackingType.WEIGHTED_DISTANCE -> {
            (weightKg ?: 0.0) > 0.0 || (distanceMeters ?: 0.0) > 0.0
        }
        TrackingType.DURATION -> {
            (durationSeconds ?: 0) > 0
        }
        TrackingType.CARDIO_RUN,
        TrackingType.CARDIO_CYCLE,
        TrackingType.CARDIO_SWIM,
        TrackingType.CARDIO_ROW,
        TrackingType.CARDIO_STAIRS,
        TrackingType.CARDIO_HIIT -> {
            (durationSeconds ?: 0) > 0 ||
                (distanceMeters ?: 0.0) > 0.0 ||
                (elevationMeters ?: 0.0) > 0.0 ||
                (inclinePct ?: 0f) > 0f ||
                (resistanceLevel ?: 0) > 0 ||
                (avgHr ?: 0) > 0 ||
                (cadence ?: 0) > 0 ||
                (avgWatts ?: 0) > 0 ||
                (laps ?: 0) > 0 ||
                (damper ?: 0) > 0 ||
                (floors ?: 0) > 0 ||
                (jumps ?: 0) > 0 ||
                (rounds ?: 0) > 0
        }
    }
}
