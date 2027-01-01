// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

private const val OVERLAY_BLUR_DURATION_MS = 200
private const val OVERLAY_VEIL_ALPHA = 0.32f
private val OVERLAY_BLUR_RADIUS = 18.dp

/**
 * Reference-counted coordinator tracking whether a modal bottom sheet or dialog
 * (ModalBottomSheet, AlertDialog) is currently open.
 *
 * Dropdown menus (DropdownMenu, ExposedDropdownMenu) do NOT register here — they never blur
 * or dim the screen behind them and instead apply blur strictly inside their own menu bounds.
 */
@Stable
class OverlayBlurController {
    private var activeCount by mutableIntStateOf(0)

    val isOverlayActive: Boolean
        get() = activeCount > 0

    fun acquire() {
        activeCount++
    }

    fun release() {
        activeCount = (activeCount - 1).coerceAtLeast(0)
    }
}

val LocalOverlayBlurController = staticCompositionLocalOf<OverlayBlurController?> { null }

/**
 * Indicates whether the host is currently blurring root content via RenderEffect.
 * ModalBottomSheet callers read this to avoid stacking a duplicate dimming scrim when
 * root blur is active.
 */
val LocalOverlayBlurActive = staticCompositionLocalOf { false }

/**
 * Registers an active popup, sheet, or dialog with the nearest [OverlayBlurHost].
 */
@Composable
fun RegisterOverlayBlur(active: Boolean = true) {
    val controller = LocalOverlayBlurController.current ?: return
    DisposableEffect(controller, active) {
        if (active) {
            controller.acquire()
        }
        onDispose {
            if (active) {
                controller.release()
            }
        }
    }
}

/**
 * Wraps the entire app content tree so that whenever a menu, bottom sheet, or dialog is open:
 * - Blur enabled and supported (API 31+): applies a real [RenderEffect] blur to the root screen
 *   content behind the overlay and removes it cleanly on close.
 * - Blur disabled or unsupported: dims the root screen content with a 32% black veil.
 *
 * Overlays passed via [overlays] are composed as siblings outside the blurred container so their
 * own surfaces always keep the crisp active theme `containerColor` with no blur of their own.
 */
@Composable
fun OverlayBlurHost(
    blurEnabled: Boolean,
    modifier: Modifier = Modifier,
    overlays: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val controller = remember { OverlayBlurController() }
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useBlur = blurEnabled && supportsRenderEffect
    val isActive = controller.isOverlayActive

    val durationMs = if (animationsEnabled) OVERLAY_BLUR_DURATION_MS else REDUCED_MOTION_FADE_MS

    val animatedBlurRadius by animateDpAsState(
        targetValue = if (isActive && useBlur) OVERLAY_BLUR_RADIUS else 0.dp,
        animationSpec = tween(durationMillis = durationMs, easing = EmphasizedEasing),
        label = "root_overlay_blur_radius",
    )
    val animatedVeilAlpha by animateFloatAsState(
        targetValue = if (isActive && !useBlur) OVERLAY_VEIL_ALPHA else 0f,
        animationSpec = tween(durationMillis = durationMs, easing = EmphasizedEasing),
        label = "root_overlay_veil_alpha",
    )

    val blurRadiusPx = with(density) { animatedBlurRadius.toPx() }
    val composeRenderEffect =
        if (supportsRenderEffect && blurRadiusPx > 0.5f) {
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
        } else {
            null
        }

    CompositionLocalProvider(
        LocalOverlayBlurController provides controller,
        LocalOverlayBlurActive provides useBlur,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            renderEffect = composeRenderEffect
                        },
            ) {
                content()
            }
            if (animatedVeilAlpha > 0.001f) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = animatedVeilAlpha)),
                )
            }
        }
        overlays()
    }
}
