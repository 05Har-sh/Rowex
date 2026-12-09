package com.example.rowex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val userProfile: UserProfile = UserProfile(),
    val recentPlans: List<WorkoutPlan> = emptyList(),
    val recentSessions: List<WorkoutSession> = emptyList(),
    val allCompletedSessions: List<WorkoutSession> = emptyList(),
    val activeSession: WorkoutSession? = null,
    val completedSessionsCountThisWeek: Int = 0,
    val totalVolumeThisWeekKg: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    planRepository: WorkoutPlanRepository,
    sessionRepository: WorkoutSessionRepository,
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        userPreferencesRepository.userProfile,
        planRepository.getAllWorkoutPlans(),
        sessionRepository.getAllSessions()
    ) { profile, plans, sessions ->
        val active = sessions.find { it.status.name == "IN_PROGRESS" }
        val completed = sessions.filter { it.status.name == "COMPLETED" }
        HomeUiState(
            userProfile = profile,
            recentPlans = plans.take(3),
            recentSessions = completed.take(3),
            allCompletedSessions = completed,
            activeSession = active,
            completedSessionsCountThisWeek = completed.size,
            totalVolumeThisWeekKg = 0.0,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )
}
