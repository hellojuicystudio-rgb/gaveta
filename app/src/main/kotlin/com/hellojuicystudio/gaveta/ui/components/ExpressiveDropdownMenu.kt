// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

private const val MENU_OPEN_DURATION_MS = 200
private const val MENU_CLOSE_DURATION_MS = 150
private const val MENU_BLUR_OVERLAY_ALPHA = 0.72f
private val MENU_BLUR_RADIUS = 20.dp

private val MenuEmphasizedDecelerateEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
private val MenuEmphasizedAccelerateEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
internal val ExpressiveMenuShape = RoundedCornerShape(20.dp)
private val ExpressiveMenuItemShape = RoundedCornerShape(16.dp)

/**
 * Shared Material 3 Expressive menu container used by both [ExpressiveDropdownMenu] and
 * [NoteTypeSelectorPill].
 *
 * - Never blurs or dims the root screen behind the popup.
 * - When blur is enabled and supported (API 31+) and a [BackdropBlurState] snapshot is available,
 *   clips strictly to the 20.dp menu bounds, applies [RenderEffect.createBlurEffect] to the
 *   translated backdrop snapshot behind the menu, and overlays active `surfaceContainerHigh` at
 *   85% opacity — leaving menu text and icons crisp.
 * - Otherwise uses solid active `surfaceContainerHigh` with M3 tonal elevation, zero border, and
 *   zero colored shadow.
 */
@Composable
internal fun ExpressiveMenuSurface(
    modifier: Modifier = Modifier,
    minWidth: androidx.compose.ui.unit.Dp = 200.dp,
    maxWidth: androidx.compose.ui.unit.Dp = 280.dp,
    progressProvider: () -> Float = { 1f },
    transformOrigin: TransformOrigin = TransformOrigin(1f, 0f),
    content: @Composable ColumnScope.() -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val blurState = LocalMenuBackdropState.current
    val blurEnabled = LocalMenuBlurEnabled.current
    val blurIntensity = LocalBlurIntensity.current
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useBackdropBlur = blurEnabled && supportsBlur && blurState != null

    var backdropBitmap by remember(blurState, useBackdropBlur) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(blurState, useBackdropBlur) {
        if (!useBackdropBlur || blurState == null) {
            backdropBitmap = null
            return@LaunchedEffect
        }
        val layer = blurState.graphicsLayer
        var attempts = 0
        var captured: ImageBitmap? = null
        while (captured == null && attempts < 3) {
            if (layer.size.width > 0 && layer.size.height > 0) {
                captured = runCatching { layer.toImageBitmap() }.getOrNull()
            }
            if (captured == null) {
                withFrameNanos { }
            }
            attempts++
        }
        backdropBitmap = captured
    }

    val density = LocalDensity.current
    val effectiveRadiusDp = remember(blurIntensity) { scaleBlurRadiusDp(MENU_BLUR_RADIUS, blurIntensity) }
    val blurRadiusPx = remember(density, effectiveRadiusDp) { with(density) { effectiveRadiusDp.toPx() } }
    val composeRenderEffect =
        remember(supportsBlur, blurRadiusPx) {
            if (supportsBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                RenderEffect
                    .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            } else {
                null
            }
        }

    var menuScreenOffset by remember { mutableStateOf(Offset.Zero) }
    val activeBitmap = if (useBackdropBlur) backdropBitmap else null
    val hasLiveBlur = activeBitmap != null && composeRenderEffect != null
    val menuSurfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackCanvasColor = MaterialTheme.colorScheme.surfaceContainer

    // Unscaled outer Box captures exact final screen coordinates regardless of open/close scale
    Box(
        modifier =
            modifier
                .onGloballyPositioned { coordinates ->
                    menuScreenOffset = coordinates.positionOnScreen()
                }
                .widthIn(min = minWidth, max = maxWidth),
    ) {
        Surface(
            shape = ExpressiveMenuShape,
            color = if (hasLiveBlur) Color.Transparent else menuSurfaceColor,
            tonalElevation = if (hasLiveBlur) 0.dp else 3.dp,
            shadowElevation = 0.dp,
            border = null,
            modifier =
                Modifier
                    .graphicsLayer {
                        val p = progressProvider().coerceIn(0f, 1f)
                        alpha = p
                        val scale = if (animationsEnabled) 0.8f + (0.2f * p) else 1f
                        scaleX = scale
                        scaleY = scale
                        this.transformOrigin = transformOrigin
                    },
        ) {
            Box {
                if (hasLiveBlur && blurState != null) {
                    Box(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .clip(ExpressiveMenuShape)
                                .graphicsLayer {
                                    clip = true
                                    shape = ExpressiveMenuShape
                                    renderEffect = composeRenderEffect
                                }
                                .drawWithContent {
                                    drawRect(color = fallbackCanvasColor)
                                    val dx = blurState.sourceScreenOffset.x - menuScreenOffset.x
                                    val dy = blurState.sourceScreenOffset.y - menuScreenOffset.y
                                    translate(left = dx, top = dy) {
                                        drawImage(activeBitmap)
                                    }
                                },
                    )
                    Box(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .clip(ExpressiveMenuShape)
                                .background(menuSurfaceColor.copy(alpha = MENU_BLUR_OVERLAY_ALPHA)),
                    )
                }
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    content = content,
                )
            }
        }
    }
}

/**
 * Material 3 Expressive dropdown menu container:
 * - Never blurs or dims the screen behind the menu.
 * - Uses active `surfaceContainerHigh` (85% opacity over a menu-only blurred backdrop when
 *   supported and enabled, or solid with M3 tonal elevation otherwise).
 * - 20.dp rounded corners, no border, zero colored shadow.
 * - Expands from the anchor button with scale 0.8 -> 1.0 and fade 0 -> 1 in 200ms
 *   (emphasized decelerate), reversing in 150ms (emphasized accelerate) on close.
 * - Reduced motion opens and closes with fade only.
 */
@Composable
fun ExpressiveDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    minWidth: Dp = 200.dp,
    maxWidth: Dp = 280.dp,
    transformOrigin: TransformOrigin = TransformOrigin(1f, 0f),
    content: @Composable ColumnScope.() -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    var isMounted by remember { mutableStateOf(expanded) }
    val progress = remember { Animatable(if (expanded) 1f else 0f) }

    LaunchedEffect(expanded, animationsEnabled) {
        if (expanded) {
            isMounted = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec =
                    tween(
                        durationMillis = if (animationsEnabled) MENU_OPEN_DURATION_MS else REDUCED_MOTION_FADE_MS,
                        easing = MenuEmphasizedDecelerateEasing,
                    ),
            )
        } else if (isMounted) {
            progress.animateTo(
                targetValue = 0f,
                animationSpec =
                    tween(
                        durationMillis = if (animationsEnabled) MENU_CLOSE_DURATION_MS else REDUCED_MOTION_FADE_MS,
                        easing = MenuEmphasizedAccelerateEasing,
                    ),
            )
            isMounted = false
        }
    }

    if (!isMounted && !expanded) return

    DropdownMenu(
        expanded = isMounted || expanded,
        onDismissRequest = onDismissRequest,
        offset = offset,
        properties =
            PopupProperties(
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ),
        shape = ExpressiveMenuShape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        modifier = modifier,
    ) {
        ExpressiveMenuSurface(
            minWidth = minWidth,
            maxWidth = maxWidth,
            progressProvider = { progress.value },
            transformOrigin = transformOrigin,
            content = content,
        )
    }
}

/**
 * Material 3 Expressive menu item with 20.dp outline leading icon, readable bodyLarge (500),
 * 48.dp minimum height, 16.dp selected pill in `secondaryContainer` with embedded check mark,
 * `error` tint for destructive actions, and 0.98 spring press scale with M3 ripple.
 */
@Composable
fun ExpressiveDropdownMenuItem(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    selected: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && animationsEnabled) 0.98f else 1f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "expressive_menu_item_scale",
    )

    val contentColor =
        when {
            selected -> MaterialTheme.colorScheme.onSecondaryContainer
            destructive -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        }
    val itemBackground =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(ExpressiveMenuItemShape)
                .background(itemBackground),
    ) {
        DropdownMenuItem(
            text = {
                if (subtitle != null) {
                    val subtitleColor =
                        if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (enabled) subtitleColor else subtitleColor.copy(alpha = 0.38f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon =
                if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    null
                },
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            colors =
                MenuDefaults.itemColors(
                    textColor = contentColor,
                    leadingIconColor = contentColor,
                    trailingIconColor = contentColor,
                    disabledTextColor = contentColor.copy(alpha = 0.38f),
                    disabledLeadingIconColor = contentColor.copy(alpha = 0.38f),
                    disabledTrailingIconColor = contentColor.copy(alpha = 0.38f),
                ),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .let { base -> if (testTag != null) base.testTag(testTag) else base },
        )
    }
}

/**
 * Group divider in `outlineVariant` with 8.dp vertical spacing above and below.
 */
@Composable
fun ExpressiveDropdownDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp,
        modifier =
            modifier
                .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
