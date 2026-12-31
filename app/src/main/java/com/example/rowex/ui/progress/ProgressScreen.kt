package com.example.rowex.ui.progress

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.border
import com.example.rowex.ui.theme.GlassTokens
import com.example.rowex.ui.theme.glassHighlight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.ui.components.GlassCard
import com.example.rowex.ui.components.RowexBadge
import com.example.rowex.ui.components.RowexEmptyState
import com.example.rowex.ui.components.RowexLoadingState
import com.example.rowex.ui.components.StripedActivityChart
import com.example.rowex.ui.components.formatVolumeCompact
import com.example.rowex.ui.components.formatWeight
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.utils.kgToDisplayWeight
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    onNavigateBack: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    var showFormulaDialog by remember { mutableStateOf(false) }

    val peakEst1Rm = remember(state.exerciseSummaries) {
        state.exerciseSummaries.maxOfOrNull { it.maxEstimated1Rm } ?: 0.0
    }

    val maxSingleLiftKg = remember(state.exerciseSummaries) {
        state.exerciseSummaries.maxOfOrNull { it.maxWeightKg } ?: 0.0
    }

    val estimatedKcalBurned = remember(state.totalVolumeLiftedKg, state.totalWorkoutsCompleted) {
        if (state.totalWorkoutsCompleted == 0) 0
        else (state.totalVolumeLiftedKg * 0.045).roundToInt().coerceAtLeast(state.totalWorkoutsCompleted * 140)
    }

    val muscleTimeline = remember(state.exerciseSummaries) {
        if (state.exerciseSummaries.isEmpty()) {
            listOf(
                "Full Body" to "Strength & Hypertrophy",
                "Upper Body" to "Hypertrophy",
                "Lower Body" to "Strength",
                "Core & Stability" to "Conditioning"
            )
        } else {
            state.exerciseSummaries.take(4).map { summary ->
                val category = when {
                    summary.exerciseName.contains("Bench", ignoreCase = true) || summary.exerciseName.contains("Chest", ignoreCase = true) || summary.exerciseName.contains("Push", ignoreCase = true) -> "Chest & Triceps"
                    summary.exerciseName.contains("Squat", ignoreCase = true) || summary.exerciseName.contains("Leg", ignoreCase = true) || summary.exerciseName.contains("Lunge", ignoreCase = true) -> "Quads & Glutes"
                    summary.exerciseName.contains("Deadlift", ignoreCase = true) || summary.exerciseName.contains("Row", ignoreCase = true) || summary.exerciseName.contains("Pull", ignoreCase = true) -> "Back & Posterior"
                    summary.exerciseName.contains("Press", ignoreCase = true) || summary.exerciseName.contains("Shoulder", ignoreCase = true) -> "Shoulders & Arms"
                    else -> "Muscle Building"
                }
                summary.exerciseName to category
            }
        }
    }

    val chartValues = remember(state.dailyActivity) {
        state.dailyActivity.map { it.completedSetCount.toFloat() }
    }
    val chartLabels = remember(state.dailyActivity) {
        state.dailyActivity.map { it.label }
    }

    var selectedBarIndex by remember { mutableIntStateOf(6) }
    val selectedActivity = state.dailyActivity.getOrNull(selectedBarIndex)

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
                            text = "Statistics",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Strength estimates & training load",
                            style = MaterialTheme.typography.bodySmall,
                            color = RowexMuted
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showFormulaDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = Color.White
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
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top 2-Column Summary Cards (Soft Pink & Soft Mint) + Muscle Group Timeline
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Soft Pink Card: Calories Burned
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color(0xFFF9CFFB),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFF111111),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text("Est. Calories", color = Color(0xFF111111).copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.height(2.dp))
                                            Text("$estimatedKcalBurned kcal", color = Color(0xFF111111), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Soft Mint Card: Max Single Lift
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color(0xFFCFFDEB),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            Icons.Default.Speed,
                                            contentDescription = null,
                                            tint = Color(0xFF111111),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text("Max Lift Weight", color = Color(0xFF111111).copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                "${formatWeight(kgToDisplayWeight(maxSingleLiftKg, state.weightUnit))} ${state.weightUnit}",
                                                color = Color(0xFF111111),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            // Right Card: Muscle Focus Timeline
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(242.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    muscleTimeline.forEach { (muscle, cat) ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF8E8E93))
                                            )
                                            Column {
                                                Text(
                                                    text = muscle,
                                                    color = Color(0xFF111111),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = cat,
                                                    color = Color(0xFF8E8E93),
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Large Hero Lime Card: Activities Chart
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = RowexAccent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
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
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = Color(0xFF111111),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text("Activities Load", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF111111).copy(alpha = 0.1f),
                                        border = BorderStroke(1.dp, Color(0xFF111111).copy(alpha = 0.2f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("Week", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF111111), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = "${selectedActivity?.completedSetCount ?: 0} sets",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111111)
                                )

                                Spacer(Modifier.height(16.dp))

                                StripedActivityChart(
                                    values = chartValues,
                                    labels = chartLabels,
                                    selectedIndex = selectedBarIndex,
                                    onSelected = { idx ->
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        selectedBarIndex = idx
                                    },
                                    valueText = { "${it.toInt()} sets" }
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Personal Records & Epley 1RM",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { showFormulaDialog = true },
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "1RM Formula Info",
                                    tint = RowexMuted
                                )
                            }
                        }
                    }

                    if (state.exerciseSummaries.isEmpty()) {
                        item {
                            GlassCard {
                                RowexEmptyState(
                                    icon = Icons.Default.EmojiEvents,
                                    title = "No weighted sets recorded yet",
                                    subtitle = "Complete sets with weight and repetitions to generate exercise records."
                                )
                            }
                        }
                    } else {
                        items(state.exerciseSummaries, key = { it.exerciseId }) { summary ->
                            ExerciseRecordCard(summary = summary, weightUnit = state.weightUnit)
                        }
                    }
                }
            }
        }
    }

    if (showFormulaDialog) {
        AlertDialog(
            onDismissRequest = { showFormulaDialog = false },
            title = { Text("Epley 1RM Formula", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Estimated 1RM = Weight × (1 + Reps / 30)\n\nCalculates your estimated 1 Rep Max based on completed weighted sets.",
                    color = RowexMuted
                )
            },
            containerColor = GlassTokens.Overlay.containerColor,
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                TextButton(onClick = { showFormulaDialog = false }) {
                    Text("Got it", color = RowexAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ExerciseRecordCard(summary: ExerciseProgressSummary, weightUnit: String) {
    val ratio = if (summary.supports1RM && summary.maxEstimated1Rm > 0.0) {
        (summary.maxWeightKg / summary.maxEstimated1Rm).toFloat().coerceIn(0.1f, 1f)
    } else 0f

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.exerciseName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (summary.supports1RM) {
                RowexBadge(
                    text = "Est. 1RM ${formatWeight(kgToDisplayWeight(summary.maxEstimated1Rm, weightUnit))} $weightUnit",
                    containerColor = Color(0x33D8FF9C),
                    contentColor = RowexAccent
                )
            }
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
                    color = RowexMuted
                )
                Text(
                    text = "${formatWeight(kgToDisplayWeight(summary.maxWeightKg, weightUnit))} $weightUnit",
                    style = RowexNumericTextStyles.InlineValue,
                    color = Color.White
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Completed Sets",
                    style = MaterialTheme.typography.labelSmall,
                    color = RowexMuted
                )
                Text(
                    text = "${summary.totalSetsCompleted}",
                    style = RowexNumericTextStyles.InlineValue,
                    color = Color.White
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
                color = RowexAccent,
                trackColor = RowexBorder
            )
        }
    }
}
