package com.example.rowex.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.data.backup.WorkoutBackupManager
import com.example.rowex.domain.model.UserProfile
import com.example.rowex.domain.model.usernameFromName
import com.example.rowex.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val nameText: String = "",
    val unitsMode: String = "metric", // "metric" (kg/cm) or "imperial" (lb/in)
    val ageText: String = "",
    val sex: String = "Prefer not", // "Male", "Female", "Prefer not"
    val heightText: String = "",
    val weightText: String = "",
    val topGoal: String = "Build muscle",
    val experienceLevel: String = "Intermediate",
    val daysPerWeek: Int = 4,
    val selectedDays: Set<String> = setOf("M-0", "W-2", "F-4", "S-5"),
    val sessionDuration: String = "60 min",
    val trainLocation: String = "Full gym",
    val selectedPlan: String = "Upper / Lower",
    val reminderDays: Set<String> = setOf("M-0", "W-2", "F-4", "S-5"),
    val reminderTime: String = "18:00",
    val defaultRestSec: Int = 90,
    val restTimerNotif: Boolean = true,
    val workoutNotif: Boolean = true
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val backupManager: WorkoutBackupManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(nameText = name) }
    }

    fun updateUnitsMode(mode: String) {
        _uiState.update { it.copy(unitsMode = mode) }
    }

    fun updateAge(age: String) {
        _uiState.update { it.copy(ageText = age) }
    }

    fun selectSex(sex: String) {
        _uiState.update { it.copy(sex = sex) }
    }

    fun updateHeight(height: String) {
        _uiState.update { it.copy(heightText = height) }
    }

    fun updateWeight(weight: String) {
        _uiState.update { it.copy(weightText = weight) }
    }

    fun selectGoal(goal: String) {
        _uiState.update { it.copy(topGoal = goal) }
    }

    fun selectExperience(level: String) {
        _uiState.update { it.copy(experienceLevel = level) }
    }

    fun selectDaysPerWeek(days: Int) {
        _uiState.update { it.copy(daysPerWeek = days) }
    }

    fun toggleDaySelection(day: String) {
        _uiState.update { state ->
            val updated = if (state.selectedDays.contains(day)) {
                state.selectedDays - day
            } else {
                state.selectedDays + day
            }
            state.copy(selectedDays = updated, reminderDays = updated)
        }
    }

    fun selectSessionDuration(dur: String) {
        _uiState.update { it.copy(sessionDuration = dur) }
    }

    fun selectTrainLocation(loc: String) {
        _uiState.update { it.copy(trainLocation = loc) }
    }

    fun selectPlan(plan: String) {
        _uiState.update { it.copy(selectedPlan = plan) }
    }

    fun toggleReminderDay(day: String) {
        _uiState.update { state ->
            val updated = if (state.reminderDays.contains(day)) {
                state.reminderDays - day
            } else {
                state.reminderDays + day
            }
            state.copy(reminderDays = updated)
        }
    }

    fun updateReminderTime(time: String) {
        _uiState.update { it.copy(reminderTime = time) }
    }

    fun selectRestSec(sec: Int) {
        _uiState.update { it.copy(defaultRestSec = sec) }
    }

    fun toggleRestTimerNotif(enabled: Boolean) {
        _uiState.update { it.copy(restTimerNotif = enabled) }
    }

    fun toggleWorkoutNotif(enabled: Boolean) {
        _uiState.update { it.copy(workoutNotif = enabled) }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 0) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        }
    }

    fun nextStep(onComplete: () -> Unit) {
        val state = _uiState.value
        if (state.currentStep < 7) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        } else {
            completeOnboarding(onComplete)
        }
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val weightUnit = if (state.unitsMode == "imperial") "lbs" else "kg"
            val heightUnit = if (state.unitsMode == "imperial") "in" else "cm"
            val distanceUnit = if (state.unitsMode == "imperial") "miles" else "kilometers"

            val heightVal = state.heightText.toDoubleOrNull() ?: 0.0
            val weightVal = state.weightText.toDoubleOrNull() ?: 0.0

            val restSec = when (state.sessionDuration) {
                "30 min" -> 60
                "45 min" -> 75
                "60 min" -> 90
                "90 min" -> 120
                else -> state.defaultRestSec
            }

            val username = if (state.nameText.isNotBlank()) {
                usernameFromName(state.nameText)
            } else ""

            val ageVal = state.ageText.toIntOrNull() ?: 0

            val profile = UserProfile(
                isOnboardingCompleted = true,
                name = state.nameText.trim(),
                age = ageVal,
                username = username,
                topGoal = state.topGoal,
                gender = state.sex,
                heightValue = heightVal,
                heightUnit = heightUnit,
                weightValue = weightVal,
                weightUnit = weightUnit,
                distanceUnit = distanceUnit,
                defaultRestSeconds = restSec,
                restTimerNotification = state.restTimerNotif,
                workoutNotification = state.workoutNotif
            )
            userPreferencesRepository.saveUserProfile(profile)
            onComplete()
        }
    }

    fun restoreBackup(jsonOrCsvContent: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val success = backupManager.importBackup(jsonOrCsvContent)
            if (success) {
                userPreferencesRepository.setOnboardingCompleted(true)
                onComplete()
            }
        }
    }
}
