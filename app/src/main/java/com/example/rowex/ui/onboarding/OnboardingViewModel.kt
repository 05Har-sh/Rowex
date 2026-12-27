package com.example.rowex.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.UserProfile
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
    val name: String = "",
    val topGoal: String = "",
    val gender: String = "",
    val birthdayDay: Int = 0,
    val birthdayMonth: String = "",
    val birthdayYear: Int = 0,
    val heightValueCm: Int = 0,
    val heightFeet: Int = 0,
    val heightInches: Int = 0,
    val heightUnit: String = "cm" // "cm" or "ft_in"
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun selectGoal(goal: String) {
        _uiState.update { it.copy(topGoal = goal) }
    }

    fun selectGender(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun updateBirthday(day: Int, month: String, year: Int) {
        _uiState.update {
            it.copy(
                birthdayDay = day,
                birthdayMonth = month,
                birthdayYear = year
            )
        }
    }

    fun updateHeightUnit(unit: String) {
        _uiState.update { it.copy(heightUnit = unit) }
    }

    fun updateHeightCm(cm: Int) {
        _uiState.update { it.copy(heightValueCm = cm) }
    }

    fun updateHeightFtIn(feet: Int, inches: Int) {
        _uiState.update { it.copy(heightFeet = feet, heightInches = inches) }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 0) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        }
    }

    fun nextStep(onComplete: () -> Unit) {
        val state = _uiState.value
        if (state.currentStep < 4) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        } else {
            completeOnboarding(onComplete)
        }
    }

    private fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val heightVal = if (state.heightUnit == "cm") {
                state.heightValueCm.toDouble().takeIf { it > 0 } ?: 0.0
            } else {
                (state.heightFeet * 30.48 + state.heightInches * 2.54).takeIf { it > 0 } ?: 0.0
            }

            val username = if (state.name.isNotBlank()) {
                state.name.lowercase().replace(" ", "") + "0012"
            } else {
                ""
            }

            val profile = UserProfile(
                isOnboardingCompleted = true,
                name = state.name.trim(),
                username = username,
                topGoal = state.topGoal,
                gender = state.gender,
                birthdayDay = state.birthdayDay,
                birthdayMonth = state.birthdayMonth,
                birthdayYear = state.birthdayYear,
                heightValue = heightVal,
                heightUnit = state.heightUnit
            )
            userPreferencesRepository.saveUserProfile(profile)
            onComplete()
        }
    }
}
