package com.example.rowex.ui.active

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.formatElapsedTimer
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import com.example.rowex.ui.utils.generateSmartWorkoutName
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

private val CompletedGreenBg = Color(0xFF22C55E).copy(alpha = 0.07f)
private val CompletedGreenBadge = Color(0xFF22C55E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    onWorkoutFinished: () -> Unit,
    onAddExercise: () -> Unit,
    selectedExerciseIds: List<String>,
    onSelectedExercisesConsumed: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val timerState = state.timerState

    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    var showSaveScreen by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    var showRestTimerSheet by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showEmptyWorkoutDialog by remember { mutableStateOf(false) }
    var showPlateCalculator by remember { mutableStateOf(false) }
    var plateCalcTargetKg by remember { mutableDoubleStateOf(60.0) }
    var exerciseToDelete by remember { mutableStateOf<WorkoutExercise?>(null) }
    var restExerciseTargetName by remember { mutableStateOf("") }
    var chosenRestDurationSecs by remember { mutableIntStateOf(timerState.restDurationSecs.coerceAtLeast(30)) }

    var swCurrentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timerState.swRunning) {
        if (timerState.swRunning) {
            while (timerState.swRunning) {
                swCurrentTime = System.currentTimeMillis()
                delay(100)
            }
        }
    }
    val swElapsedMs = if (timerState.swRunning) {
        timerState.swAccumulatedMs + (swCurrentTime - timerState.swStartTimeMs)
    } else {
        timerState.swAccumulatedMs
    }

    LaunchedEffect(selectedExerciseIds) {
        if (selectedExerciseIds.isNotEmpty()) {
            viewModel.addExercises(selectedExerciseIds)
            onSelectedExercisesConsumed()
        }
    }

    val session = state.session
    val completedSets = session?.exercises?.sumOf { ex -> ex.sets.count { it.isCompleted } } ?: 0
    val validCompletedSetsCount = session?.exercises?.sumOf { ex ->
        ex.sets.count { it.isCompleted && (it.reps ?: 0) > 0 }
    } ?: 0

    val volumeKg = session?.exercises.orEmpty().sumOf { exercise ->
        val mult = exercise.volumeMultiplier.coerceAtLeast(1)
        exercise.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }.sumOf { set ->
            (set.weightKg ?: 0.0) * (set.reps ?: 0) * mult
        }
    }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session?.id) {
        if (session != null) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1000)
            }
        }
    }

    fun handleAttemptFinish() {
        if (session == null) return
        if (session.exercises.isEmpty() || validCompletedSetsCount == 0) {
            view.performHapticFeedback(HapticFeedbackConstants.REJECT)
            showEmptyWorkoutDialog = true
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            showSaveScreen = true
        }
    }

    if (state.isFinished && session != null) {
        AnimatedVisibility(
            visible = true,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(260)) + slideInVertically(tween(300)) { it / 16 }
        ) {
            WorkoutCompleteScreen(
                session = session,
                nowMs = nowMs,
                volumeKg = volumeKg,
                completedSets = completedSets,
                onDone = onWorkoutFinished
            )
        }
        return
    }

    if (showSaveScreen && session != null) {
        AnimatedVisibility(
            visible = true,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 18 }
        ) {
            SaveWorkoutScreen(
                session = session,
                nowMs = nowMs,
                volumeKg = volumeKg,
                completedSets = completedSets,
                onBack = { showSaveScreen = false },
                onSave = viewModel::saveWorkout
            )
        }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onWorkoutFinished) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Minimize Workout",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    title = {
                        val isStopwatchActive = timerState.swRunning || timerState.swAccumulatedMs > 0
                        val isTimerActive = timerState.timerRunning || (timerState.timerRemainingSecs > 0 && timerState.timerRemainingSecs < timerState.timerTargetSecs)

                        when {
                            isStopwatchActive -> {
                                val mins = (swElapsedMs / 60000)
                                val secs = (swElapsedMs % 60000) / 1000
                                Surface(
                                    onClick = { showClock = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF143900).copy(alpha = 0.6f),
                                    border = BorderStroke(1.5.dp, Color(0xFF34C759))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF34C759)))
                                        Text(
                                            text = String.format(Locale.US, "Stopwatch  %02d:%02d", mins, secs),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            isTimerActive -> {
                                Surface(
                                    onClick = { showClock = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF143900).copy(alpha = 0.6f),
                                    border = BorderStroke(1.5.dp, Color(0xFF34C759))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF34C759)))
                                        Text(
                                            text = String.format(Locale.US, "Timer  %02d:%02d", timerState.timerRemainingSecs / 60, timerState.timerRemainingSecs % 60),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            else -> {
                                Text(
                                    text = session?.name.orEmpty().ifBlank { "Workout" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    },
                    actions = {
                        if (session != null) {
                            IconButton(onClick = { showClock = true }) {
                                Icon(
                                    Icons.Default.Timer,
                                    contentDescription = "Open timer and stopwatch",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Button(
                                onClick = { handleAttemptFinish() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (validCompletedSetsCount > 0) Color(0xFF0A84FF) else Color(0xFF2C2C2E),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.padding(end = spacing.md)
                            ) {
                                Text("Finish", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )
                if (session != null) {
                    WorkoutMetricsBar(
                        session = session,
                        nowMs = nowMs,
                        volumeKg = volumeKg,
                        completedSets = completedSets
                    )
                }
            }
        },
        bottomBar = {
            // Sticky Rest Timer Mini-Bar
            if (timerState.restRunning && timerState.restRemainingSecs > 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF1C1C1E),
                    border = BorderStroke(1.dp, Color(0xFF2C2C2E))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val progress = (timerState.restRemainingSecs.toFloat() / timerState.restDurationSecs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = Color(0xFF22C55E),
                            trackColor = Color(0xFF2C2C2E)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Rest: ${timerState.restRemainingSecs / 60}:${String.format(Locale.US, "%02d", timerState.restRemainingSecs % 60)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { viewModel.adjustRestTimer(-15) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("-15s", fontSize = 12.sp, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.adjustRestTimer(15) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("+15s", fontSize = 12.sp, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.skipRestTimer() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Skip", fontSize = 12.sp, color = Color(0xFFFF3B30))
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading || session == null) {
            RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Preparing workout session…"
            )
        } else {
            var itemsList by remember(session.exercises) { mutableStateOf(session.exercises) }
            var draggingId by remember { mutableStateOf<String?>(null) }
            var dragAbsoluteOffsetY by remember { mutableFloatStateOf(0f) }
            var initialItemIndex by remember { mutableIntStateOf(-1) }

            val estimatedSlotHeightPx = 650f

            val targetIndex = remember(draggingId, dragAbsoluteOffsetY, initialItemIndex, itemsList.size) {
                if (draggingId == null || initialItemIndex == -1) -1
                else {
                    val rawShift = dragAbsoluteOffsetY / estimatedSlotHeightPx
                    val direction = if (rawShift >= 0) 1 else -1
                    val magnitude = abs(rawShift)
                    val slotsShifted = if (magnitude >= 0.55f) {
                        (1 + floor(magnitude - 0.55f)).toInt() * direction
                    } else {
                        0
                    }
                    (initialItemIndex + slotsShifted).coerceIn(0, itemsList.size - 1)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (session.exercises.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp, bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A84FF).copy(alpha = 0.12f))
                                    .border(BorderStroke(1.dp, Color(0xFF0A84FF).copy(alpha = 0.25f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(34.dp),
                                    tint = Color(0xFF0A84FF)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Get Started", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                "Add exercises or pick a routine to start your workout",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF8E8E93),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                            )

                            Button(
                                onClick = onAddExercise,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("Add Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                } else {
                    items(itemsList, key = { it.id }) { exercise ->
                        val isDragging = exercise.id == draggingId
                        val itemIndex = itemsList.indexOfFirst { it.id == exercise.id }

                        val rawTranslationY = if (isDragging) {
                            dragAbsoluteOffsetY
                        } else if (draggingId != null && initialItemIndex != -1 && targetIndex != -1) {
                            when {
                                initialItemIndex < targetIndex && itemIndex in (initialItemIndex + 1)..targetIndex -> -estimatedSlotHeightPx
                                initialItemIndex > targetIndex && itemIndex in targetIndex until initialItemIndex -> estimatedSlotHeightPx
                                else -> 0f
                            }
                        } else {
                            0f
                        }

                        val animatedTranslationY by animateFloatAsState(
                            targetValue = rawTranslationY,
                            animationSpec = if (isDragging) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                            label = "cardTranslationY"
                        )

                        ActiveExerciseCard(
                            exercise = exercise,
                            isDragging = isDragging,
                            translationY = animatedTranslationY,
                            onRestClick = {
                                restExerciseTargetName = exercise.exerciseName
                                showRestTimerSheet = true
                            },
                            onAddSet = { viewModel.addSet(exercise) },
                            onOpenPlateCalc = { target ->
                                plateCalcTargetKg = target
                                showPlateCalculator = true
                            },
                            onRequestRemove = { exerciseToDelete = exercise },
                            onNoteChanged = { viewModel.updateExerciseNotes(exercise.id, it) },
                            onToggleSet = { set, weight, reps ->
                                view.performHapticFeedback(
                                    if (!set.isCompleted) HapticFeedbackConstants.CONTEXT_CLICK
                                    else HapticFeedbackConstants.CLOCK_TICK
                                )
                                viewModel.toggleSetCompletion(set, weight, reps)
                            },
                            onUpdateSetValues = { set, weight, reps, setType ->
                                viewModel.updateSetValues(set, weight, reps, setType)
                            },
                            onDragStart = {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                draggingId = exercise.id
                                initialItemIndex = itemsList.indexOfFirst { it.id == exercise.id }
                                dragAbsoluteOffsetY = 0f
                            },
                            onDragMove = { dy ->
                                dragAbsoluteOffsetY += dy
                            },
                            onDragEnd = {
                                if (initialItemIndex != -1 && targetIndex != -1 && initialItemIndex != targetIndex) {
                                    val mutable = itemsList.toMutableList()
                                    val item = mutable.removeAt(initialItemIndex)
                                    mutable.add(targetIndex, item)
                                    itemsList = mutable
                                    viewModel.reorderExercises(mutable)
                                }
                                draggingId = null
                                dragAbsoluteOffsetY = 0f
                                initialItemIndex = -1
                            }
                        )
                    }

                    item {
                        Button(
                            onClick = onAddExercise,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Add Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = { showDiscardDialog = true }
                        ) {
                            Text(
                                "Discard Workout",
                                color = Color(0xFFFF3B30),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClock) {
        ClockSheet(
            swRunning = timerState.swRunning,
            swElapsedMs = swElapsedMs,
            onToggleStopwatch = { viewModel.toggleStopwatch() },
            onResetStopwatch = { viewModel.resetStopwatch() },
            timerRemaining = timerState.timerRemainingSecs,
            timerTargetSecs = timerState.timerTargetSecs,
            timerRunning = timerState.timerRunning,
            onSelectTimerSecs = { secs -> viewModel.setTimerTarget(secs) },
            onToggleTimer = { viewModel.toggleTimer() },
            onResetTimer = { viewModel.resetTimer() },
            onDismiss = { showClock = false }
        )
    }

    if (showPlateCalculator) {
        PlateCalculatorSheet(
            initialTargetKg = plateCalcTargetKg,
            onDismiss = { showPlateCalculator = false }
        )
    }

    if (showRestTimerSheet) {
        RestTimerSheet(
            exerciseName = restExerciseTargetName.ifBlank { "Workout" },
            selectedDuration = chosenRestDurationSecs,
            remainingSeconds = timerState.restRemainingSecs,
            isRunning = timerState.restRunning,
            onDurationSelected = { secs ->
                chosenRestDurationSecs = secs
                viewModel.setRestDuration(secs)
            },
            onStart = {
                viewModel.startRestTimer(restExerciseTargetName.ifBlank { "Workout" }, chosenRestDurationSecs)
                showRestTimerSheet = false
            },
            onToggle = { viewModel.toggleRestTimerRunning() },
            onDone = { showRestTimerSheet = false }
        )
    }

    exerciseToDelete?.let { target ->
        RowexConfirmDialog(
            title = "Remove ${target.exerciseName}?",
            message = "Are you sure you want to remove this exercise and its logged sets from this workout?",
            confirmLabel = "Remove",
            isDestructive = true,
            onConfirm = {
                viewModel.removeExercise(target.id)
                exerciseToDelete = null
            },
            onDismiss = { exerciseToDelete = null }
        )
    }

    if (showEmptyWorkoutDialog && session != null) {
        AlertDialog(
            onDismissRequest = { showEmptyWorkoutDialog = false },
            title = { Text("Log Workout", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You haven't completed any sets or exercises yet. Please complete at least one set with reps before saving, or discard this workout.",
                    color = Color(0xFF8E8E93)
                )
            },
            containerColor = Color(0xFF1C1C1E),
            confirmButton = {
                Button(
                    onClick = {
                        showEmptyWorkoutDialog = false
                        viewModel.discardWorkout()
                        onWorkoutFinished()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30))
                ) {
                    Text("Discard Workout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyWorkoutDialog = false }) {
                    Text("Keep Editing", color = Color(0xFF0A84FF))
                }
            }
        )
    }

    if (showDiscardDialog && session != null) {
        RowexConfirmDialog(
            title = "Discard Workout?",
            message = "This will permanently remove this workout and its sets.",
            confirmLabel = "Discard",
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                viewModel.discardWorkout()
                onWorkoutFinished()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun WorkoutMetricsBar(
    session: WorkoutSession,
    nowMs: Long,
    volumeKg: Double,
    completedSets: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        WorkoutMetric("Duration", formatElapsedTimer(session.startTimeEpochMs, nowMs), true)
        WorkoutMetric("Volume", "${formatWeight(volumeKg)} kg")
        WorkoutMetric("Sets", "$completedSets")
    }
}

@Composable
private fun WorkoutMetric(label: String, value: String, accent: Boolean = false) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF8E8E93))
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (accent) Color(0xFF0A84FF) else Color.White
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    isDragging: Boolean = false,
    translationY: Float = 0f,
    modifier: Modifier = Modifier,
    onRestClick: () -> Unit,
    onAddSet: () -> Unit,
    onOpenPlateCalc: (Double) -> Unit,
    onRequestRemove: () -> Unit,
    onNoteChanged: (String) -> Unit,
    onToggleSet: (WorkoutSet, Double?, Int?) -> Unit,
    onUpdateSetValues: (WorkoutSet, Double?, Int?, SetType) -> Unit,
    onDragStart: () -> Unit = {},
    onDragMove: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    var showNote by remember(exercise.id) { mutableStateOf(exercise.notes.isNotBlank()) }
    var noteText by remember(exercise.id, exercise.notes) { mutableStateOf(exercise.notes) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val isDumbbell = exercise.volumeMultiplier == 2 || exercise.exerciseName.contains("Dumbbell", ignoreCase = true)
    val kgColumnHeader = if (isDumbbell) "KG (each)" else "KG"
    val isCardio = exercise.trackingType.name.startsWith("CARDIO")

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dragScale"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (isDragging) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dragAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                this.translationY = translationY
                scaleX = scale
                scaleY = scale
                alpha = cardAlpha
                shadowElevation = if (isDragging) 16.dp.toPx() else 0f
            }
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E))
            .border(
                BorderStroke(
                    width = if (isDragging) 2.dp else 1.dp,
                    color = if (isDragging) Color(0xFF0A84FF) else Color(0xFF2C2C2E)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A84FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (exercise.notes.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = "Has note",
                        tint = Color(0xFF0A84FF),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                Surface(
                    onClick = onRestClick,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2C2C2E)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Rest",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showOverflowMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color(0xFF8E8E93))
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (showNote) "Hide Note" else "Add Note") },
                            onClick = {
                                showNote = !showNote
                                showOverflowMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Plate Calculator") },
                            onClick = {
                                showOverflowMenu = false
                                val firstKg = exercise.sets.firstOrNull()?.weightKg ?: 60.0
                                onOpenPlateCalc(firstKg)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = Color(0xFFFF3B30)) },
                            onClick = {
                                showOverflowMenu = false
                                onRequestRemove()
                            }
                        )
                    }
                }

                // Drag Handle Icon with detectDragGesturesAfterLongPress for smooth long-press drag
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .pointerInput(exercise.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    onDragStart()
                                },
                                onDragEnd = {
                                    onDragEnd()
                                },
                                onDragCancel = {
                                    onDragEnd()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragMove(dragAmount.y)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Reorder Exercise",
                        tint = if (isDragging) Color(0xFF0A84FF) else Color(0xFF8E8E93),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        if (showNote) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    onNoteChanged(it)
                },
                placeholder = { Text("Add exercise note...", color = Color(0xFF636366)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF2C2C2E),
                    unfocusedContainerColor = Color(0xFF2C2C2E),
                    focusedBorderColor = Color(0xFF0A84FF),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }

        Spacer(Modifier.height(14.dp))

        if (isCardio) {
            CardioActivityRow(exercise = exercise)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SetHeader("SET", Modifier.width(42.dp))
                SetHeader("PREVIOUS", Modifier.weight(1.1f))
                SetHeader(kgColumnHeader, Modifier.weight(1f))
                SetHeader("REPS", Modifier.weight(1f))
                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exercise.sets.forEach { set ->
                    ActiveSetRow(
                        set = set,
                        onToggle = { weight, reps -> onToggleSet(set, weight, reps) },
                        onUpdateValues = { weight, reps, setType -> onUpdateSetValues(set, weight, reps, setType) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1B1E24),
                border = BorderStroke(1.dp, Color(0xFF2C2C2E))
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Set", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CardioActivityRow(exercise: WorkoutExercise) {
    var isRunning by remember { mutableStateOf(false) }
    var startTime by remember { mutableLongStateOf(0L) }
    var accumulatedTime by remember { mutableLongStateOf(0L) }
    var currentTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isRunning, startTime) {
        if (isRunning) {
            while (isRunning) {
                currentTime = System.currentTimeMillis()
                delay(100)
            }
        }
    }

    val totalMs = if (isRunning) accumulatedTime + (currentTime - startTime) else accumulatedTime
    val elapsedSecs = (totalMs / 1000).toInt()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF2C2C2E),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("CARDIO ACTIVITY", color = Color(0xFF8E8E93), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "%02d:%02d", elapsedSecs / 60, elapsedSecs % 60),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Button(
                onClick = {
                    if (isRunning) {
                        accumulatedTime += System.currentTimeMillis() - startTime
                        isRunning = false
                    } else {
                        startTime = System.currentTimeMillis()
                        isRunning = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) Color(0xFFFF3B30) else Color(0xFF22C55E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isRunning) "Pause" else "Start Activity", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SetHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF8E8E93),
        modifier = modifier,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

@Composable
private fun ActiveSetRow(
    set: WorkoutSet,
    onToggle: (Double?, Int?) -> Unit,
    onUpdateValues: (Double?, Int?, SetType) -> Unit
) {
    var weightText by remember(set.id) {
        mutableStateOf(set.weightKg?.let(::formatWeight).orEmpty())
    }
    var repsText by remember(set.id) {
        mutableStateOf(set.reps?.toString().orEmpty())
    }
    var currentSetType by remember(set.id) {
        mutableStateOf(set.setType)
    }

    val rowColor by animateColorAsState(
        targetValue = if (set.isCompleted) CompletedGreenBg else Color.Transparent,
        animationSpec = tween(220),
        label = "completedSetColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowColor)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val setTypeBg = when (currentSetType) {
            SetType.WARMUP -> Color(0xFFD97706)
            SetType.DROP -> Color(0xFF9333EA)
            SetType.FAILURE -> Color(0xFFFF3B30)
            else -> Color(0xFF2C2C2E)
        }
        val setTypeLabel = when (currentSetType) {
            SetType.WARMUP -> "W"
            SetType.DROP -> "D"
            SetType.FAILURE -> "F"
            else -> "${set.setNumber}"
        }

        Box(
            modifier = Modifier
                .width(42.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(setTypeBg)
                .clickable {
                    currentSetType = when (currentSetType) {
                        SetType.WORKING -> SetType.WARMUP
                        SetType.WARMUP -> SetType.DROP
                        SetType.DROP -> SetType.FAILURE
                        SetType.FAILURE -> SetType.WORKING
                    }
                    onUpdateValues(weightText.toDoubleOrNull(), repsText.toIntOrNull(), currentSetType)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = setTypeLabel,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }

        val prevText = if (set.weightKg != null && set.reps != null) {
            "${formatWeight(set.weightKg)} × ${set.reps}"
        } else "—"

        Box(
            modifier = Modifier
                .weight(1.1f)
                .height(48.dp)
                .clickable {
                    if (set.weightKg != null && weightText.isEmpty()) {
                        weightText = formatWeight(set.weightKg)
                    }
                    if (set.reps != null && repsText.isEmpty()) {
                        repsText = set.reps.toString()
                    }
                    onUpdateValues(weightText.toDoubleOrNull(), repsText.toIntOrNull(), currentSetType)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = prevText,
                fontSize = 13.sp,
                color = Color(0xFF8E8E93),
                textAlign = TextAlign.Center,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }

        SetValueField(
            value = weightText,
            hint = "0",
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Decimal,
            onValueChange = {
                weightText = it
                onUpdateValues(it.toDoubleOrNull(), repsText.toIntOrNull(), currentSetType)
            }
        )

        SetValueField(
            value = repsText,
            hint = "0",
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
            onValueChange = {
                repsText = it
                onUpdateValues(weightText.toDoubleOrNull(), it.toIntOrNull(), currentSetType)
            }
        )

        IconButton(
            onClick = { onToggle(weightText.toDoubleOrNull(), repsText.toIntOrNull()) },
            modifier = Modifier.size(48.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (set.isCompleted) CompletedGreenBadge else Color(0xFF2C2C2E)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Complete set",
                    tint = if (set.isCompleted) Color.White else Color(0xFF8E8E93)
                )
            }
        }
    }
}

@Composable
private fun SetValueField(
    value: String,
    hint: String,
    modifier: Modifier,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 3.dp)
            .height(48.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF2C2C2E)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFF0A84FF)),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = hint,
                                style = TextStyle(
                                    color = Color(0xFF636366),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaveWorkoutScreen(
    session: WorkoutSession,
    nowMs: Long,
    volumeKg: Double,
    completedSets: Int,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val defaultSmartTitle = remember(session) {
        if (session.name == "Empty Workout" || session.name == "Log Workout" || session.name.isBlank()) {
            generateSmartWorkoutName(session.exercises)
        } else {
            session.name
        }
    }

    var title by remember(session.id) { mutableStateOf(defaultSmartTitle) }
    var notes by remember(session.id) { mutableStateOf(session.notes) }
    val dateLabel = remember(session.startTimeEpochMs) {
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
            .format(Date(session.startTimeEpochMs))
    }

    Scaffold(
        containerColor = Color(0xFF000000),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                title = { Text("Save Workout", textAlign = TextAlign.Center, color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF000000))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Workout Name", color = Color(0xFF8E8E93)) },
                        placeholder = { Text("e.g. Chest & Shoulders", color = Color(0xFF636366)) },
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1C1C1E),
                            unfocusedContainerColor = Color(0xFF1C1C1E),
                            focusedBorderColor = Color(0xFF0A84FF),
                            unfocusedBorderColor = Color(0xFF2C2C2E)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Session Notes", color = Color(0xFF8E8E93)) },
                        placeholder = { Text("How did your workout go?", color = Color(0xFF636366)) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1C1C1E),
                            unfocusedContainerColor = Color(0xFF1C1C1E),
                            focusedBorderColor = Color(0xFF0A84FF),
                            unfocusedBorderColor = Color(0xFF2C2C2E),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SaveMetric("Duration", formatElapsedTimer(session.startTimeEpochMs, nowMs))
                        SaveMetric("Volume", "${formatWeight(volumeKg)} kg")
                        SaveMetric("Sets", "$completedSets")
                    }
                }

                item { HorizontalDivider(color = Color(0xFF2C2C2E)) }
                item { SaveDetailRow(Icons.Default.CalendarToday, "Started Date", dateLabel) }
                item { HorizontalDivider(color = Color(0xFF2C2C2E)) }
                item { SaveDetailRow(Icons.Default.FitnessCenter, "Exercises Completed", "${session.exercises.size}") }
                item { HorizontalDivider(color = Color(0xFF2C2C2E)) }

                if (session.exercises.isNotEmpty()) {
                    item {
                        Text("Exercise Summary", color = Color(0xFF8E8E93), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    items(session.exercises) { ex ->
                        val done = ex.sets.count { it.isCompleted }
                        val best = ex.sets.filter { it.isCompleted && it.weightKg != null && it.reps != null && it.reps > 0 }
                            .maxByOrNull { (it.weightKg ?: 0.0) * (it.reps ?: 0) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1C1C1E),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.exerciseName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(
                                    text = if (best != null) "Best: ${formatWeight(best.weightKg!!)} kg × ${best.reps}" else "$done sets",
                                    color = Color(0xFF0A84FF),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(title, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(54.dp),
                enabled = title.isNotBlank()
            ) {
                Text("Save Workout", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun SaveMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF8E8E93))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun SaveDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.weight(1f))
        Text(value, color = Color(0xFF8E8E93))
    }
}

@Composable
private fun WorkoutCompleteScreen(
    session: WorkoutSession,
    nowMs: Long,
    volumeKg: Double,
    completedSets: Int,
    onDone: () -> Unit
) {
    val duration = formatElapsedTimer(session.startTimeEpochMs, session.endTimeEpochMs ?: nowMs)
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color(0xFF000000),
            bottomBar = {
                Button(
                    onClick = onDone,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(56.dp)
                ) {
                    Text("Done", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(28.dp))
                Text("Good job!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "Workout saved",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(Modifier.height(28.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = Color(0xFF1C1C1E),
                    border = BorderStroke(1.dp, Color(0xFF2C2C2E))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(session.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(30.dp))
                        SummaryMetric(duration, "Duration")
                        SummaryMetric("${formatWeight(volumeKg)} kg", "Volume")
                        SummaryMetric("$completedSets", "Sets")
                        Spacer(Modifier.height(38.dp))
                        Text("ROWEX", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    "${session.exercises.size} exercises · $completedSets sets completed",
                    color = Color(0xFF8E8E93)
                )
            }
        }

        CelebratoryConfettiOverlay(
            sessionId = session.id,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private enum class ConfettiShape {
    RECTANGLE,
    CIRCLE,
    RIBBON
}

private class ConfettiParticle(
    val initialXRatio: Float,
    val initialYPx: Float,
    val vx: Float,
    val vy: Float,
    val sizePx: Float,
    val color: Color,
    val shape: ConfettiShape,
    val rotationSpeed: Float,
    val swaySpeed: Float,
    val swayAmount: Float,
    val maxLifeSecs: Float,
    val delaySecs: Float
) {
    var x = 0f
    var y = 0f
    var currentVy = vy
    var rotation = 0f
    var flipAngle = 0f
    var ageSecs = 0f
    var alpha = 1f
    var isAlive = true

    fun update(dt: Float, gravity: Float, canvasWidth: Float, canvasHeight: Float) {
        if (!isAlive) return
        ageSecs += dt
        if (ageSecs < delaySecs) return

        val activeTime = ageSecs - delaySecs
        currentVy += gravity * dt
        y += currentVy * dt

        val sway = kotlin.math.sin(activeTime * swaySpeed) * swayAmount
        x += (vx + sway) * dt
        if (canvasWidth > 0f) {
            val currentX = initialXRatio * canvasWidth + x
            val clampedX = currentX.coerceIn(-20f, canvasWidth + 20f)
            x = clampedX - initialXRatio * canvasWidth
        }

        rotation += rotationSpeed * dt
        flipAngle += (rotationSpeed * 1.5f) * dt

        val totalActiveDuration = maxLifeSecs - delaySecs
        val lifeRatio = if (totalActiveDuration > 0f) activeTime / totalActiveDuration else 1f
        val currentPosY = initialYPx + y
        val heightRatio = if (canvasHeight > 0f) currentPosY / canvasHeight else 0f

        val lifeAlpha = (1f - ((lifeRatio - 0.7f) / 0.3f)).coerceIn(0f, 1f)
        val heightAlpha = (1f - ((heightRatio - 0.75f) / 0.25f)).coerceIn(0f, 1f)

        alpha = minOf(lifeAlpha, heightAlpha)

        if (activeTime >= totalActiveDuration || currentPosY > canvasHeight + 60f || alpha <= 0f) {
            isAlive = false
        }
    }
}

@Composable
private fun CelebratoryConfettiOverlay(
    sessionId: String,
    modifier: Modifier = Modifier
) {
    var hasPlayedConfetti by rememberSaveable(sessionId) { mutableStateOf(false) }
    if (hasPlayedConfetti) return

    var isAnimating by remember { mutableStateOf(true) }
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    LaunchedEffect(sessionId) {
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        } catch (_: Exception) {}
    }

    if (!isAnimating) return

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    val particles = remember(density) {
        val palette = listOf(
            Color(0xFF0A84FF), // Primary Blue
            Color(0xFF38BDF8), // Cyan / Light Blue
            Color(0xFFFFD60A), // Gold / Yellow
            Color(0xFF22C55E), // Vibrant Green
            Color(0xFFBF5AF2), // Purple
            Color(0xFFFF9F0A), // Orange
            Color(0xFFFF375F), // Pink
            Color(0xFFA3E635)  // Electric Lime
        )
        val shapes = ConfettiShape.entries
        val random = java.util.Random()

        List(100) {
            val shape = shapes[random.nextInt(shapes.size)]
            val baseDp = when (shape) {
                ConfettiShape.CIRCLE -> random.nextFloat() * 6f + 8f
                ConfettiShape.RECTANGLE -> random.nextFloat() * 8f + 10f
                ConfettiShape.RIBBON -> random.nextFloat() * 10f + 12f
            }
            val sizePx = with(density) { baseDp.dp.toPx() }
            ConfettiParticle(
                initialXRatio = random.nextFloat(),
                initialYPx = -random.nextFloat() * 100f - 10f,
                vx = (random.nextFloat() - 0.5f) * 220f,
                vy = random.nextFloat() * 200f + 150f,
                sizePx = sizePx,
                color = palette[random.nextInt(palette.size)],
                shape = shape,
                rotationSpeed = (random.nextFloat() - 0.5f) * 540f,
                swaySpeed = random.nextFloat() * 6f + 3f,
                swayAmount = random.nextFloat() * 50f + 25f,
                maxLifeSecs = random.nextFloat() * 1.0f + 2.5f,
                delaySecs = random.nextFloat() * 0.4f
            )
        }
    }

    LaunchedEffect(isAnimating) {
        if (isAnimating) {
            var lastTimeNanos = 0L
            var allFinished = false
            while (!allFinished) {
                withFrameNanos { frameTimeNanos ->
                    if (lastTimeNanos != 0L) {
                        val dt = ((frameTimeNanos - lastTimeNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                        var activeCount = 0
                        for (p in particles) {
                            p.update(
                                dt = dt,
                                gravity = 450f,
                                canvasWidth = screenWidthPx,
                                canvasHeight = screenHeightPx
                            )
                            if (p.isAlive) activeCount++
                        }
                        if (activeCount == 0) {
                            allFinished = true
                        }
                    }
                    lastTimeNanos = frameTimeNanos
                }
            }
            hasPlayedConfetti = true
            isAnimating = false
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width

        for (p in particles) {
            if (!p.isAlive || p.ageSecs < p.delaySecs) continue

            val posX = p.initialXRatio * width + p.x
            val posY = p.initialYPx + p.y

            val pAlpha = p.alpha.coerceIn(0f, 1f)
            if (pAlpha <= 0f) continue

            val drawColor = p.color.copy(alpha = p.color.alpha * pAlpha)
            val flipScaleY = kotlin.math.cos(Math.toRadians(p.flipAngle.toDouble())).toFloat()

            withTransform({
                translate(left = posX, top = posY)
                rotate(degrees = p.rotation)
                scale(scaleX = 1f, scaleY = flipScaleY)
            }) {
                when (p.shape) {
                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = drawColor,
                            radius = p.sizePx / 2f
                        )
                    }
                    ConfettiShape.RECTANGLE -> {
                        drawRect(
                            color = drawColor,
                            topLeft = Offset(-p.sizePx / 2f, -p.sizePx / 2f),
                            size = Size(p.sizePx, p.sizePx * 0.7f)
                        )
                    }
                    ConfettiShape.RIBBON -> {
                        drawRoundRect(
                            color = drawColor,
                            topLeft = Offset(-p.sizePx / 2f, -p.sizePx * 0.25f),
                            size = Size(p.sizePx * 1.6f, p.sizePx * 0.5f),
                            cornerRadius = CornerRadius(p.sizePx * 0.2f, p.sizePx * 0.2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF8E8E93))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RestTimerSheet(
    exerciseName: String,
    selectedDuration: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    onDurationSelected: (Int) -> Unit,
    onStart: () -> Unit,
    onToggle: () -> Unit,
    onDone: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDone,
        containerColor = Color(0xFF1C1C1E)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (exerciseName.isNotBlank()) "Rest Timer ($exerciseName)" else "Rest Timer",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = if (isRunning) "${remainingSeconds / 60}:${String.format(Locale.US, "%02d", remainingSeconds % 60)}" else "${selectedDuration / 60}:${String.format(Locale.US, "%02d", selectedDuration % 60)}",
                style = RowexNumericTextStyles.HeroMetric,
                fontSize = 48.sp,
                color = Color.White
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(30, 60, 90, 120, 180).forEach { secs ->
                    FilterChip(
                        selected = selectedDuration == secs,
                        onClick = { onDurationSelected(secs) },
                        label = { Text("${secs}s") }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (isRunning) {
                        onToggle()
                    } else {
                        onStart()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(
                    text = if (isRunning) "Pause Rest Timer" else "Start Rest Timer (${selectedDuration}s)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockSheet(
    swRunning: Boolean,
    swElapsedMs: Long,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    timerRemaining: Int,
    timerTargetSecs: Int,
    timerRunning: Boolean,
    onSelectTimerSecs: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E)
    ) {
        var isStopwatchMode by remember { mutableStateOf(true) }

        val swMins = (swElapsedMs / 60000)
        val swSecs = (swElapsedMs % 60000) / 1000
        val swMillis = (swElapsedMs % 1000) / 10

        val isStopwatchActive = swRunning || swElapsedMs > 0L
        val isTimerActive = timerRunning || (timerRemaining < timerTargetSecs)

        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isStopwatchMode,
                    onClick = {
                        if (!isTimerActive) {
                            isStopwatchMode = true
                        }
                    },
                    enabled = !isTimerActive,
                    label = { Text(if (isTimerActive) "Stopwatch (Locked)" else "Stopwatch") }
                )
                FilterChip(
                    selected = !isStopwatchMode,
                    onClick = {
                        if (!isStopwatchActive) {
                            isStopwatchMode = false
                        }
                    },
                    enabled = !isStopwatchActive,
                    label = { Text(if (isStopwatchActive) "Timer (Locked)" else "Timer") }
                )
            }

            Spacer(Modifier.height(24.dp))

            if (isStopwatchMode) {
                Text(
                    text = String.format(Locale.US, "%02d:%02d.%02d", swMins, swSecs, swMillis),
                    style = RowexNumericTextStyles.HeroMetric,
                    fontSize = 52.sp,
                    color = Color.White
                )

                Spacer(Modifier.height(28.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onToggleStopwatch,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(if (swRunning) "Pause" else "Start", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onResetStopwatch,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Reset", color = Color.White)
                    }
                }
            } else {
                Text(
                    text = String.format(Locale.US, "%02d:%02d", timerRemaining / 60, timerRemaining % 60),
                    style = RowexNumericTextStyles.HeroMetric,
                    fontSize = 52.sp,
                    color = Color.White
                )

                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 180, 300, 600).forEach { secs ->
                        FilterChip(
                            selected = timerTargetSecs == secs,
                            onClick = {
                                if (!timerRunning) {
                                    onSelectTimerSecs(secs)
                                }
                            },
                            label = { Text("${secs / 60}m") }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(if (timerRunning) "Pause" else "Start", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onResetTimer,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Reset", color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}
