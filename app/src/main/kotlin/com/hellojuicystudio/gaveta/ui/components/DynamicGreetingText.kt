// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val WORD_STAGGER_MS = 40L
private const val TOTAL_TRANSITION_MS = 600
private val GreetingEmphasizedEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

@Immutable
sealed interface GreetingToken {
    @Immutable
    data class Word(
        val text: String,
        val highlighted: Boolean = false,
    ) : GreetingToken

    @Immutable
    data class InlineIcon(
        @DrawableRes val resId: Int,
        val highlighted: Boolean = false,
    ) : GreetingToken
}

@Immutable
data class DynamicGreetingMessage(
    val id: String,
    val primaryTokens: List<GreetingToken>,
    val secondaryTokens: List<GreetingToken>,
    val chipLabel: String?,
    @DrawableRes val chipIconRes: Int?,
    val isWarning: Boolean,
)

/**
 * Fixed-height editorial greeting slot that transitions messages word-by-word:
 * - Outgoing words exit upwards (~6dp) with staggered fade-out (40ms between words).
 * - Incoming words enter from below (~6dp) with staggered fade-in (40ms between words).
 * - Total transition fits ~600ms with the Material 3 Emphasized deceleration curve.
 * - Inline Solar Outline icons (16-18dp) align vertically with letter centers.
 * - Reduced motion swaps messages immediately without per-word animation.
 */
@Composable
fun DynamicGreetingSlot(
    message: DynamicGreetingMessage,
    animationsEnabled: Boolean,
    onChipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val slideOffsetPx = remember(density) { with(density) { 6.dp.toPx() } }

    var currentMsg by remember { mutableStateOf(message) }
    var outgoingMsg by remember { mutableStateOf<DynamicGreetingMessage?>(null) }
    var transitionGen by remember { mutableStateOf(0) }

    LaunchedEffect(message.id, animationsEnabled) {
        if (currentMsg.id == message.id) return@LaunchedEffect
        if (!animationsEnabled) {
            outgoingMsg = currentMsg
            currentMsg = message
            transitionGen++
            delay(220L)
            outgoingMsg = null
        } else {
            outgoingMsg = currentMsg
            currentMsg = message
            transitionGen++
            delay(TOTAL_TRANSITION_MS.toLong() + 40L)
            outgoingMsg = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val leaving = outgoingMsg
        if (leaving != null) {
            AnimatedGreetingLayer(
                key = "out_${leaving.id}_$transitionGen",
                message = leaving,
                isEntering = false,
                animate = transitionGen > 0,
                motionEnabled = animationsEnabled,
                slideOffsetPx = if (animationsEnabled) slideOffsetPx else 0f,
                onChipClick = onChipClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
        AnimatedGreetingLayer(
            key = "in_${currentMsg.id}_$transitionGen",
            message = currentMsg,
            isEntering = true,
            animate = transitionGen > 0,
            motionEnabled = animationsEnabled,
            slideOffsetPx = if (animationsEnabled) slideOffsetPx else 0f,
            onChipClick = onChipClick,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun AnimatedGreetingLayer(
    key: String,
    message: DynamicGreetingMessage,
    isEntering: Boolean,
    animate: Boolean,
    motionEnabled: Boolean,
    slideOffsetPx: Float,
    onChipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalTokens = message.primaryTokens.size + message.secondaryTokens.size
    val chipContainerColor =
        if (message.isWarning) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
    val chipContentColor =
        if (message.isWarning) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        }

    // Shared progress array so each word animates independently with a 40ms stagger inside ~600ms total
    val tokenProgress =
        remember(key) {
            val initial =
                if (!animate) {
                    1f
                } else if (isEntering) {
                    0f
                } else {
                    1f
                }
            List(totalTokens.coerceAtLeast(1)) { Animatable(initial) }
        }
    val chipAlpha =
        remember(key) {
            Animatable(
                if (!animate) {
                    1f
                } else if (isEntering) {
                    0f
                } else {
                    1f
                },
            )
        }

    LaunchedEffect(key, animate, motionEnabled) {
        if (!animate) return@LaunchedEffect
        val target = if (isEntering) 1f else 0f
        if (!motionEnabled) {
            // Reduced motion: fade only, no stagger or vertical slide
            tokenProgress.forEach { anim ->
                launch { anim.animateTo(targetValue = target, animationSpec = tween(durationMillis = 180)) }
            }
            launch { chipAlpha.animateTo(targetValue = target, animationSpec = tween(durationMillis = 180)) }
            return@LaunchedEffect
        }
        val maxDelay = ((totalTokens - 1).coerceAtLeast(0) * WORD_STAGGER_MS).coerceAtMost(320L)
        val effectiveStagger =
            if (totalTokens > 1) {
                (maxDelay / (totalTokens - 1)).coerceAtMost(WORD_STAGGER_MS)
            } else {
                0L
            }
        val perWordDuration = (TOTAL_TRANSITION_MS - maxDelay.toInt()).coerceIn(240, 440)

        tokenProgress.forEachIndexed { idx, anim ->
            launch {
                val delayMs = idx * effectiveStagger
                if (delayMs > 0L) delay(delayMs)
                anim.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = perWordDuration, easing = GreetingEmphasizedEasing),
                )
            }
        }
        launch {
            if (isEntering) delay(90L)
            chipAlpha.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 360, easing = GreetingEmphasizedEasing),
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Primary line: headlineLarge, weight 700, width 100
        TokenFlowLine(
            tokens = message.primaryTokens,
            progressList = tokenProgress,
            progressOffset = 0,
            isEntering = isEntering,
            slideOffsetPx = slideOffsetPx,
            baseStyle = MaterialTheme.typography.headlineLarge,
            highlightStyle = MaterialTheme.typography.headlineLarge,
            baseColor = MaterialTheme.colorScheme.onSurface,
            highlightColor = MaterialTheme.colorScheme.primary,
            iconSizeDp = 20,
            horizontalSpacingDp = 6,
            verticalSpacingDp = 2,
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Secondary line (up to 2 lines, bodyLarge / blue highlighted numbers & keywords)
        TokenFlowLine(
            tokens = message.secondaryTokens,
            progressList = tokenProgress,
            progressOffset = message.primaryTokens.size,
            isEntering = isEntering,
            slideOffsetPx = slideOffsetPx,
            baseStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
            highlightStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
            highlightColor = MaterialTheme.colorScheme.primary,
            iconSizeDp = 16,
            horizontalSpacingDp = 5,
            verticalSpacingDp = 2,
        )

        // AssistChip already reserves ~8.dp visual inset above its 32.dp pill inside a 48.dp touch target
        Spacer(modifier = Modifier.height(2.dp))

        // Fixed 48.dp chip slot so layout never shifts even when a message omits a chip
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .graphicsLayer { alpha = chipAlpha.value },
            contentAlignment = Alignment.CenterStart,
        ) {
            if (!message.chipLabel.isNullOrBlank() && isEntering) {
                val chipMorph by animateFloatAsState(
                    targetValue = if (message.isWarning) 1f else 0f,
                    animationSpec = if (motionEnabled) expressiveSpring() else snap(),
                    label = "greeting_chip_morph",
                )
                val chipShape = remember(chipMorph) { PillToCookieChipShape(chipMorph) }
                AssistChip(
                    onClick = onChipClick,
                    label = {
                        Text(
                            text = message.chipLabel,
                            style =
                                MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon =
                        message.chipIconRes?.let { iconRes ->
                            {
                                Icon(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        },
                    shape = chipShape,
                    colors =
                        AssistChipDefaults.assistChipColors(
                            containerColor = chipContainerColor,
                            labelColor = chipContentColor,
                            leadingIconContentColor = chipContentColor,
                        ),
                    border = null,
                    modifier = Modifier.testTag("home_context_chip"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TokenFlowLine(
    tokens: List<GreetingToken>,
    progressList: List<Animatable<Float, *>>,
    progressOffset: Int,
    isEntering: Boolean,
    slideOffsetPx: Float,
    baseStyle: androidx.compose.ui.text.TextStyle,
    highlightStyle: androidx.compose.ui.text.TextStyle,
    baseColor: Color,
    highlightColor: Color,
    iconSizeDp: Int,
    horizontalSpacingDp: Int,
    verticalSpacingDp: Int,
    maxLines: Int = 2,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacingDp.dp),
        verticalArrangement = Arrangement.spacedBy(verticalSpacingDp.dp, Alignment.CenterVertically),
        maxLines = maxLines,
    ) {
        tokens.forEachIndexed { localIdx, token ->
            val p = progressList.getOrNull(progressOffset + localIdx)?.value ?: 1f
            val dy =
                if (isEntering) {
                    (1f - p) * slideOffsetPx
                } else {
                    -(1f - p) * slideOffsetPx
                }

            val tokenModifier =
                Modifier
                    .align(Alignment.CenterVertically)
                    .graphicsLayer {
                        alpha = p.coerceIn(0f, 1f)
                        translationY = dy
                    }

            when (token) {
                is GreetingToken.Word -> {
                    Text(
                        text = token.text,
                        style = if (token.highlighted) highlightStyle else baseStyle,
                        color = if (token.highlighted) highlightColor else baseColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = tokenModifier,
                    )
                }

                is GreetingToken.InlineIcon -> {
                    Icon(
                        painter = painterResource(token.resId),
                        contentDescription = null,
                        tint = if (token.highlighted) highlightColor else baseColor,
                        modifier =
                            tokenModifier
                                .padding(horizontal = 1.dp)
                                .size(iconSizeDp.dp),
                    )
                }
            }
        }
    }
}

/**
 * Compact fixed-height rotating greeting slot sized to live inside Home's 56dp floating pill.
 * Keeps primary and secondary lines on single ellipsized rows so the pill never resizes.
 * Respects reduced motion by performing fade-only transitions with no slide or stagger.
 */
@Composable
fun CompactGreetingPillSlot(
    message: DynamicGreetingMessage,
    animationsEnabled: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val slideOffsetPx = remember(density) { with(density) { 5.dp.toPx() } }

    var currentMsg by remember { mutableStateOf(message) }
    var outgoingMsg by remember { mutableStateOf<DynamicGreetingMessage?>(null) }
    var transitionGen by remember { mutableStateOf(0) }

    LaunchedEffect(message.id, animationsEnabled) {
        if (currentMsg.id == message.id) return@LaunchedEffect
        outgoingMsg = currentMsg
        currentMsg = message
        transitionGen++
        delay(if (animationsEnabled) TOTAL_TRANSITION_MS.toLong() + 40L else 220L)
        outgoingMsg = null
    }

    Box(
        modifier = modifier.height(40.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val leaving = outgoingMsg
        if (leaving != null) {
            CompactAnimatedGreetingLayer(
                key = "compact_out_${leaving.id}_$transitionGen",
                message = leaving,
                isEntering = false,
                animate = transitionGen > 0,
                motionEnabled = animationsEnabled,
                slideOffsetPx = if (animationsEnabled) slideOffsetPx else 0f,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                highlightColor = highlightColor,
            )
        }
        CompactAnimatedGreetingLayer(
            key = "compact_in_${currentMsg.id}_$transitionGen",
            message = currentMsg,
            isEntering = true,
            animate = transitionGen > 0,
            motionEnabled = animationsEnabled,
            slideOffsetPx = if (animationsEnabled) slideOffsetPx else 0f,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            highlightColor = highlightColor,
        )
    }
}

@Composable
private fun CompactAnimatedGreetingLayer(
    key: String,
    message: DynamicGreetingMessage,
    isEntering: Boolean,
    animate: Boolean,
    motionEnabled: Boolean,
    slideOffsetPx: Float,
    primaryColor: Color,
    secondaryColor: Color,
    highlightColor: Color,
) {
    val progress =
        remember(key) {
            Animatable(
                if (!animate) {
                    1f
                } else if (isEntering) {
                    0f
                } else {
                    1f
                },
            )
        }

    LaunchedEffect(key, animate, motionEnabled) {
        if (!animate) return@LaunchedEffect
        val target = if (isEntering) 1f else 0f
        if (!motionEnabled) {
            progress.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = REDUCED_MOTION_FADE_MS),
            )
        } else {
            progress.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 360, easing = GreetingEmphasizedEasing),
            )
        }
    }

    val p = progress.value
    val dy =
        if (!motionEnabled) {
            0f
        } else if (isEntering) {
            (1f - p) * slideOffsetPx
        } else {
            -(1f - p) * slideOffsetPx
        }

    val primaryText =
        remember(message.primaryTokens) {
            message.primaryTokens.filterIsInstance<GreetingToken.Word>().joinToString(" ") { it.text }
        }
    val secondaryText =
        remember(message.secondaryTokens) {
            message.secondaryTokens.filterIsInstance<GreetingToken.Word>().joinToString(" ") { it.text }
        }
    val leadIconRes =
        remember(message.primaryTokens, message.chipIconRes) {
            message.primaryTokens
                .filterIsInstance<GreetingToken.InlineIcon>()
                .firstOrNull()
                ?.resId
                ?: message.chipIconRes
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = p.coerceIn(0f, 1f)
                    translationY = dy
                },
        verticalArrangement = Arrangement.Center,
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (leadIconRes != null) {
                Icon(
                    painter = painterResource(leadIconRes),
                    contentDescription = null,
                    tint = if (message.isWarning) highlightColor else primaryColor.copy(alpha = 0.90f),
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = primaryText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (message.isWarning) highlightColor else primaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (secondaryText.isNotEmpty()) {
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.bodySmall,
                color = secondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Fixed-height expanded greeting slot rendering ONLY line 2 (headlineLarge, bold)
 * and line 3 (bodyLarge) so the static date AssistChip below never shifts position.
 * Uses sequential AnimatedContent fade (200ms out, then 200ms in; 100ms under reduced motion)
 * so two messages are never visible at the same time.
 */
@Composable
fun ExpandedHeaderGreetingLines(
    message: DynamicGreetingMessage,
    animationsEnabled: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val fadeDurationMs = if (animationsEnabled) 200 else 100

    AnimatedContent(
        targetState = message,
        contentKey = { it.id },
        transitionSpec = {
            (
                fadeIn(animationSpec = tween(durationMillis = fadeDurationMs, delayMillis = fadeDurationMs)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = fadeDurationMs))
            ).using(SizeTransform(clip = true))
        },
        modifier =
            modifier
                .fillMaxWidth()
                .height(68.dp),
        contentAlignment = Alignment.CenterStart,
        label = "expanded_header_greeting",
    ) { active ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
        ) {
            StaticGreetingTokenLine(
                tokens = active.primaryTokens,
                baseStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                highlightStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                baseColor = primaryTextColor,
                highlightColor = accentColor,
                iconSizeDp = 22,
                horizontalSpacingDp = 8,
                verticalSpacingDp = 2,
                maxLines = 1,
            )

            Spacer(modifier = Modifier.height(4.dp))

            StaticGreetingTokenLine(
                tokens = active.secondaryTokens,
                baseStyle = MaterialTheme.typography.bodyLarge,
                highlightStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                baseColor = secondaryTextColor,
                highlightColor = accentColor,
                iconSizeDp = 18,
                horizontalSpacingDp = 5,
                verticalSpacingDp = 2,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaticGreetingTokenLine(
    tokens: List<GreetingToken>,
    baseStyle: androidx.compose.ui.text.TextStyle,
    highlightStyle: androidx.compose.ui.text.TextStyle,
    baseColor: Color,
    highlightColor: Color,
    iconSizeDp: Int,
    horizontalSpacingDp: Int,
    verticalSpacingDp: Int,
    maxLines: Int = 1,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacingDp.dp),
        verticalArrangement = Arrangement.spacedBy(verticalSpacingDp.dp, Alignment.CenterVertically),
        maxLines = maxLines,
    ) {
        tokens.forEach { token ->
            val tokenModifier = Modifier.align(Alignment.CenterVertically)
            when (token) {
                is GreetingToken.Word -> {
                    Text(
                        text = token.text,
                        style = if (token.highlighted) highlightStyle else baseStyle,
                        color = if (token.highlighted) highlightColor else baseColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = tokenModifier,
                    )
                }

                is GreetingToken.InlineIcon -> {
                    Icon(
                        painter = painterResource(token.resId),
                        contentDescription = null,
                        tint = if (token.highlighted) highlightColor else baseColor,
                        modifier =
                            tokenModifier
                                .padding(horizontal = 1.dp)
                                .size(iconSizeDp.dp),
                    )
                }
            }
        }
    }
}
