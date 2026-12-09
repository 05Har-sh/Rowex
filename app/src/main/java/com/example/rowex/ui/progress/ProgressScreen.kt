package com.example.rowex.ui.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.ui.components.*
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val spacing = RowexThemeTokens.spacing
    val peakEst1Rm = remember(state.exerciseSummaries) {
        state.exerciseSummaries.maxOfOrNull { it.maxEstimated1Rm } ?: 0.0
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "Progress & Analytics",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Strength estimates & training load",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                RowexLoadingState(
                    modifier = Modifier.padding(padding),
                    message = "Calculating training analytics…"
                )
            }

            state.totalWorkoutsCompleted == 0 && state.exerciseSummaries.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    RowexEmptyState(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        title = "Complete workouts to see progress",
                        subtitle = "Log completed weighted sets to track volume load, personal records, and estimated 1RM trends."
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
                    verticalArrangement = Arrangement.spacedBy(spacing.lg)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                RowexMetricTile(
                                    label = "Workouts",
                                    value = "${state.totalWorkoutsCompleted}",
                                    unit = "done",
                                    icon = Icons.Default.CheckCircle,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                RowexMetricTile(
                                    label = "Volume Load",
                                    value = formatVolumeCompact(state.totalVolumeLiftedKg),
                                    unit = "kg",
                                    icon = Icons.Default.Bolt,
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                RowexMetricTile(
                                    label = "Tracked Lifts",
                                    value = "${state.exerciseSummaries.size}",
                                    icon = Icons.Default.FitnessCenter,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                RowexMetricTile(
                                    label = "Peak Est. 1RM",
                                    value = "${peakEst1Rm.roundToInt()}",
                                    unit = "kg",
                                    icon = Icons.Default.EmojiEvents,
                                    accentColor = RowexThemeTokens.colors.prAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (state.exerciseSummaries.any { it.maxEstimated1Rm > 0.0 || it.maxWeightKg > 0.0 }) {
                        item {
                            ExerciseStrengthChart(summaries = state.exerciseSummaries)
                        }
                    }

                    item {
                        RowexSectionHeader(
                            title = "Personal Records & Epley 1RM",
                            subtitle = "Estimated 1RM = Weight × (1 + Reps / 30)"
                        )
                    }

                    if (state.exerciseSummaries.isEmpty()) {
                        item {
                            RowexCard {
                                RowexEmptyState(
                                    icon = Icons.Default.EmojiEvents,
                                    title = "No weighted sets recorded yet",
                                    subtitle = "Complete sets with weight and repetitions to generate exercise records."
                                )
                            }
                        }
                    } else {
                        items(state.exerciseSummaries, key = { it.exerciseName }) { summary ->
                            ExerciseRecordCard(summary = summary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseRecordCard(summary: ExerciseProgressSummary) {
    val ratio = if (summary.maxEstimated1Rm > 0.0) {
        (summary.maxWeightKg / summary.maxEstimated1Rm).toFloat().coerceIn(0f, 1f)
    } else 0f

    RowexCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.exerciseName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            RowexBadge(
                text = "Est. 1RM ${summary.maxEstimated1Rm.roundToInt()} kg",
                containerColor = RowexThemeTokens.colors.prContainer,
                contentColor = RowexThemeTokens.colors.onPrContainer
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Max Weight",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${formatWeight(summary.maxWeightKg)} kg",
                    style = RowexNumericTextStyles.InlineValue,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Completed Sets",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${summary.totalSetsCompleted}",
                    style = RowexNumericTextStyles.InlineValue,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (ratio > 0f) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
