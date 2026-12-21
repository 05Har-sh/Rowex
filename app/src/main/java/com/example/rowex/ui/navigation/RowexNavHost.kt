package com.example.rowex.ui.navigation

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.ui.active.ActiveWorkoutScreen
import com.example.rowex.ui.active.ActiveWorkoutViewModel
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.formatElapsedTimer
import com.example.rowex.ui.exercises.ExerciseLibraryScreen
import com.example.rowex.ui.exercises.ExerciseLibraryViewModel
import com.example.rowex.ui.history.HistoryScreen
import com.example.rowex.ui.history.HistoryViewModel
import com.example.rowex.ui.home.HomeScreen
import com.example.rowex.ui.home.HomeViewModel
import com.example.rowex.ui.onboarding.OnboardingScreen
import com.example.rowex.ui.onboarding.OnboardingViewModel
import com.example.rowex.ui.plans.WorkoutPlansScreen
import com.example.rowex.ui.plans.WorkoutPlansViewModel
import com.example.rowex.ui.profile.ProfileScreen
import com.example.rowex.ui.profile.ProfileViewModel
import com.example.rowex.ui.progress.ProgressScreen
import com.example.rowex.ui.progress.ProgressViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun RowexNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val homeViewModel: HomeViewModel = hiltViewModel()
    val profileState by profileViewModel.uiState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()

    val activeSession = homeState.activeSession
    var sessionToDiscard by remember { mutableStateOf<WorkoutSession?>(null) }

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Workouts,
        BottomNavItem.Profile
    )

    val view = LocalView.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = (currentRoute in items.map { it.route } ||
        currentRoute == Screen.History.route ||
        currentRoute == Screen.Progress.route) && currentRoute != Screen.Onboarding.route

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Floating Active Workout Bar if session is running and not on ActiveWorkoutScreen
                if (showBottomBar && activeSession != null && currentRoute?.startsWith("active_workout") != true) {
                    FloatingActiveWorkoutBar(
                        session = activeSession,
                        onExpand = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            navController.navigate(Screen.ActiveWorkout.createRoute(sessionId = activeSession.id))
                        },
                        onDiscard = {
                            sessionToDiscard = activeSession
                        }
                    )
                }

                if (showBottomBar) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF000000),
                        tonalElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = Color(0xFF2C2C2E)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items.forEach { item ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        it.route == item.route
                                    } == true

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable { switchTab(item.route) }
                                    ) {
                                        Icon(
                                            painter = painterResource(id = item.iconResId),
                                            contentDescription = item.title,
                                            modifier = Modifier.size(22.dp),
                                            tint = if (selected) Color(0xFF0789F9) else Color(0xFF8E8E93)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.title,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color(0xFF0789F9) else Color(0xFF8E8E93)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val startDest = if (!profileState.userProfile.isOnboardingCompleted) {
            Screen.Onboarding.route
        } else {
            Screen.Workouts.route
        }

        NavHost(
            navController = navController,
            startDestination = startDest,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(Screen.Onboarding.route) {
                val onboardingViewModel: OnboardingViewModel = hiltViewModel()
                OnboardingScreen(
                    viewModel = onboardingViewModel,
                    onOnboardingComplete = {
                        navController.navigate(Screen.Workouts.route) {
                            popUpTo(Screen.Onboarding.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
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
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Progress.route) {
                val viewModel: ProgressViewModel = hiltViewModel()
                ProgressScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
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

    if (sessionToDiscard != null) {
        val activeVm: ActiveWorkoutViewModel = hiltViewModel()
        RowexConfirmDialog(
            title = "Discard Workout?",
            message = "This will permanently remove this active workout session.",
            confirmLabel = "Discard",
            isDestructive = true,
            onConfirm = {
                activeVm.discardWorkout()
                sessionToDiscard = null
            },
            onDismiss = { sessionToDiscard = null }
        )
    }
}

@Composable
private fun FloatingActiveWorkoutBar(
    session: WorkoutSession,
    onExpand: () -> Unit,
    onDiscard: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1.seconds)
        }
    }

    val elapsedText = formatElapsedTimer(session.startTimeEpochMs, nowMs)
    val exerciseSubtitle = session.exercises.firstOrNull()?.exerciseName ?: "In Progress"

    Surface(
        onClick = onExpand,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .height(58.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1C1C1E),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C2C2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Chevron Up expand icon button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C2C2E))
                    .clickable(onClick = onExpand),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Expand Workout",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Center details (Green dot + Title Timer & Exercise Subtitle)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34C759))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${session.name} $elapsedText",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exerciseSubtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 13.dp)
                )
            }

            // Right Red Discard Trash Icon
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C2C2E))
                    .clickable(onClick = onDiscard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Discard Workout",
                    tint = Color(0xFFFF3B30),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
