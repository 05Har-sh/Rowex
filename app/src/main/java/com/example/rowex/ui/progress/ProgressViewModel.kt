package com.example.rowex.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ExerciseProgressSummary(
    val exerciseName: String,
    val maxWeightKg: Double,
    val maxEstimated1Rm: Double,
    val totalSetsCompleted: Int
)

data class ProgressUiState(
    val totalWorkoutsCompleted: Int = 0,
    val totalVolumeLiftedKg: Double = 0.0,
    val exerciseSummaries: List<ExerciseProgressSummary> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = sessionRepository.getAllSessions()
        .map { sessions ->
            val completed = sessions.filter { it.status.name == "COMPLETED" }
            var totalVolume = 0.0
            val exerciseStatsMap = mutableMapOf<String, MutableList<Triple<Double, Int, Double>>>()

            for (session in completed) {
                for (ex in session.exercises) {
                    val list = exerciseStatsMap.getOrPut(ex.exerciseName) { mutableListOf() }
                    for (set in ex.sets) {
                        if (set.isCompleted && set.weightKindValidOrEquivalent() && set.weightKg != null && set.reps != null && set.reps > 0) {
                            val setVol = set.weightKg * set.reps
                            totalVolume += setVol
                            val e1rm = set.weightKg * (1.0 + set.reps.toDouble() / 30.0)
                            list.add(Triple(set.weightKg, set.reps, e1rm))
                        }
                    }
                }
            }

            val summaries = exerciseStatsMap.map { (name, triples) ->
                val maxW = triples.maxOfOrNull { it.first } ?: 0.0
                val maxE1 = triples.maxOfOrNull { it.third } ?: 0.0
                ExerciseProgressSummary(
                    exerciseName = name,
                    maxWeightKg = maxW,
                    maxEstimated1Rm = maxE1,
                    totalSetsCompleted = triples.size
                )
            }.sortedByDescending { it.totalSetsCompleted }

            ProgressUiState(
                totalWorkoutsCompleted = completed.size,
                totalVolumeLiftedKg = totalVolume,
                exerciseSummaries = summaries,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProgressUiState(isLoading = true)
        )

    private fun com.example.rowex.domain.model.WorkoutSet.weightKindValidOrEquivalent(): Boolean {
        return weightKg != null && weightKg > 0.0
    }
}
