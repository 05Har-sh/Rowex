package com.example.rowex.ui.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.repository.WorkoutPlanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkoutPlansUiState(
    val plans: List<WorkoutPlan> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class WorkoutPlansViewModel @Inject constructor(
    private val workoutPlanRepository: WorkoutPlanRepository
) : ViewModel() {

    val uiState: StateFlow<WorkoutPlansUiState> = workoutPlanRepository.getAllWorkoutPlans()
        .map { WorkoutPlansUiState(plans = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WorkoutPlansUiState(isLoading = true)
        )

    fun duplicatePlan(planId: String) {
        viewModelScope.launch {
            workoutPlanRepository.duplicatePlan(planId)
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            workoutPlanRepository.deletePlan(planId)
        }
    }
}
