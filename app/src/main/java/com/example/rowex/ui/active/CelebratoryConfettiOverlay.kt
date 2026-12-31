package com.example.rowex.ui.active

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.example.rowex.ui.theme.RowexAccent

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
internal fun CelebratoryConfettiOverlay(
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
            RowexAccent,
            Color(0xFF38BDF8),
            Color(0xFFFFD60A),
            Color(0xFF22C55E),
            Color(0xFFBF5AF2),
            Color(0xFFFF9F0A),
            Color(0xFFFF375F),
            Color(0xFFA3E635)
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
            ConfettiParticle(
                initialXRatio = random.nextFloat(),
                initialYPx = -random.nextFloat() * 100f - 10f,
                vx = (random.nextFloat() - 0.5f) * 220f,
                vy = random.nextFloat() * 200f + 150f,
                sizePx = with(density) { baseDp.dp.toPx() },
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
                        for (particle in particles) {
                            particle.update(dt, 450f, screenWidthPx, screenHeightPx)
                            if (particle.isAlive) activeCount++
                        }
                        if (activeCount == 0) allFinished = true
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
        for (particle in particles) {
            if (!particle.isAlive || particle.ageSecs < particle.delaySecs) continue

            val posX = particle.initialXRatio * width + particle.x
            val posY = particle.initialYPx + particle.y
            val particleAlpha = particle.alpha.coerceIn(0f, 1f)
            if (particleAlpha <= 0f) continue

            val drawColor = particle.color.copy(alpha = particle.color.alpha * particleAlpha)
            val flipScaleY = kotlin.math.cos(Math.toRadians(particle.flipAngle.toDouble())).toFloat()

            withTransform({
                translate(left = posX, top = posY)
                rotate(degrees = particle.rotation)
                scale(scaleX = 1f, scaleY = flipScaleY)
            }) {
                when (particle.shape) {
                    ConfettiShape.CIRCLE -> drawCircle(drawColor, radius = particle.sizePx / 2f)
                    ConfettiShape.RECTANGLE -> drawRect(
                        color = drawColor,
                        topLeft = Offset(-particle.sizePx / 2f, -particle.sizePx / 2f),
                        size = Size(particle.sizePx, particle.sizePx * 0.7f)
                    )
                    ConfettiShape.RIBBON -> drawRoundRect(
                        color = drawColor,
                        topLeft = Offset(-particle.sizePx / 2f, -particle.sizePx * 0.25f),
                        size = Size(particle.sizePx * 1.6f, particle.sizePx * 0.5f),
                        cornerRadius = CornerRadius(particle.sizePx * 0.2f, particle.sizePx * 0.2f)
                    )
                }
            }
        }
    }
}
