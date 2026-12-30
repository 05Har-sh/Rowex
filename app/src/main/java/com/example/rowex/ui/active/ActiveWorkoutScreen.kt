package com.example.rowex.ui.active

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.rowex.data.timer.CardioTimerState
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.TrackingType
import com.example.rowex.domain.model.WorkoutExercise
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.domain.model.WorkoutSet
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.formatElapsedTimer
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexApricot
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexField
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexOnApricot
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.utils.displayDistanceToMeters
import com.example.rowex.ui.utils.displayWeightToKg
import com.example.rowex.ui.utils.distanceShortLabel
import com.example.rowex.ui.utils.formatDurationTimer
import com.example.rowex.ui.utils.generateSmartWorkoutName
import com.example.rowex.ui.utils.kgToDisplayWeight
import com.example.rowex.ui.utils.metersToDisplayDistance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val CompletedLimeBg = Color(0x33D8FF9C)
private val CompletedLimeBadge = Color(0xFFD8FF9C)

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
    val profile = state.userProfile
    val weightUnit = profile.weightUnit
    val distanceUnit = profile.distanceUnit

    val view = LocalView.current
    DisposableEffect(profile.keepScreenAwake) {
        view.keepScreenOn = profile.keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    fun triggerHaptic(constant: Int) {
        if (profile.soundAndHapticsEnabled) {
            view.performHapticFeedback(constant)
        }
    }

    var showSaveScreen by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    var showRestTimerSheet by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showEmptyWorkoutDialog by remember { mutableStateOf(false) }
    var showUnfinishedSetsSheet by remember { mutableStateOf(false) }
    var showPlateCalculator by remember { mutableStateOf(false) }
    var plateCalcTargetKg by remember { mutableDoubleStateOf(60.0) }
    var exerciseToDelete by remember { mutableStateOf<WorkoutExercise?>(null) }
    var restExerciseTargetName by remember { mutableStateOf("") }
    var chosenRestDurationSecs by remember(profile.defaultRestSeconds) {
        mutableIntStateOf(profile.defaultRestSeconds.coerceAtLeast(15))
    }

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
    val completedSets = session?.exercises?.sumOf { ex ->
        val isCardioOrDur = ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION
        val activeCardioSecs = timerState.cardioTimers[ex.id]?.currentElapsedSecs(timerState.tickEpochMs) ?: 0
        if (isCardioOrDur && activeCardioSecs > 0 && ex.sets.none { it.isCompleted }) 1
        else ex.sets.count { it.isCompleted }
    } ?: 0

    val validCompletedSetsCount = session?.exercises?.sumOf { ex ->
        val isCardioOrDur = ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION
        val activeCardioSecs = timerState.cardioTimers[ex.id]?.currentElapsedSecs(timerState.tickEpochMs) ?: 0
        val setCount = ex.sets.count {
            it.isCompleted && (
                (it.reps ?: 0) > 0 ||
                    (it.durationSeconds ?: 0) > 0 ||
                    (it.distanceMeters ?: 0.0) > 0.0
                )
        }
        if (setCount > 0) setCount
        else if (isCardioOrDur && activeCardioSecs > 0) 1
        else 0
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

    val emptySetsCount = session?.exercises?.sumOf { ex ->
        val isCardioOrDur = ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION
        val activeCardioSecs = timerState.cardioTimers[ex.id]?.currentElapsedSecs(timerState.tickEpochMs) ?: 0
        ex.sets.count { set ->
            !set.hasEntryData(ex.trackingType) &&
                !(isCardioOrDur && activeCardioSecs > 0 && set.id == ex.sets.firstOrNull()?.id)
        }
    } ?: 0

    val emptyExercisesCount = session?.exercises?.count { ex ->
        val isCardioOrDur = ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION
        val activeCardioSecs = timerState.cardioTimers[ex.id]?.currentElapsedSecs(timerState.tickEpochMs) ?: 0
        ex.sets.isEmpty() || (
            ex.sets.none { it.hasEntryData(ex.trackingType) } &&
                !(isCardioOrDur && activeCardioSecs > 0)
            )
    } ?: 0

    fun handleAttemptFinish() {
        if (session == null) return
        if (session.exercises.isEmpty() || validCompletedSetsCount == 0) {
            triggerHaptic(HapticFeedbackConstants.REJECT)
            showEmptyWorkoutDialog = true
        } else if (emptySetsCount > 0 || emptyExercisesCount > 0) {
            triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
            showUnfinishedSetsSheet = true
        } else {
            triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
            showSaveScreen = true
        }
    }

    LaunchedEffect(state.isFinished, session) {
        if (state.isFinished && session == null) {
            onWorkoutFinished()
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
                weightUnit = weightUnit,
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
                weightUnit = weightUnit,
                distanceUnit = distanceUnit,
                onBack = { showSaveScreen = false },
                onSave = viewModel::saveWorkout
            )
        }
        return
    }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF111111)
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
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x33D8FF9C),
                                    border = BorderStroke(1.dp, RowexAccent)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RowexAccent))
                                        Text(
                                            text = String.format(Locale.US, "Stopwatch  %02d:%02d", mins, secs),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = RowexAccent
                                        )
                                    }
                                }
                            }
                            isTimerActive -> {
                                Surface(
                                    onClick = { showClock = true },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x33D8FF9C),
                                    border = BorderStroke(1.dp, RowexAccent)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RowexAccent))
                                        Text(
                                            text = String.format(Locale.US, "Timer  %02d:%02d", timerState.timerRemainingSecs / 60, timerState.timerRemainingSecs % 60),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = RowexAccent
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
                                    containerColor = if (validCompletedSetsCount > 0) RowexAccent else RowexBorder,
                                    contentColor = if (validCompletedSetsCount > 0) RowexOnAccent else Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.padding(end = 16.dp)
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
                        completedSets = completedSets,
                        weightUnit = weightUnit
                    )
                }
            }
        },
        bottomBar = {
            // Sticky Rest Timer Mini-Bar
            if (timerState.restRunning && timerState.restRemainingSecs > 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = RowexSurface,
                    border = BorderStroke(1.dp, RowexBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val progress = (timerState.restRemainingSecs.toFloat() / timerState.restDurationSecs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = RowexAccent,
                            trackColor = RowexBorder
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
                                Icon(Icons.Default.Timer, contentDescription = null, tint = RowexAccent, modifier = Modifier.size(20.dp))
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
                                    colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("-15s", fontSize = 12.sp, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.adjustRestTimer(15) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("+15s", fontSize = 12.sp, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.skipRestTimer() },
                                    colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(50)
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
            var itemsList by remember { mutableStateOf(session.exercises) }
            LaunchedEffect(session.exercises) {
                val currentIds = itemsList.map { it.id }.toSet()
                val newIds = session.exercises.map { it.id }.toSet()
                if (currentIds != newIds) {
                    itemsList = session.exercises
                } else {
                    itemsList = itemsList.mapNotNull { item -> session.exercises.find { it.id == item.id } }
                }
            }
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            var settleJob by remember { mutableStateOf<Job?>(null) }

            var draggingId by remember { mutableStateOf<String?>(null) }
            var settlingDraggedId by remember { mutableStateOf<String?>(null) }
            var dragAbsoluteOffsetY by remember { mutableFloatStateOf(0f) }
            var initialItemIndex by remember { mutableIntStateOf(-1) }

            val dropOffsets = remember { mutableStateMapOf<String, Float>() }
            val dropProgress = remember { mutableFloatStateOf(1f) }
            val itemHeights = remember { mutableStateMapOf<String, Int>() }
            val liveVisualOffsets = remember { mutableMapOf<String, Float>() }

            val density = LocalDensity.current
            val itemSpacingPx = remember(density) { with(density) { 16.dp.toPx() } }
            val estimatedSlotHeightPx = remember(density) { with(density) { 300.dp.toPx() } }

            fun getItemHeightPx(id: String): Float {
                val visible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == id }
                if (visible != null) return visible.size.toFloat()
                return itemHeights[id]?.toFloat() ?: estimatedSlotHeightPx
            }

            val draggedStepPx = remember(draggingId, itemSpacingPx, estimatedSlotHeightPx) {
                val id = draggingId
                if (id == null) 0f else getItemHeightPx(id) + itemSpacingPx
            }

            val targetIndex = remember(draggingId, dragAbsoluteOffsetY, initialItemIndex, itemsList, itemSpacingPx, estimatedSlotHeightPx) {
                if (draggingId == null || initialItemIndex == -1 || initialItemIndex !in itemsList.indices) -1
                else if (dragAbsoluteOffsetY > 0f) {
                    var bestIdx = initialItemIndex
                    var cumulativeOffset = 0f
                    for (idx in (initialItemIndex + 1) until itemsList.size) {
                        val step = getItemHeightPx(itemsList[idx].id) + itemSpacingPx
                        if (dragAbsoluteOffsetY > cumulativeOffset + step / 2f) {
                            bestIdx = idx
                            cumulativeOffset += step
                        } else {
                            break
                        }
                    }
                    bestIdx
                } else if (dragAbsoluteOffsetY < 0f) {
                    var bestIdx = initialItemIndex
                    var cumulativeOffset = 0f
                    for (idx in (initialItemIndex - 1) downTo 0) {
                        val step = getItemHeightPx(itemsList[idx].id) + itemSpacingPx
                        if (dragAbsoluteOffsetY < cumulativeOffset - step / 2f) {
                            bestIdx = idx
                            cumulativeOffset -= step
                        } else {
                            break
                        }
                    }
                    bestIdx
                } else {
                    initialItemIndex
                }
            }

            LazyColumn(
                state = listState,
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
                                    .background(Color(0x33D8FF9C))
                                    .border(BorderStroke(1.dp, RowexAccent), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(34.dp),
                                    tint = RowexAccent
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Get Started",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Add exercises or pick a routine to start your workout",
                                style = MaterialTheme.typography.bodyMedium,
                                color = RowexMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                items(itemsList, key = { it.id }) { exercise ->
                    val isDragging = exercise.id == draggingId
                    val isSettling = !isDragging && exercise.id == settlingDraggedId
                    val indexInList = itemsList.indexOfFirst { it.id == exercise.id }

                    val shiftTargetY = if (!isDragging && draggingId != null && targetIndex != -1 && initialItemIndex != -1) {
                        if (initialItemIndex < targetIndex && indexInList in (initialItemIndex + 1)..targetIndex) {
                            -draggedStepPx
                        } else if (initialItemIndex > targetIndex && indexInList in targetIndex until initialItemIndex) {
                            draggedStepPx
                        } else 0f
                    } else 0f

                    val animatedShiftY = if (draggingId != null) {
                        val value by animateFloatAsState(
                            targetValue = shiftTargetY,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "cardShiftY"
                        )
                        value
                    } else 0f

                    val settleOffset = (dropOffsets[exercise.id] ?: 0f) * (1f - dropProgress.floatValue)
                    val visualTranslationY = if (isDragging) {
                        dragAbsoluteOffsetY
                    } else if (draggingId != null) {
                        animatedShiftY + settleOffset
                    } else {
                        settleOffset
                    }
                    liveVisualOffsets[exercise.id] = visualTranslationY

                    ActiveExerciseCard(
                        exercise = exercise,
                        previousSets = state.previousSetsByExerciseId[exercise.exerciseId].orEmpty(),
                        weightUnit = weightUnit,
                        distanceUnit = distanceUnit,
                        cardioTimerState = timerState.cardioTimers[exercise.id],
                        tickEpochMs = timerState.tickEpochMs,
                        isDragging = isDragging,
                        isSettling = isSettling,
                        translationY = visualTranslationY,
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
                        onToggleSet = { set, weightKg, reps, durSecs, rpe ->
                            triggerHaptic(
                                if (!set.isCompleted) HapticFeedbackConstants.CONTEXT_CLICK
                                else HapticFeedbackConstants.CLOCK_TICK
                            )
                            viewModel.toggleSetCompletion(exercise, set, weightKg, reps, durSecs, rpe)
                        },
                        onUpdateSetValues = { set, weightKg, reps, setType, durSecs, distM, rpe ->
                            viewModel.updateSetValues(set, weightKg, reps, setType, durSecs, distM, rpe)
                        },
                        onToggleCardioTimer = {
                            triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
                            viewModel.toggleCardioTimer(exercise)
                        },
                        onUpdateCardioSet = { set, durSecs, distM, rpe, inclinePct, avgWatts, laps, floors, rounds, completed ->
                            viewModel.updateCardioSet(
                                exerciseId = exercise.id,
                                set = set,
                                durationSeconds = durSecs,
                                distanceMeters = distM,
                                rpe = rpe,
                                inclinePct = inclinePct,
                                avgWatts = avgWatts,
                                laps = laps,
                                floors = floors,
                                rounds = rounds,
                                isCompleted = completed
                            )
                        },
                        onDragStart = {
                            settleJob?.cancel()
                            listState.layoutInfo.visibleItemsInfo.forEach { info ->
                                val key = info.key as? String
                                if (key != null) itemHeights[key] = info.size
                            }
                            val currentResidual = (dropOffsets[exercise.id] ?: 0f) * (1f - dropProgress.floatValue)
                            dropOffsets.remove(exercise.id)
                            if (dropOffsets.isEmpty()) {
                                dropProgress.floatValue = 1f
                                settlingDraggedId = null
                            } else {
                                val startProgress = dropProgress.floatValue
                                settleJob = coroutineScope.launch {
                                    animate(
                                        initialValue = startProgress,
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { value, _ ->
                                        dropProgress.floatValue = value
                                    }
                                    dropOffsets.clear()
                                    settlingDraggedId = null
                                }
                            }
                            triggerHaptic(HapticFeedbackConstants.LONG_PRESS)
                            draggingId = exercise.id
                            initialItemIndex = itemsList.indexOfFirst { it.id == exercise.id }
                            dragAbsoluteOffsetY = currentResidual
                        },
                        onDragMove = { dy ->
                            dragAbsoluteOffsetY += dy
                        },
                        onDragEnd = {
                            settleJob?.cancel()
                            val currentDraggingId = draggingId
                            val fromIdx = initialItemIndex
                            val toIdx = targetIndex
                            val currentDragOffset = dragAbsoluteOffsetY

                            val newDropOffsets = mutableMapOf<String, Float>()
                            if (
                                currentDraggingId != null &&
                                fromIdx != -1 &&
                                toIdx != -1 &&
                                fromIdx != toIdx &&
                                fromIdx in itemsList.indices &&
                                toIdx in itemsList.indices
                            ) {
                                val draggedStep = getItemHeightPx(currentDraggingId) + itemSpacingPx
                                val draggedLayoutDelta = if (fromIdx < toIdx) {
                                    ((fromIdx + 1)..toIdx).sumOf { idx ->
                                        (getItemHeightPx(itemsList[idx].id) + itemSpacingPx).toDouble()
                                    }.toFloat()
                                } else {
                                    -(toIdx until fromIdx).sumOf { idx ->
                                        (getItemHeightPx(itemsList[idx].id) + itemSpacingPx).toDouble()
                                    }.toFloat()
                                }

                                itemsList.forEachIndexed { idx, ex ->
                                    val layoutDelta = when {
                                        ex.id == currentDraggingId -> draggedLayoutDelta
                                        fromIdx < toIdx && idx in (fromIdx + 1)..toIdx -> -draggedStep
                                        fromIdx > toIdx && idx in toIdx until fromIdx -> draggedStep
                                        else -> 0f
                                    }
                                    val visualBeforeDrop = if (ex.id == currentDraggingId) {
                                        currentDragOffset
                                    } else {
                                        liveVisualOffsets[ex.id] ?: 0f
                                    }
                                    val residual = visualBeforeDrop - layoutDelta
                                    if (abs(residual) > 0.5f) {
                                        newDropOffsets[ex.id] = residual
                                    }
                                }

                                val savedFirstIndex = listState.firstVisibleItemIndex
                                val savedFirstOffset = listState.firstVisibleItemScrollOffset

                                val mutable = itemsList.toMutableList()
                                val item = mutable.removeAt(fromIdx)
                                mutable.add(toIdx, item)
                                val reorderedWithIndices = mutable.mapIndexed { idx, ex -> ex.copy(orderIndex = idx) }
                                itemsList = reorderedWithIndices
                                viewModel.reorderExercises(reorderedWithIndices)
                                if (fromIdx == savedFirstIndex || toIdx == savedFirstIndex) {
                                    listState.requestScrollToItem(savedFirstIndex, savedFirstOffset)
                                }
                            } else if (currentDraggingId != null) {
                                itemsList.forEach { ex ->
                                    val visualBeforeDrop = if (ex.id == currentDraggingId) {
                                        currentDragOffset
                                    } else {
                                        liveVisualOffsets[ex.id] ?: 0f
                                    }
                                    if (abs(visualBeforeDrop) > 0.5f) {
                                        newDropOffsets[ex.id] = visualBeforeDrop
                                    }
                                }
                            }

                            dropOffsets.clear()
                            dropOffsets.putAll(newDropOffsets)
                            settlingDraggedId = if (newDropOffsets.isNotEmpty()) currentDraggingId else null
                            draggingId = null
                            dragAbsoluteOffsetY = 0f
                            initialItemIndex = -1

                            if (newDropOffsets.isNotEmpty()) {
                                dropProgress.floatValue = 0f
                                settleJob = coroutineScope.launch {
                                    animate(
                                        initialValue = 0f,
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { value, _ ->
                                        dropProgress.floatValue = value
                                    }
                                    dropOffsets.clear()
                                    settlingDraggedId = null
                                }
                            } else {
                                dropProgress.floatValue = 1f
                            }
                        }
                    )
                }

                item {
                    Button(
                        onClick = onAddExercise,
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = RowexOnAccent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RowexOnAccent)
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Discard Workout",
                            color = Color(0xFFFF3B30),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showDiscardDialog = true }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showPlateCalculator) {
        PlateCalculatorSheet(
            initialTargetKg = plateCalcTargetKg,
            weightUnit = weightUnit,
            defaultBarKg = profile.defaultBarbellKg,
            onDismiss = { showPlateCalculator = false }
        )
    }

    if (showRestTimerSheet) {
        RestTimerSheet(
            exerciseName = restExerciseTargetName,
            selectedDuration = chosenRestDurationSecs,
            remainingSeconds = timerState.restRemainingSecs,
            isRunning = timerState.restRunning,
            onDurationSelected = { chosenRestDurationSecs = it },
            onStart = { viewModel.startRestTimer(restExerciseTargetName, chosenRestDurationSecs) },
            onToggle = { viewModel.toggleRestTimerRunning() },
            onDone = { showRestTimerSheet = false }
        )
    }

    if (showClock) {
        ClockSheet(
            swElapsedMs = swElapsedMs,
            swRunning = timerState.swRunning,
            timerRemainingSecs = timerState.timerRemainingSecs,
            timerRunning = timerState.timerRunning,
            timerTargetSecs = timerState.timerTargetSecs,
            onToggleStopwatch = { viewModel.toggleStopwatch() },
            onResetStopwatch = { viewModel.resetStopwatch() },
            onSetTimerTarget = { secs -> viewModel.setTimerTarget(secs) },
            onToggleTimer = { viewModel.toggleTimer() },
            onResetTimer = { viewModel.resetTimer() },
            onDismiss = { showClock = false }
        )
    }

    if (showDiscardDialog) {
        RowexConfirmDialog(
            title = "Discard Workout?",
            message = "Are you sure you want to discard this workout? All progress will be lost.",
            confirmLabel = "Discard",
            isDestructive = true,
            onConfirm = {
                viewModel.discardWorkout()
                showDiscardDialog = false
            },
            onDismiss = { showDiscardDialog = false }
        )
    }

    if (showEmptyWorkoutDialog) {
        RowexConfirmDialog(
            title = "Empty Workout",
            message = "Add at least one completed set before finishing your workout.",
            confirmLabel = "Add Exercise",
            onConfirm = {
                showEmptyWorkoutDialog = false
                onAddExercise()
            },
            onDismiss = { showEmptyWorkoutDialog = false }
        )
    }

    if (showUnfinishedSetsSheet && session != null) {
        UnfinishedSetsBottomSheet(
            emptySetsCount = emptySetsCount,
            emptyExercisesCount = emptyExercisesCount,
            onFinishWorkout = {
                triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
                showUnfinishedSetsSheet = false
                showSaveScreen = true
            },
            onDismiss = { showUnfinishedSetsSheet = false }
        )
    }

    exerciseToDelete?.let { exercise ->
        RowexConfirmDialog(
            title = "Remove Exercise?",
            message = "Remove \"${exercise.exerciseName}\" from this workout?",
            confirmLabel = "Remove",
            isDestructive = true,
            onConfirm = {
                viewModel.removeExercise(exercise.id)
                exerciseToDelete = null
            },
            onDismiss = { exerciseToDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnfinishedSetsBottomSheet(
    emptySetsCount: Int,
    emptyExercisesCount: Int,
    onFinishWorkout: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val setsPhrase = if (emptySetsCount == 1) "1 empty set" else "$emptySetsCount empty sets"
    val exercisesPhrase = if (emptyExercisesCount == 1) "1 empty exercise" else "$emptyExercisesCount empty exercises"

    val titleText = when {
        emptySetsCount > 0 -> "Unfinished sets"
        else -> "Unfinished exercises"
    }
    val subtitleText = when {
        emptySetsCount > 0 && emptyExercisesCount > 0 -> "$setsPhrase · $exercisesPhrase"
        emptySetsCount > 0 -> "$setsPhrase detected"
        else -> "$exercisesPhrase detected"
    }
    val description = buildAnnotatedString {
        append("You have ")
        if (emptySetsCount > 0) {
            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                append(setsPhrase)
            }
        }
        if (emptySetsCount > 0 && emptyExercisesCount > 0) {
            append(" and ")
        }
        if (emptyExercisesCount > 0) {
            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                append(exercisesPhrase)
            }
        }
        append(" that won't be included in your workout history.")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RowexSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF525256))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RowexApricot),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = RowexOnApricot,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = RowexApricot
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = RowexMuted
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Are you sure you want to finish this workout?",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onFinishWorkout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RowexAccent,
                    contentColor = RowexOnAccent
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Finish workout",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = RowexOnAccent
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RowexField,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, RowexBorder),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Go back",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun WorkoutMetricsBar(
    session: WorkoutSession,
    nowMs: Long,
    volumeKg: Double,
    completedSets: Int,
    weightUnit: String
) {
    Surface(
        color = Color(0xFF111111),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WorkoutMetric("Duration", formatElapsedTimer(session.startTimeEpochMs, nowMs), accentColor = RowexAccent)
            WorkoutMetric("Volume", "${formatWeight(kgToDisplayWeight(volumeKg, weightUnit))} $weightUnit")
            WorkoutMetric("Sets", "$completedSets")
        }
    }
}

@Composable
private fun WorkoutMetric(label: String, value: String, accentColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = RowexMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accentColor)
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    previousSets: List<WorkoutSet>,
    weightUnit: String,
    distanceUnit: String,
    cardioTimerState: CardioTimerState?,
    tickEpochMs: Long,
    isDragging: Boolean = false,
    isSettling: Boolean = false,
    translationY: Float = 0f,
    modifier: Modifier = Modifier,
    onRestClick: () -> Unit,
    onAddSet: () -> Unit,
    onOpenPlateCalc: (Double) -> Unit,
    onRequestRemove: () -> Unit,
    onNoteChanged: (String) -> Unit,
    onToggleSet: (WorkoutSet, Double?, Int?, Int?, Float?) -> Unit,
    onUpdateSetValues: (WorkoutSet, Double?, Int?, SetType, Int?, Double?, Float?) -> Unit,
    onToggleCardioTimer: () -> Unit,
    onUpdateCardioSet: (WorkoutSet, Int?, Double?, Float?, Float?, Int?, Int?, Int?, Int?, Boolean) -> Unit,
    onDragStart: () -> Unit = {},
    onDragMove: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    var showNote by remember(exercise.id) { mutableStateOf(exercise.notes.isNotBlank()) }
    var noteText by remember(exercise.id, exercise.notes) { mutableStateOf(exercise.notes) }
    var showRpeColumn by remember(exercise.id) { mutableStateOf(exercise.sets.any { it.rpe != null }) }
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    var showOverflowMenu by remember { mutableStateOf(false) }

    val unitUpper = weightUnit.uppercase()
    val isDumbbell = exercise.volumeMultiplier == 2 || exercise.exerciseName.contains("Dumbbell", ignoreCase = true)
    val weightColumnHeader = if (isDumbbell) "$unitUpper (each)" else unitUpper
    val isCardio = exercise.trackingType.name.startsWith("CARDIO")
    val isDuration = exercise.trackingType == TrackingType.DURATION
    val isWeightedDistance = exercise.trackingType == TrackingType.WEIGHTED_DISTANCE

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.04f else 1f,
        animationSpec = if (isDragging) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "dragScale"
    )

    GlassCard(
        modifier = modifier
            .zIndex(if (isDragging) 10f else if (isSettling) 5f else 1f)
            .graphicsLayer {
                this.translationY = translationY
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RowexAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showNote) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = "Has note",
                        tint = RowexAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                Surface(
                    onClick = onRestClick,
                    shape = RoundedCornerShape(50),
                    color = RowexBorder,
                    border = BorderStroke(1.dp, RowexBorder)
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
                        Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = RowexMuted)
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
                        if (!isCardio) {
                            DropdownMenuItem(
                                text = { Text(if (showRpeColumn) "Hide RPE" else "Show RPE") },
                                onClick = {
                                    showRpeColumn = !showRpeColumn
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
                        }
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = Color(0xFFFF3B30)) },
                            onClick = {
                                showOverflowMenu = false
                                onRequestRemove()
                            }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .pointerInput(exercise.id) {
                            detectDragGestures(
                                onDragStart = { currentOnDragStart() },
                                onDragEnd = { currentOnDragEnd() },
                                onDragCancel = { currentOnDragEnd() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    currentOnDragMove(dragAmount.y)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Reorder Exercise",
                        tint = if (isDragging) RowexAccent else RowexMuted,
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
                placeholder = { Text("Add exercise note...", color = Color(0x66FFFFFF)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RowexSurface,
                    unfocusedContainerColor = RowexSurface,
                    focusedBorderColor = RowexAccent,
                    unfocusedBorderColor = RowexBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }

        Spacer(Modifier.height(14.dp))

        if (isCardio) {
            val primarySet = exercise.sets.firstOrNull()
            if (primarySet != null) {
                CardioActivityRow(
                    exercise = exercise,
                    set = primarySet,
                    previousSet = previousSets.firstOrNull(),
                    distanceUnit = distanceUnit,
                    timerState = cardioTimerState,
                    tickEpochMs = tickEpochMs,
                    onToggleTimer = onToggleCardioTimer,
                    onUpdateCardioSet = { durSecs, distM, rpe, inclinePct, avgWatts, laps, floors, rounds, completed ->
                        onUpdateCardioSet(primarySet, durSecs, distM, rpe, inclinePct, avgWatts, laps, floors, rounds, completed)
                    }
                )
            }
        } else if (isDuration) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SetHeader("SET", Modifier.width(42.dp))
                SetHeader("PREVIOUS", Modifier.weight(1.1f))
                SetHeader("SEC", Modifier.weight(1.2f))
                if (showRpeColumn) SetHeader("RPE", Modifier.weight(0.75f))
                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exercise.sets.forEachIndexed { idx, set ->
                    val prevSet = previousSets.firstOrNull { it.setNumber == set.setNumber }
                        ?: previousSets.getOrNull(idx)
                    DurationSetRow(
                        set = set,
                        previousSet = prevSet,
                        showRpe = showRpeColumn,
                        onToggle = { durSecs, rpe -> onToggleSet(set, null, null, durSecs, rpe) },
                        onUpdateValues = { durSecs, setType, rpe ->
                            onUpdateSetValues(set, null, null, setType, durSecs, null, rpe)
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(50),
                color = RowexBorder,
                border = BorderStroke(1.dp, RowexBorder)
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
        } else {
            val secondColHeader = if (isWeightedDistance) "DIST (m)" else "REPS"
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SetHeader("SET", Modifier.width(42.dp))
                SetHeader("PREVIOUS", Modifier.weight(1.1f))
                SetHeader(weightColumnHeader, Modifier.weight(1f))
                SetHeader(secondColHeader, Modifier.weight(1f))
                if (showRpeColumn) SetHeader("RPE", Modifier.weight(0.75f))
                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                exercise.sets.forEachIndexed { idx, set ->
                    val prevSet = previousSets.firstOrNull { it.setNumber == set.setNumber }
                        ?: previousSets.getOrNull(idx)
                    ActiveSetRow(
                        set = set,
                        previousSet = prevSet,
                        weightUnit = weightUnit,
                        isWeightedDistance = isWeightedDistance,
                        showRpe = showRpeColumn,
                        onToggle = { weightKg, reps, rpe -> onToggleSet(set, weightKg, reps, set.durationSeconds, rpe) },
                        onUpdateValues = { weightKg, reps, setType, distMeters, rpe ->
                            onUpdateSetValues(set, weightKg, reps, setType, set.durationSeconds, distMeters, rpe)
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(50),
                color = RowexBorder,
                border = BorderStroke(1.dp, RowexBorder)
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
private fun CardioActivityRow(
    exercise: WorkoutExercise,
    set: WorkoutSet,
    previousSet: WorkoutSet?,
    distanceUnit: String,
    timerState: CardioTimerState?,
    tickEpochMs: Long,
    onToggleTimer: () -> Unit,
    onUpdateCardioSet: (Int?, Double?, Float?, Float?, Int?, Int?, Int?, Int?, Boolean) -> Unit
) {
    val isRunning = timerState?.isRunning == true
    val elapsedSecs = timerState?.currentElapsedSecs(tickEpochMs) ?: (set.durationSeconds ?: 0)
    val distLabel = distanceShortLabel(distanceUnit)

    var distanceText by remember(set.id) {
        mutableStateOf(
            set.distanceMeters?.takeIf { it > 0.0 }?.let {
                formatWeight(metersToDisplayDistance(it, distanceUnit))
            }.orEmpty()
        )
    }
    var rpeText by remember(set.id) {
        mutableStateOf(set.rpe?.let { formatWeight(it.toDouble()) }.orEmpty())
    }
    var extraMetricText by remember(set.id, exercise.trackingType) {
        val initial = when (exercise.trackingType) {
            TrackingType.CARDIO_RUN -> set.inclinePct?.let { formatWeight(it.toDouble()) }
            TrackingType.CARDIO_CYCLE, TrackingType.CARDIO_ROW -> set.avgWatts?.toString()
            TrackingType.CARDIO_SWIM -> set.laps?.toString()
            TrackingType.CARDIO_STAIRS -> set.floors?.toString()
            TrackingType.CARDIO_HIIT -> set.rounds?.toString()
            else -> null
        }
        mutableStateOf(initial.orEmpty())
    }

    val extraLabel = when (exercise.trackingType) {
        TrackingType.CARDIO_RUN -> "Incline %"
        TrackingType.CARDIO_CYCLE, TrackingType.CARDIO_ROW -> "Avg Watts"
        TrackingType.CARDIO_SWIM -> "Laps"
        TrackingType.CARDIO_STAIRS -> "Floors"
        TrackingType.CARDIO_HIIT -> "Rounds"
        else -> "HR (bpm)"
    }

    fun emitUpdate(completedOverride: Boolean = set.isCompleted) {
        val distMeters = distanceText.toDoubleOrNull()?.let { displayDistanceToMeters(it, distanceUnit) }
        val rpeVal = rpeText.toFloatOrNull()?.coerceIn(1f, 10f)
        val extraDouble = extraMetricText.toDoubleOrNull()
        val extraInt = extraMetricText.toIntOrNull()
        onUpdateCardioSet(
            elapsedSecs.takeIf { it > 0 } ?: set.durationSeconds,
            distMeters,
            rpeVal,
            if (exercise.trackingType == TrackingType.CARDIO_RUN) extraDouble?.toFloat() else set.inclinePct,
            if (exercise.trackingType == TrackingType.CARDIO_CYCLE || exercise.trackingType == TrackingType.CARDIO_ROW) extraInt else set.avgWatts,
            if (exercise.trackingType == TrackingType.CARDIO_SWIM) extraInt else set.laps,
            if (exercise.trackingType == TrackingType.CARDIO_STAIRS) extraInt else set.floors,
            if (exercise.trackingType == TrackingType.CARDIO_HIIT) extraInt else set.rounds,
            completedOverride
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (set.isCompleted) CompletedLimeBg else RowexSurface,
        border = BorderStroke(1.dp, if (set.isCompleted) RowexAccent else RowexBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = exercise.trackingType.displayName.uppercase(),
                        color = RowexMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatDurationTimer(elapsedSecs),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (previousSet != null) {
                        val prevDur = previousSet.durationSeconds?.let(::formatDurationTimer)
                        val prevDist = previousSet.distanceMeters?.takeIf { it > 0.0 }?.let {
                            "${formatWeight(metersToDisplayDistance(it, distanceUnit))} $distLabel"
                        }
                        val prevLine = listOfNotNull(prevDur, prevDist).joinToString(" · ")
                        if (prevLine.isNotEmpty()) {
                            Text(
                                text = "Previous: $prevLine",
                                color = RowexMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) Color(0xFFFF3B30) else RowexAccent,
                            contentColor = if (isRunning) Color.White else RowexOnAccent
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(if (isRunning) "Pause" else if (elapsedSecs > 0) "Resume" else "Start", fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { emitUpdate(completedOverride = !set.isCompleted) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (set.isCompleted) CompletedLimeBadge else RowexBorder),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Complete cardio set",
                                tint = if (set.isCompleted) RowexOnAccent else RowexMuted
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (exercise.trackingType != TrackingType.CARDIO_HIIT && exercise.trackingType != TrackingType.CARDIO_STAIRS) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        SetHeader("DIST ($distLabel)", Modifier.fillMaxWidth())
                        Spacer(Modifier.height(4.dp))
                        SetValueField(
                            value = distanceText,
                            hint = "0.0",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = {
                                distanceText = it
                                emitUpdate()
                            }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    SetHeader(extraLabel.uppercase(), Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    SetValueField(
                        value = extraMetricText,
                        hint = "—",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardType = if (exercise.trackingType == TrackingType.CARDIO_RUN) KeyboardType.Decimal else KeyboardType.Number,
                        onValueChange = {
                            extraMetricText = it
                            emitUpdate()
                        }
                    )
                }

                Column(modifier = Modifier.weight(0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
                    SetHeader("RPE", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    SetValueField(
                        value = rpeText,
                        hint = "—",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = {
                            rpeText = it
                            emitUpdate()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationSetRow(
    set: WorkoutSet,
    previousSet: WorkoutSet?,
    showRpe: Boolean,
    onToggle: (Int?, Float?) -> Unit,
    onUpdateValues: (Int?, SetType, Float?) -> Unit
) {
    var secText by remember(set.id) {
        mutableStateOf(set.durationSeconds?.toString().orEmpty())
    }
    var rpeText by remember(set.id) {
        mutableStateOf(set.rpe?.let { formatWeight(it.toDouble()) }.orEmpty())
    }
    var currentSetType by remember(set.id) { mutableStateOf(set.setType) }

    val rowColor by animateColorAsState(
        targetValue = if (set.isCompleted) CompletedLimeBg else Color.Transparent,
        animationSpec = tween(220),
        label = "completedDurationSetColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowColor)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SetTypeBadge(
            setNumber = set.setNumber,
            setType = currentSetType,
            onCycle = { next ->
                currentSetType = next
                onUpdateValues(secText.toIntOrNull(), currentSetType, rpeText.toFloatOrNull())
            }
        )

        val prevText = previousSet?.durationSeconds?.let { "${it}s" } ?: "—"
        Box(
            modifier = Modifier
                .weight(1.1f)
                .height(48.dp)
                .clickable {
                    if (previousSet?.durationSeconds != null) {
                        secText = previousSet.durationSeconds.toString()
                        onUpdateValues(secText.toIntOrNull(), currentSetType, rpeText.toFloatOrNull())
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = prevText,
                fontSize = 13.sp,
                color = RowexMuted,
                textAlign = TextAlign.Center,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }

        SetValueField(
            value = secText,
            hint = "0",
            modifier = Modifier.weight(1.2f),
            keyboardType = KeyboardType.Number,
            onValueChange = {
                secText = it
                onUpdateValues(it.toIntOrNull(), currentSetType, rpeText.toFloatOrNull())
            }
        )

        if (showRpe) {
            SetValueField(
                value = rpeText,
                hint = "—",
                modifier = Modifier.weight(0.75f),
                keyboardType = KeyboardType.Decimal,
                onValueChange = {
                    rpeText = it
                    onUpdateValues(secText.toIntOrNull(), currentSetType, it.toFloatOrNull())
                }
            )
        }

        IconButton(
            onClick = { onToggle(secText.toIntOrNull(), rpeText.toFloatOrNull()) },
            modifier = Modifier.size(48.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (set.isCompleted) CompletedLimeBadge else RowexBorder),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Complete set",
                    tint = if (set.isCompleted) RowexOnAccent else RowexMuted
                )
            }
        }
    }
}

@Composable
private fun SetTypeBadge(
    setNumber: Int,
    setType: SetType,
    onCycle: (SetType) -> Unit
) {
    val setTypeBg = when (setType) {
        SetType.WARMUP -> Color(0xFFD97706)
        SetType.DROP -> Color(0xFF9333EA)
        SetType.FAILURE -> Color(0xFFFF3B30)
        else -> RowexBorder
    }
    val setTypeLabel = when (setType) {
        SetType.WARMUP -> "W"
        SetType.DROP -> "D"
        SetType.FAILURE -> "F"
        else -> "$setNumber"
    }

    Box(
        modifier = Modifier
            .width(42.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(setTypeBg)
            .clickable {
                val next = when (setType) {
                    SetType.WORKING -> SetType.WARMUP
                    SetType.WARMUP -> SetType.DROP
                    SetType.DROP -> SetType.FAILURE
                    SetType.FAILURE -> SetType.WORKING
                }
                onCycle(next)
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
}

@Composable
private fun SetHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = RowexMuted,
        modifier = modifier,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

@Composable
private fun ActiveSetRow(
    set: WorkoutSet,
    previousSet: WorkoutSet?,
    weightUnit: String,
    isWeightedDistance: Boolean,
    showRpe: Boolean,
    onToggle: (Double?, Int?, Float?) -> Unit,
    onUpdateValues: (Double?, Int?, SetType, Double?, Float?) -> Unit
) {
    var weightText by remember(set.id, weightUnit) {
        mutableStateOf(
            set.weightKg?.let { formatWeight(kgToDisplayWeight(it, weightUnit)) }.orEmpty()
        )
    }
    var secondText by remember(set.id, isWeightedDistance) {
        mutableStateOf(
            if (isWeightedDistance) set.distanceMeters?.toInt()?.toString().orEmpty()
            else set.reps?.toString().orEmpty()
        )
    }
    var rpeText by remember(set.id) {
        mutableStateOf(set.rpe?.let { formatWeight(it.toDouble()) }.orEmpty())
    }
    var currentSetType by remember(set.id) {
        mutableStateOf(set.setType)
    }

    val rowColor by animateColorAsState(
        targetValue = if (set.isCompleted) CompletedLimeBg else Color.Transparent,
        animationSpec = tween(220),
        label = "completedSetColor"
    )

    fun parseWeightKg(): Double? = weightText.toDoubleOrNull()?.let { displayWeightToKg(it, weightUnit) }
    fun parseReps(): Int? = if (isWeightedDistance) 1 else secondText.toIntOrNull()
    fun parseDistMeters(): Double? = if (isWeightedDistance) secondText.toDoubleOrNull() else set.distanceMeters
    fun parseRpe(): Float? = rpeText.toFloatOrNull()?.coerceIn(1f, 10f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowColor)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SetTypeBadge(
            setNumber = set.setNumber,
            setType = currentSetType,
            onCycle = { next ->
                currentSetType = next
                onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
            }
        )

        val prevText = if (previousSet != null) {
            if (isWeightedDistance) {
                val pw = previousSet.weightKg?.let { formatWeight(kgToDisplayWeight(it, weightUnit)) }
                val pd = previousSet.distanceMeters?.toInt()
                if (pw != null && pd != null) "$pw × ${pd}m" else "—"
            } else if (previousSet.weightKg != null && previousSet.reps != null) {
                "${formatWeight(kgToDisplayWeight(previousSet.weightKg, weightUnit))} × ${previousSet.reps}"
            } else "—"
        } else "—"

        Box(
            modifier = Modifier
                .weight(1.1f)
                .height(48.dp)
                .clickable {
                    if (previousSet != null) {
                        if (previousSet.weightKg != null) {
                            weightText = formatWeight(kgToDisplayWeight(previousSet.weightKg, weightUnit))
                        }
                        if (isWeightedDistance && previousSet.distanceMeters != null) {
                            secondText = previousSet.distanceMeters.toInt().toString()
                        } else if (previousSet.reps != null) {
                            secondText = previousSet.reps.toString()
                        }
                        onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = prevText,
                fontSize = 13.sp,
                color = RowexMuted,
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
                onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
            }
        )

        SetValueField(
            value = secondText,
            hint = "0",
            modifier = Modifier.weight(1f),
            keyboardType = KeyboardType.Number,
            onValueChange = {
                secondText = it
                onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
            }
        )

        if (showRpe) {
            SetValueField(
                value = rpeText,
                hint = "—",
                modifier = Modifier.weight(0.75f),
                keyboardType = KeyboardType.Decimal,
                onValueChange = {
                    rpeText = it
                    onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
                }
            )
        }

        IconButton(
            onClick = {
                onUpdateValues(parseWeightKg(), parseReps(), currentSetType, parseDistMeters(), parseRpe())
                onToggle(parseWeightKg(), parseReps(), parseRpe())
            },
            modifier = Modifier.size(48.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (set.isCompleted) CompletedLimeBadge else RowexBorder),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Complete set",
                    tint = if (set.isCompleted) RowexOnAccent else RowexMuted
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
        shape = RoundedCornerShape(14.dp),
        color = RowexSurface,
        border = BorderStroke(1.dp, RowexBorder)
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
                cursorBrush = SolidColor(RowexAccent),
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = hint,
                                style = TextStyle(
                                    color = Color(0x66FFFFFF),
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
    weightUnit: String,
    distanceUnit: String,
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
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                title = { Text("Save Workout", textAlign = TextAlign.Center, color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111111))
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
                        label = { Text("Workout Name", color = RowexMuted) },
                        placeholder = { Text("e.g. Chest & Shoulders", color = Color(0x66FFFFFF)) },
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = RowexSurface,
                            unfocusedContainerColor = RowexSurface,
                            focusedBorderColor = RowexAccent,
                            unfocusedBorderColor = RowexBorder
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Session Notes", color = RowexMuted) },
                        placeholder = { Text("How did your workout go?", color = Color(0x66FFFFFF)) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = RowexSurface,
                            unfocusedContainerColor = RowexSurface,
                            focusedBorderColor = RowexAccent,
                            unfocusedBorderColor = RowexBorder,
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
                        SaveMetric("Volume", "${formatWeight(kgToDisplayWeight(volumeKg, weightUnit))} $weightUnit")
                        SaveMetric("Sets", "$completedSets")
                    }
                }

                item { HorizontalDivider(color = RowexBorder) }
                item { SaveDetailRow(Icons.Default.CalendarToday, "Started Date", dateLabel) }
                item { HorizontalDivider(color = RowexBorder) }
                item { SaveDetailRow(Icons.Default.FitnessCenter, "Exercises Completed", "${session.exercises.size}") }
                item { HorizontalDivider(color = RowexBorder) }

                if (session.exercises.isNotEmpty()) {
                    item {
                        Text("Exercise Summary", color = RowexMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    items(session.exercises) { ex ->
                        val isCardioOrDur = ex.trackingType.name.startsWith("CARDIO") || ex.trackingType == TrackingType.DURATION
                        val done = ex.sets.count { it.isCompleted }
                        val firstCardioSet = ex.sets.firstOrNull()
                        val summaryLabel = if (isCardioOrDur && firstCardioSet != null) {
                            val dur = firstCardioSet.durationSeconds?.let(::formatDurationTimer)
                            val dist = firstCardioSet.distanceMeters?.takeIf { it > 0.0 }?.let {
                                "${formatWeight(metersToDisplayDistance(it, distanceUnit))} ${distanceShortLabel(distanceUnit)}"
                            }
                            listOfNotNull(dur, dist).joinToString(" · ").ifEmpty { "$done sets" }
                        } else {
                            val best = ex.sets.filter { it.isCompleted && it.weightKg != null && it.reps != null && it.reps > 0 }
                                .maxByOrNull { (it.weightKg ?: 0.0) * (it.reps ?: 0) }
                            if (best != null) "Best: ${formatWeight(kgToDisplayWeight(best.weightKg!!, weightUnit))} $weightUnit × ${best.reps}" else "$done sets"
                        }
                        GlassCard(
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.exerciseName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                Text(
                                    text = summaryLabel,
                                    color = RowexAccent,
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
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .height(54.dp),
                enabled = title.isNotBlank()
            ) {
                Text("Save Workout", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = RowexOnAccent)
            }
        }
    }
}

@Composable
private fun SaveMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = RowexMuted)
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
        Icon(icon, contentDescription = null, tint = RowexAccent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.weight(1f))
        Text(value, color = RowexMuted)
    }
}

@Composable
private fun WorkoutCompleteScreen(
    session: WorkoutSession,
    nowMs: Long,
    volumeKg: Double,
    completedSets: Int,
    weightUnit: String,
    onDone: () -> Unit
) {
    val duration = formatElapsedTimer(session.startTimeEpochMs, session.endTimeEpochMs ?: nowMs)
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color(0xFF111111),
            bottomBar = {
                Button(
                    onClick = onDone,
                    colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(56.dp)
                ) {
                    Text("Done", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RowexOnAccent)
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
                    color = RowexMuted,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(Modifier.height(28.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(28.dp),
                    color = RowexSurface,
                    border = BorderStroke(1.dp, RowexBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(session.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(30.dp))
                        SummaryMetric(duration, "Duration")
                        SummaryMetric("${formatWeight(kgToDisplayWeight(volumeKg, weightUnit))} $weightUnit", "Volume")
                        SummaryMetric("$completedSets", "Sets")
                        Spacer(Modifier.height(38.dp))
                        Text("ROWEX", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = RowexAccent)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    "${session.exercises.size} exercises · $completedSets sets completed",
                    color = RowexMuted
                )
            }
        }

        CelebratoryConfettiOverlay(
            sessionId = session.id,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SummaryMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = RowexMuted)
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
        containerColor = RowexSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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

            Spacer(Modifier.height(24.dp))

            val displaySecs = if (isRunning) remainingSeconds else selectedDuration
            Text(
                text = String.format(Locale.US, "%02d:%02d", displaySecs / 60, displaySecs % 60),
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold,
                color = RowexAccent
            )

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 60, 90, 120, 180).forEach { dur ->
                    val isSelected = selectedDuration == dur
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) RowexAccent else RowexBorder)
                            .border(1.dp, if (isSelected) RowexAccent else RowexBorder, RoundedCornerShape(50))
                            .clickable { onDurationSelected(dur) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (dur < 60) "${dur}s" else "${dur / 60}m",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) RowexOnAccent else Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!isRunning) {
                    Button(
                        onClick = onStart,
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Start Timer", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onToggle,
                        colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Pause", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockSheet(
    swElapsedMs: Long,
    swRunning: Boolean,
    timerRemainingSecs: Int,
    timerRunning: Boolean,
    timerTargetSecs: Int,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSetTimerTarget: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RowexSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(RowexBorder)
                    .border(1.dp, RowexBorder, RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(if (selectedTab == 0) RowexAccent else Color.Transparent)
                        .clickable { selectedTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Stopwatch", color = if (selectedTab == 0) RowexOnAccent else Color.White, fontWeight = FontWeight.SemiBold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(if (selectedTab == 1) RowexAccent else Color.Transparent)
                        .clickable { selectedTab = 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Timer", color = if (selectedTab == 1) RowexOnAccent else Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(32.dp))

            if (selectedTab == 0) {
                val mins = (swElapsedMs / 60000)
                val secs = (swElapsedMs % 60000) / 1000
                val millis = (swElapsedMs % 1000) / 10

                Text(
                    text = String.format(Locale.US, "%02d:%02d.%02d", mins, secs, millis),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(36.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onToggleStopwatch,
                        colors = ButtonDefaults.buttonColors(containerColor = if (swRunning) Color(0xFFFF3B30) else RowexAccent, contentColor = if (swRunning) Color.White else RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(if (swRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onResetStopwatch,
                        colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    text = String.format(Locale.US, "%02d:%02d", timerRemainingSecs / 60, timerRemainingSecs % 60),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = RowexAccent
                )

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 120, 300, 600).forEach { target ->
                        val isSelected = timerTargetSecs == target
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) RowexAccent else RowexBorder)
                                .border(1.dp, if (isSelected) RowexAccent else RowexBorder, RoundedCornerShape(50))
                                .clickable { onSetTimerTarget(target) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (target < 60) "${target}s" else "${target / 60}m",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) RowexOnAccent else Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(36.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = if (timerRunning) Color(0xFFFF3B30) else RowexAccent, contentColor = if (timerRunning) Color.White else RowexOnAccent),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(if (timerRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onResetTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = RowexBorder),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
            RowexAccent,       // Lime Accent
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
