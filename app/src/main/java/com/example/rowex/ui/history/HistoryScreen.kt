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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.foundation.border
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.domain.model.WorkoutSession
import com.example.rowex.R
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexCard
import com.example.rowex.ui.components.RowexConfirmDialog
import com.example.rowex.ui.components.RowexEmptyState
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.RowexMetricTile
import com.example.rowex.ui.components.formatDurationShort
import com.example.rowex.ui.components.formatVolumeCompact
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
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
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d, yyyy · HH:mm", Locale.getDefault()) }

    var selectedSession by remember { mutableStateOf<WorkoutSession?>(null) }
    var sessionToDelete by remember { mutableStateOf<WorkoutSession?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var historyRangeDays by remember { mutableIntStateOf(0) }
    val historyCutoff = remember(historyRangeDays) {
        if (historyRangeDays == 0) null
        else System.currentTimeMillis() - historyRangeDays * 24L * 60L * 60L * 1000L
    }
    val filteredSessions = remember(state.completedSessions, searchQuery, historyCutoff) {
        filterHistorySessions(state.completedSessions, searchQuery, historyCutoff)
    }

    val totalCompletedSets = remember(state.completedSessions) {
        state.completedSessions.sumOf { s ->
            s.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
        }
    }
    val totalVolumeKg = remember(state.completedSessions) {
        state.completedSessions.sumOf { sessionVolumeKg(it) }
    }

    Scaffold(
        containerColor = Color(0xFF111111),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF111111)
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
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (state.completedSessions.isNotEmpty()) {
                            Text(
                                text = "${state.completedSessions.size} completed ${if (state.completedSessions.size == 1) "session" else "sessions"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RowexMuted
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
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(stringResource(R.string.history_search_hint)) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0, 30, 90).forEach { days ->
                                FilterChip(
                                    selected = historyRangeDays == days,
                                    onClick = { historyRangeDays = days },
                                    label = {
                                        Text(
                                            when (days) {
                                                0 -> stringResource(R.string.history_range_all)
                                                else -> stringResource(R.string.history_range_days, days)
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Completed Sets Tile: Secondary Pink #F5D5FF
                            ColoredMetricTile(
                                label = "Completed Sets",
                                value = "$totalCompletedSets",
                                icon = Icons.Default.CheckCircle,
                                containerColor = Color(0xFFFFFFFF), // Secondary Pink #F5D5FF
                                contentColor = Color(0xFF111111),
                                modifier = Modifier.weight(1f)
                            )
                            val totalVolDisplay = com.example.rowex.ui.utils.kgToDisplayWeight(totalVolumeKg, state.userProfile.weightUnit)
                            // Total Volume Tile: Apricot #FFC699
                            ColoredMetricTile(
                                label = "Total Volume",
                                value = formatVolumeCompact(totalVolDisplay),
                                unit = state.userProfile.weightUnit,
                                icon = Icons.Default.Bolt,
                                containerColor = Color(0xFFFFC699), // Apricot #FFC699
                                contentColor = Color(0xFF111111),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (filteredSessions.isEmpty()) {
                        item {
                            RowexEmptyState(
                                icon = Icons.Default.Search,
                                title = stringResource(R.string.history_no_matches),
                                subtitle = stringResource(R.string.history_no_matches_hint)
                            )
                        }
                    } else {
                        items(filteredSessions, key = { it.id }) { session ->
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
    }

    selectedSession?.let { session ->
        HistoryDetailSheet(
            session = session,
            formattedDate = dateFormat.format(Date(session.startTimeEpochMs)),
            onDismiss = { selectedSession = null },
            onRequestDelete = {
                sessionToDelete = session
                selectedSession = null
            }
        )
    }

    sessionToDelete?.let { session ->
        RowexConfirmDialog(
            title = "Delete History Entry?",
            message = "Remove \"${session.name}\" recorded on ${dateFormat.format(Date(session.startTimeEpochMs))}? This cannot be undone.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteSession(session.id)
                sessionToDelete = null
            },
            onDismiss = { sessionToDelete = null }
        )
    }
}

@Composable
private fun ColoredMetricTile(
    label: String,
    value: String,
    unit: String? = null,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        modifier = modifier.height(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor.copy(alpha = 0.75f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    modifier = Modifier.alignByBaseline()
                )
                if (unit != null) {
                    Text(
                        text = unit,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor.copy(alpha = 0.75f),
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
        }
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

    GlassCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = RowexMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RowexBadge(
                text = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs),
                containerColor = RowexBorder
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = RowexBorder)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text(
                        text = "EXERCISES",
                        style = MaterialTheme.typography.labelSmall,
                        color = RowexMuted
                    )
                    Text(
                        text = "${session.exercises.size}",
                        style = RowexNumericTextStyles.InlineValue,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = "SETS",
                        style = MaterialTheme.typography.labelSmall,
                        color = RowexMuted
                    )
                    Text(
                        text = "$completedSets",
                        style = RowexNumericTextStyles.InlineValue,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = "VOLUME",
                        style = MaterialTheme.typography.labelSmall,
                        color = RowexMuted
                    )
                    Text(
                        text = "${formatWeight(volumeKg)} kg",
                        style = RowexNumericTextStyles.InlineValue,
                        color = RowexAccent
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = RowexMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDetailSheet(
    session: WorkoutSession,
    formattedDate: String,
    onDismiss: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val completedSets = remember(session) {
        session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    val volumeKg = remember(session) { sessionVolumeKg(session) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GlassTokens.Overlay.containerColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = RowexMuted
                    )
                }
                IconButton(onClick = onRequestDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Session",
                        tint = Color(0xFFFF3B30)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RowexMetricTile(
                    label = "Duration",
                    value = formatDurationShort(session.startTimeEpochMs, session.endTimeEpochMs),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                RowexMetricTile(
                    label = "Sets Done",
                    value = "$completedSets",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                RowexMetricTile(
                    label = "Volume",
                    value = "${formatWeight(volumeKg)} kg",
                    accentColor = RowexAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = RowexBorder)

            Text(
                text = "Recorded Exercises",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(session.exercises) { ex ->
                    GlassCard(
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = ex.exerciseName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RowexAccent
                            )
                            ex.sets.filter { it.isCompleted }.forEach { set ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Set ${set.setNumber} (${set.setType.name.lowercase().replaceFirstChar { it.uppercase() }})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RowexMuted
                                    )
                                    Text(
                                        text = "${set.weightKg?.let(::formatWeight) ?: 0} kg × ${set.reps ?: 0}",
                                        style = RowexNumericTextStyles.InlineValue,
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

private fun sessionVolumeKg(session: WorkoutSession): Double {
    return session.exercises.sumOf { exercise ->
        val mult = exercise.volumeMultiplier.coerceAtLeast(1)
        exercise.sets.filter { it.isCompleted }.sumOf { set ->
            (set.weightKg ?: 0.0) * (set.reps ?: 0) * mult
        }
    }
}
