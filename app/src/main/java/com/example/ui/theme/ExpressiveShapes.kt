package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Android 16/17 Material 3 Expressive geometric shapes for varied visual rhythm across
 * kinetic backdrops, hero marks, badges, avatars, starter cards, and interactive surfaces.
 */
object ExpressiveShapes {

    /** Soft superellipse (squircle) used for app marks, avatars, and tool badges. */
    val Squircle: Shape = SuperellipseShape(exponent = 3.2f)

    /** Tighter sculptural squircle for interactive action chips. */
    val TightSquircle: Shape = SuperellipseShape(exponent = 4.2f)

    /** 4-lobed clover geometry inspired by Android 17 / M3 Expressive badges. */
    val Clover: Shape = PolarHarmonicShape(lobes = 4, depth = 0.17f, phaseRad = PI / 4.0)

    /** 8-petal scalloped cookie/flower badge shape. */
    val ScallopFlower: Shape = PolarHarmonicShape(lobes = 8, depth = 0.095f, phaseRad = 0.0)

    /** 7-petal organic M3 Expressive cookie badge. */
    val Cookie7: Shape = PolarHarmonicShape(lobes = 7, depth = 0.105f, phaseRad = 0.0)

    /** 6-petal soft flower badge shape. */
    val SoftHexFlower: Shape = PolarHarmonicShape(lobes = 6, depth = 0.11f, phaseRad = PI / 6.0)

    /** 12-petal fluid wavy circle for hero halos and status pills. */
    val WavyCircle: Shape = PolarHarmonicShape(lobes = 12, depth = 0.065f, phaseRad = 0.0)

    /** Rotated diamond/gem with smooth rounded tips. */
    val GemDiamond: Shape = PolarHarmonicShape(lobes = 4, depth = 0.12f, phaseRad = 0.0)

    /** 4-blade twisted pinwheel badge for dynamic AI motion cues. */
    val Pinwheel: Shape = PinwheelShape(blades = 4, depth = 0.16f, twistRad = 0.55)

    /** Architectural arch dome shape (rounded dome top, structured soft bottom). */
    val ArchDome: Shape = RoundedCornerShape(
        topStartPercent = 48,
        topEndPercent = 48,
        bottomEndPercent = 20,
        bottomStartPercent = 20
    )

    /** 10-lobed playful starburst pill shape for Beta & AI highlights. */
    val Starburst: Shape = PolarHarmonicShape(lobes = 10, depth = 0.085f, phaseRad = 0.0)

    /** 14-ray sunny starburst for kinetic hero backgrounds. */
    val SunnyBurst: Shape = PolarHarmonicShape(lobes = 14, depth = 0.07f, phaseRad = 0.0)

    /** Soft asymmetric shield/pebble shape. */
    val Pebble: Shape = RoundedCornerShape(
        topStart = 24.dp,
        topEnd = 10.dp,
        bottomEnd = 24.dp,
        bottomStart = 14.dp
    )

    /** Expressive stacked settings card radius. */
    val SettingsCard: Shape = RoundedCornerShape(24.dp)

    /** Thick stadium capsule shape for action pills, tabs, and starter rows. */
    val Pill: Shape = CircleShape
}

private class SuperellipseShape(
    exponent: Float = 3.2f
) : Shape {
    private val steps = 40
    private val unitX = FloatArray(steps)
    private val unitY = FloatArray(steps)

    init {
        val invExp = 2f / exponent
        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val cosT = cos(theta).toFloat()
            val sinT = sin(theta).toFloat()
            unitX[i] = sign(cosT) * abs(cosT).pow(invExp)
            unitY[i] = sign(sinT) * abs(sinT).pow(invExp)
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val rx = size.width * 0.5f
        val ry = size.height * 0.5f
        if (rx <= 0f || ry <= 0f) return Outline.Generic(path)

        path.moveTo(rx + rx * unitX[0], ry + ry * unitY[0])
        for (i in 1 until steps) {
            path.lineTo(rx + rx * unitX[i], ry + ry * unitY[i])
        }
        path.close()
        return Outline.Generic(path)
    }
}

private class PolarHarmonicShape(
    lobes: Int,
    private val depth: Float,
    phaseRad: Double = 0.0
) : Shape {
    private val steps = 56
    private val scale = 1f - depth
    private val unitX = FloatArray(steps)
    private val unitY = FloatArray(steps)

    init {
        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val r = scale * (1f + depth * cos(lobes * theta + phaseRad).toFloat())
            unitX[i] = r * cos(theta).toFloat()
            unitY[i] = r * sin(theta).toFloat()
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val radius = min(cx, cy)
        if (radius <= 0f) return Outline.Generic(path)

        path.moveTo(cx + radius * unitX[0], cy + radius * unitY[0])
        for (i in 1 until steps) {
            path.lineTo(cx + radius * unitX[i], cy + radius * unitY[i])
        }
        path.close()
        return Outline.Generic(path)
    }
}

private class PinwheelShape(
    blades: Int = 4,
    private val depth: Float = 0.16f,
    twistRad: Double = 0.55
) : Shape {
    private val steps = 56
    private val scale = 1f - depth
    private val unitX = FloatArray(steps)
    private val unitY = FloatArray(steps)

    init {
        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val wave = cos(blades * theta + twistRad * sin(blades * theta))
            val r = scale * (1f + depth * wave.toFloat())
            unitX[i] = r * cos(theta).toFloat()
            unitY[i] = r * sin(theta).toFloat()
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val radius = min(cx, cy)
        if (radius <= 0f) return Outline.Generic(path)

        path.moveTo(cx + radius * unitX[0], cy + radius * unitY[0])
        for (i in 1 until steps) {
            path.lineTo(cx + radius * unitX[i], cy + radius * unitY[i])
        }
        path.close()
        return Outline.Generic(path)
    }
}
