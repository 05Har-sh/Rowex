package com.example.rowex.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rowex.data.local.entity.BodyMetricEntity
import com.example.rowex.ui.progress.ExerciseProgressSummary
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Compares Max Weight vs Estimated 1RM across top tracked exercises with interactive selection.
 */
@Composable
fun ExerciseStrengthChart(
    summaries: List<ExerciseProgressSummary>,
    modifier: Modifier = Modifier
) {
    val topExercises = remember(summaries) {
        summaries.filter { it.maxEstimated1Rm > 0.0 || it.maxWeightKg > 0.0 }.take(5)
    }
    if (topExercises.isEmpty()) return

    val view = LocalView.current
    var selectedIndex by remember { mutableStateOf(0) }
    val safeSelected = selectedIndex.coerceIn(0, topExercises.lastIndex)
    val maxScale = remember(topExercises) {
        (topExercises.maxOf { maxOf(it.maxEstimated1Rm, it.maxWeightKg) } * 1.1).coerceAtLeast(10.0)
    }

    var played by remember { mutableStateOf(false) }
    LaunchedEffect(topExercises) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "strengthBarAnim"
    )

    val colors = RowexThemeTokens.colors
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = colors.chartStrength
    val projectedColor = colors.prAccent.copy(alpha = 0.45f)

    RowexCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Strength Overview",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Top exercises · Max Weight vs Est. 1RM",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = primaryColor, label = "Max Weight")
            LegendItem(color = colors.prAccent, label = "Est. 1RM (Epley)")
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            topExercises.forEachIndexed { index, item ->
                val isSelected = index == safeSelected
                val weightRatio = (item.maxWeightKg / maxScale).toFloat().coerceIn(0f, 1f) * animProgress
                val e1rmRatio = (item.maxEstimated1Rm / maxScale).toFloat().coerceIn(0f, 1f) * animProgress

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            else Color.Transparent
                        )
                        .clickable {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            selectedIndex = index
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .semantics {
                            contentDescription =
                                "${item.exerciseName}: Max weight ${formatWeight(item.maxWeightKg)} kg, Estimated 1RM ${item.maxEstimated1Rm.roundToInt()} kg"
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.exerciseName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${formatWeight(item.maxWeightKg)} / ${item.maxEstimated1Rm.roundToInt()} kg",
                            style = RowexNumericTextStyles.InlineValue,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        val radius = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(
                            color = trackColor,
                            size = size,
                            cornerRadius = radius
                        )
                        if (e1rmRatio > 0f) {
                            drawRoundRect(
                                color = projectedColor,
                                size = Size(size.width * e1rmRatio, size.height),
                                cornerRadius = radius
                            )
                        }
                        if (weightRatio > 0f) {
                            drawRoundRect(
                                color = primaryColor,
                                size = Size(size.width * weightRatio, size.height),
                                cornerRadius = radius
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Interactive Body Weight Trend Sparkline using recorded BodyMetricEntity points.
 * Requires >= 2 points to plot; never fabricates intermediate data.
 */
@Composable
fun BodyWeightTrendChart(
    metrics: List<BodyMetricEntity>,
    modifier: Modifier = Modifier
) {
    val chronological = remember(metrics) {
        metrics.sortedBy { it.timestampMs }
    }
    if (chronological.size < 2) return

    val view = LocalView.current
    var selectedIdx by remember(chronological) { mutableStateOf(chronological.lastIndex) }
    val selectedPoint = chronological[selectedIdx.coerceIn(0, chronological.lastIndex)]
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    val minVal = remember(chronological) { chronological.minOf { it.value } }
    val maxVal = remember(chronological) { chronological.maxOf { it.value } }
    val range = (maxVal - minVal).takeIf { it > 0.1 } ?: 2.0
    val yMin = minVal - range * 0.15
    val yMax = maxVal + range * 0.15

    val lineColor = RowexThemeTokens.colors.chartVolume
    val gridColor = RowexThemeTokens.colors.chartGrid
    val surfaceColor = MaterialTheme.colorScheme.surface

    var played by remember { mutableStateOf(false) }
    LaunchedEffect(chronological.size) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "weightTrendAnim"
    )

    RowexCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Weight Trend",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${chronological.size} recorded entries",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "${formatWeight(selectedPoint.value)} ${selectedPoint.unit} · ${dateFormat.format(Date(selectedPoint.timestampMs))}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .height(132.dp)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatWeight(maxVal),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatWeight(minVal),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp)
                    .pointerInput(chronological) {
                        detectTapGestures { offset ->
                            val padX = 16f
                            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                            val closest = chronological.indices.minByOrNull { idx ->
                                val px = padX + (idx.toFloat() / (chronological.size - 1)) * usableW
                                abs(px - offset.x)
                            }
                            if (closest != null) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                selectedIdx = closest
                            }
                        }
                    }
                    .semantics {
                        contentDescription =
                            "Body weight trend from ${formatWeight(chronological.first().value)} to ${formatWeight(chronological.last().value)} kg"
                    }
            ) {
                val padX = 16f
                val padY = 14f
                val w = (size.width - padX * 2f).coerceAtLeast(1f)
                val h = (size.height - padY * 2f).coerceAtLeast(1f)

                // Subtle horizontal reference grid
                for (i in 0..2) {
                    val y = padY + (h / 2f) * i
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = chronological.mapIndexed { idx, entry ->
                    val x = padX + (idx.toFloat() / (chronological.size - 1)) * w
                    val normY = ((entry.value - yMin) / (yMax - yMin)).toFloat().coerceIn(0f, 1f)
                    val y = padY + (1f - normY * animProgress) * h
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y)
                        else {
                            val prev = points[idx - 1]
                            val midX = (prev.x + pt.x) / 2f
                            cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                        }
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.22f),
                            lineColor.copy(alpha = 0.0f)
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                points.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIdx
                    if (isSelected) {
                        drawCircle(
                            color = lineColor.copy(alpha = 0.24f),
                            radius = 9.dp.toPx(),
                            center = pt
                        )
                    }
                    drawCircle(
                        color = surfaceColor,
                        radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = lineColor,
                        radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                        center = pt,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}
