package com.example.rowex.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rowex.ui.theme.RowexAccent
import com.example.rowex.ui.theme.RowexBorder
import com.example.rowex.ui.theme.RowexMuted
import com.example.rowex.ui.theme.RowexNumericTextStyles
import com.example.rowex.ui.theme.RowexOnAccent
import com.example.rowex.ui.theme.RowexSurface
import com.example.rowex.ui.theme.RowexThemeTokens
import java.util.Locale
import kotlin.math.roundToInt

/** Scales to 0.96 while pressed, with a bouncy spring. */
fun Modifier.pressScale(source: MutableInteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "pressScale"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Large glowing circular Start Workout button with 200dp radial halo & 148dp Lime circle */
@Composable
fun StartButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Start Workout"
) {
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val glow by rememberInfiniteTransition(label = "halo").animateFloat(
        initialValue = 0.20f,
        targetValue = 0.50f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .size(200.dp)
            .pressScale(source),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.55f to RowexAccent.copy(alpha = glow),
                            1.0f to Color.Transparent
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .clip(CircleShape)
                    .background(RowexAccent)
                    .clickable(
                        interactionSource = source,
                        indication = null
                    ) {
                        try {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        } catch (_: Exception) {}
                        onClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = RowexOnAccent,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Segmented control whose lime pill slides between options. */
@Composable
fun LimeSegmentedSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(RowexSurface)
            .border(1.dp, RowexBorder, RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        val segment = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(
            targetValue = segment * selectedIndex.coerceAtLeast(0),
            animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
            label = "pillOffset"
        )
        if (selectedIndex >= 0) {
            Box(
                Modifier
                    .offset(x = offset)
                    .width(segment)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(RowexAccent)
            )
        }
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val color by animateColorAsState(
                    if (index == selectedIndex) RowexOnAccent else RowexMuted,
                    label = "segmentText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = index == selectedIndex,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            try {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            } catch (_: Exception) {}
                            onSelected(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = color, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

/** Drop-in replacement for Material FilterChip with spring colour and press motion. */
@Composable
fun LimeFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val colorSpec = spring<Color>(stiffness = Spring.StiffnessMedium)
    val background by animateColorAsState(if (selected) RowexAccent else RowexSurface, colorSpec, label = "chipBg")
    val outline by animateColorAsState(if (selected) RowexAccent else RowexBorder, colorSpec, label = "chipBorder")
    val content by animateColorAsState(if (selected) RowexOnAccent else RowexMuted, colorSpec, label = "chipText")

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .pressScale(source)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox
            ) {
                try {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                } catch (_: Exception) {}
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .clip(CircleShape)
                .background(background)
                .border(1.dp, outline, CircleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) content else content.copy(alpha = 0.4f)
            ) {
                leadingIcon?.invoke()
                label()
            }
        }
    }
}

/** Bar chart with hatched bars, staggered entrance and a tooltip on the selected bar. */
@Composable
fun StripedActivityChart(
    values: List<Float>,
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueText: (Float) -> String = { it.toInt().toString() }
) {
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    Row(modifier.fillMaxWidth().height(200.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEachIndexed { index, value ->
            val height = remember { Animatable(0f) }
            LaunchedEffect(value, max) {
                kotlinx.coroutines.delay(index * 40L)
                height.animateTo(value / max, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow))
            }
            val selected = index == selectedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = selected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        try {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        } catch (_: Exception) {}
                        onSelected(index)
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                    if (selected) {
                        Text(
                            valueText(value),
                            color = RowexOnAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(RowexAccent)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
                Canvas(Modifier.weight(1f).fillMaxWidth()) {
                    val barHeight = size.height * height.value.coerceIn(0f, 1f)
                    if (barHeight <= 0f) return@Canvas
                    val top = size.height - barHeight
                    val radius = CornerRadius(size.width / 2)
                    val bar = Path().apply {
                        addRoundRect(RoundRect(0f, top, size.width, size.height, radius))
                    }
                    clipPath(bar) {
                        if (selected) {
                            drawRect(RowexAccent)
                        } else {
                            var x = -size.height
                            while (x < size.width) {
                                drawLine(
                                    RowexBorder,
                                    Offset(x, size.height),
                                    Offset(x + size.height, 0f),
                                    strokeWidth = 4.dp.toPx()
                                )
                                x += 12.dp.toPx()
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    labels.getOrElse(index) { "" },
                    color = RowexMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = RowexSurface,
    borderColor: Color = RowexBorder,
    shape: Shape = RoundedCornerShape(20.dp),
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }

    val liquidModifier = Modifier
        .fillMaxWidth()
        .drawBehind {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x1AFFFFFF),
                        Color(0x05FFFFFF),
                        Color.Transparent
                    )
                ),
                size = size,
                cornerRadius = CornerRadius(20.dp.toPx())
            )
        }

    if (onClick != null) {
        Surface(
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            },
            modifier = modifier
                .then(liquidModifier)
                .pressScale(interactionSource),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            interactionSource = interactionSource
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.then(liquidModifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun PillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val thumbPosition by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "toggleThumb"
    )

    Surface(
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onCheckedChange(!checked)
        },
        shape = RoundedCornerShape(50),
        color = RowexSurface,
        border = BorderStroke(1.dp, RowexBorder),
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (22 * thumbPosition).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (checked) RowexAccent else RowexMuted)
            )
        }
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBackClick != null) {
                Surface(
                    onClick = onBackClick,
                    shape = CircleShape,
                    color = RowexSurface,
                    border = BorderStroke(1.dp, RowexBorder),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = RowexMuted
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

@Composable
fun RowexCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = RowexSurface,
    borderColor: Color = RowexBorder,
    shape: Shape = RoundedCornerShape(20.dp),
    contentPadding: PaddingValues = PaddingValues(RowexThemeTokens.spacing.lg),
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        shape = shape,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun RowexSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = RowexMuted
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = RowexThemeTokens.spacing.xs)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = RowexAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RowexMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = RowexAccent,
    containerColor: Color = RowexSurface,
    borderColor: Color = RowexBorder,
    contentColor: Color = Color.White,
    labelColor: Color = RowexMuted
) {
    RowexCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        contentPadding = PaddingValues(RowexThemeTokens.spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (icon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = accentColor
                )
            }
        }
        Spacer(modifier = Modifier.height(RowexThemeTokens.spacing.xs))
        Row(
            horizontalArrangement = Arrangement.spacedBy(RowexThemeTokens.spacing.xs),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = value,
                style = RowexNumericTextStyles.HeroMetric,
                color = contentColor,
                modifier = Modifier.alignByBaseline()
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = labelColor,
                    modifier = Modifier.alignByBaseline()
                )
            }
        }
    }
}

@Composable
fun RowexBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = RowexBorder,
    contentColor: Color = Color.White
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Composable
fun RowexConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = Color.White, fontWeight = FontWeight.Bold) },
        text = { Text(text = message, color = RowexMuted) },
        containerColor = RowexSurface,
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) Color(0xFFFF3B30) else RowexAccent,
                    contentColor = if (isDestructive) Color.White else RowexOnAccent
                )
            ) {
                Text(text = confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = RowexAccent)
            }
        }
    )
}

@Composable
fun RowexEmptyStateBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = RowexAccent,
    badgeSize: Dp = 64.dp,
    iconSize: Dp = 30.dp
) {
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.12f))
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = accentColor
        )
    }
}

@Composable
fun RowexEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(RowexThemeTokens.spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RowexEmptyStateBadge(
            icon = icon,
            accentColor = RowexAccent,
            badgeSize = 64.dp,
            iconSize = 30.dp
        )
        Spacer(modifier = Modifier.height(RowexThemeTokens.spacing.md))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(RowexThemeTokens.spacing.xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = RowexMuted,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(RowexThemeTokens.spacing.lg))
            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(containerColor = RowexAccent, contentColor = RowexOnAccent),
                shape = RoundedCornerShape(50)
            ) {
                Text(text = actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RowexLoadingState(
    modifier: Modifier = Modifier,
    message: String = "Loading…"
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = RowexAccent,
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(RowexThemeTokens.spacing.md))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = RowexMuted
            )
        }
    }
}

fun formatWeight(value: Double): String {
    val rounded = (value * 100.0).roundToInt() / 100.0
    return when {
        kotlin.math.abs(rounded - rounded.roundToInt()) < 0.005 -> rounded.roundToInt().toString()
        kotlin.math.abs(rounded * 10.0 - (rounded * 10.0).roundToInt()) < 0.05 -> String.format(Locale.US, "%.1f", rounded)
        else -> String.format(Locale.US, "%.2f", rounded)
    }
}

fun formatVolumeCompact(volumeKg: Double): String {
    return when {
        volumeKg >= 1_000_000 -> String.format(Locale.US, "%.1fM", volumeKg / 1_000_000)
        volumeKg >= 1_000 -> String.format(Locale.US, "%.1fk", volumeKg / 1_000)
        else -> volumeKg.roundToInt().toString()
    }
}

fun formatElapsedTimer(startTimeEpochMs: Long, nowMs: Long): String {
    val elapsedMs = (nowMs - startTimeEpochMs).coerceAtLeast(0L)
    val seconds = (elapsedMs / 1000) % 60
    val minutes = (elapsedMs / (1000 * 60)) % 60
    val hours = elapsedMs / (1000 * 60 * 60)

    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatDurationShort(startTimeEpochMs: Long, endTimeEpochMs: Long?): String {
    val end = endTimeEpochMs ?: System.currentTimeMillis()
    val elapsedMins = ((end - startTimeEpochMs) / 60000).coerceAtLeast(1)
    val hours = elapsedMins / 60
    val mins = elapsedMins % 60

    return if (hours > 0) {
        "${hours}h ${mins}m"
    } else {
        "${mins}m"
    }
}
