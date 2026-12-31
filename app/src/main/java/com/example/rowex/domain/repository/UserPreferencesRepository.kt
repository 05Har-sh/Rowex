package com.example.rowex.domain.repository

import com.example.rowex.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userProfile: Flow<UserProfile>
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun updateName(name: String)
    suspend fun updateWeeklyWorkoutGoal(goal: Int)
    suspend fun clearAllPreferences()
}
