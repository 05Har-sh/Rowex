package com.example.rowex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.calculateSetVolumeKg
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import java.util.Calendar

data class HomeUiState(
    val userProfile: UserProfile = UserProfile(),
    val recentPlans: List<WorkoutPlan> = emptyList(),
    val recentSessions: List<WorkoutSession> = emptyList(),
    val allCompletedSessions: List<WorkoutSession> = emptyList(),
    val activeSession: WorkoutSession? = null,
    val completedSessionsCountThisWeek: Int = 0,
    val totalVolumeThisWeekKg: Double = 0.0,
    val streakWeeks: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    planRepository: WorkoutPlanRepository,
    private val sessionRepository: WorkoutSessionRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        userPreferencesRepository.userProfile,
        planRepository.getAllWorkoutPlans(),
        sessionRepository.getAllSessions()
    ) { profile, plans, sessions ->
        val active = sessions.find { it.status.name == "IN_PROGRESS" }
        val completed = sessions.filter { it.status.name == "COMPLETED" }

        val calNow = Calendar.getInstance()
        val currentYear = calNow.get(Calendar.YEAR)
        val currentWeek = calNow.get(Calendar.WEEK_OF_YEAR)

        val thisWeekSessions = completed.filter { s ->
            val c = Calendar.getInstance().apply { timeInMillis = s.startTimeEpochMs }
            c.get(Calendar.YEAR) == currentYear && c.get(Calendar.WEEK_OF_YEAR) == currentWeek
        }

        val thisWeekVolume = thisWeekSessions.sumOf { s ->
            s.exercises.sumOf { ex ->
                ex.sets.sumOf { set -> calculateSetVolumeKg(ex, set) }
            }
        }

        val streak = calculateWeekStreak(completed)

        HomeUiState(
            userProfile = profile,
            recentPlans = plans.take(3),
            recentSessions = completed.take(3),
            allCompletedSessions = completed,
            activeSession = active,
            completedSessionsCountThisWeek = thisWeekSessions.size,
            totalVolumeThisWeekKg = thisWeekVolume,
            streakWeeks = streak,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    private fun calculateWeekStreak(completedSessions: List<WorkoutSession>): Int {
        if (completedSessions.isEmpty()) return 0
        val cal = Calendar.getInstance()
        val workedWeeks = completedSessions.map { s ->
            cal.timeInMillis = s.startTimeEpochMs
            cal.get(Calendar.YEAR) to cal.get(Calendar.WEEK_OF_YEAR)
        }.toSet()

        val checkCal = Calendar.getInstance()
        var streak = 0

        var y = checkCal.get(Calendar.YEAR)
        var w = checkCal.get(Calendar.WEEK_OF_YEAR)

        if (!workedWeeks.contains(y to w)) {
            checkCal.add(Calendar.WEEK_OF_YEAR, -1)
            y = checkCal.get(Calendar.YEAR)
            w = checkCal.get(Calendar.WEEK_OF_YEAR)
            if (!workedWeeks.contains(y to w)) {
                return 0
            }
        }

        while (workedWeeks.contains(y to w)) {
            streak++
            checkCal.add(Calendar.WEEK_OF_YEAR, -1)
            y = checkCal.get(Calendar.YEAR)
            w = checkCal.get(Calendar.WEEK_OF_YEAR)
        }

        return streak
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
        }
    }

    fun updateWeeklyWorkoutGoal(goal: Int) {
        viewModelScope.launch {
            userPreferencesRepository.updateWeeklyWorkoutGoal(goal.coerceIn(1, 7))
        }
    }
}
