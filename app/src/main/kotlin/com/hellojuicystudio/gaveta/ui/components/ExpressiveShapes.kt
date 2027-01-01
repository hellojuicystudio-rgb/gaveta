// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

const val EMPHASIZED_DURATION_MS = 300
const val SCREEN_TRANSITION_MS = 250
const val TAB_SWITCH_FADE_MS = 150
const val REDUCED_MOTION_FADE_MS = 100
val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

/**
 * Shared Material 3 Expressive spring spec (medium damping, medium stiffness).
 */
fun <T> expressiveSpring() =
    spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

/**
 * Organic superellipse squircle shape for expressive icon containers.
 */
val SquircleShape: Shape =
    GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = cx
        val ry = cy
        val n = 3.2
        val steps = 64
        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val ct = cos(theta)
            val st = sin(theta)
            val x = cx + (rx * sign(ct) * abs(ct).pow(2.0 / n)).toFloat()
            val y = cy + (ry * sign(st) * abs(st).pow(2.0 / n)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

/**
 * Organic scalloped cookie silhouette inspired by Material 3 Expressive shapes.
 */
fun cookieShape(
    lobes: Int = 8,
    depth: Float = 0.09f,
): Shape =
    GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = minOf(cx, cy) * (1f - depth)
        val amp = minOf(cx, cy) * depth
        val steps = 96
        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseR + amp * cos(lobes * theta).toFloat()
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

/**
 * Organic flower silhouette with softer wider petals.
 */
fun flowerShape(
    petals: Int = 6,
    depth: Float = 0.14f,
): Shape =
    GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = minOf(cx, cy) * (1f - depth)
        val amp = minOf(cx, cy) * depth
        val steps = 96
        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val wave = abs(cos((petals * theta) / 2.0)).toFloat()
            val r = baseR + amp * wave
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

val Cookie8Shape: Shape = cookieShape(lobes = 8, depth = 0.09f)
val Cookie12Shape: Shape = cookieShape(lobes = 12, depth = 0.06f)
val Flower6Shape: Shape = flowerShape(petals = 6, depth = 0.13f)
val Clover4Shape: Shape = flowerShape(petals = 4, depth = 0.14f)
val OrganicPillShape: Shape = CircleShape

/**
 * Custom folder silhouette with a top-left raised tab, smooth shoulder transition,
 * and rounded body corners (default 24.dp).
 */
fun folderTabShape(
    tabWidthFraction: Float = 0.42f,
    tabHeightPx: Float = 0f,
    tabHeightDp: Float = 14f,
    cornerRadiusDp: Float = 24f,
    shoulderWidthDp: Float = 22f,
): Shape =
    object : Shape {
        override fun createOutline(
            size: androidx.compose.ui.geometry.Size,
            layoutDirection: androidx.compose.ui.unit.LayoutDirection,
            density: androidx.compose.ui.unit.Density,
        ): androidx.compose.ui.graphics.Outline {
            val w = size.width
            val h = size.height
            val rawTabH = if (tabHeightPx > 0f) tabHeightPx else with(density) { tabHeightDp.dp.toPx() }
            val tabH = rawTabH.coerceIn(0f, h * 0.35f)
            val r = with(density) { cornerRadiusDp.dp.toPx() }.coerceIn(0f, minOf(w * 0.25f, (h - tabH) * 0.45f))
            val tabR = (r * 0.72f).coerceIn(0f, tabH * 0.95f)
            val shoulder = with(density) { shoulderWidthDp.dp.toPx() }.coerceIn(4f, w * 0.25f)
            val tabEnd = (w * tabWidthFraction).coerceIn(tabR + 4f, (w - r - shoulder).coerceAtLeast(tabR + 4f))
            val bodyTopEndX = (tabEnd + shoulder).coerceAtMost(w - r)

            val path =
                androidx.compose.ui.graphics.Path().apply {
                    // Start on left edge below tab top-left corner
                    moveTo(0f, tabR)
                    // Tab top-left rounded corner
                    quadraticTo(0f, 0f, tabR, 0f)
                    // Tab top edge
                    lineTo(tabEnd - tabR * 0.3f, 0f)
                    // Smooth S-curve shoulder descending from tab top to body top edge
                    cubicTo(
                        tabEnd + shoulder * 0.22f,
                        0f,
                        tabEnd + shoulder * 0.32f,
                        tabH,
                        bodyTopEndX,
                        tabH,
                    )
                    // Body top edge to top-right corner
                    lineTo(w - r, tabH)
                    // Body top-right rounded corner
                    quadraticTo(w, tabH, w, tabH + r)
                    // Right edge
                    lineTo(w, h - r)
                    // Bottom-right rounded corner
                    quadraticTo(w, h, w - r, h)
                    // Bottom edge
                    lineTo(r, h)
                    // Bottom-left rounded corner
                    quadraticTo(0f, h, 0f, h - r)
                    close()
                }
            return androidx.compose.ui.graphics.Outline
                .Generic(path)
        }
    }

val FolderTabCardShape: Shape =
    folderTabShape(
        tabWidthFraction = 0.40f,
        tabHeightDp = 14f,
        cornerRadiusDp = 24f,
        shoulderWidthDp = 24f,
    )

val FolderTabWideCardShape: Shape =
    folderTabShape(
        tabWidthFraction = 0.30f,
        tabHeightDp = 13f,
        cornerRadiusDp = 24f,
        shoulderWidthDp = 24f,
    )

@Composable
fun OrganicIconBadge(
    @DrawableRes iconRes: Int,
    shape: Shape,
    containerColor: Color,
    iconTint: Color,
    sizeDp: Int = 44,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(sizeDp.dp)
                .clip(shape)
                .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size((sizeDp * 0.50f).dp),
        )
    }
}

/**
 * Scales the composable down to 0.97 on press and springs back with M3 Expressive physics.
 */
@Composable
fun Modifier.expressivePressScale(
    interactionSource: InteractionSource,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && animationsEnabled) 0.97f else 1f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "expressive_press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
