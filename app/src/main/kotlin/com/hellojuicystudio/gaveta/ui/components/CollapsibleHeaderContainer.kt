// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.ui.theme.tabularBold

val GavetaHeaderShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
val GavetaCompactHeaderHeight = 64.dp
val GavetaStandardExpandedHeaderHeight = 100.dp
val GavetaHomeExpandedHeaderHeight = 202.dp

/**
 * Tracks a LazyListState scroll progress from 0f (expanded at top) to 1f (compact row).
 */
@Composable
fun rememberHeaderCollapseFraction(
    listState: LazyListState,
    collapseThresholdDp: Dp = 96.dp,
): Float {
    val density = LocalDensity.current
    val thresholdPx =
        remember(density, collapseThresholdDp) {
            with(density) { collapseThresholdDp.toPx() }.coerceAtLeast(1f)
        }
    val fraction by remember(listState, thresholdPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / thresholdPx).coerceIn(0f, 1f)
            }
        }
    }
    return fraction
}

/**
 * Shared full-width header surface for all screens:
 * - Active theme `surfaceContainer` at 70% opacity over RenderEffect backdrop blur when enabled.
 * - Solid active theme `surfaceContainer` when blur is disabled or unsupported.
 * - 28dp bottom corners, zero dividers, zero gradients, zero colored shadows.
 */
@Composable
fun GavetaHeaderContainer(
    blurState: BackdropBlurState?,
    blurEnabled: Boolean,
    fallbackCanvasColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val headerSurfaceColor = MaterialTheme.colorScheme.surfaceContainer

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(GavetaHeaderShape),
    ) {
        FloatingPillBackdrop(
            blurState = blurState,
            blurEnabled = blurEnabled,
            fallbackCanvasColor = fallbackCanvasColor,
            shape = GavetaHeaderShape,
            blurRadiusDp = 24.dp,
            overlayColor = headerSurfaceColor.copy(alpha = 0.70f),
            solidFallbackColor = headerSurfaceColor,
            modifier = Modifier.matchParentSize(),
        )
        CompositionLocalProvider(LocalHeaderBackdropState provides blurState) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .statusBarsPadding(),
                content = content,
            )
        }
    }
}

/**
 * Standardized 44dp circular tonal action button (surfaceContainerHigh) inside a 48dp touch target,
 * with an optional unread count badge at the top-end corner.
 */
@Composable
fun GavetaHeaderTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    badgeTestTag: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val blurEnabled = LocalMenuBlurEnabled.current
    val headerBlurState = LocalHeaderBackdropState.current
    val useButtonBlur = blurEnabled && headerBlurState != null
    Box(contentAlignment = Alignment.TopEnd) {
        Box(
            modifier =
                modifier
                    .expressivePressScale(interactionSource, animationsEnabled)
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .neutralFloatingShadow(isCircle = true)
                        .clip(CircleShape)
                        .then(if (useButtonBlur) Modifier else Modifier.background(containerColor)),
                contentAlignment = Alignment.Center,
            ) {
                if (useButtonBlur) {
                    FloatingPillBackdrop(
                        blurState = headerBlurState,
                        blurEnabled = true,
                        fallbackCanvasColor = containerColor,
                        shape = CircleShape,
                        blurRadiusDp = 16.dp,
                        overlayColor = containerColor.copy(alpha = 0.72f),
                        solidFallbackColor = containerColor,
                        modifier = Modifier.matchParentSize(),
                    )
                }
                icon()
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier =
                    Modifier
                        .padding(top = 2.dp, end = 2.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .then(if (badgeTestTag != null) Modifier.testTag(badgeTestTag) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style =
                        MaterialTheme.typography.labelSmall
                            .tabularBold()
                            .copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Standardized back button used across all screens (Arquivos, Documentos, Editor, Visualizador, Chat).
 * Uses a single consistent icon, neutral floating shadow, and 48dp touch target.
 */
@Composable
fun GavetaBackButton(
    onClick: () -> Unit,
    contentDescription: String = "Voltar",
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
) {
    GavetaHeaderTonalIconButton(
        onClick = onClick,
        containerColor = containerColor,
        animationsEnabled = animationsEnabled,
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Standardized collapsible header for Arquivos, Documentos, Chat, and Ajustes.
 * Collapses smoothly from [GavetaStandardExpandedHeaderHeight] (headlineLarge or headlineMedium bold + subtitle)
 * to [GavetaCompactHeaderHeight] (single 64dp row with titleLarge bold) with zero text overlap.
 * Under reduced motion, snaps cleanly via a 100ms sequential fade with no vertical slide.
 */
@Composable
fun GavetaStandardCollapsibleHeader(
    title: String,
    subtitle: String?,
    collapseFraction: Float,
    animationsEnabled: Boolean,
    blurState: BackdropBlurState?,
    blurEnabled: Boolean,
    fallbackCanvasColor: Color,
    modifier: Modifier = Modifier,
    useMediumTitle: Boolean = false,
    leadingAction: (@Composable () -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
) {
    val isCompact = collapseFraction >= 0.5f

    GavetaHeaderContainer(
        blurState = blurState,
        blurEnabled = blurEnabled,
        fallbackCanvasColor = fallbackCanvasColor,
        modifier = modifier,
    ) {
        if (!animationsEnabled) {
            val bodyHeight = if (isCompact) GavetaCompactHeaderHeight else GavetaStandardExpandedHeaderHeight
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(bodyHeight)
                        .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                AnimatedContent(
                    targetState = isCompact,
                    transitionSpec = {
                        fadeIn(tween(durationMillis = 100, delayMillis = 100)) togetherWith
                            fadeOut(tween(durationMillis = 100))
                    },
                    label = "standard_header_reduced_motion",
                ) { compact ->
                    StandardHeaderRowContent(
                        title = title,
                        subtitle = subtitle,
                        isCompact = compact,
                        useMediumTitle = useMediumTitle,
                        leadingAction = leadingAction,
                        trailingActions = trailingActions,
                    )
                }
            }
        } else {
            val bodyHeight = lerp(GavetaStandardExpandedHeaderHeight, GavetaCompactHeaderHeight, collapseFraction)
            // Sequential alpha windows guarantee expanded and compact text are never visible simultaneously
            val expandedAlpha = (1f - (collapseFraction / 0.45f)).coerceIn(0f, 1f)
            val compactAlpha = ((collapseFraction - 0.55f) / 0.45f).coerceIn(0f, 1f)

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(bodyHeight)
                        .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingAction != null) {
                        leadingAction()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (expandedAlpha > 0f) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer { alpha = expandedAlpha },
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = title,
                                    style =
                                        if (useMediumTitle) {
                                            MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                                        } else {
                                            MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
                                        },
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (compactAlpha > 0f) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer { alpha = compactAlpha },
                            )
                        }
                    }
                    if (trailingActions != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            content = trailingActions,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardHeaderRowContent(
    title: String,
    subtitle: String?,
    isCompact: Boolean,
    useMediumTitle: Boolean,
    leadingAction: (@Composable () -> Unit)?,
    trailingActions: (@Composable RowScope.() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingAction != null) {
            leadingAction()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style =
                    when {
                        isCompact -> MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        useMediumTitle -> MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        else -> MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
                    },
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!isCompact && !subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailingActions != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = trailingActions,
            )
        }
    }
}
