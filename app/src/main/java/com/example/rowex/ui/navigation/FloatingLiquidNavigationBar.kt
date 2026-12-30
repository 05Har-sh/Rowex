package com.example.rowex.ui.navigation

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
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
 * Compact Floating Frosted Glass Bottom Navigation Bar for Rowex.
 *
 * Features:
 * - Instant 0ms touch responsiveness on press down
 * - 25% reduced horizontal breadth slider pill centered on active tab
 * - Reduced vertical height (56dp) with compact translucent frosted glass capsule
 * - 50% dimmed shine/highlight levels for subtle ambient dark glass aesthetics
 * - Icons only (Home, Workout, History, Profile) with high-contrast active highlights
 * - Fluid spring physics drag & snap gesture animations
 * - 48dp minimum touch target size for full accessibility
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

    var localIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }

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
            .height(56.dp)
            .clip(pillShape)
            .then(
                if (backdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { pillShape },
                        effects = {
                            blur(20f)
                            lens(refractionHeight = 5f, refractionAmount = 8f)
                        },
                        highlight = { Highlight(width = 1.dp, alpha = 0.10f) },
                        shadow = null
                    )
                } else {
                    Modifier
                }
            )
            .background(Color(0xE61C1C20), pillShape)
            .border(BorderStroke(1.dp, Color(0x1CFFFFFF)), pillShape)
            .drawBehind {
                // Outer subtle glossy rim highlight stroke (50% dimmed)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x1AFFFFFF),
                            Color(0x04FFFFFF),
                            Color.Transparent
                        )
                    ),
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f)
                )
            }
    ) {
        val density = LocalDensity.current
        val totalWidthPx = with(density) { constraints.maxWidth.toFloat() }
        val paddingPx = with(density) { 5.dp.toPx() }
        val usableWidthPx = (totalWidthPx - 2 * paddingPx).coerceAtLeast(1f)
        val itemCount = items.size.coerceAtLeast(1)
        val slotWidthPx = usableWidthPx / itemCount
        val indicatorWidthPx = slotWidthPx * 0.75f

        fun getTargetX(index: Int): Float {
            val centerPx = paddingPx + (index + 0.5f) * slotWidthPx
            return centerPx - indicatorWidthPx / 2f
        }

        val animPos = remember { Animatable(getTargetX(localIndex)) }
        var isDragging by remember { mutableStateOf(false) }

        val springSpec = remember {
            spring<Float>(
                dampingRatio = 0.80f,
                stiffness = 1200f
            )
        }

        LaunchedEffect(localIndex, isDragging) {
            if (!isDragging) {
                val target = getTargetX(localIndex.coerceIn(0, itemCount - 1))
                if (animationsEnabled) {
                    animPos.animateTo(target, springSpec)
                } else {
                    animPos.snapTo(target)
                }
            }
        }

        var prevX by remember { mutableFloatStateOf(animPos.value) }
        var currentVelocity by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(animPos.value) {
            val delta = animPos.value - prevX
            prevX = animPos.value
            currentVelocity = currentVelocity * 0.4f + delta * 0.6f
        }

        val targetStretch = if (abs(currentVelocity) > 0.5f) {
            (1.0f + (abs(currentVelocity) / 40f).coerceAtMost(0.12f))
        } else {
            1.0f
        }

        val animatedStretch by animateFloatAsState(
            targetValue = targetStretch,
            animationSpec = spring(
                dampingRatio = 0.70f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "LiquidStretch"
        )

        val squishFactor = (1.0f / sqrt(animatedStretch.toDouble())).toFloat()

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Translucent Frosted Glass Slider Pill
            Box(
                modifier = Modifier
                    .offset { IntOffset(animPos.value.roundToInt(), with(density) { 5.dp.toPx() }.roundToInt()) }
                    .size(width = with(density) { indicatorWidthPx.toDp() }, height = 46.dp)
                    .graphicsLayer {
                        scaleX = animatedStretch
                        scaleY = squishFactor
                    }
                    .clip(indicatorShape)
                    .background(Color(0x1AFFFFFF), indicatorShape)
                    .border(BorderStroke(1.dp, Color(0x1FFFFFFF)), indicatorShape)
                    .drawBehind {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x20FFFFFF),
                                    Color(0x08FFFFFF),
                                    Color.Transparent
                                ),
                                endY = size.height * 0.45f
                            ),
                            size = size,
                            cornerRadius = CornerRadius(size.height / 2f)
                        )
                    }
            )

            // Tabs Row with Instant Touch Down Response
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == localIndex
                    var isPressed by remember { mutableStateOf(false) }

                    val iconScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.88f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "IconScale"
                    )

                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0x99FFFFFF),
                        animationSpec = tween(80),
                        label = "ContentColor"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .pointerInput(index) {
                                detectTapGestures(
                                    onPress = {
                                        try {
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        } catch (_: Exception) {}
                                        isPressed = true
                                        localIndex = index
                                        onSelect(index)
                                        tryAwaitRelease()
                                        isPressed = false
                                    }
                                )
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
                            tint = contentColor,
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
