package com.example.rowex.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.backup.WorkoutBackupManager
import com.example.rowex.domain.model.BodyMetric
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.repository.BodyMetricRepository
import com.example.rowex.domain.repository.ExerciseRepository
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

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val metrics: List<BodyMetric> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val bodyMetricRepository: BodyMetricRepository,
    private val sessionRepository: WorkoutSessionRepository,
    private val planRepository: WorkoutPlanRepository,
    private val exerciseRepository: ExerciseRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val backupManager: WorkoutBackupManager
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
            started = SharingStarted.Eagerly,
            initialValue = ProfileUiState(isLoading = false)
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

    fun resetAllData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            sessionRepository.deleteAllSessions()
            planRepository.deleteAllPlans()
            bodyMetricRepository.deleteAllMetrics()
            exerciseRepository.deleteCustomExercises()
            exerciseRepository.resetExerciseUserFlags()
            userPreferencesRepository.clearAllPreferences()
            onComplete()
        }
    }

    suspend fun getExportJsonString(): String = backupManager.exportJsonString()

    suspend fun importJsonString(jsonString: String): Boolean = backupManager.importJsonString(jsonString)

    suspend fun importHevyCsvString(csvContent: String): Boolean = backupManager.importHevyCsvString(csvContent)
}
