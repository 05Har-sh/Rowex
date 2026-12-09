package com.example.rowex.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val metrics: List<BodyMetricEntity> = emptyList(),
    val sessions: List<com.example.rowex.domain.model.WorkoutSession> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val bodyMetricRepository: BodyMetricRepository,
    sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        bodyMetricRepository.getAllMetrics(),
        sessionRepository.getAllSessions()
    ) { metrics, sessions ->
        ProfileUiState(
            metrics = metrics,
            sessions = sessions.filter { it.status.name == "COMPLETED" },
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
}
