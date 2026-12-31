package com.example.rowex.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.UserPreferencesRepository
import com.example.rowex.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val completedSessions: List<WorkoutSession> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val isLoading: Boolean = false
)

internal fun filterHistorySessions(
    sessions: List<WorkoutSession>,
    query: String,
    fromEpochMs: Long? = null
): List<WorkoutSession> {
    val normalizedQuery = query.trim()
    return sessions.filter { session ->
        val matchesQuery = normalizedQuery.isEmpty() ||
            session.name.contains(normalizedQuery, ignoreCase = true) ||
            session.exercises.any { it.exerciseName.contains(normalizedQuery, ignoreCase = true) }
        val matchesDate = fromEpochMs == null || session.startTimeEpochMs >= fromEpochMs
        matchesQuery && matchesDate
    }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sessionRepository: WorkoutSessionRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        sessionRepository.getAllSessions(),
        userPreferencesRepository.userProfile
    ) { sessions, profile ->
        val completed = sessions.filter { it.status.name == "COMPLETED" }
        HistoryUiState(completedSessions = completed, userProfile = profile, isLoading = false)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState(isLoading = true)
        )

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
        }
    }
}
