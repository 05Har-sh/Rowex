package com.example.rowex.ui.navigation

import android.view.HapticFeedbackConstants
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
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
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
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
import com.example.rowex.ui.plans.CreateEditPlanScreen
import com.example.rowex.ui.plans.CreateEditPlanViewModel
import com.example.rowex.ui.profile.ProfileScreen
import com.example.rowex.ui.profile.ProfileViewModel
import com.example.rowex.ui.progress.ProgressScreen
import com.example.rowex.ui.progress.ProgressViewModel
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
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

    val backdrop = rememberLayerBackdrop()

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Workouts,
        BottomNavItem.History,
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val startDest = if (!profileState.userProfile.isOnboardingCompleted) {
            Screen.Onboarding.route
        } else {
            Screen.Workouts.route
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            NavHost(
                navController = navController,
                startDestination = startDest,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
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
                        navController.navigate(Screen.CreateEditPlan.createRoute())
                    },
                    onExploreExercises = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute())
                    },
                    onEditPlan = { planId ->
                        navController.navigate(Screen.CreateEditPlan.createRoute(planId))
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
                    onResetDataComplete = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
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
                route = Screen.CreateEditPlan.route,
                arguments = listOf(
                    navArgument("planId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val viewModel: CreateEditPlanViewModel = hiltViewModel()
                val selectedExerciseIds by remember(entry) {
                    entry.savedStateHandle.getStateFlow(
                        "selectedExerciseIds",
                        arrayListOf<String>()
                    )
                }.collectAsState()
                val planId = entry.arguments?.getString("planId")

                LaunchedEffect(planId) {
                    viewModel.loadPlan(planId)
                }
                LaunchedEffect(selectedExerciseIds) {
                    if (selectedExerciseIds.isNotEmpty()) {
                        viewModel.addExercises(selectedExerciseIds)
                        entry.savedStateHandle["selectedExerciseIds"] = arrayListOf<String>()
                    }
                }
                CreateEditPlanScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onAddExercises = {
                        navController.navigate(Screen.ExerciseLibrary.createRoute(selectForWorkout = true))
                    },
                    onSaved = { navController.popBackStack() }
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

        // Floating Bottom Nav & Active Workout Bar
        if (showBottomBar) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Floating Active Workout Bar if session is running and not on ActiveWorkoutScreen
                if (activeSession != null && currentRoute?.startsWith("active_workout") != true) {
                    FloatingActiveWorkoutBar(
                        session = activeSession,
                        onExpand = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            navController.navigate(Screen.ActiveWorkout.createRoute(sessionId = activeSession.id))
                        },
                        onDiscard = {
                            sessionToDiscard = activeSession
                        },
                        backdrop = backdrop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val selectedIndex = items.indexOfFirst { item ->
                    currentDestination?.hierarchy?.any { it.route == item.route } == true
                }.coerceAtLeast(0)

                FloatingLiquidNavigationBar(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        val item = items.getOrNull(index) ?: return@FloatingLiquidNavigationBar
                        switchTab(item.route)
                    },
                    backdrop = backdrop
                )
            }
        }
    }

    if (sessionToDiscard != null) {
        val target = sessionToDiscard!!
        RowexConfirmDialog(
            title = "Discard Workout?",
            message = "This will permanently remove this active workout session.",
            confirmLabel = "Discard",
            isDestructive = true,
            onConfirm = {
                homeViewModel.deleteSession(target.id)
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
    onDiscard: () -> Unit,
    backdrop: com.kyant.backdrop.Backdrop? = null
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
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .height(58.dp)
            .then(
                if (backdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(50) },
                        effects = {
                            blur(GlassTokens.Elevated.blurRadius.value)
                            lens(refractionHeight = 5f, refractionAmount = 8f)
                        },
                        highlight = { Highlight(width = GlassTokens.Elevated.borderWidth, alpha = GlassTokens.Elevated.highlightAlpha) },
                        shadow = null
                    )
                } else {
                    Modifier
                }
            )
            .glassHighlight(GlassTokens.Elevated.highlightAlpha),
        shape = RoundedCornerShape(50),
        color = GlassTokens.Elevated.containerColor,
        border = androidx.compose.foundation.BorderStroke(GlassTokens.Elevated.borderWidth, GlassTokens.Elevated.borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(com.example.rowex.ui.theme.RowexAccent)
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
                    color = Color(0xB3FFFFFF),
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
