package com.example.rowex.ui.navigation

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rowex.ui.active.ActiveWorkoutScreen
import com.example.rowex.ui.active.ActiveWorkoutViewModel
import com.example.rowex.ui.exercises.ExerciseLibraryScreen
import com.example.rowex.ui.exercises.ExerciseLibraryViewModel
import com.example.rowex.ui.history.HistoryScreen
import com.example.rowex.ui.history.HistoryViewModel
import com.example.rowex.ui.home.HomeScreen
import com.example.rowex.ui.home.HomeViewModel
import com.example.rowex.ui.plans.WorkoutPlansScreen
import com.example.rowex.ui.plans.WorkoutPlansViewModel
import com.example.rowex.ui.profile.ProfileScreen
import com.example.rowex.ui.profile.ProfileViewModel
import com.example.rowex.ui.progress.ProgressScreen
import com.example.rowex.ui.progress.ProgressViewModel

@Composable
fun RowexNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Workouts,
        BottomNavItem.Profile
    )

    val view = LocalView.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = currentRoute in items.map { it.route } ||
        currentRoute == Screen.History.route ||
        currentRoute == Screen.Progress.route

    fun switchTab(route: String) {
        if (currentRoute != route) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 0.dp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        items.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                selected = selected,
                                onClick = { switchTab(item.route) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Workouts.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = viewModel,
                    onStartEmptyWorkout = {
                        navController.navigate(Screen.ActiveWorkout.createRoute())
                    },
                    onStartPlanWorkout = { templateId ->
                        navController.navigate(Screen.ActiveWorkout.createRoute(templateId = templateId))
                    },
                    onBrowseExercises = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute())
                    },
                    onCreatePlan = {
                        switchTab(Screen.Workouts.route)
                    },
                    onViewActiveWorkout = { sessionId ->
                        navController.navigate(Screen.ActiveWorkout.createRoute(sessionId = sessionId))
                    }
                )
            }

            composable(Screen.Workouts.route) {
                val viewModel: WorkoutPlansViewModel = hiltViewModel()
                WorkoutPlansScreen(
                    viewModel = viewModel,
                    onStartEmptyWorkout = {
                        navController.navigate(Screen.ActiveWorkout.createRoute())
                    },
                    onCreateNewPlan = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute())
                    },
                    onStartWorkoutFromPlan = { templateId ->
                        navController.navigate(Screen.ActiveWorkout.createRoute(templateId = templateId))
                    }
                )
            }

            composable(Screen.History.route) {
                val viewModel: HistoryViewModel = hiltViewModel()
                HistoryScreen(viewModel = viewModel)
            }

            composable(Screen.Progress.route) {
                val viewModel: ProgressViewModel = hiltViewModel()
                ProgressScreen(viewModel = viewModel)
            }

            composable(Screen.Profile.route) {
                val viewModel: ProfileViewModel = hiltViewModel()
                ProfileScreen(
                    viewModel = viewModel,
                    onStartWorkout = {
                        navController.navigate(Screen.ActiveWorkout.createRoute())
                    },
                    onViewStatistics = {
                        navController.navigate(Screen.Progress.route)
                    },
                    onViewExercises = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute())
                    },
                    onViewHistory = {
                        navController.navigate(Screen.History.route)
                    }
                )
            }

            composable(
                route = Screen.ExerciseLibrary.route,
                arguments = listOf(
                    navArgument("selectForWorkout") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { entry ->
                val viewModel: ExerciseLibraryViewModel = hiltViewModel()
                ExerciseLibraryScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    selectionMode = entry.arguments?.getBoolean("selectForWorkout") ?: false,
                    onExercisesSelected = { ids ->
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "selectedExerciseIds",
                            ArrayList(ids)
                        )
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.ActiveWorkout.route,
                arguments = listOf(
                    navArgument("templateId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("sessionId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                val viewModel: ActiveWorkoutViewModel = hiltViewModel()
                val selectedExerciseIds by remember(entry) {
                    entry.savedStateHandle.getStateFlow(
                        "selectedExerciseIds",
                        arrayListOf<String>()
                    )
                }.collectAsState()
                ActiveWorkoutScreen(
                    viewModel = viewModel,
                    onWorkoutFinished = {
                        navController.popBackStack()
                    },
                    onAddExercise = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute(selectForWorkout = true))
                    },
                    selectedExerciseIds = selectedExerciseIds,
                    onSelectedExercisesConsumed = {
                        entry.savedStateHandle["selectedExerciseIds"] = arrayListOf<String>()
                    }
                )
            }
        }
    }
}
