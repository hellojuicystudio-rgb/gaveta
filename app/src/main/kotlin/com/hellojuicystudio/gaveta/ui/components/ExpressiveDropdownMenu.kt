// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

private const val MENU_OPEN_DURATION_MS = 200
private const val MENU_CLOSE_DURATION_MS = 150

private val MenuEmphasizedDecelerateEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
private val MenuEmphasizedAccelerateEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
private val ExpressiveMenuShape = RoundedCornerShape(20.dp)
private val ExpressiveMenuItemShape = RoundedCornerShape(16.dp)

/**
 * Material 3 Expressive dropdown menu container:
 * - Charcoal/neutral `surfaceContainerHigh` container (never pure white in dark mode),
 *   20.dp rounded corners, no border, M3 tonal elevation, zero colored shadow, zero blur/glass.
 * - Width constrained between 200.dp and 280.dp with 8.dp vertical padding top and bottom.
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
                        durationMillis = MENU_OPEN_DURATION_MS,
                        easing = MenuEmphasizedDecelerateEasing,
                    ),
            )
        } else if (isMounted) {
            progress.animateTo(
                targetValue = 0f,
                animationSpec =
                    tween(
                        durationMillis = MENU_CLOSE_DURATION_MS,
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
        shape = ExpressiveMenuShape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        modifier = modifier,
    ) {
        Surface(
            shape = ExpressiveMenuShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 3.dp,
            shadowElevation = 0.dp,
            border = null,
            modifier =
                Modifier
                    .graphicsLayer {
                        val p = progress.value.coerceIn(0f, 1f)
                        alpha = p
                        val scale = if (animationsEnabled) 0.8f + (0.2f * p) else 1f
                        scaleX = scale
                        scaleY = scale
                        this.transformOrigin = transformOrigin
                    }
                    .widthIn(min = 200.dp, max = 280.dp),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                content = content,
            )
        }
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
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
