package com.example.rowex.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

            // 1. Collapsible 7-day / Monthly Activity Calendar with Workout Count Badges
            item {
                CollapsibleWorkoutCalendar(
                    completedSessions = state.allCompletedSessions
                )
            }

            // 2. Weekly Goal Ring Hero Card
            item {
                WeeklyGoalHeroCard(
                    completedCount = state.completedSessionsCountThisWeek,
                    targetGoal = 4,
                    nextRoutineName = state.recentPlans.firstOrNull()?.name ?: "Full Body Workout",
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
                            unit = "completed",
                            icon = Icons.Default.CheckCircle,
                            accentColor = Color(0xFF0A84FF),
                            modifier = Modifier.weight(1f)
                        )
                        RowexMetricTile(
                            label = "This Week's Volume",
                            value = formatVolumeCompact(recentVolumeKg),
                            unit = "kg",
                            icon = Icons.Default.Bolt,
                            accentColor = Color(0xFF38BDF8),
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
    targetGoal: Int = 4,
    nextRoutineName: String,
    onStart: () -> Unit
) {
    val progressRatio = (completedCount.toFloat() / targetGoal.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF1C1C1E),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C2C2E))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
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
                            color = Color(0xFF0A84FF),
                            trackColor = Color(0xFF2C2C2E),
                            strokeWidth = 5.dp
                        )
                        Text(
                            text = "$completedCount/$targetGoal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Weekly Goal",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            RowexBadge(
                                text = "🔥 1 wk streak",
                                containerColor = Color(0xFF332000),
                                contentColor = Color(0xFFFBBF24)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Next Up: $nextRoutineName · ~45 min",
                            fontSize = 13.sp,
                            color = Color(0xFF8E8E93)
                        )
                    }
                }
            }

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Workout", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun CollapsibleWorkoutCalendar(
    completedSessions: List<WorkoutSession>
) {
    var isExpanded by remember { mutableStateOf(false) }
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

    val todayCal = Calendar.getInstance()
    val todayDayOfMonth = todayCal.get(Calendar.DAY_OF_MONTH)
    val totalSlots = firstDayOfWeekIndex + maxDaysInMonth
    val rows = (totalSlots + 6) / 7

    val todaySlot = firstDayOfWeekIndex + todayDayOfMonth - 1
    val todayRowIndex = (todaySlot / 7).coerceIn(0, (rows - 1).coerceAtLeast(0))

    val startRow = if (isExpanded) 0 else todayRowIndex
    val endRow = if (isExpanded) rows else (todayRowIndex + 1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E))
            .padding(16.dp)
    ) {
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

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand/Collapse",
                        tint = Color(0xFF0A84FF)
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
                    color = Color(0xFF8E8E93),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in startRow until endRow) {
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
                                .height(36.dp),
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
                                    isWorkoutDay -> Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFDBA74))
                                    isToday -> Modifier
                                        .size(32.dp)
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
                                        fontSize = 13.sp,
                                        fontWeight = if (isWorkoutDay || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = textColor
                                    )
                                    if (count >= 1) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF0A84FF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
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

    RowexCard(
        onClick = onResume,
        containerColor = Color(0xFF07284A),
        borderColor = Color(0xFF0A84FF)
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
                        .background(Color(0xFF0A84FF))
                )
                Text(
                    text = "LIVE SESSION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A84FF)
                )
            }
            RowexBadge(
                text = formatElapsedTimer(session.startTimeEpochMs, nowMs),
                containerColor = Color(0xFF1C1C1E),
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
            color = Color(0xFF8E8E93)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onResume,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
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
                        .background(Color(0xFF2C2C2E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFF0A84FF)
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
                        color = Color(0xFF8E8E93),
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
                    text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF8E8E93),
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
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatPlural(plan.exercises.size, "exercise", "exercises"),
                    style = RowexNumericTextStyles.InlineValue,
                    color = Color(0xFF8E8E93)
                )
            }
            FilledTonalIconButton(
                onClick = onStart,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start ${plan.name}",
                    tint = Color(0xFF0A84FF)
                )
            }
        }
    }
}
