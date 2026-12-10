package com.example.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Android 17 / Material 3 Expressive physics-based motion tokens and reusable fluid animations.
 */
object StudioMotion {
    fun <T> expressiveSpatialSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = 560f
    )

    fun <T> gentleSpatialSpring() = spring<T>(
        dampingRatio = 0.84f,
        stiffness = 260f
    )

    fun layoutSizeSpring() = spring<IntSize>(
        dampingRatio = 0.80f,
        stiffness = 340f
    )

    val cardEnterTransition: EnterTransition =
        fadeIn(tween(220, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
            ) +
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                initialOffsetY = { it / 6 }
            )

    val cardExitTransition: ExitTransition =
        fadeOut(tween(150)) +
            scaleOut(targetScale = 0.96f, animationSpec = tween(150))

    val panelExpandTransition: EnterTransition =
        fadeIn(tween(180)) +
            expandVertically(animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f))

    val panelCollapseTransition: ExitTransition =
        fadeOut(tween(140)) +
            shrinkVertically(animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f))

    val placementSpring = spring<IntOffset>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMediumLow
    )
}

/**
 * Adds a tactile Android 17 spring scale-bounce on press without consuming pointer click events.
 */
fun Modifier.expressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = StudioMotion.snappySpring(),
        label = "expressivePressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) {
                isPressed = false
                return@pointerInput
            }
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                waitForUpOrCancellation()
                isPressed = false
            }
        }
}

/**
 * Staggered spring reveal wrapper for list items and onboarding cards.
 */
@Composable
fun ExpressiveStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 42L))
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = StudioMotion.cardEnterTransition,
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Animated Gemini Aurora gradient brush for active AI accents, hero borders, and thinking states.
 */
@Composable
fun rememberGeminiAuroraBrush(
    active: Boolean = true,
    alpha: Float = 0.85f
): Brush {
    if (!active) {
        return Brush.linearGradient(
            colors = listOf(
                GeminiSapphire.copy(alpha = 0.25f),
                GeminiCyan.copy(alpha = 0.20f)
            )
        )
    }
    val transition = rememberInfiniteTransition(label = "geminiAurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPhase"
    )
    val startX = -150f + phase * 500f
    val endX = 350f + phase * 600f
    return Brush.linearGradient(
        colors = listOf(
            GeminiSapphire.copy(alpha = alpha),
            GeminiCyan.copy(alpha = alpha),
            GeminiIris.copy(alpha = alpha),
            GeminiSapphire.copy(alpha = alpha)
        ),
        start = Offset(startX, 0f),
        end = Offset(endX, 320f)
    )
}

/**
 * Living breathing indicator dot used during streaming, thinking, and live preview states.
 */
@Composable
fun GeminiPulseDot(
    color: Color = GeminiCyan,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "pulseDot")
    val scale by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape)
            .background(color)
    )
}
