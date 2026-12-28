package com.example.rowex.ui.navigation

import androidx.annotation.DrawableRes
import com.example.rowex.R

sealed class BottomNavItem(
    val route: String,
    val title: String,
    @DrawableRes val iconResId: Int
) {
    object Home : BottomNavItem(Screen.Home.route, "Home", R.drawable.ic_nav_home)
    object Workouts : BottomNavItem(Screen.Workouts.route, "Workout", R.drawable.ic_nav_workout)
    object History : BottomNavItem(Screen.History.route, "History", R.drawable.ic_nav_history)
    object Profile : BottomNavItem(Screen.Profile.route, "Profile", R.drawable.ic_nav_profile)
}
