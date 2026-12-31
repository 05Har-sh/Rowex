package com.example.rowex.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.Exercise
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.calculateSetVolumeKg
import com.example.rowex.domain.model.estimateEpley1RmKg
import com.example.rowex.domain.repository.ExerciseRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class DailyWorkoutActivity(
    val label: String,
    val completedSetCount: Int
)

data class ExerciseProgressSummary(
    val exerciseId: String,
    val exerciseName: String,
    val maxWeightKg: Double,
    val maxEstimated1Rm: Double,
    val totalSetsCompleted: Int,
    val supports1RM: Boolean
)

data class ProgressUiState(
    val totalWorkoutsCompleted: Int = 0,
    val totalVolumeLiftedKg: Double = 0.0,
    val exerciseSummaries: List<ExerciseProgressSummary> = emptyList(),
    val dailyActivity: List<DailyWorkoutActivity> = emptyList(),
    val weightUnit: String = "kg",
    val isLoading: Boolean = false
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    sessionRepository: WorkoutSessionRepository,
    exerciseRepository: ExerciseRepository,
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        sessionRepository.getAllSessions(),
        exerciseRepository.getAllExercises(),
        userPreferencesRepository.userProfile
    ) { sessions, exercises, profile ->
        calculateProgress(sessions, exercises, profile.weightUnit)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProgressUiState(isLoading = true)
        )
}

private data class MutableExerciseProgress(
    val exerciseId: String,
    val exerciseName: String,
    val supports1RM: Boolean,
    var maxWeightKg: Double = 0.0,
    var maxEstimated1Rm: Double = 0.0,
    var totalSetsCompleted: Int = 0
)

internal fun calculateProgress(
    sessions: List<WorkoutSession>,
    exercises: List<Exercise>,
    weightUnit: String
): ProgressUiState {
    val completed = sessions.filter { it.status.name == "COMPLETED" }
    val exerciseCatalog = exercises.associateBy { it.id }
    val exerciseStats = mutableMapOf<String, MutableExerciseProgress>()
    var totalVolumeKg = 0.0

    for (session in completed) {
        for (exercise in session.exercises) {
            val supports1RM = exerciseCatalog[exercise.exerciseId]?.supports1RM == true
            for (set in exercise.sets) {
                totalVolumeKg += calculateSetVolumeKg(exercise, set)
                if (
                    !set.isCompleted ||
                    set.setType == SetType.WARMUP ||
                    (set.weightKg ?: 0.0) <= 0.0 ||
                    (set.reps ?: 0) <= 0
                ) {
                    continue
                }

                val stats = exerciseStats.getOrPut(exercise.exerciseId) {
                    MutableExerciseProgress(
                        exerciseId = exercise.exerciseId,
                        exerciseName = exercise.exerciseName,
                        supports1RM = supports1RM
                    )
                }
                val weightKg = set.weightKg ?: continue
                stats.maxWeightKg = maxOf(stats.maxWeightKg, weightKg)
                stats.totalSetsCompleted++
                estimateEpley1RmKg(set, supports1RM)?.let { estimated ->
                    stats.maxEstimated1Rm = maxOf(stats.maxEstimated1Rm, estimated)
                }
            }
        }
    }

    return ProgressUiState(
        totalWorkoutsCompleted = completed.size,
        totalVolumeLiftedKg = totalVolumeKg,
        exerciseSummaries = exerciseStats.values.map { stats ->
            ExerciseProgressSummary(
                exerciseId = stats.exerciseId,
                exerciseName = stats.exerciseName,
                maxWeightKg = stats.maxWeightKg,
                maxEstimated1Rm = stats.maxEstimated1Rm,
                totalSetsCompleted = stats.totalSetsCompleted,
                supports1RM = stats.supports1RM
            )
        }.sortedByDescending { it.totalSetsCompleted },
        dailyActivity = buildLastSevenDaysActivity(completed),
        weightUnit = weightUnit,
        isLoading = false
    )
}

internal fun buildLastSevenDaysActivity(
    sessions: List<WorkoutSession>,
    nowMs: Long = System.currentTimeMillis()
): List<DailyWorkoutActivity> {
    val today = Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dayStarts = (6 downTo 0).map { daysAgo ->
        (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
    }
    val dateFormat = SimpleDateFormat("EEE", Locale.getDefault())
    val countsByDay = dayStarts.associate { day ->
        day.timeInMillis to 0
    }.toMutableMap()

    for (session in sessions) {
        if (session.status.name != "COMPLETED") continue
        val sessionDay = Calendar.getInstance().apply {
            timeInMillis = session.startTimeEpochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        if (sessionDay !in countsByDay) continue
        val completedSets = session.exercises.sumOf { exercise ->
            exercise.sets.count { it.isCompleted }
        }
        countsByDay[sessionDay] = countsByDay.getValue(sessionDay) + completedSets
    }

    return dayStarts.map { day ->
        DailyWorkoutActivity(
            label = dateFormat.format(Date(day.timeInMillis)),
            completedSetCount = countsByDay.getValue(day.timeInMillis)
        )
    }
}
