// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.Matrix
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compose Shape driven by an AndroidX Graphics Shapes [Morph].
 * Normalizes and scales the polygon path from [0f..1f] bounds to fill the target size.
 */
class MorphPolygonShape(
    private val morph: Morph,
    private val percentage: Float,
) : Shape {
    private val matrix = Matrix()
    private val androidPath = android.graphics.Path()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        androidPath.reset()
        morph.toPath(progress = percentage.coerceIn(0f, 1f), path = androidPath)
        matrix.reset()
        matrix.setScale(size.width, size.height)
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

/**
 * Category icon badge that starts as MaterialShapes.Cookie9Sided and smoothly morphs into
 * MaterialShapes.Circle when selected or pressed using M3 Expressive spring physics.
 * When reduced motion is active, the shape snaps immediately.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MorphingCategoryBadge(
    @DrawableRes iconRes: Int,
    containerColor: Color,
    iconTint: Color,
    morphedToCircle: Boolean,
    sizeDp: Int = 42,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    modifier: Modifier = Modifier,
) {
    val morph =
        remember {
            Morph(
                start = MaterialShapes.Cookie9Sided,
                end = MaterialShapes.Circle,
            )
        }
    val morphProgress by animateFloatAsState(
        targetValue = if (morphedToCircle) 1f else 0f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "category_badge_morph",
    )
    val shape = remember(morph, morphProgress) { MorphPolygonShape(morph, morphProgress) }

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
 * Soft filter-chip silhouette that morphs smoothly between a clean stadium pill (0f)
 * and a light scalloped cookie pill (1f) without cramping horizontal text labels.
 */
class PillToCookieChipShape(
    private val morphProgress: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val p = morphProgress.coerceIn(0f, 1f)
        val w = size.width
        val h = size.height
        val r = h / 2f
        val path = Path()

        if (p <= 0.01f || w <= h * 0.6f) {
            path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 0f,
                    top = 0f,
                    right = w,
                    bottom = h,
                    radiusX = r,
                    radiusY = r,
                ),
            )
            return Outline.Generic(path)
        }

        // Subtle scalloped cookie amplitude along the pill perimeter
        val amp = (h * 0.065f) * p
        val straightHalf = ((w - h) / 2f).coerceAtLeast(0f)
        val cx = w / 2f
        val cy = h / 2f
        val topSteps = (straightHalf / 6f).toInt().coerceIn(4, 16)
        val arcSteps = 20

        // Top edge left-to-right with gentle wave
        val startX = r
        val endX = w - r
        for (i in 0..topSteps) {
            val t = i / topSteps.toFloat()
            val x = startX + (endX - startX) * t
            val wave = sin(t * PI * 3.0).toFloat() * amp
            val y = wave.coerceAtLeast(0f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        // Right semicircle with subtle scallop
        for (i in 1..arcSteps) {
            val theta = -PI / 2.0 + (PI * i / arcSteps)
            val wave = cos(theta * 4.0).toFloat() * amp * 0.85f
            val rad = r - amp * 0.4f + wave
            path.lineTo(endX + rad * cos(theta).toFloat(), cy + rad * sin(theta).toFloat())
        }
        // Bottom edge right-to-left with gentle wave
        for (i in 1..topSteps) {
            val t = i / topSteps.toFloat()
            val x = endX - (endX - startX) * t
            val wave = sin(t * PI * 3.0).toFloat() * amp
            val y = (h - wave).coerceAtMost(h)
            path.lineTo(x, y)
        }
        // Left semicircle with subtle scallop
        for (i in 1..arcSteps) {
            val theta = PI / 2.0 + (PI * i / arcSteps)
            val wave = cos(theta * 4.0).toFloat() * amp * 0.85f
            val rad = r - amp * 0.4f + wave
            path.lineTo(startX + rad * cos(theta).toFloat(), cy + rad * sin(theta).toFloat())
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Centered Material 3 Expressive LoadingIndicator with "Lendo arquivos..." label.
 * When [isLoading] transitions from true to false, morphs the indicator into a checkmark
 * and fades out cleanly. Falls back to fade-only when reduced motion is active.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveScanLoadingOverlay(
    isLoading: Boolean,
    label: String = "Lendo arquivos...",
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    modifier: Modifier = Modifier,
) {
    var wasLoading by remember { mutableStateOf(false) }
    var showCompletionCheck by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading) {
        if (isLoading) {
            wasLoading = true
            showCompletionCheck = false
        } else if (wasLoading) {
            wasLoading = false
            showCompletionCheck = true
            delay(if (animationsEnabled) 650L else 350L)
            showCompletionCheck = false
        }
    }

    val visible = isLoading || showCompletionCheck
    val checkMorph =
        remember {
            Morph(
                start = MaterialShapes.Cookie9Sided,
                end = MaterialShapes.Circle,
            )
        }
    val completionProgress by animateFloatAsState(
        targetValue = if (showCompletionCheck) 1f else 0f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "scan_complete_morph",
    )
    val badgeShape = remember(checkMorph, completionProgress) { MorphPolygonShape(checkMorph, completionProgress) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(if (animationsEnabled) tween(180) else snap()),
        exit = fadeOut(if (animationsEnabled) tween(320) else snap()),
        modifier = modifier,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading && !showCompletionCheck) {
                    if (animationsEnabled) {
                        LoadingIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                    } else {
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(badgeShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                        )
                    }
                } else {
                    val scale =
                        if (animationsEnabled) {
                            0.85f + 0.15f * completionProgress
                        } else {
                            1f
                        }
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(badgeShape)
                                .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Leitura concluída",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
            Text(
                text = if (showCompletionCheck && !isLoading) "Pronto" else label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Cached 16.dp top scroll fade gradient so list items glide beneath headers without a harsh cut.
 * Uses [drawWithCache] so the vertical [Brush] is only allocated when dimensions or color change.
 */
@Composable
fun TopScrollFadeEdge(
    canvasColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(16.dp)
                .drawWithCache {
                    val fadeBrush =
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to canvasColor,
                                    1.0f to Color.Transparent,
                                ),
                        )
                    onDrawBehind {
                        drawRect(brush = fadeBrush)
                    }
                },
    )
}

/**
 * Cached 16.dp bottom scroll fade gradient so scrolling text glides behind floating bottom bars
 * without a harsh horizontal cut.
 */
@Composable
fun BottomScrollFadeEdge(
    canvasColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(16.dp)
                .drawWithCache {
                    val fadeBrush =
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to Color.Transparent,
                                    1.0f to canvasColor,
                                ),
                        )
                    onDrawBehind {
                        drawRect(brush = fadeBrush)
                    }
                },
    )
}
