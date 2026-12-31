package com.example.rowex.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.R
import com.example.rowex.domain.model.WorkoutPlan
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexLavender
import com.example.rowex.ui.theme.RowexLime
import com.example.rowex.ui.theme.RowexMintAqua
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexOnLavender
import com.example.rowex.ui.theme.RowexOnLime
import com.example.rowex.ui.theme.RowexOnMintAqua
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.theme.RowexSurfaceContainer
import com.example.rowex.ui.utils.formatPlural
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
    val todayLabel = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }
    val greetingName = state.userProfile.name.ifBlank { state.userProfile.username.ifBlank { "Athlete" } }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF111111)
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
                            color = RowexMuted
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
                bottom = 120.dp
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

            // 1. Extended Monthly Activity Calendar with Workout Count Badges
            item {
                WorkoutCalendarView(
                    completedSessions = state.allCompletedSessions
                )
            }

            // 2. Weekly Goal Ring Hero Card
            item {
                WeeklyGoalHeroCard(
                    completedCount = state.completedSessionsCountThisWeek,
                    targetGoal = state.userProfile.weeklyWorkoutGoal,
                    streakWeeks = state.streakWeeks,
                    nextRoutineName = state.recentPlans.firstOrNull()?.name ?: "Full Body Workout",
                    onGoalChange = viewModel::updateWeeklyWorkoutGoal,
                    onStart = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onStartEmptyWorkout()
                    }
                )
            }

            // 3. Training Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RowexSectionHeader(
                        title = "Training Summary",
                        subtitle = "Recorded completed sessions"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RowexMetricTile(
                            label = "Workouts",
                            value = "${state.completedSessionsCountThisWeek}",
                            unit = "completed",
                            icon = Icons.Default.CheckCircle,
                            accentColor = RowexOnLime,
                            containerColor = RowexLime,
                            borderColor = RowexLime,
                            contentColor = RowexOnLime,
                            labelColor = RowexOnLime.copy(alpha = 0.72f),
                            modifier = Modifier.weight(1f)
                        )
                        val volumeDisplay = com.example.rowex.ui.utils.kgToDisplayWeight(recentVolumeKg, state.userProfile.weightUnit)
                        RowexMetricTile(
                            label = "This Week's Volume",
                            value = formatVolumeCompact(volumeDisplay),
                            unit = state.userProfile.weightUnit,
                            icon = Icons.Default.Bolt,
                            accentColor = RowexOnMintAqua,
                            containerColor = RowexMintAqua,
                            borderColor = RowexMintAqua,
                            contentColor = RowexOnMintAqua,
                            labelColor = RowexOnMintAqua.copy(alpha = 0.72f),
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
                    GlassCard {
                        RowexEmptyState(
                            icon = Icons.Rounded.Layers,
                            title = "No workout plans yet",
                            subtitle = "Build reusable routines or start an empty session right away.",
                            actionLabel = "Go to Workout",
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
private fun WeeklyGoalHeroCard(
    completedCount: Int,
    targetGoal: Int,
    streakWeeks: Int,
    nextRoutineName: String,
    onGoalChange: (Int) -> Unit,
    onStart: () -> Unit
) {
    val safeGoal = targetGoal.coerceIn(1, 7)
    val progressRatio = (completedCount.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

    GlassCard(
        containerColor = RowexLavender,
        borderColor = RowexLavender
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier.fillMaxSize(),
                            color = RowexOnLavender,
                            trackColor = RowexOnLavender.copy(alpha = 0.16f),
                            strokeWidth = 5.dp
                        )
                        Text(
                            text = "$completedCount/$safeGoal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RowexOnLavender
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Weekly Goal",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = RowexOnLavender
                            )
                            if (streakWeeks > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                RowexBadge(
                                    text = "🔥 $streakWeeks wk${if (streakWeeks == 1) "" else "s"} streak",
                                    containerColor = RowexOnLavender.copy(alpha = 0.12f),
                                    contentColor = RowexOnLavender
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Next Up: $nextRoutineName · ~45 min",
                            fontSize = 13.sp,
                            color = RowexOnLavender.copy(alpha = 0.72f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onGoalChange((safeGoal - 1).coerceAtLeast(1)) },
                                enabled = safeGoal > 1
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.weekly_goal_decrease))
                            }
                            Text(
                                text = stringResource(R.string.weekly_workouts_target),
                                style = MaterialTheme.typography.labelMedium,
                                color = RowexOnLavender
                            )
                            IconButton(
                                onClick = { onGoalChange((safeGoal + 1).coerceAtMost(7)) },
                                enabled = safeGoal < 7
                            ) {
                                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.weekly_goal_increase))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RowexSurfaceContainer,
                    contentColor = RowexLime
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = RowexLime, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Workout", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RowexLime)
            }
        }
    }
}

@Composable
private fun WorkoutCalendarView(
    completedSessions: List<WorkoutSession>
) {
    var calendarState by remember { mutableStateOf(Calendar.getInstance()) }
    val view = LocalView.current

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val displayedMonthText = remember(calendarState.timeInMillis) {
        monthYearFormat.format(calendarState.time)
    }

    val workoutCountMap = remember(completedSessions) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        completedSessions.groupBy { sdf.format(Date(it.startTimeEpochMs)) }
            .mapValues { it.value.size }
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

    val totalSlots = firstDayOfWeekIndex + maxDaysInMonth
    val rows = (totalSlots + 6) / 7

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayedMonthText,
                fontSize = 17.sp,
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
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        val newCal = calendarState.clone() as Calendar
                        newCal.add(Calendar.MONTH, 1)
                        calendarState = newCal
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val dayHeaders = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayHeaders.forEach { header ->
                Text(
                    text = header,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = RowexMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                .height(42.dp),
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
                                val count = workoutCountMap[dateStr] ?: 0
                                val isWorkoutDay = count > 0
                                val isToday = (dateStr == todayDateStr)

                                val bgModifier = when {
                                    isWorkoutDay && isToday -> Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(RowexAccent)
                                        .border(1.5.dp, Color.White, CircleShape)
                                    isWorkoutDay -> Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(RowexAccent)
                                    isToday -> Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, Color.White, CircleShape)
                                    else -> Modifier.size(34.dp)
                                }

                                val textColor = when {
                                    isWorkoutDay -> RowexOnAccent
                                    isToday -> Color.White
                                    else -> Color.White
                                }

                                Box(
                                    modifier = Modifier.size(38.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = bgModifier,
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNumber",
                                            fontSize = 13.sp,
                                            fontWeight = if (isWorkoutDay || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = textColor
                                        )
                                    }
                                    if (count >= 1) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(15.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFF5D5FF))
                                                .border(1.dp, RowexSurface, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.sp,
                                                lineHeight = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = RowexOnLavender,
                                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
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

    GlassCard(
        onClick = onResume,
        borderColor = RowexAccent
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
                        .background(RowexAccent)
                )
                Text(
                    text = "LIVE SESSION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = RowexAccent
                )
            }
            RowexBadge(
                text = formatElapsedTimer(session.startTimeEpochMs, nowMs),
                containerColor = RowexBorder,
                contentColor = Color.White
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = session.name,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${formatPlural(session.exercises.size, "exercise", "exercises")} · $completedSets/$totalSets sets completed",
            style = MaterialTheme.typography.bodySmall,
            color = RowexMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onResume,
            colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = RowexOnAccent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Resume Workout", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RecentSessionRow(session: WorkoutSession) {
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    GlassCard(
        contentPadding = PaddingValues(16.dp)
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
                        .clip(CircleShape)
                        .background(RowexBorder),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = RowexAccent
                    )
                }
                Column {
                    Text(
                        text = session.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${dateFormat.format(Date(session.startTimeEpochMs))} · ${formatPlural(session.exercises.size, "exercise", "exercises")} · ${formatPlural(completedSets, "set", "sets")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RowexMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RowexBadge(
                    text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs),
                    containerColor = RowexBorder
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = RowexMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PlanQuickStartCard(
    plan: WorkoutPlan,
    onStart: () -> Unit
) {
    GlassCard(onClick = onStart) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatPlural(plan.exercises.size, "exercise", "exercises"),
                    style = RowexNumericTextStyles.InlineValue,
                    color = RowexMuted
                )
            }
            FilledTonalIconButton(
                onClick = onStart,
                modifier = Modifier.size(44.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color(0x33D8FF9C),
                    contentColor = RowexAccent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start ${plan.name}",
                    tint = RowexAccent
                )
            }
        }
    }
}
