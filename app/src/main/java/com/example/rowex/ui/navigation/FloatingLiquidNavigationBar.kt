package com.example.rowex.ui.navigation

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Floating Liquid Glass Bottom Navigation Bar for Rowex.
 *
 * Features:
 * - Backdrop liquid glass with AGSL refraction & blur fallback
 * - Translucent lime-green sliding indicator pill with subtle glow
 * - Spring physics animation with liquid drop stretch & squish
 * - Drag-to-slide & snap gestures across tabs
 * - Pressed icon bounce and color cross-fade
 * - Full accessibility with 48dp min touch targets & content descriptions
 */
@Composable
fun FloatingLiquidNavigationBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()

    // Respect system animation scale setting
    val animationsEnabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) != 0f
        } catch (_: Exception) {
            true
        }
    }

    val pillShape = RoundedCornerShape(50)
    val indicatorShape = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .width(310.dp)
            .height(68.dp)
            .clip(pillShape)
            .then(
                if (backdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { pillShape },
                        effects = {
                            blur(24f)
                            lens(refractionHeight = 8f, refractionAmount = 12f)
                        },
                        highlight = { Highlight(width = 1.dp, alpha = 0.15f) },
                        shadow = null
                    )
                } else {
                    Modifier
                }
            )
            .background(Color(0xE6141517), pillShape)
            .border(BorderStroke(1.dp, Color(0x26FFFFFF)), pillShape)
            .drawBehind {
                // Soft top highlight line along top curve
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x2EFFFFFF),
                            Color(0x05FFFFFF),
                            Color.Transparent
                        )
                    ),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                )
            }
    ) {
        val density = LocalDensity.current
        val totalWidthPx = with(density) { constraints.maxWidth.toFloat() }
        val paddingPx = with(density) { 6.dp.toPx() }
        val usableWidthPx = (totalWidthPx - 2 * paddingPx).coerceAtLeast(1f)
        val itemCount = items.size.coerceAtLeast(1)
        val slotWidthPx = usableWidthPx / itemCount
        val indicatorWidthPx = with(density) { 72.dp.toPx() }

        fun getTargetX(index: Int): Float {
            val centerPx = paddingPx + (index + 0.5f) * slotWidthPx
            return centerPx - indicatorWidthPx / 2f
        }

        val animPos = remember { Animatable(getTargetX(selectedIndex)) }
        var isDragging by remember { mutableStateOf(false) }

        // Fluid spring physics for pill sliding
        val springSpec = remember {
            spring<Float>(
                dampingRatio = 0.72f,
                stiffness = 500f
            )
        }

        // Animate position when selectedIndex changes (if not actively dragging)
        LaunchedEffect(selectedIndex, isDragging) {
            if (!isDragging) {
                val target = getTargetX(selectedIndex.coerceIn(0, itemCount - 1))
                if (animationsEnabled) {
                    animPos.animateTo(target, springSpec)
                } else {
                    animPos.snapTo(target)
                }
            }
        }

        // Dynamic fluid stretch & squish physics
        var prevX by remember { mutableFloatStateOf(animPos.value) }
        var currentVelocity by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(animPos.value) {
            val delta = animPos.value - prevX
            prevX = animPos.value
            currentVelocity = currentVelocity * 0.4f + delta * 0.6f
        }

        val targetStretch = if (abs(currentVelocity) > 0.5f) {
            (1.0f + (abs(currentVelocity) / 35f).coerceAtMost(0.18f))
        } else {
            1.0f
        }

        // Animated stretch smoothly springs back to 1.0f (original shape) when resting
        val animatedStretch by animateFloatAsState(
            targetValue = targetStretch,
            animationSpec = spring(
                dampingRatio = 0.65f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "LiquidStretch"
        )

        val squishFactor = (1.0f / sqrt(animatedStretch.toDouble())).toFloat()

        // Container with drag gesture handling
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .pointerInput(itemCount) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = {
                            isDragging = false
                            val currentCenterX = animPos.value + indicatorWidthPx / 2f
                            val relativeX = currentCenterX - paddingPx
                            val nearestIndex = ((relativeX / slotWidthPx) - 0.5f)
                                .roundToInt()
                                .coerceIn(0, itemCount - 1)
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onSelect(nearestIndex)
                            coroutineScope.launch {
                                if (animationsEnabled) {
                                    animPos.animateTo(getTargetX(nearestIndex), springSpec)
                                } else {
                                    animPos.snapTo(getTargetX(nearestIndex))
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            coroutineScope.launch {
                                animPos.animateTo(getTargetX(selectedIndex), springSpec)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val minX = getTargetX(0)
                            val maxX = getTargetX(itemCount - 1)
                            val newX = (animPos.value + dragAmount).coerceIn(minX, maxX)
                            coroutineScope.launch {
                                animPos.snapTo(newX)
                            }
                        }
                    )
                }
        ) {
            // Translucent Lime-Green Sliding Indicator Pill with subtle glow
            Box(
                modifier = Modifier
                    .offset { IntOffset(animPos.value.roundToInt(), 0) }
                    .size(width = 72.dp, height = 56.dp)
                    .graphicsLayer {
                        scaleX = animatedStretch
                        scaleY = squishFactor
                    }
                    .clip(indicatorShape)
                    .drawBehind {
                        // Subtle green ambient glow behind the pill
                        drawRoundRect(
                            color = Color(0x40C8E87A),
                            size = size,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                        )
                    }
                    .background(Color(0xD9C8E87A), indicatorShape)
            )

            // Tabs Row
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    // Icon press bounce animation
                    val iconScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.88f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "IconScale"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onSelect(index)
                            }
                            .semantics {
                                role = Role.Tab
                                contentDescription = item.title
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = item.iconResId),
                            contentDescription = item.title,
                            tint = if (isSelected) Color(0xFF141517) else Color(0x99FFFFFF),
                            modifier = Modifier
                                .size(22.dp)
                                .scale(iconScale)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Floating Navigation Bar Preview", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun FloatingLiquidNavigationBarPreview() {
    var selectedIndex by remember { mutableStateOf(0) }
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Workouts,
        BottomNavItem.History,
        BottomNavItem.Profile
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        FloatingLiquidNavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = { selectedIndex = it }
        )
    }
}
