package com.example.rowex.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight

/**
 * Layered Glass UI Design Tokens for Rowex.
 * Configures surface transparency, border opacity, top specular highlights,
 * shadow elevation, and backdrop blur.
 */
@Immutable
data class GlassStyle(
    val surfaceTint: Color,
    val containerColor: Color,
    val borderColor: Color,
    val borderWidth: Dp = 1.dp,
    val highlightAlpha: Float = 0f,
    val blurRadius: Dp = 16.dp,
    val shadowColor: Color = Color(0x40000000),
    val shadowElevation: Dp = 0.dp
)

object GlassTokens {
    /** Level 1: Subdued background cards, list items */
    val Subtle = GlassStyle(
        surfaceTint = Color(0x05FFFFFF), // ~2% white
        containerColor = Color(0xFF1C1C1E),
        borderColor = RowexBorder,
        borderWidth = 1.dp,
        highlightAlpha = 0f,
        blurRadius = 12.dp
    )

    /** Level 2: Standard bento cards, dashboard cards, metric tiles */
    val Standard = GlassStyle(
        surfaceTint = Color(0x0AFFFFFF), // 4% white
        containerColor = Color(0xFF1C1C1E),
        borderColor = RowexBorder,
        borderWidth = 1.dp,
        highlightAlpha = 0f,
        blurRadius = 16.dp
    )

    /** Level 3: Strong stats cards, charts, active workout summary cards */
    val Strong = GlassStyle(
        surfaceTint = Color(0x0EFFFFFF), // 5% white
        containerColor = Color(0xFF1C1C1E),
        borderColor = RowexBorder,
        borderWidth = 1.dp,
        highlightAlpha = 0f,
        blurRadius = 20.dp,
        shadowElevation = 0.dp
    )

    /** Level 4: Floating navigation bars, active workout floating timer bar */
    val Elevated = GlassStyle(
        surfaceTint = Color(0x14FFFFFF), // 8% white
        containerColor = Color(0xE6141517),
        borderColor = Color(0x26FFFFFF),
        borderWidth = 1.dp,
        highlightAlpha = 0.12f,
        blurRadius = 24.dp,
        shadowElevation = 4.dp
    )

    /** Level 5: Bottom sheets, modal dialogs, full overlays */
    val Overlay = GlassStyle(
        surfaceTint = Color.Transparent,
        containerColor = Color(0xFF1C1C1E),
        borderColor = RowexBorder,
        borderWidth = 1.dp,
        highlightAlpha = 0f,
        blurRadius = 24.dp,
        shadowElevation = 0.dp
    )
}

/**
 * Modifier that scales to 0.96 while pressed, with a spring animation.
 */
fun Modifier.glassPressScale(source: MutableInteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "glassPressScale"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Modifier that renders a subtle top specular sheen / highlight gradient on glass surfaces.
 */
fun Modifier.glassHighlight(
    highlightAlpha: Float = 0.12f,
    tintColor: Color = Color.White
): Modifier = drawBehind {
    if (highlightAlpha <= 0f) return@drawBehind
    val topHighlightHeight = size.height * 0.35f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = highlightAlpha),
                tintColor.copy(alpha = highlightAlpha * 0.15f),
                Color.Transparent
            ),
            endY = topHighlightHeight
        ),
        size = size
    )
}

/**
 * Centralized Reusable Layered Glass Surface Component.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    glassStyle: GlassStyle = GlassTokens.Standard,
    shape: Shape = RoundedCornerShape(20.dp),
    onClick: (() -> Unit)? = null,
    backdrop: Backdrop? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }

    val glassBackdropModifier = Modifier.then(
        if (backdrop != null) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    blur(glassStyle.blurRadius.value)
                    lens(refractionHeight = 6f, refractionAmount = 10f)
                },
                highlight = { Highlight(width = glassStyle.borderWidth, alpha = glassStyle.highlightAlpha) },
                shadow = null
            )
        } else {
            Modifier
        }
    )

    if (onClick != null) {
        Surface(
            onClick = {
                try {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                } catch (_: Exception) {}
                onClick()
            },
            modifier = modifier
                .then(glassBackdropModifier)
                .glassPressScale(interactionSource),
            shape = shape,
            color = glassStyle.containerColor,
            border = BorderStroke(glassStyle.borderWidth, glassStyle.borderColor),
            interactionSource = interactionSource,
            tonalElevation = 0.dp,
            shadowElevation = glassStyle.shadowElevation
        ) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(glassStyle.surfaceTint)
                    .padding(contentPadding)
            ) {
                Column(content = content)
            }
        }
    } else {
        Surface(
            modifier = modifier.then(glassBackdropModifier),
            shape = shape,
            color = glassStyle.containerColor,
            border = BorderStroke(glassStyle.borderWidth, glassStyle.borderColor),
            tonalElevation = 0.dp,
            shadowElevation = glassStyle.shadowElevation
        ) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(glassStyle.surfaceTint)
                    .padding(contentPadding)
            ) {
                Column(content = content)
            }
        }
    }
}
