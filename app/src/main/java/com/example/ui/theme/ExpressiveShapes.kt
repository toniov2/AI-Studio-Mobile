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
 * Android 17 / Material 3 Expressive geometric shapes for varied visual rhythm across badges,
 * avatars, starter cards, and interactive surfaces.
 */
object ExpressiveShapes {

    /** Soft superellipse (squircle) used for app marks, avatars, and tool badges. */
    val Squircle: Shape = SuperellipseShape(exponent = 3.2f)

    /** 4-lobed clover geometry inspired by Android 17 / M3 Expressive badges. */
    val Clover: Shape = PolarHarmonicShape(lobes = 4, depth = 0.17f, phaseRad = PI / 4.0)

    /** 8-petal scalloped cookie/flower badge shape. */
    val ScallopFlower: Shape = PolarHarmonicShape(lobes = 8, depth = 0.095f, phaseRad = 0.0)

    /** 6-petal soft flower badge shape. */
    val SoftHexFlower: Shape = PolarHarmonicShape(lobes = 6, depth = 0.11f, phaseRad = PI / 6.0)

    /** Rotated diamond/gem with smooth rounded tips. */
    val GemDiamond: Shape = PolarHarmonicShape(lobes = 4, depth = 0.12f, phaseRad = 0.0)

    /** Architectural arch dome shape (rounded dome top, structured soft bottom). */
    val ArchDome: Shape = RoundedCornerShape(
        topStartPercent = 48,
        topEndPercent = 48,
        bottomEndPercent = 20,
        bottomStartPercent = 20
    )

    /** PixelPlay-style stacked settings card radius. */
    val SettingsCard: Shape = RoundedCornerShape(22.dp)

    /** Thick stadium capsule shape for action pills, tabs, and starter rows. */
    val Pill: Shape = CircleShape
}

private class SuperellipseShape(
    private val exponent: Float = 3.2f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val rx = size.width / 2f
        val ry = size.height / 2f
        if (rx <= 0f || ry <= 0f) return Outline.Generic(path)

        val steps = 64
        val invExp = 2f / exponent
        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val cosT = cos(theta).toFloat()
            val sinT = sin(theta).toFloat()
            val x = rx + rx * sign(cosT) * abs(cosT).pow(invExp)
            val y = ry + ry * sign(sinT) * abs(sinT).pow(invExp)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private class PolarHarmonicShape(
    private val lobes: Int,
    private val depth: Float,
    private val phaseRad: Double = 0.0
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = min(cx, cy) * (1f - depth)
        if (baseRadius <= 0f) return Outline.Generic(path)

        val steps = 96
        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseRadius * (1f + depth * cos(lobes * theta + phaseRad).toFloat())
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
