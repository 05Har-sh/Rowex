package com.example.rowex.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val metrics: List<BodyMetricEntity> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val bodyMetricRepository: BodyMetricRepository,
    private val sessionRepository: WorkoutSessionRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.userProfile,
        bodyMetricRepository.getAllMetrics(),
        sessionRepository.getAllSessions()
    ) { profile, metrics, sessions ->
        val completedSessions = sessions.filter { session ->
            session.status.name == "COMPLETED" &&
                session.exercises.any { ex -> ex.sets.any { s -> s.isCompleted } }
        }
        ProfileUiState(
            userProfile = profile,
            metrics = metrics,
            sessions = completedSessions,
            isLoading = false
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState(isLoading = true)
        )

    fun logBodyWeight(weightKg: Double) {
        viewModelScope.launch {
            bodyMetricRepository.saveMetric("WEIGHT", weightKg, "kg")
        }
    }

    fun deleteMetric(id: String) {
        viewModelScope.launch {
            bodyMetricRepository.deleteMetric(id)
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateName(name)
        }
    }

    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            userPreferencesRepository.saveUserProfile(profile)
        }
    }
}
