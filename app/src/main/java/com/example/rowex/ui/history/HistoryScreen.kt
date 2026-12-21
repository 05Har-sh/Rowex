package com.example.rowex.ui.history

import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexEmptyState
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexMetricTile
import com.example.rowex.ui.components.formatDurationShort
import com.example.rowex.ui.components.formatVolumeCompact
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateBack: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val spacing = RowexThemeTokens.spacing
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d, yyyy · HH:mm", Locale.getDefault()) }

    var selectedSession by remember { mutableStateOf<WorkoutSession?>(null) }
    var sessionToDelete by remember { mutableStateOf<WorkoutSession?>(null) }

    val totalCompletedSets = remember(state.completedSessions) {
        state.completedSessions.sumOf { s ->
            s.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
        }
    }
    val totalVolumeKg = remember(state.completedSessions) {
        state.completedSessions.sumOf { sessionVolumeKg(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Workout History",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.completedSessions.isNotEmpty()) {
                            Text(
                                text = "${state.completedSessions.size} completed ${if (state.completedSessions.size == 1) "session" else "sessions"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                RowexLoadingState(
                    modifier = Modifier.padding(padding),
                    message = "Loading workout history…"
                )
            }

            state.completedSessions.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    RowexEmptyState(
                        icon = Icons.Default.History,
                        title = "No completed workouts yet",
                        subtitle = "Finish a workout session to preserve your training logs and volume history."
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(
                        start = spacing.lg,
                        end = spacing.lg,
                        top = spacing.sm,
                        bottom = spacing.xl
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            RowexMetricTile(
                                label = "Completed Sets",
                                value = "$totalCompletedSets",
                                icon = Icons.Default.CheckCircle,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            RowexMetricTile(
                                label = "Total Volume",
                                value = formatVolumeCompact(totalVolumeKg),
                                unit = "kg",
                                icon = Icons.Default.Bolt,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    items(state.completedSessions, key = { it.id }) { session ->
                        HistorySessionCard(
                            session = session,
                            formattedDate = dateFormat.format(Date(session.startTimeEpochMs)),
                            onClick = { selectedSession = session }
                        )
                    }
                }
            }
        }
    }

    selectedSession?.let { session ->
        ModalBottomSheet(
            onDismissRequest = { selectedSession = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            SessionDetailSheet(
                session = session,
                formattedDate = dateFormat.format(Date(session.startTimeEpochMs)),
                onDismiss = { selectedSession = null },
                onRequestDelete = { sessionToDelete = session }
            )
        }
    }

    sessionToDelete?.let { target ->
        RowexConfirmDialog(
            title = "Delete Workout Session?",
            message = "Delete \"${target.name}\"? This will remove the recorded sets and update your statistics.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                viewModel.deleteSession(target.id)
                if (selectedSession?.id == target.id) {
                    selectedSession = null
                }
                sessionToDelete = null
            },
            onDismiss = { sessionToDelete = null }
        )
    }
}

@Composable
private fun HistorySessionCard(
    session: WorkoutSession,
    formattedDate: String,
    onClick: () -> Unit
) {
    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    val volumeKg = remember(session) { sessionVolumeKg(session) }

    RowexCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View Details",
                tint = Color(0xFF8E8E93),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RowexBadge(
                text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
            RowexBadge(text = "$completedSets completed sets")
            if (volumeKg > 0.0) {
                RowexBadge(
                    text = "${formatVolumeCompact(volumeKg)} kg vol",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (session.exercises.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = RowexThemeTokens.colors.subtleDivider)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                session.exercises.take(4).forEach { ex ->
                    val done = ex.sets.count { it.isCompleted }
                    val bestSet = ex.sets.filter { it.isCompleted && it.weightKg != null && it.reps != null && it.reps > 0 }
                        .maxByOrNull { (it.weightKg ?: 0.0) * (it.reps ?: 0) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = ex.exerciseName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (bestSet != null) {
                                "Best: ${formatWeight(bestSet.weightKg!!)} kg × ${bestSet.reps}"
                            } else {
                                "$done sets"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (session.exercises.size > 4) {
                    Text(
                        text = "+ ${session.exercises.size - 4} more exercises · Tap for details",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionDetailSheet(
    session: WorkoutSession,
    formattedDate: String,
    onDismiss: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val volumeKg = remember(session) { sessionVolumeKg(session) }
    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RowexBadge(
                    text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
                RowexBadge(text = "$completedSets completed sets")
                if (volumeKg > 0.0) {
                    RowexBadge(
                        text = "${formatVolumeCompact(volumeKg)} kg vol",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        if (session.notes.isNotBlank()) {
            item {
                RowexCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)) {
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = session.notes,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        items(session.exercises, key = { it.id }) { exercise ->
            RowexCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exercise.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    RowexBadge(text = exercise.primaryMuscleGroup.displayName)
                }
                Spacer(modifier = Modifier.height(10.dp))
                exercise.sets.forEach { set ->
                    val w = set.weightKg?.let { "${formatWeight(it)} kg" } ?: "—"
                    val r = set.reps?.let { "$it reps" } ?: "—"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (set.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = Color(0xFF34C759),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Set ${set.setNumber}",
                                style = RowexNumericTextStyles.InlineValue,
                                color = if (set.isCompleted) MaterialTheme.colorScheme.onSurface else Color(0xFF636366)
                            )
                            if (set.setType.name != "WORKING") {
                                RowexBadge(text = set.setType.displayName)
                            }
                            if (!set.isCompleted) {
                                RowexBadge(
                                    text = "Skipped",
                                    containerColor = Color(0xFF2C2C2E),
                                    contentColor = Color(0xFF8E8E93)
                                )
                            }
                        }
                        Text(
                            text = "$w × $r",
                            style = RowexNumericTextStyles.InlineValue,
                            color = if (set.isCompleted) MaterialTheme.colorScheme.onSurface else Color(0xFF636366)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRequestDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFFF3B30))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Workout Log", color = Color(0xFFFF3B30), fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun sessionVolumeKg(session: WorkoutSession): Double {
    return session.exercises.sumOf { ex ->
        ex.sets.sumOf { set ->
            if (set.isCompleted && set.weightKg != null && set.reps != null && set.reps > 0) {
                set.weightKg * set.reps
            } else 0.0
        }
    }
}
