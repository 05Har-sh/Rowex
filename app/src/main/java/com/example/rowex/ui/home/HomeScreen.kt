package com.example.rowex.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.components.RowexEmptyState
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexMetricTile
import com.example.rowex.ui.components.RowexSectionHeader
import com.example.rowex.ui.components.formatDurationShort
import com.example.rowex.ui.components.formatElapsedTimer
import com.example.rowex.ui.components.formatVolumeCompact
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartEmptyWorkout: () -> Unit,
    onStartPlanWorkout: (String) -> Unit,
    onBrowseExercises: () -> Unit,
    onCreatePlan: () -> Unit,
    onViewActiveWorkout: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    val todayLabel = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }
    val greetingName = state.userProfile.name.ifBlank { state.userProfile.username.ifBlank { "Athlete" } }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF000000)
                ),
                title = {
                    Column {
                        Text(
                            text = "Welcome back, $greetingName",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = todayLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF8E8E93)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Loading training overview…"
            )
            return@Scaffold
        }

        val recentVolumeKg = remember(state.recentSessions) {
            state.recentSessions.sumOf { session ->
                session.exercises.sumOf { ex ->
                    ex.sets.sumOf { set ->
                        if (set.isCompleted && set.weightKg != null && set.reps != null && set.reps > 0) {
                            set.weightKg * set.reps
                        } else 0.0
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Active Session Banner if any
            item {
                AnimatedVisibility(
                    visible = state.activeSession != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    state.activeSession?.let { active ->
                        ActiveSessionBanner(
                            session = active,
                            onResume = {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                onViewActiveWorkout(active.id)
                            }
                        )
                    }
                }
            }

            // 1. Standalone Dark Activity Calendar View
            item {
                HomeWorkoutCalendar(
                    completedSessions = state.allCompletedSessions
                )
            }

            // 2. Training Hero Card ("Build your strongest session") below the calendar
            item {
                TrainingHeroCard(
                    onStart = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onStartEmptyWorkout()
                    }
                )
            }

            // 3. Training Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    RowexSectionHeader(
                        title = "Training Summary",
                        subtitle = "Recorded completed sessions"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        RowexMetricTile(
                            label = "Workouts",
                            value = "${state.completedSessionsCountThisWeek}",
                            unit = "total",
                            icon = Icons.Default.CheckCircle,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        RowexMetricTile(
                            label = "Recent Volume",
                            value = formatVolumeCompact(recentVolumeKg),
                            unit = "kg",
                            icon = Icons.Default.Bolt,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Recent Activity
            if (state.recentSessions.isNotEmpty()) {
                item {
                    RowexSectionHeader(
                        title = "Recent Activity",
                        subtitle = "Latest completed sessions"
                    )
                }
                items(state.recentSessions, key = { "recent_${it.id}" }) { session ->
                    RecentSessionRow(session = session)
                }
            }

            // 5. Workout Routines
            item {
                RowexSectionHeader(
                    title = "Workout Routines",
                    actionLabel = if (state.recentPlans.isNotEmpty()) "All Routines" else null,
                    onActionClick = onCreatePlan
                )
            }

            if (state.recentPlans.isEmpty()) {
                item {
                    RowexCard {
                        RowexEmptyState(
                            icon = Icons.Default.FitnessCenter,
                            title = "No workout plans yet",
                            subtitle = "Build reusable routines or start an empty session right away.",
                            actionLabel = "Go to Workouts",
                            onActionClick = onCreatePlan
                        )
                    }
                }
            } else {
                items(state.recentPlans, key = { it.id }) { plan ->
                    PlanQuickStartCard(
                        plan = plan,
                        onStart = { onStartPlanWorkout(plan.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeWorkoutCalendar(
    completedSessions: List<WorkoutSession>
) {
    var calendarState by remember { mutableStateOf(Calendar.getInstance()) }
    val view = LocalView.current

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val displayedMonthText = remember(calendarState.timeInMillis) {
        monthYearFormat.format(calendarState.time)
    }

    val workoutDatesSet = remember(completedSessions) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        completedSessions.map { sdf.format(Date(it.startTimeEpochMs)) }.toSet()
    }

    val todaySdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val todayDateStr = remember { todaySdf.format(Date()) }

    val displayedCal = remember(calendarState.timeInMillis) {
        (calendarState.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    val firstDayOfWeekIndex = displayedCal.get(Calendar.DAY_OF_WEEK) - 1
    val maxDaysInMonth = displayedCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentYear = displayedCal.get(Calendar.YEAR)
    val currentMonth = displayedCal.get(Calendar.MONTH)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayedMonthText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        val newCal = calendarState.clone() as Calendar
                        newCal.add(Calendar.MONTH, -1)
                        calendarState = newCal
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        val newCal = calendarState.clone() as Calendar
                        newCal.add(Calendar.MONTH, 1)
                        calendarState = newCal
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val dayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayHeaders.forEach { header ->
                Text(
                    text = header,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF8E8E93),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val totalSlots = firstDayOfWeekIndex + maxDaysInMonth
        val rows = (totalSlots + 6) / 7

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (c in 0 until 7) {
                        val dayIndex = r * 7 + c
                        val dayNumber = dayIndex - firstDayOfWeekIndex + 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNumber in 1..maxDaysInMonth) {
                                val dateStr = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    currentYear,
                                    currentMonth + 1,
                                    dayNumber
                                )
                                val isWorkoutDay = workoutDatesSet.contains(dateStr)
                                val isToday = (dateStr == todayDateStr)

                                val bgModifier = when {
                                    isWorkoutDay -> Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFDBA74))
                                    isToday -> Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, Color.White, CircleShape)
                                    else -> Modifier
                                }

                                val textColor = when {
                                    isWorkoutDay -> Color(0xFF1C1C1E)
                                    isToday -> Color.White
                                    else -> Color.White
                                }

                                Box(
                                    modifier = bgModifier,
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$dayNumber",
                                        fontSize = 14.sp,
                                        fontWeight = if (isWorkoutDay || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingHeroCard(onStart: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        onClick = onStart
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.ic_rowex_arc),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.large)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            0f to Color(0xFF11161D).copy(alpha = 0.98f),
                            0.62f to Color(0xFF11161D).copy(alpha = 0.18f),
                            1f to Color(0xFF11161D).copy(alpha = 0.05f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            ) {
                RowexBadge(
                    text = "TODAY'S TRAINING",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Build your\nstrongest session",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF7F8F2)
                )
            }
            FilledTonalIconButton(
                onClick = onStart,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(52.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start workout",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveSessionBanner(
    session: WorkoutSession,
    onResume: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1.seconds)
        }
    }

    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    val totalSets = remember(session) {
        session.exercises.sumOf { it.sets.size }
    }

    RowexCard(
        onClick = onResume,
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "LIVE SESSION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            RowexBadge(
                text = formatElapsedTimer(session.startTimeEpochMs, nowMs),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = session.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${session.exercises.size} exercises · $completedSets/$totalSets sets completed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onResume,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Resume Workout")
        }
    }
}

@Composable
private fun RecentSessionRow(session: WorkoutSession) {
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    RowexCard(
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = session.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${dateFormat.format(Date(session.startTimeEpochMs))} · ${session.exercises.size} exercises · $completedSets sets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            RowexBadge(
                text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs)
            )
        }
    }
}

@Composable
private fun PlanQuickStartCard(
    plan: WorkoutPlan,
    onStart: () -> Unit
) {
    RowexCard(onClick = onStart) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${plan.exercises.size} exercises",
                    style = RowexNumericTextStyles.InlineValue,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(
                onClick = onStart,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start ${plan.name}"
                )
            }
        }
    }
}
