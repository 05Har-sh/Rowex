package com.example.rowex.ui.active

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.formatElapsedTimer
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CompletedGreen = Color(0xFF143900)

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
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    var showSaveScreen by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    var showRestTimer by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var restExerciseName by remember { mutableStateOf("") }
    var restEnabled by remember { mutableStateOf(false) }
    var restDuration by remember { mutableIntStateOf(60) }
    var restRunning by remember { mutableStateOf(false) }
    var restStartedAt by remember { mutableLongStateOf(0L) }
    var restRemaining by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedExerciseIds) {
        if (selectedExerciseIds.isNotEmpty()) {
            viewModel.addExercises(selectedExerciseIds)
            onSelectedExercisesConsumed()
        }
    }

    LaunchedEffect(restRunning, restStartedAt, restDuration) {
        if (restRunning) {
            while (restRemaining > 0) {
                val elapsed = ((System.currentTimeMillis() - restStartedAt) / 1000).toInt()
                restRemaining = (restDuration - elapsed).coerceAtLeast(0)
                if (restRemaining == 0) {
                    restRunning = false
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    break
                }
                delay(250)
            }
        }
    }

    val session = state.session
    val completedSets = session?.exercises?.sumOf { ex -> ex.sets.count { it.isCompleted } } ?: 0
    val totalSets = session?.exercises?.sumOf { it.sets.size } ?: 0
    val volumeKg = session?.exercises.orEmpty().sumOf { exercise ->
        exercise.sets.filter { it.isCompleted }.sumOf { set ->
            (set.weightKg ?: 0.0) * (set.reps ?: 0)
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
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    title = {
                        Text(
                            "Log Workout",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    actions = {
                        if (session != null) {
                            IconButton(onClick = { showClock = true }) {
                                Icon(
                                    Icons.Default.Timer,
                                    contentDescription = "Open timer and stopwatch",
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Button(
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    showSaveScreen = true
                                },
                                modifier = Modifier.padding(end = spacing.md)
                            ) {
                                Text("Finish")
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
        }
    ) { padding ->
        if (state.isLoading || session == null) {
            RowexLoadingState(
                modifier = Modifier.padding(padding),
                message = "Preparing workout session…"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding(),
                contentPadding = PaddingValues(
                    start = spacing.lg,
                    end = spacing.lg,
                    top = spacing.md,
                    bottom = spacing.xxl
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                if (session.exercises.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 52.dp, bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                contentDescription = null,
                                modifier = Modifier.size(54.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(20.dp))
                            Text("Get started", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Add an exercise to start your workout",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                            )
                            Button(
                                onClick = onAddExercise,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add Exercise")
                            }
                        }
                    }
                } else {
                    items(session.exercises, key = { it.id }) { exercise ->
                        ActiveExerciseCard(
                            exercise = exercise,
                            restEnabled = restEnabled,
                            restRemaining = restRemaining,
                            onRestClick = {
                                restExerciseName = exercise.exerciseName
                                showRestTimer = true
                            },
                            onAddSet = { viewModel.addSet(exercise) },
                            onNoteChanged = { viewModel.updateExerciseNotes(exercise.id, it) },
                            onToggleSet = { set, weight, reps ->
                                view.performHapticFeedback(
                                    if (!set.isCompleted) HapticFeedbackConstants.CONTEXT_CLICK
                                    else HapticFeedbackConstants.CLOCK_TICK
                                )
                                viewModel.toggleSetCompletion(set, weight, reps)
                                if (!set.isCompleted && restEnabled && restDuration > 0) {
                                    restRemaining = restDuration
                                    restStartedAt = System.currentTimeMillis()
                                    restRunning = true
                                    restExerciseName = exercise.exerciseName
                                }
                            }
                        )
                    }

                    item {
                        Button(
                            onClick = onAddExercise,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add Exercise")
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        FilledTonalButton(
                            onClick = { showSettings = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Settings")
                        }
                        FilledTonalButton(
                            onClick = { showDiscardDialog = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Discard Workout")
                        }
                    }
                }
            }
        }
    }

    if (showClock) {
        ClockSheet(onDismiss = { showClock = false })
    }
    if (showRestTimer) {
        RestTimerSheet(
            exerciseName = restExerciseName,
            selectedDuration = restDuration,
            remainingSeconds = restRemaining,
            isRunning = restRunning,
            onDurationSelected = {
                restDuration = it
                restEnabled = it > 0
                restRemaining = it
                restRunning = false
            },
            onToggle = {
                if (restRunning) {
                    restRunning = false
                } else if (restDuration > 0) {
                    if (restRemaining <= 0) restRemaining = restDuration
                    restStartedAt = System.currentTimeMillis() -
                        ((restDuration - restRemaining) * 1000L)
                    restRunning = true
                }
            },
            onDone = { showRestTimer = false }
        )
    }
    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Workout settings") },
            text = { Text("Weights are recorded in kilograms. Set your rest timer from any exercise card.") },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) { Text("Done") }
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
            .padding(horizontal = 18.dp, vertical = 14.dp),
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
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    restEnabled: Boolean,
    restRemaining: Int,
    onRestClick: () -> Unit,
    onAddSet: () -> Unit,
    onNoteChanged: (String) -> Unit,
    onToggleSet: (WorkoutSet, Double?, Int?) -> Unit
) {
    var showNote by remember(exercise.id) { mutableStateOf(exercise.notes.isNotBlank()) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                exercise.exerciseName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(onClick = { showNote = !showNote }) {
                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Note")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledTonalButton(onClick = onRestClick, contentPadding = PaddingValues(horizontal = 14.dp)) {
                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (restEnabled) "Rest: ${restRemaining}s" else "Rest: OFF")
            }
        }

        if (showNote) {
            OutlinedTextField(
                value = exercise.notes,
                onValueChange = onNoteChanged,
                placeholder = { Text("Add a session note") },
                leadingIcon = { Icon(Icons.Default.NoteAdd, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SetHeader("SET", Modifier.width(42.dp))
            SetHeader("PREVIOUS", Modifier.weight(0.9f))
            SetHeader("KG", Modifier.weight(1f))
            SetHeader("REPS", Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            exercise.sets.forEach { set ->
                ActiveSetRow(
                    set = set,
                    onToggle = { weight, reps -> onToggleSet(set, weight, reps) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        FilledTonalButton(
            onClick = onAddSet,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Add Set")
        }
    }
}

@Composable
private fun SetHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

@Composable
private fun ActiveSetRow(
    set: WorkoutSet,
    onToggle: (Double?, Int?) -> Unit
) {
    var weightText by remember(set.id, set.weightKg) {
        mutableStateOf(set.weightKg?.let(::formatWeight).orEmpty())
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(set.reps?.toString().orEmpty())
    }
    val rowColor by animateColorAsState(
        targetValue = if (set.isCompleted) CompletedGreen else MaterialTheme.colorScheme.background,
        animationSpec = tween(220),
        label = "completedSetColor"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (set.isCompleted) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "setCheckScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(rowColor)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(42.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text("${set.setNumber}", style = RowexNumericTextStyles.InlineValue)
        }
        Text(
            "—",
            modifier = Modifier.weight(0.9f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        SetValueField(
            value = weightText,
            hint = "0",
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Decimal,
            onValueChange = { weightText = it }
        )
        SetValueField(
            value = repsText,
            hint = "0",
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
            onValueChange = { repsText = it }
        )
        IconButton(
            onClick = { onToggle(weightText.toDoubleOrNull(), repsText.toIntOrNull()) },
            modifier = Modifier.size(48.dp).graphicsLayer {
                scaleX = checkScale
                scaleY = checkScale
            }
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (set.isCompleted) Color(0xFF55C626) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = if (set.isCompleted) "Mark set incomplete" else "Mark set complete",
                    tint = if (set.isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        textStyle = RowexNumericTextStyles.InlineValue.copy(textAlign = TextAlign.Center),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Next
        ),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.padding(horizontal = 4.dp).height(52.dp)
    )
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
    var title by remember(session.id) { mutableStateOf(session.name) }
    var notes by remember(session.id) { mutableStateOf(session.notes) }
    val dateLabel = remember(session.startTimeEpochMs) {
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
            .format(Date(session.startTimeEpochMs))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Save Workout", textAlign = TextAlign.Center) },
                actions = {
                    TextButton(onClick = { onSave(title, notes) }) {
                        Text("Save", style = MaterialTheme.typography.titleMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Workout title") },
                    textStyle = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { Text("How did your workout go?") },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    minLines = 2,
                    maxLines = 4
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SaveMetric("Duration", formatElapsedTimer(session.startTimeEpochMs, nowMs))
                    SaveMetric("Volume", "${formatWeight(volumeKg)} kg")
                    SaveMetric("Sets", "$completedSets")
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SaveDetailRow(Icons.Default.CalendarToday, "Date", dateLabel)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SaveDetailRow(Icons.Default.FitnessCenter, "Exercises", "${session.exercises.size}")
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            Button(
                onClick = { onSave(title, notes) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(54.dp),
                enabled = title.isNotBlank()
            ) {
                Text("Save Workout")
            }
        }
    }
}

@Composable
private fun SaveMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun SaveDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(56.dp)
            ) {
                Text("Done", style = MaterialTheme.typography.titleMedium)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))
            Text("Good job!", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Workout saved",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(Modifier.height(28.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = MaterialTheme.shapes.extraLarge,
                color = Color(0xFF020B20),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(session.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(30.dp))
                    SummaryMetric(duration, "Duration")
                    SummaryMetric("${formatWeight(volumeKg)} kg", "Volume")
                    SummaryMetric("$completedSets", "Sets")
                    Spacer(Modifier.height(38.dp))
                    Text("ROWEX", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "${session.exercises.size} exercises · $completedSets sets completed",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyLarge)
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
    onToggle: () -> Unit,
    onDone: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDone,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Rest Timer", style = MaterialTheme.typography.titleLarge)
            Text(exerciseName, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 30, 60, 90, 120).forEach { seconds ->
                    FilterChip(
                        selected = selectedDuration == seconds,
                        onClick = { onDurationSelected(seconds) },
                        label = { Text(if (seconds == 0) "Off" else "${seconds}s") }
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                if (selectedDuration == 0) "OFF" else formatClock(remainingSeconds),
                style = MaterialTheme.typography.displaySmall,
                color = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onToggle, enabled = selectedDuration > 0) {
                    Text(if (isRunning) "Pause" else "Start")
                }
                OutlinedButton(onClick = onDone) { Text("Done") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockSheet(onDismiss: () -> Unit) {
    var stopwatchSelected by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsedBeforeStart by remember { mutableIntStateOf(0) }
    var timerDuration by remember { mutableIntStateOf(60) }
    var remaining by remember { mutableIntStateOf(60) }
    var elapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, stopwatchSelected, startedAt, elapsedBeforeStart, timerDuration) {
        while (running) {
            val secondsPassed = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
            if (stopwatchSelected) {
                elapsed = elapsedBeforeStart + secondsPassed
            } else {
                remaining = (timerDuration - secondsPassed).coerceAtLeast(0)
                if (remaining == 0) running = false
            }
            delay(250)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Clock", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !stopwatchSelected,
                    onClick = { stopwatchSelected = false; running = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Timer") }
                SegmentedButton(
                    selected = stopwatchSelected,
                    onClick = { stopwatchSelected = true; running = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Stopwatch") }
            }
            Spacer(Modifier.height(34.dp))
            if (stopwatchSelected) {
                Text(formatStopwatch(elapsed), style = MaterialTheme.typography.displaySmall)
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
                    CircularProgressIndicator(
                        progress = { if (timerDuration > 0) remaining.toFloat() / timerDuration else 0f },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 6.dp
                    )
                    Text(formatClock(remaining), style = MaterialTheme.typography.displaySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        timerDuration = (timerDuration - 15).coerceAtLeast(15)
                        remaining = timerDuration
                    }) { Text("−15s") }
                    TextButton(onClick = {
                        timerDuration += 15
                        remaining = timerDuration
                    }) { Text("+15s") }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (running) {
                        running = false
                        if (stopwatchSelected) elapsedBeforeStart = elapsed
                    } else {
                        if (!stopwatchSelected && remaining <= 0) remaining = timerDuration
                        elapsedBeforeStart = if (stopwatchSelected) elapsed else 0
                        startedAt = System.currentTimeMillis()
                        running = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(if (running) "Pause" else "Start")
            }
            if (!running && (elapsed > 0 || remaining != timerDuration)) {
                TextButton(
                    onClick = {
                        elapsed = 0
                        elapsedBeforeStart = 0
                        remaining = timerDuration
                    }
                ) { Text("Reset") }
            }
        }
    }
}

private fun formatClock(seconds: Int): String =
    "%02d:%02d".format(seconds.coerceAtLeast(0) / 60, seconds.coerceAtLeast(0) % 60)

private fun formatStopwatch(seconds: Int): String =
    "%02d:%02d:%02d".format(
        seconds / 3600,
        (seconds % 3600) / 60,
        seconds % 60
    )
