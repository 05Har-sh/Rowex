package com.example.rowex.domain.model

data class UserProfile(
    val isOnboardingCompleted: Boolean = false,
    val name: String = "",
    val age: Int = 0,
    val username: String = "",
    val bio: String = "",
    val link: String = "",
    val topGoal: String = "",
    val weeklyWorkoutGoal: Int = 4,
    val gender: String = "",
    val birthdayDay: Int = 0,
    val birthdayMonth: String = "",
    val birthdayYear: Int = 0,
    val heightValue: Double = 0.0,
    val heightUnit: String = "cm", // "cm" or "in"
    val weightValue: Double = 0.0,
    val weightUnit: String = "kg", // "kg" or "lbs"
    val distanceUnit: String = "kilometers", // "kilometers" or "miles"
    val notificationsEnabled: Boolean = true,
    val restTimerNotification: Boolean = true,
    val workoutNotification: Boolean = true,
    val themeMode: String = "Dark", // "Dark", "Light", "System"
    val defaultRestSeconds: Int = 90,
    val autoStartRestTimer: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val soundAndHapticsEnabled: Boolean = true,
    val defaultBarbellKg: Double = 20.0,
    val autoFillPreviousSets: Boolean = true
)
