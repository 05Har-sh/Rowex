package com.example.rowex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.WorkoutPlanRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HomeUiState(
    val recentPlans: List<WorkoutPlan> = emptyList(),
    val recentSessions: List<WorkoutSession> = emptyList(),
    val activeSession: WorkoutSession? = null,
    val completedSessionsCountThisWeek: Int = 0,
    val totalVolumeThisWeekKg: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    planRepository: WorkoutPlanRepository,
    sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        planRepository.getAllWorkoutPlans(),
        sessionRepository.getAllSessions()
    ) { plans, sessions ->
        val active = sessions.find { it.status.name == "IN_PROGRESS" }
        val completed = sessions.filter { it.status.name == "COMPLETED" }
        HomeUiState(
            recentPlans = plans.take(3),
            recentSessions = completed.take(3),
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
