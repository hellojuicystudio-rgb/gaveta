// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Morph
import kotlinx.coroutines.delay

val GavetaPullToRefreshThreshold = 120.dp

/**
 * Material 3 Expressive PullToRefresh container enforcing a 120.dp threshold and exposing the
 * indicator layer so callers can place it above collapsible headers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressivePullToRefreshBox(
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    showOverlayIndicator: Boolean = true,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier.pullToRefresh(
                isRefreshing = isRefreshing,
                state = state,
                threshold = GavetaPullToRefreshThreshold,
                onRefresh = onRefresh,
            ),
    ) {
        content()
        if (showOverlayIndicator) {
            ExpressivePullToRefreshOverlayIndicator(
                state = state,
                isRefreshing = isRefreshing,
                refreshSucceededEvent = refreshSucceededEvent,
                animationsEnabled = animationsEnabled,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

/**
 * Overlay pull-to-refresh indicator placed AFTER headers in the parent Box with high zIndex
 * so it always renders clearly on top of the header.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressivePullToRefreshOverlayIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    modifier: Modifier = Modifier,
) {
    var showCompletionCheck by remember { mutableStateOf(false) }

    LaunchedEffect(refreshSucceededEvent) {
        if (refreshSucceededEvent > 0) {
            showCompletionCheck = true
            delay(if (animationsEnabled) 650L else 350L)
            showCompletionCheck = false
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            showCompletionCheck = false
        }
    }

    ExpressivePullToRefreshIndicator(
        state = state,
        isRefreshing = isRefreshing,
        showCompletionCheck = showCompletionCheck,
        animationsEnabled = animationsEnabled,
        modifier =
            modifier
                .zIndex(20f)
                .statusBarsPadding(),
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressivePullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    showCompletionCheck: Boolean,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val distanceFraction = state.distanceFraction.coerceIn(0f, 1.5f)
    val shouldShow = isRefreshing || showCompletionCheck || distanceFraction > 0.02f
    val targetOffsetDp =
        when {
            isRefreshing || showCompletionCheck -> 16.dp
            else -> (distanceFraction.coerceIn(0f, 1f) * 72f - 48f).dp
        }
    val offsetPx by animateFloatAsState(
        targetValue = with(density) { targetOffsetDp.toPx() },
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "pull_refresh_offset",
    )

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
        label = "pull_refresh_check_morph",
    )
    val morphShape =
        remember(checkMorph, completionProgress) {
            MorphPolygonShape(checkMorph, completionProgress)
        }

    val indicatorDescription =
        when {
            showCompletionCheck && !isRefreshing -> "Atualização concluída"
            isRefreshing -> "Atualizando..."
            else -> "Puxe para atualizar"
        }

    AnimatedVisibility(
        visible = shouldShow,
        enter = fadeIn(if (animationsEnabled) tween(160) else snap()),
        exit = fadeOut(if (animationsEnabled) tween(280) else snap()),
        modifier =
            modifier
                .padding(top = 8.dp)
                .graphicsLayer {
                    translationY = offsetPx
                }
                .semantics { contentDescription = indicatorDescription },
    ) {
        Surface(
            modifier =
                Modifier
                    .size(48.dp)
                    .neutralFloatingShadow(isCircle = true),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    showCompletionCheck && !isRefreshing -> {
                        val scale =
                            if (animationsEnabled) {
                                0.85f + 0.15f * completionProgress
                            } else {
                                1f
                            }
                        Box(
                            modifier =
                                Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .clip(morphShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    isRefreshing -> {
                        if (animationsEnabled) {
                            LoadingIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp),
                            )
                        } else {
                            // Reduced motion: static circle without rotation
                            Box(
                                modifier =
                                    Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                    else -> {
                        val pullAlpha = distanceFraction.coerceIn(0f, 1f)
                        if (animationsEnabled) {
                            LoadingIndicator(
                                progress = { distanceFraction.coerceIn(0f, 1f) },
                                color = MaterialTheme.colorScheme.primary,
                                modifier =
                                    Modifier
                                        .size(34.dp)
                                        .graphicsLayer { alpha = pullAlpha },
                            )
                        } else {
                            Box(
                                modifier =
                                    Modifier
                                        .size(22.dp)
                                        .graphicsLayer { alpha = pullAlpha }
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
        }
    }
}
