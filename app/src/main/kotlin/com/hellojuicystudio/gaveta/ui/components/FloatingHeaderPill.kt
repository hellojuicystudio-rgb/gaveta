// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.ui.theme.GavetaDarkSurfaceContainerHigh
import com.hellojuicystudio.gaveta.ui.theme.GavetaDarkTextPrimary
import com.hellojuicystudio.gaveta.ui.theme.GavetaDarkTextSecondary

val FloatingHeaderHeight = 56.dp
val FloatingHeaderHorizontalMargin = 16.dp
val FloatingHeaderTopMargin = 8.dp
val FloatingPillPrimaryContent = GavetaDarkTextPrimary
val FloatingPillSecondaryContent = GavetaDarkTextSecondary
private val FloatingPillBlurOverlay = Color.Black.copy(alpha = 0.85f)
private val FloatingPillSolidFallback = GavetaDarkSurfaceContainerHigh

/**
 * Holds a [GraphicsLayer] recorded from the scrolling content behind a floating pill/dock
 * so API 31+ RenderEffect blur blurs the real backdrop pixels without touching foreground text.
 */
@Stable
class BackdropBlurState(
    val graphicsLayer: GraphicsLayer,
) {
    var sourceRootOffset by mutableStateOf(Offset.Zero)
    var sourceScreenOffset by mutableStateOf(Offset.Zero)
}

/**
 * Provides the active screen's [BackdropBlurState] and blur toggle state to dropdown menus so
 * each menu blurs strictly its own popup area without ever blurring or dimming the root screen.
 */
val LocalMenuBackdropState = staticCompositionLocalOf<BackdropBlurState?> { null }
val LocalHeaderBackdropState = staticCompositionLocalOf<BackdropBlurState?> { null }
val LocalMenuBlurEnabled = staticCompositionLocalOf { false }
val LocalBlurIntensity = staticCompositionLocalOf { 0.7f }

fun scaleBlurRadiusDp(
    baseRadiusDp: Dp,
    intensity: Float,
): Dp {
    val clamped = intensity.coerceIn(0.2f, 1.0f)
    val multiplier = 0.25f + (clamped * 1.15f)
    return (baseRadiusDp * multiplier).coerceIn(4.dp, 36.dp)
}

@Composable
fun rememberBackdropBlurState(): BackdropBlurState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { BackdropBlurState(layer) }
}

/**
 * Records the sibling content drawn beneath floating glass pills and popup menus.
 * Must be placed on a sibling behind the pill (never on an ancestor that includes the pill).
 */
fun Modifier.backdropBlurSource(
    state: BackdropBlurState?,
    enabled: Boolean,
): Modifier {
    if (state == null || !enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
    }
    return this
        .onGloballyPositioned { coordinates ->
            state.sourceRootOffset = coordinates.positionInRoot()
            state.sourceScreenOffset = coordinates.positionOnScreen()
        }
        .drawWithContent {
            if (size.width > 0f && size.height > 0f) {
                state.graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(state.graphicsLayer)
            } else {
                drawContent()
            }
        }
}

/**
 * Dedicated background layer for floating pills and dock containers.
 *
 * - Blur enabled and supported (Android 12+): blurs the recorded backdrop behind the pill
 *   with [RenderEffect.createBlurEffect] scaled by [LocalBlurIntensity].
 * - Blur disabled or unsupported: draws a flat solid fallback fill.
 *
 * Foreground icons and text sit in a sibling layout above this backdrop so they stay crisp.
 */
@Composable
fun FloatingPillBackdrop(
    blurState: BackdropBlurState?,
    blurEnabled: Boolean,
    fallbackCanvasColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    blurRadiusDp: Dp = 20.dp,
    overlayColor: Color = FloatingPillBlurOverlay,
    solidFallbackColor: Color = FloatingPillSolidFallback,
) {
    val isBlurActive = blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (isBlurActive) {
        val density = LocalDensity.current
        val intensity = LocalBlurIntensity.current
        val effectiveRadiusDp = remember(blurRadiusDp, intensity) { scaleBlurRadiusDp(blurRadiusDp, intensity) }
        val blurRadiusPx = remember(density, effectiveRadiusDp) { with(density) { effectiveRadiusDp.toPx() } }
        var pillRootOffset by remember { mutableStateOf(Offset.Zero) }
        val composeRenderEffect =
            remember(blurRadiusPx) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    RenderEffect
                        .createBlurEffect(
                            blurRadiusPx,
                            blurRadiusPx,
                            Shader.TileMode.CLAMP,
                        )
                        .asComposeRenderEffect()
                } else {
                    null
                }
            }

        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .clip(shape)
                    .onGloballyPositioned { coordinates ->
                        pillRootOffset = coordinates.positionInRoot()
                    },
        ) {
            if (blurState != null && composeRenderEffect != null) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                clip = true
                                this.shape = shape
                                renderEffect = composeRenderEffect
                            }
                            .drawWithContent {
                                drawRect(color = fallbackCanvasColor)
                                val layer = blurState.graphicsLayer
                                if (layer.size.width > 0 && layer.size.height > 0) {
                                    val dx = blurState.sourceRootOffset.x - pillRootOffset.x
                                    val dy = blurState.sourceRootOffset.y - pillRootOffset.y
                                    translate(left = dx, top = dy) {
                                        drawLayer(layer)
                                    }
                                }
                            },
                )
            }
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(overlayColor),
            )
        }
    } else {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(solidFallbackColor),
        )
    }
}

/**
 * Floating 56dp pill header with 16dp horizontal margins and 8dp top offset below status bars.
 * No borders, no gradients, no fade edges, and no colored shadows.
 */
@Composable
fun FloatingHeaderPill(
    blurState: BackdropBlurState?,
    blurEnabled: Boolean,
    fallbackCanvasColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    top = FloatingHeaderTopMargin,
                    start = FloatingHeaderHorizontalMargin,
                    end = FloatingHeaderHorizontalMargin,
                )
                .height(FloatingHeaderHeight),
    ) {
        FloatingPillBackdrop(
            blurState = blurState,
            blurEnabled = blurEnabled,
            fallbackCanvasColor = fallbackCanvasColor,
            shape = CircleShape,
        )
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
