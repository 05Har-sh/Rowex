package com.example.rowex.domain.model

data class UserProfile(
    val isOnboardingCompleted: Boolean = false,
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val link: String = "",
    val topGoal: String = "Build Muscle", // "Fat Loss", "Build Muscle", "Strength Training", "Regular Fitness"
    val gender: String = "Male",
    val birthdayDay: Int = 4,
    val birthdayMonth: String = "Dec",
    val birthdayYear: Int = 2008,
    val heightValue: Double = 192.0,
    val heightUnit: String = "cm", // "cm" or "in"
    val weightValue: Double = 75.0,
    val weightUnit: String = "kg", // "kg" or "lbs"
    val distanceUnit: String = "kilometers", // "kilometers" or "miles"
    val notificationsEnabled: Boolean = true,
    val restTimerNotification: Boolean = true,
    val workoutNotification: Boolean = true,
    val themeMode: String = "Dark" // "Dark", "Light", "System"
)
