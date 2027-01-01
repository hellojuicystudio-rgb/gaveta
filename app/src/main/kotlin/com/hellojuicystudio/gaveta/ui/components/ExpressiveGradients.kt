// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Pure Compose depth gradient for M3 Expressive cards (category, origin, and suggestion cards).
 *
 * Draws three layered, blur-free brushes derived strictly from the card's own tonal family:
 * 1. Base vertical gradient from container tone to one step darker at the base.
 * 2. Soft upper-third radial glow using the family's primary tone (20%–30% alpha) with wide
 *    falloff so no hard cut appears along card borders.
 * 3. Subtle bottom fade toward the lighter tone of the family to separate text from buttons.
 *
 * Respects reduced-motion settings by keeping gradients visible while disabling glow animation.
 */
@Composable
fun Modifier.expressiveDepthGradient(
    containerColor: Color,
    primaryColor: Color,
    onPrimaryColor: Color,
    isDark: Boolean,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    isPressed: Boolean = false,
    pulseGlow: Boolean = false,
): Modifier {
    val pulseAlpha =
        if (animationsEnabled && pulseGlow) {
            val transition = rememberInfiniteTransition(label = "expressive_glow_pulse")
            val animated by transition.animateFloat(
                initialValue = 0.20f,
                targetValue = 0.26f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(durationMillis = 3600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                label = "expressive_glow_alpha",
            )
            animated
        } else {
            0.21f
        }

    val targetGlowAlpha =
        when {
            !animationsEnabled -> 0.21f
            isPressed -> 0.29f
            else -> pulseAlpha
        }

    val glowAlpha by animateFloatAsState(
        targetValue = targetGlowAlpha,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "expressive_depth_glow_alpha",
    )

    val darkerStep =
        if (isDark) {
            lerp(containerColor, onPrimaryColor, 0.42f)
        } else {
            lerp(containerColor, primaryColor, 0.14f)
        }

    val lighterStep =
        if (isDark) {
            lerp(containerColor, primaryColor, 0.24f)
        } else {
            lerp(containerColor, Color.White, 0.48f)
        }

    val baseMid = lerp(containerColor, darkerStep, 0.35f)
    val bottomFadeAlpha = if (isDark) 0.22f else 0.42f

    return this.drawWithCache {
        val baseVertical =
            Brush.verticalGradient(
                colorStops =
                    arrayOf(
                        0.0f to containerColor,
                        0.55f to baseMid,
                        1.0f to darkerStep,
                    ),
            )

        val radialRadius = maxOf(size.width, size.height) * 0.96f
        val radialGlow =
            Brush.radialGradient(
                colorStops =
                    arrayOf(
                        0.0f to primaryColor.copy(alpha = glowAlpha),
                        0.52f to primaryColor.copy(alpha = glowAlpha * 0.36f),
                        1.0f to Color.Transparent,
                    ),
                center = Offset(size.width * 0.5f, size.height * 0.28f),
                radius = radialRadius.coerceAtLeast(1f),
            )

        val bottomFade =
            Brush.verticalGradient(
                colorStops =
                    arrayOf(
                        0.58f to Color.Transparent,
                        1.0f to lighterStep.copy(alpha = bottomFadeAlpha),
                    ),
            )

        onDrawBehind {
            drawRect(brush = baseVertical)
            drawRect(brush = radialGlow)
            drawRect(brush = bottomFade)
        }
    }
}
