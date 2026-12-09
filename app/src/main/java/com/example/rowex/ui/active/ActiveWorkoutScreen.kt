package com.example.rowex.ui.active

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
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
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    onWorkoutFinished: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    var showFinishDialog by remember { mutableStateOf(false) }

    if (state.isFinished) {
        LaunchedEffect(Unit) {
            onWorkoutFinished()
        }
    }

    val session = state.session
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session?.id) {
        if (session != null) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1.seconds)
            }
        }
    }

    val completedSets = remember(session) {
        session?.exercises?.sumOf { ex -> ex.sets.count { it.isCompleted } } ?: 0
    }
    val totalSets = remember(session) {
        session?.exercises?.sumOf { it.sets.size } ?: 0
    }
    val progressRatio by animateFloatAsState(
        targetValue = if (totalSets > 0) completedSets.toFloat() / totalSets.toFloat() else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "sessionProgress"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Column {
                            Text(
                                text = session?.name ?: "Active Workout",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (session != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = formatElapsedTimer(session.startTimeEpochMs, nowMs),
                                        style = RowexNumericTextStyles.Timer,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "· $completedSets/$totalSets sets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (session != null) {
                            Button(
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    showFinishDialog = true
                                },
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .heightIn(min = 40.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Text("Finish", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                )
                if (session != null) {
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    ) { padding ->
        when {
            session == null -> {
                RowexLoadingState(
                    modifier = Modifier.padding(padding),
                    message = "Preparing workout session…"
                )
            }

            session.exercises.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    RowexEmptyState(
                        icon = Icons.Default.FitnessCenter,
                        title = "No exercises in session",
                        subtitle = "Start from a workout routine or ensure exercises are loaded in the library."
                    )
                }
            }

            else -> {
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
                    items(session.exercises, key = { it.id }) { exercise ->
                        ActiveExerciseCard(
                            exercise = exercise,
                            onToggleSet = { set, weight, reps ->
                                view.performHapticFeedback(
                                    if (!set.isCompleted) HapticFeedbackConstants.CONTEXT_CLICK
                                    else HapticFeedbackConstants.CLOCK_TICK
                                )
                                viewModel.toggleSetCompletion(set, weight, reps)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFinishDialog && session != null) {
        RowexConfirmDialog(
            title = "Finish Workout?",
            message = "Save \"${session.name}\" with $completedSets completed ${if (completedSets == 1) "set" else "sets"} (${formatElapsedTimer(session.startTimeEpochMs, nowMs)})?",
            confirmLabel = "Finish & Save",
            onConfirm = {
                showFinishDialog = false
                viewModel.finishWorkout()
            },
            onDismiss = { showFinishDialog = false }
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    onToggleSet: (WorkoutSet, Double?, Int?) -> Unit
) {
    val doneCount = exercise.sets.count { it.isCompleted }

    RowexCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RowexBadge(
                        text = exercise.primaryMuscleGroup.displayName,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    RowexBadge(text = exercise.trackingType.displayName)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$doneCount/${exercise.sets.size}",
                style = RowexNumericTextStyles.InlineValue,
                color = if (doneCount == exercise.sets.size && exercise.sets.isNotEmpty()) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "KG",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "REPS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                textAlign = TextAlign.Center
            )
            Box(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            exercise.sets.forEach { set ->
                ActiveSetRow(
                    set = set,
                    onToggle = { w, r -> onToggleSet(set, w, r) }
                )
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    set: WorkoutSet,
    onToggle: (Double?, Int?) -> Unit
) {
    var weightText by remember(set.id, set.weightKg) {
        mutableStateOf(set.weightKg?.let { formatWeight(it) } ?: "")
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(set.reps?.toString() ?: "")
    }

    val colors = RowexThemeTokens.colors
    val rowBg by animateColorAsState(
        targetValue = if (set.isCompleted) colors.completedSetSurface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        animationSpec = tween(220),
        label = "setRowBg"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (set.isCompleted) colors.completedSetBorder else Color.Transparent,
        animationSpec = tween(220),
        label = "setRowBorder"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (set.isCompleted) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )

    Surface(
        shape = MaterialTheme.shapes.small,
        color = rowBg,
        border = BorderStroke(1.dp, rowBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(34.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(
                        if (set.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${set.setNumber}",
                    style = RowexNumericTextStyles.InlineValue,
                    color = if (set.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }

            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                placeholder = {
                    Text(
                        text = "0",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                textStyle = RowexNumericTextStyles.InlineValue.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            )

            OutlinedTextField(
                value = repsText,
                onValueChange = { repsText = it },
                placeholder = {
                    Text(
                        text = "0",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                textStyle = RowexNumericTextStyles.InlineValue.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            )

            IconButton(
                onClick = {
                    val w = weightText.toDoubleOrNull()
                    val r = repsText.toIntOrNull()
                    onToggle(w, r)
                },
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (set.isCompleted) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (set.isCompleted) "Mark set incomplete" else "Mark set complete",
                        modifier = Modifier.size(18.dp),
                        tint = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
