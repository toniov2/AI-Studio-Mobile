package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Android 17 / Material 3 Expressive & PixelPlay-inspired physics-based motion tokens and reusable fluid animations.
 */
object StudioMotion {
    fun <T> expressiveSpatialSpring() = spring<T>(
        dampingRatio = 0.62f,
        stiffness = 380f
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.56f,
        stiffness = 520f
    )

    fun <T> jellySpring() = spring<T>(
        dampingRatio = 0.42f,
        stiffness = 440f
    )

    fun <T> bouncyNeighborSpring() = spring<T>(
        dampingRatio = 0.46f,
        stiffness = 460f
    )

    fun <T> gentleSpatialSpring() = spring<T>(
        dampingRatio = 0.80f,
        stiffness = 260f
    )

    fun layoutSizeSpring() = spring<IntSize>(
        dampingRatio = 0.72f,
        stiffness = 340f
    )

    val cardEnterTransition: EnterTransition =
        fadeIn(tween(220, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 420f)
            ) +
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
                initialOffsetY = { it / 5 }
            )

    val cardExitTransition: ExitTransition =
        fadeOut(tween(150)) +
            scaleOut(targetScale = 0.94f, animationSpec = tween(150))

    val panelExpandTransition: EnterTransition =
        fadeIn(tween(180)) +
            expandVertically(animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f))

    val panelCollapseTransition: ExitTransition =
        fadeOut(tween(140)) +
            shrinkVertically(animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f))

    val sidebarExpandTransition: EnterTransition =
        fadeIn(tween(200)) +
            expandHorizontally(animationSpec = spring(dampingRatio = 0.76f, stiffness = 340f))

    val sidebarCollapseTransition: ExitTransition =
        fadeOut(tween(150)) +
            shrinkHorizontally(animationSpec = spring(dampingRatio = 0.90f, stiffness = 420f))

    val placementSpring = spring<IntOffset>(
        dampingRatio = 0.66f,
        stiffness = Spring.StiffnessMediumLow
    )
}

/**
 * Coordinates sympathetic spring-bounce reactions across neighboring buttons in a toolbar or chip row.
 * When item [index] is pressed or tapped, that button squishes while adjacent buttons bounce outward!
 */
@Stable
class NeighborBounceState {
    var activeIndex by mutableIntStateOf(-1)
    var pulseTick by mutableIntStateOf(0)

    fun trigger(index: Int) {
        activeIndex = index
        pulseTick++
    }
}

@Composable
fun rememberNeighborBounceState(): NeighborBounceState {
    val state = remember { NeighborBounceState() }
    LaunchedEffect(state.pulseTick) {
        if (state.activeIndex >= 0) {
            delay(240L)
            state.activeIndex = -1
        }
    }
    return state
}

/**
 * Applies Android 17 living spring physics to a button or chip inside a [NeighborBounceState] group:
 * pressing this item compresses it smoothly AND sends a sympathetic spring hop to its neighbors.
 */
fun Modifier.neighborBounce(
    state: NeighborBounceState,
    index: Int,
    enabled: Boolean = true,
    pressedScale: Float = 0.90f
): Modifier = composed {
    var isHolding by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    val activeIdx = state.activeIndex
    val delta = if (activeIdx >= 0) index - activeIdx else 99
    val absDelta = abs(delta)

    val targetScale = when {
        !enabled -> 1f
        isHolding -> pressedScale
        absDelta == 0 -> 1.05f
        absDelta == 1 -> 1.08f
        absDelta == 2 -> 1.035f
        else -> 1f
    }
    val targetOffsetX = when {
        !enabled || activeIdx < 0 || absDelta == 0 || absDelta > 2 -> 0f
        absDelta == 1 -> with(density) { (delta * 6.0f).dp.toPx() }
        else -> with(density) { ((if (delta > 0) 1 else -1) * 2.8f).dp.toPx() }
    }
    val targetOffsetY = when {
        !enabled || activeIdx < 0 -> 0f
        absDelta == 1 -> with(density) { (-3.5f).dp.toPx() }
        absDelta == 2 -> with(density) { (-1.5f).dp.toPx() }
        else -> 0f
    }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = StudioMotion.bouncyNeighborSpring(),
        label = "neighborBounceScale"
    )
    val tx by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = StudioMotion.bouncyNeighborSpring(),
        label = "neighborBounceTx"
    )
    val ty by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = StudioMotion.bouncyNeighborSpring(),
        label = "neighborBounceTy"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationX = tx
            translationY = ty
        }
        .pointerInput(enabled, index, state) {
            if (!enabled) {
                isHolding = false
                return@pointerInput
            }
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                isHolding = true
                state.trigger(index)
                waitForUpOrCancellation()
                isHolding = false
            }
        }
}

/**
 * Adds a tactile Android 17 jelly spring scale-bounce on press without consuming pointer click events.
 */
fun Modifier.expressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.935f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = StudioMotion.jellySpring(),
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
 * Subtle ambient blurred Aurora glow inspired by Android 17 Material You frosted surfaces.
 */
@Composable
fun StudioAmbientBlurBackdrop(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary

    val transition = rememberInfiniteTransition(label = "ambientBlurBackdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "backdropDrift"
    )

    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.blur(50.dp)
    } else {
        modifier
    }

    Canvas(modifier = blurMod.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * (0.20f + drift * 0.22f), h * 0.14f),
                radius = w.coerceAtLeast(h) * 0.45f
            ),
            radius = w.coerceAtLeast(h) * 0.45f,
            center = Offset(w * (0.20f + drift * 0.22f), h * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * (0.84f - drift * 0.18f), h * 0.36f),
                radius = w.coerceAtLeast(h) * 0.39f
            ),
            radius = w.coerceAtLeast(h) * 0.39f,
            center = Offset(w * (0.84f - drift * 0.18f), h * 0.36f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(w * 0.50f, h * (0.88f - drift * 0.10f)),
                radius = w.coerceAtLeast(h) * 0.42f
            ),
            radius = w.coerceAtLeast(h) * 0.42f,
            center = Offset(w * 0.50f, h * (0.88f - drift * 0.10f))
        )
    }
}

/**
 * Returns an animated morphing RoundedCornerShape that springs between unselected and selected radii,
 * matching Material 3 Expressive chip/card morphing physics.
 */
@Composable
fun rememberMorphingCornerShape(
    selected: Boolean,
    unselectedRadius: Dp = 12.dp,
    selectedRadius: Dp = 24.dp
): RoundedCornerShape {
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) selectedRadius else unselectedRadius,
        animationSpec = StudioMotion.snappySpring(),
        label = "morphingCornerRadius"
    )
    return RoundedCornerShape(cornerRadius)
}

/**
 * Expressive geometric badge container with subtle living rotation/breathing animation.
 */
@Composable
fun ExpressiveLivingShapeBadge(
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    border: BorderStroke? = null,
    animateRotation: Boolean = true,
    rotationDegreesAmplitude: Float = 8f,
    content: @Composable BoxScope.() -> Unit
) {
    val rotationAngle = if (animateRotation) {
        val transition = rememberInfiniteTransition(label = "expressiveBadgeBreath")
        val angle by transition.animateFloat(
            initialValue = -rotationDegreesAmplitude,
            targetValue = rotationDegreesAmplitude,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "badgeAngle"
        )
        angle
    } else {
        0f
    }

    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = rotationAngle
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                rotationZ = -rotationAngle
            },
            content = content
        )
    }
}

/**
 * PixelPlay-style floating bob + gentle breathing modifier for hero expressive collage shapes.
 */
fun Modifier.floatingDrift(
    amplitudeDp: Float = 5f,
    durationMs: Int = 3800,
    phaseReverse: Boolean = false,
    rotationAmplitudeDeg: Float = 2.5f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "floatingDrift")
    val progress by transition.animateFloat(
        initialValue = if (phaseReverse) 1f else -1f,
        targetValue = if (phaseReverse) -1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY"
    )
    val density = LocalDensity.current
    val yPx = with(density) { (progress * amplitudeDp).dp.toPx() }
    this.graphicsLayer {
        translationY = yPx
        rotationZ = progress * rotationAmplitudeDeg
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
        delay((index.coerceAtMost(8) * 35L))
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
 * Animated Aurora gradient brush synchronized with the active Material You / Android 17 system colorScheme.
 */
@Composable
fun rememberGeminiAuroraBrush(
    active: Boolean = true,
    alpha: Float = 0.85f
): Brush {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary
    if (!active) {
        return Brush.linearGradient(
            colors = listOf(
                primary.copy(alpha = 0.28f),
                tertiary.copy(alpha = 0.22f)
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
            primary.copy(alpha = alpha),
            tertiary.copy(alpha = alpha),
            secondary.copy(alpha = alpha),
            primary.copy(alpha = alpha)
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
    color: Color = MaterialTheme.colorScheme.tertiary,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "pulseDot")
    val scale by transition.animateFloat(
        initialValue = 0.76f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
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

/**
 * PixelPlay-style animated voice / TTS equalizer bars.
 */
@Composable
fun AnimatedVoiceEqualizerBars(
    color: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 4,
    maxHeight: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "voiceEqualizer")
    val phase1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq1"
    )
    val phase2 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 440, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq2"
    )
    val phase3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 310, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq3"
    )

    Row(
        modifier = modifier.height(maxHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
    ) {
        for (i in 0 until barCount) {
            val hFraction = when (i % 3) {
                0 -> phase1
                1 -> phase2
                else -> phase3
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(hFraction.coerceIn(0.2f, 1f))
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * PixelPlay-style split pill segmented switcher (e.g., [ ПАРАМЕТРЫ | ИНФО ] or [ Чаты | Пресеты | Закладки ])
 * with a sliding spring-animated capsule indicator.
 */
@Composable
fun PixelPlaySegmentedPillSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    indicatorColor: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    height: Dp = 44.dp
) {
    if (options.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, options.lastIndex)

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val segmentWidth = maxWidth / options.size
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * clampedIndex,
                animationSpec = StudioMotion.snappySpring(),
                label = "segmentedIndicatorOffset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(indicatorColor)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                options.forEachIndexed { idx, label ->
                    val isSelected = idx == clampedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
                        animationSpec = tween(180),
                        label = "segmentedTextColor"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable { onSelectIndex(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Spring-animated integer counter helper for smooth live token and Spark quota displays.
 */
@Composable
fun rememberAnimatedCounter(target: Int): Int {
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = StudioMotion.gentleSpatialSpring(),
        label = "animatedCounter"
    )
    return animated
}

