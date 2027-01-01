// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R

private val AlertCardShape = RoundedCornerShape(28.dp)

enum class AlertCardVariant {
    /** Solid `primary` card for actionable alerts (e.g. "Libere espaço"). */
    ACTION,

    /** Solid `tertiary` card for suggestions (e.g. "Sugestões de limpeza"). */
    SUGGESTION,

    /** Solid `surfaceContainerHighest` card with a subtle diagonal line pattern for tips ("Dicas de economia"). */
    TIP,
}

data class AlertCardAction(
    val label: String,
    val onClick: () -> Unit,
    val testTag: String? = null,
)

/**
 * Self-contained Material 3 Expressive highlight card for alerts, cleanup suggestions, and tips:
 * - Solid container with 28.dp corners, zero border, zero blur, zero colored shadow.
 * - Family colors strictly from the active MaterialTheme (never white in Dark mode).
 * - Organic Solar Outline icon on the left, dismiss IconButton at top-right, titleLarge title,
 *   bodyMedium detail, and 1+ pill action buttons laid out in a Row strictly inside the card.
 * - Never floats over another card or over the dock.
 * - Under reduced motion, uses fade-only entry/exit.
 */
@Composable
fun AlertSuggestionCard(
    variant: AlertCardVariant,
    @DrawableRes iconRes: Int,
    iconShape: Shape,
    title: String,
    detail: String,
    actions: List<AlertCardAction>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    cardTestTag: String? = null,
    dismissTestTag: String? = null,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val enterAnim = fadeIn(tween(if (animationsEnabled) 220 else REDUCED_MOTION_FADE_MS))
    val exitAnim =
        if (animationsEnabled) {
            fadeOut(tween(180)) + shrinkVertically(tween(220))
        } else {
            fadeOut(tween(REDUCED_MOTION_FADE_MS))
        }

    AnimatedVisibility(
        visible = visible,
        enter = enterAnim,
        exit = exitAnim,
        modifier = modifier,
    ) {
        val scheme = MaterialTheme.colorScheme
        val containerColor =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.primary
                AlertCardVariant.SUGGESTION -> scheme.tertiary
                AlertCardVariant.TIP -> scheme.surfaceContainerHighest
            }
        val contentColor =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary
                AlertCardVariant.SUGGESTION -> scheme.onTertiary
                AlertCardVariant.TIP -> scheme.onSurface
            }
        val detailColor =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary.copy(alpha = 0.86f)
                AlertCardVariant.SUGGESTION -> scheme.onTertiary.copy(alpha = 0.86f)
                AlertCardVariant.TIP -> scheme.onSurfaceVariant
            }
        val badgeContainerColor =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary.copy(alpha = 0.16f)
                AlertCardVariant.SUGGESTION -> scheme.onTertiary.copy(alpha = 0.16f)
                AlertCardVariant.TIP -> scheme.secondaryContainer
            }
        val badgeIconColor =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary
                AlertCardVariant.SUGGESTION -> scheme.onTertiary
                AlertCardVariant.TIP -> scheme.onSecondaryContainer
            }
        val primaryButtonBg =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.primaryContainer
                AlertCardVariant.SUGGESTION -> scheme.tertiaryContainer
                AlertCardVariant.TIP -> scheme.primary
            }
        val primaryButtonContent =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimaryContainer
                AlertCardVariant.SUGGESTION -> scheme.onTertiaryContainer
                AlertCardVariant.TIP -> scheme.onPrimary
            }
        val secondaryButtonBg =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary.copy(alpha = 0.18f)
                AlertCardVariant.SUGGESTION -> scheme.onTertiary.copy(alpha = 0.18f)
                AlertCardVariant.TIP -> scheme.surfaceContainerHigh
            }
        val secondaryButtonContent =
            when (variant) {
                AlertCardVariant.ACTION -> scheme.onPrimary
                AlertCardVariant.SUGGESTION -> scheme.onTertiary
                AlertCardVariant.TIP -> scheme.onSurface
            }
        val linePatternColor = scheme.onSurface.copy(alpha = 0.055f)
        val interactionSource = remember { MutableInteractionSource() }

        Surface(
            shape = AlertCardShape,
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (animationsEnabled && onCardClick != null) {
                            Modifier.expressivePressScale(interactionSource, animationsEnabled)
                        } else {
                            Modifier
                        },
                    )
                    .then(if (cardTestTag != null) Modifier.testTag(cardTestTag) else Modifier)
                    .clip(AlertCardShape)
                    .then(
                        if (onCardClick != null) {
                            Modifier.clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onCardClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle diagonal line pattern exclusively for TIP cards ("Dicas de economia")
                if (variant == AlertCardVariant.TIP) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val step = 18.dp.toPx()
                        val stroke = 1.dp.toPx()
                        var x = -size.height
                        while (x < size.width + size.height) {
                            drawLine(
                                color = linePatternColor,
                                start = Offset(x, size.height),
                                end = Offset(x + size.height, 0f),
                                strokeWidth = stroke,
                            )
                            x += step
                        }
                    }
                }

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Header row: organic Solar Outline badge on left + dismiss IconButton on top-right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        OrganicIconBadge(
                            iconRes = iconRes,
                            shape = iconShape,
                            containerColor = badgeContainerColor,
                            iconTint = badgeIconColor,
                            sizeDp = 48,
                        )
                        if (onDismiss != null) {
                            IconButton(
                                onClick = onDismiss,
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .then(
                                            if (dismissTestTag != null) {
                                                Modifier.testTag(dismissTestTag)
                                            } else {
                                                Modifier
                                            },
                                        ),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_close_outline),
                                    contentDescription = "Dispensar",
                                    tint = contentColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Title (titleLarge) + detail (bodyMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = contentColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = detailColor,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Pill action buttons strictly inside the card (side-by-side Row if more than one)
                    if (actions.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            actions.forEachIndexed { index, action ->
                                val isPrimary = index == 0
                                FilledTonalButton(
                                    onClick = action.onClick,
                                    shape = CircleShape,
                                    colors =
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor = if (isPrimary) primaryButtonBg else secondaryButtonBg,
                                            contentColor = if (isPrimary) primaryButtonContent else secondaryButtonContent,
                                        ),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                    modifier =
                                        Modifier
                                            .heightIn(min = 48.dp)
                                            .then(
                                                if (action.testTag != null) {
                                                    Modifier.testTag(action.testTag)
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                ) {
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
