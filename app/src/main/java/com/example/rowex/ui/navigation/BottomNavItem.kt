package com.example.rowex.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home)
    object Workouts : BottomNavItem(Screen.Workouts.route, "Workout", Icons.Default.FitnessCenter)
    object Profile : BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person)
}
