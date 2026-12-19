package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Android 16/17 Material 3 Expressive motion specs, morphing controls, and kinetic geometric shapes.
 */
object StudioMotion {
    /** M3 Expressive Fast Spatial Spring for snappy bouncy UI feedback. */
    fun <T> expressiveSpatialSpring() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = 460f
    )

    /** M3 Expressive Snappy Spring for shape morphing and icon swaps. */
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 580f
    )

    /** Playful elastic spring for tactile button squish & scale. */
    fun <T> jellySpring() = spring<T>(
        dampingRatio = 0.62f,
        stiffness = 500f
    )

    fun <T> pixelPlayWaveSpring() = spring<T>(
        dampingRatio = 0.70f,
        stiffness = 480f
    )

    fun <T> gentleSpatialSpring() = spring<T>(
        dampingRatio = 0.84f,
        stiffness = 300f
    )

    fun layoutSizeSpring() = spring<IntSize>(
        dampingRatio = 0.78f,
        stiffness = 420f
    )

    val screenTransition = (
        fadeIn(tween(240, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = 360f)
            ) +
            slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f),
                initialOffsetX = { it / 8 }
            )
        ) togetherWith (
        fadeOut(tween(180)) +
            scaleOut(targetScale = 1.04f, animationSpec = tween(180)) +
            slideOutHorizontally(
                animationSpec = tween(180),
                targetOffsetX = { -it / 10 }
            )
        )

    val cardEnterTransition: EnterTransition =
        fadeIn(tween(190, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = 0.70f, stiffness = 460f)
            ) +
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.76f, stiffness = 420f),
                initialOffsetY = { it / 6 }
            )

    val cardExitTransition: ExitTransition =
        fadeOut(tween(130)) +
            scaleOut(targetScale = 0.95f, animationSpec = tween(130))

    val panelExpandTransition: EnterTransition =
        fadeIn(tween(170)) +
            scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = 0.80f, stiffness = 440f)) +
            expandVertically(animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f))

    val panelCollapseTransition: ExitTransition =
        fadeOut(tween(120)) +
            shrinkVertically(animationSpec = spring(dampingRatio = 0.90f, stiffness = 460f))

    val sidebarExpandTransition: EnterTransition =
        fadeIn(tween(200)) +
            expandHorizontally(animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f))

    val sidebarCollapseTransition: ExitTransition =
        fadeOut(tween(140)) +
            shrinkHorizontally(animationSpec = spring(dampingRatio = 0.92f, stiffness = 460f))

    val placementSpring = spring<IntOffset>(
        dampingRatio = 0.74f,
        stiffness = Spring.StiffnessMediumLow
    )
}

/**
 * Coordinates PixelPlay / Material 3 Expressive horizontal wave physics across neighboring buttons.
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
            delay(185L)
            state.activeIndex = -1
        }
    }
    return state
}

internal fun computeNeighborWaveTargets(
    index: Int,
    activeIndex: Int,
    isHolding: Boolean,
    enabled: Boolean,
    pressedScale: Float = 1.12f
): Pair<Float, Float> {
    if (!enabled) return 1f to 0f
    if (isHolding) return pressedScale to 0f
    if (activeIndex < 0) return 1f to 0f

    val delta = index - activeIndex
    val absDelta = abs(delta)
    return when (absDelta) {
        0 -> 1.07f to 0f
        1 -> 1f to (delta * 6.5f)
        2 -> 1f to ((if (delta > 0) 1f else -1f) * 2.5f)
        else -> 1f to 0f
    }
}

fun Modifier.neighborBounce(
    state: NeighborBounceState,
    index: Int,
    enabled: Boolean = true,
    pressedScale: Float = 1.12f
): Modifier = composed {
    var isHolding by remember { mutableStateOf(false) }
    val density = LocalDensity.current.density

    val (targetScale, targetOffsetXDp) = computeNeighborWaveTargets(
        index = index,
        activeIndex = state.activeIndex,
        isHolding = isHolding,
        enabled = enabled,
        pressedScale = pressedScale
    )

    val scaleAnim = animateFloatAsState(
        targetValue = targetScale,
        animationSpec = StudioMotion.pixelPlayWaveSpring(),
        label = "neighborWaveScale"
    )
    val txAnim = animateFloatAsState(
        targetValue = targetOffsetXDp,
        animationSpec = StudioMotion.pixelPlayWaveSpring(),
        label = "neighborWaveTx"
    )

    this
        .graphicsLayer {
            val s = scaleAnim.value
            scaleX = s
            scaleY = s
            translationX = txAnim.value * density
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
                try {
                    waitForUpOrCancellation()
                } finally {
                    isHolding = false
                }
            }
        }
}

/**
 * Adds smooth GPU-composited tactile spring squish on tap without recompositions per frame.
 */
fun Modifier.expressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scaleAnim = animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = StudioMotion.jellySpring(),
        label = "expressivePressScale"
    )
    this
        .graphicsLayer {
            val s = scaleAnim.value
            scaleX = s
            scaleY = s
        }
        .pointerInput(enabled) {
            if (!enabled) {
                isPressed = false
                return@pointerInput
            }
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    isPressed = false
                }
            }
        }
}

/**
 * Material 3 Expressive morphing corner shape that smoothly springs between [restingRadius]
 * and [activeRadius] (e.g. squircle <-> pill or pill <-> rounded square).
 */
@Composable
fun rememberMorphingCornerShape(
    selected: Boolean,
    unselectedRadius: Dp = 14.dp,
    selectedRadius: Dp = 26.dp
): RoundedCornerShape {
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) selectedRadius else unselectedRadius,
        animationSpec = StudioMotion.snappySpring(),
        label = "morphingCornerRadius"
    )
    return RoundedCornerShape(cornerRadius)
}

/**
 * Computes smoothly animated corner radii for a Material 3 Expressive connected button group item:
 * outer edges stay pill-rounded, inner seams tighten, and the active item springs into a full capsule.
 */
@Composable
fun rememberExpressiveGroupShape(
    index: Int,
    count: Int,
    selected: Boolean,
    pressed: Boolean = false,
    outerRadius: Dp = 22.dp,
    innerRadius: Dp = 7.dp,
    selectedRadius: Dp = 24.dp,
    pressedRadius: Dp = 12.dp
): RoundedCornerShape {
    val isFirst = index == 0
    val isLast = index == count - 1
    val targetStart = when {
        pressed -> pressedRadius
        selected -> selectedRadius
        isFirst -> outerRadius
        else -> innerRadius
    }
    val targetEnd = when {
        pressed -> pressedRadius
        selected -> selectedRadius
        isLast -> outerRadius
        else -> innerRadius
    }
    val startR by animateDpAsState(targetStart, StudioMotion.snappySpring(), label = "groupStartR")
    val endR by animateDpAsState(targetEnd, StudioMotion.snappySpring(), label = "groupEndR")
    return RoundedCornerShape(
        topStart = startR,
        bottomStart = startR,
        topEnd = endR,
        bottomEnd = endR
    )
}

/**
 * Material 3 Expressive filled button that morphs its corner radius from pill to squircle on press
 * with tactile spring squish and zero heavy blur overhead.
 */
@Composable
fun ExpressiveMorphButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restingRadius: Dp = 28.dp,
    pressedRadius: Dp = 12.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (enabled && isPressed) pressedRadius else restingRadius,
        animationSpec = StudioMotion.snappySpring(),
        label = "morphBtnCorner"
    )
    val scaleAnim = animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.955f else 1f,
        animationSpec = StudioMotion.jellySpring(),
        label = "morphBtnScale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = contentPadding,
        modifier = modifier.graphicsLayer {
            val s = scaleAnim.value
            scaleX = s
            scaleY = s
        },
        content = content
    )
}

/**
 * Material 3 Expressive tonal button that morphs its corner radius on press with elastic feedback.
 */
@Composable
fun ExpressiveMorphTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restingRadius: Dp = 24.dp,
    pressedRadius: Dp = 11.dp,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (enabled && isPressed) pressedRadius else restingRadius,
        animationSpec = StudioMotion.snappySpring(),
        label = "morphTonalCorner"
    )
    val scaleAnim = animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.95f else 1f,
        animationSpec = StudioMotion.jellySpring(),
        label = "morphTonalScale"
    )
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = contentPadding,
        modifier = modifier.graphicsLayer {
            val s = scaleAnim.value
            scaleX = s
            scaleY = s
        },
        content = content
    )
}

/**
 * Material 3 Expressive outlined button that morphs its corner radius on press.
 */
@Composable
fun ExpressiveMorphOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restingRadius: Dp = 24.dp,
    pressedRadius: Dp = 11.dp,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (enabled && isPressed) pressedRadius else restingRadius,
        animationSpec = StudioMotion.snappySpring(),
        label = "morphOutlinedCorner"
    )
    val scaleAnim = animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.95f else 1f,
        animationSpec = StudioMotion.jellySpring(),
        label = "morphOutlinedScale"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        border = border,
        contentPadding = contentPadding,
        modifier = modifier.graphicsLayer {
            val s = scaleAnim.value
            scaleX = s
            scaleY = s
        },
        content = content
    )
}

/**
 * Reusable Material 3 Expressive selectable pill/card surface that smoothly morphs corners,
 * tint, border, and press scale on every interaction.
 */
@Composable
fun ExpressiveMorphPill(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unselectedRadius: Dp = 14.dp,
    selectedRadius: Dp = 24.dp,
    pressedRadius: Dp = 10.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    selectedBorderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
    content: @Composable RowScope.(tint: Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = when {
            isPressed -> pressedRadius
            selected -> selectedRadius
            else -> unselectedRadius
        },
        animationSpec = StudioMotion.snappySpring(),
        label = "morphPillCorner"
    )
    val scaleAnim = animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = StudioMotion.jellySpring(),
        label = "morphPillScale"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else containerColor,
        animationSpec = tween(180),
        label = "morphPillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) selectedContentColor else contentColor,
        animationSpec = tween(180),
        label = "morphPillFg"
    )
    val stroke by animateColorAsState(
        targetValue = if (selected) selectedBorderColor else borderColor,
        animationSpec = tween(180),
        label = "morphPillBorder"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        border = BorderStroke(if (selected) 1.2.dp else 1.dp, stroke),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            content(fg)
        }
    }
}

/**
 * Animated Material 3 Expressive pill/squircle icon button that morphs corners,
 * animates container & tint colors, and squishes tactilely when pressed or active.
 */
@Composable
fun ExpressiveMorphIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    visualSize: Dp = 40.dp,
    restingRadius: Dp = 20.dp,
    selectedRadius: Dp = 13.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    border: BorderStroke? = null,
    content: @Composable BoxScope.(tint: Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morphedRadius by animateDpAsState(
        targetValue = when {
            !enabled -> restingRadius
            isPressed -> 11.dp
            selected -> selectedRadius
            else -> restingRadius
        },
        animationSpec = StudioMotion.snappySpring(),
        label = "morphIconBtnRadius"
    )
    val scaleAnim = animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.88f
            selected -> 1.04f
            else -> 1f
        },
        animationSpec = StudioMotion.jellySpring(),
        label = "morphIconBtnScale"
    )
    val animatedBg by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else containerColor,
        animationSpec = tween(200),
        label = "morphIconBtnBg"
    )
    val animatedTint by animateColorAsState(
        targetValue = when {
            !enabled -> contentColor.copy(alpha = 0.38f)
            selected -> selectedContentColor
            else -> contentColor
        },
        animationSpec = tween(200),
        label = "morphIconBtnTint"
    )

    val visualShape = RoundedCornerShape(morphedRadius)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .graphicsLayer {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = visualShape,
            color = animatedBg,
            contentColor = animatedTint,
            border = border,
            modifier = Modifier
                .size(visualSize)
                .clip(visualShape)
                .indication(interactionSource, ripple(bounded = true))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                content(animatedTint)
            }
        }
    }
}

/**
 * Pure obsidian / clean surface backdrop with zero blue glow.
 */
@Composable
fun StudioAmbientBlurBackdrop(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val topColor = if (isDark) Color.Black else Color(0xFFF9FAFC)
    val midColor = if (isDark) Color(0xFF040507) else Color(0xFFF2F5FA)
    val bottomColor = if (isDark) Color.Black else Color(0xFFF7F9FC)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor)
                )
            )
    )
}

/**
 * Material 3 Expressive living kinetic backdrop featuring multiple smoothly orbiting,
 * counter-rotating geometric shapes (WavyCircle, Clover, ScallopFlower, Pinwheel, Cookie7,
 * GemDiamond, SunnyBurst) rendered strictly in GPU draw phase (`graphicsLayer`) with clean
 * tonal contrast (zero muddy blue glow in dark obsidian mode).
 */
@Composable
fun StudioKineticShapesBackdrop(
    enabled: Boolean = true,
    intensity: Float = 1f,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary

    val infinite = rememberInfiniteTransition(label = "kineticShapesBackdrop")
    val slowSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kineticSlowSpin"
    )
    val reverseSpin by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 38_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kineticReverseSpin"
    )
    val orbitPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kineticOrbitPhase"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kineticBreathe"
    )

    val density = LocalDensity.current.density
    val baseAlpha = (if (isDark) 0.11f else 0.18f) * intensity.coerceIn(0.2f, 1.3f)
    val neutralTone = if (isDark) Color(0xFF14171F) else MaterialTheme.colorScheme.surfaceContainerHigh

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // 1. Top-right slowly spinning ScallopFlower
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(200.dp)
                .graphicsLayer {
                    translationX = wPx * 0.18f + cos(orbitPhase) * 12f * density
                    translationY = -hPx * 0.04f + sin(orbitPhase) * 10f * density
                    rotationZ = slowSpin
                    scaleX = breathe
                    scaleY = breathe
                }
                .clip(ExpressiveShapes.ScallopFlower)
                .background(primary.copy(alpha = baseAlpha * 0.85f))
        )

        // 2. Top-left drifting Clover
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(132.dp)
                .graphicsLayer {
                    translationX = -wPx * 0.12f + sin(orbitPhase) * 14f * density
                    translationY = hPx * 0.07f + cos(orbitPhase) * 12f * density
                    rotationZ = reverseSpin
                }
                .clip(ExpressiveShapes.Clover)
                .background(tertiary.copy(alpha = baseAlpha * 0.9f))
        )

        // 3. Center-left edge-anchored Pinwheel
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(96.dp)
                .graphicsLayer {
                    translationX = -wPx * 0.16f + cos(orbitPhase * 1.2f) * 10f * density
                    translationY = -hPx * 0.08f + sin(orbitPhase * 0.9f) * 12f * density
                    rotationZ = slowSpin * 1.4f
                }
                .clip(ExpressiveShapes.Pinwheel)
                .background(secondary.copy(alpha = baseAlpha * 0.65f))
        )

        // 4. Mid-right edge-anchored GemDiamond
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(88.dp)
                .graphicsLayer {
                    translationX = wPx * 0.15f + sin(orbitPhase * 1.1f) * 10f * density
                    translationY = hPx * 0.12f - cos(orbitPhase) * 12f * density
                    rotationZ = reverseSpin * 1.2f
                    scaleX = 2.02f - breathe
                    scaleY = 2.02f - breathe
                }
                .clip(ExpressiveShapes.GemDiamond)
                .background(neutralTone.copy(alpha = if (isDark) 0.45f * intensity else 0.62f * intensity))
        )

        // 5. Bottom-left SunnyBurst
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(172.dp)
                .graphicsLayer {
                    translationX = -wPx * 0.16f + cos(orbitPhase * 0.8f) * 12f * density
                    translationY = hPx * 0.06f + sin(orbitPhase) * 10f * density
                    rotationZ = reverseSpin * 0.8f
                }
                .clip(ExpressiveShapes.SunnyBurst)
                .background(tertiary.copy(alpha = baseAlpha * 0.75f))
        )

        // 6. Bottom-right Cookie7
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(148.dp)
                .graphicsLayer {
                    translationX = wPx * 0.14f - sin(orbitPhase) * 12f * density
                    translationY = hPx * 0.04f - cos(orbitPhase * 1.1f) * 12f * density
                    rotationZ = slowSpin * 0.9f
                    scaleX = breathe
                    scaleY = breathe
                }
                .clip(ExpressiveShapes.Cookie7)
                .background(primary.copy(alpha = baseAlpha * 0.75f))
        )
    }
}

enum class FrostedSurfaceStyle(
    val blurRadius: Dp,
    val darkAlpha: Float,
    val lightAlpha: Float,
    val topHighlightAlphaDark: Float,
    val topHighlightAlphaLight: Float
) {
    CHROME_BAR(0.dp, 0.92f, 0.96f, 0.04f, 0.55f),
    SHEET_SURFACE(0.dp, 0.96f, 0.98f, 0.045f, 0.60f),
    FLOATING_PILL(0.dp, 0.90f, 0.95f, 0.055f, 0.55f),
    GLASS_CARD(0.dp, 0.92f, 0.96f, 0.04f, 0.48f),
    MODAL_SCRIM(0.dp, 0.97f, 0.98f, 0.05f, 0.60f)
}

/**
 * High-performance Material 3 tonal surface backdrop (zero RenderEffect blur passes for 120fps).
 */
@Composable
fun StudioFrostedChromeBackdrop(
    enabled: Boolean,
    baseColor: Color,
    modifier: Modifier = Modifier,
    style: FrostedSurfaceStyle = FrostedSurfaceStyle.CHROME_BAR,
    shape: Shape = androidx.compose.ui.graphics.RectangleShape,
    tintAccent: Color = MaterialTheme.colorScheme.primary
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    if (!enabled) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .clip(shape)
                .background(baseColor)
        )
        return
    }

    val surfaceBase = if (isDark) {
        val darkTone = when (style) {
            FrostedSurfaceStyle.CHROME_BAR -> Color(0xFF0A0C10)
            FrostedSurfaceStyle.SHEET_SURFACE -> Color(0xFF101319)
            FrostedSurfaceStyle.FLOATING_PILL -> Color(0xFF141820)
            FrostedSurfaceStyle.GLASS_CARD -> Color(0xFF11141B)
            FrostedSurfaceStyle.MODAL_SCRIM -> Color(0xFF151922)
        }
        darkTone.copy(alpha = style.darkAlpha)
    } else {
        baseColor.copy(alpha = style.lightAlpha)
    }
    val edgeHighlight = if (isDark) {
        Color.White.copy(alpha = style.topHighlightAlphaDark)
    } else {
        Color.White.copy(alpha = style.topHighlightAlphaLight)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(surfaceBase)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(edgeHighlight, Color.Transparent),
                        endY = size.height * 0.45f
                    )
                )
            }
    )
}

/**
 * Zero-cost no-op replacement for heavy full-screen RenderEffect modal blur.
 * Modals use crisp M3 Expressive scrim + tonal elevation + spring motion instead.
 */
fun Modifier.studioModalBackdropBlur(enabled: Boolean): Modifier = this

fun Modifier.studioShimmer(
    enabled: Boolean = true,
    baseColor: Color? = null,
    highlightColor: Color? = null
): Modifier = composed {
    if (!enabled) return@composed this
    val resolvedBase = baseColor ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val resolvedHighlight = highlightColor ?: MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f)
    val transition = rememberInfiniteTransition(label = "studioShimmer")
    val phaseState = transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    return@composed this.drawBehind {
        val p = phaseState.value
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val startX = (p - 0.45f) * w
        val endX = (p + 0.45f) * w
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(resolvedBase, resolvedHighlight, resolvedBase),
                start = Offset(startX, 0f),
                end = Offset(endX, h)
            )
        )
    }
}

@Composable
fun StudioSkeletonPulseRow(
    modifier: Modifier = Modifier,
    height: Dp = 54.dp,
    shape: Shape = ExpressiveShapes.SettingsCard
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .studioShimmer()
    )
}

/**
 * Expressive geometric badge container with subtle living rotation/breathing animation rendered in GPU draw phase.
 */
@Composable
fun ExpressiveLivingShapeBadge(
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    border: BorderStroke? = null,
    animateRotation: Boolean = true,
    continuousSpin: Boolean = false,
    rotationDegreesAmplitude: Float = 8f,
    content: @Composable BoxScope.() -> Unit
) {
    val angleState = if (animateRotation) {
        val transition = rememberInfiniteTransition(label = "expressiveBadgeBreath")
        if (continuousSpin) {
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 18_000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "badgeSpin"
            )
        } else {
            transition.animateFloat(
                initialValue = -rotationDegreesAmplitude,
                targetValue = rotationDegreesAmplitude,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "badgeAngle"
            )
        }
    } else {
        null
    }

    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = angleState?.value ?: 0f
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                rotationZ = -(angleState?.value ?: 0f)
            },
            content = content
        )
    }
}

fun Modifier.floatingDrift(
    amplitudeDp: Float = 5f,
    durationMs: Int = 3800,
    phaseReverse: Boolean = false,
    rotationAmplitudeDeg: Float = 2.5f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "floatingDrift")
    val progressState = transition.animateFloat(
        initialValue = if (phaseReverse) 1f else -1f,
        targetValue = if (phaseReverse) -1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY"
    )
    val density = LocalDensity.current.density
    this.graphicsLayer {
        val p = progressState.value
        translationY = p * amplitudeDp * density
        rotationZ = p * rotationAmplitudeDeg
    }
}

@Composable
fun ExpressiveStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!visible) {
            delay((index.coerceAtMost(8) * 32L))
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = StudioMotion.cardEnterTransition,
        modifier = modifier
    ) {
        content()
    }
}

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

@Composable
fun GeminiPulseDot(
    color: Color = MaterialTheme.colorScheme.tertiary,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "pulseDot")
    val scaleState = transition.animateFloat(
        initialValue = 0.80f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 880, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
                alpha = (s - 0.80f) / 0.44f * 0.42f + 0.58f
            }
            .clip(CircleShape)
            .background(color)
    )
}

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
            val density = LocalDensity.current
            val segmentWidthPx = with(density) { segmentWidth.toPx() }
            val indicatorOffsetPx by animateFloatAsState(
                targetValue = segmentWidthPx * clampedIndex,
                animationSpec = StudioMotion.snappySpring(),
                label = "segmentedIndicatorOffsetPx"
            )

            Box(
                modifier = Modifier
                    .graphicsLayer { translationX = indicatorOffsetPx }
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
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .expressivePress(pressedScale = 0.94f)
                            .clickable { onSelectIndex(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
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

@Composable
fun rememberAnimatedCounter(target: Int): Int {
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = StudioMotion.gentleSpatialSpring(),
        label = "animatedCounter"
    )
    return animated
}

@Composable
fun ExpressiveBetaBadge(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f),
    contentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer,
    dotColor: Color = GeminiEmerald
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GeminiPulseDot(color = dotColor, size = 6.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = ExpressiveShapes.Pill,
            color = containerColor,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.20f)),
            modifier = modifier
                .minimumInteractiveComponentSize()
                .expressivePress(pressedScale = 0.93f)
        ) {
            content()
        }
    } else {
        Surface(
            shape = ExpressiveShapes.Pill,
            color = containerColor,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.20f)),
            modifier = modifier
        ) {
            content()
        }
    }
}

@Composable
fun ExpressiveFrostedSectionCard(
    blurEnabled: Boolean,
    modifier: Modifier = Modifier,
    style: FrostedSurfaceStyle = FrostedSurfaceStyle.GLASS_CARD,
    shape: Shape = ExpressiveShapes.SettingsCard,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            StudioFrostedChromeBackdrop(
                enabled = blurEnabled,
                baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
                style = style,
                shape = shape,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
fun ExpressiveDialogSurface(
    onDismissRequest: () -> Unit,
    blurEnabled: Boolean = true,
    maxWidth: Dp = 460.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }

        val backdropInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = backdropInteraction,
                        indication = null,
                        onClick = onDismissRequest
                    )
            )
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(170)) + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = StudioMotion.expressiveSpatialSpring()
                ),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.94f)
            ) {
                val innerInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    ),
                    tonalElevation = 0.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxWidth)
                        .clip(RoundedCornerShape(30.dp))
                        .clickable(
                            interactionSource = innerInteraction,
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        StudioFrostedChromeBackdrop(
                            enabled = blurEnabled,
                            baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            style = FrostedSurfaceStyle.MODAL_SCRIM,
                            shape = RoundedCornerShape(30.dp),
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            content = content
                        )
                    }
                }
            }
        }
    }
}
