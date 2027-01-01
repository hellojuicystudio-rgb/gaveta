// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.HomeChartInsights
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.ui.components.CategoryDonutChartCard
import com.hellojuicystudio.gaveta.ui.components.ExpressivePullToRefreshBox
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardCollapsibleHeader
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardExpandedHeaderHeight
import com.hellojuicystudio.gaveta.ui.components.LargestFilesChartCard
import com.hellojuicystudio.gaveta.ui.components.WeeklyActivityChartCard
import com.hellojuicystudio.gaveta.ui.components.backdropBlurSource
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.components.rememberBackdropBlurState
import com.hellojuicystudio.gaveta.ui.components.rememberHeaderCollapseFraction
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

/**
 * Dedicated Gráficos tab displaying visual category distribution, weekly activity, and largest
 * files with the standardized collapsible header container and RenderEffect backdrop blur.
 */
@Composable
fun ChartsScreen(
    homeCharts: HomeChartInsights,
    onFileClick: (IndexedFileItem) -> Unit,
    onConnectSafFolder: () -> Unit,
    onImportFiles: () -> Unit,
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    onRefresh: () -> Unit,
    blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val blurState = rememberBackdropBlurState()
    val collapseFraction = rememberHeaderCollapseFraction(listState)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerClearance = statusBarTop + GavetaStandardExpandedHeaderHeight + 16.dp

    val defaultSubtitle = stringResource(R.string.charts_subtitle_default)
    val subtitle =
        remember(homeCharts.totalCategorizedBytes, defaultSubtitle) {
            if (homeCharts.totalCategorizedBytes > 0L) {
                "${Formatters.formatBytesPrecise(homeCharts.totalCategorizedBytes)} distribuídos por categoria"
            } else {
                defaultSubtitle
            }
        }

    val screenCanvas = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(extended.dockContainer),
    ) {
        SurfaceBox(
            backgroundColor = screenCanvas,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
        ) {
            ExpressivePullToRefreshBox(
                isRefreshing = isRefreshing,
                refreshSucceededEvent = refreshSucceededEvent,
                onRefresh = onRefresh,
                animationsEnabled = animationsEnabled,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .backdropBlurSource(blurState, blurEnabled),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        state = listState,
                        modifier =
                            Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxSize(),
                        contentPadding =
                            PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = headerClearance,
                                bottom = 28.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "charts_donut") {
                            CategoryDonutChartCard(
                                usages = homeCharts.categoryUsages,
                                totalBytes = homeCharts.totalCategorizedBytes,
                                onEmptyAction = onConnectSafFolder,
                            )
                        }
                        item(key = "charts_weekly") {
                            WeeklyActivityChartCard(
                                points = homeCharts.weeklyActivity,
                                onEmptyAction = onImportFiles,
                            )
                        }
                        item(key = "charts_largest") {
                            LargestFilesChartCard(
                                files = homeCharts.largestFiles,
                                onFileClick = onFileClick,
                                onEmptyAction = onImportFiles,
                            )
                        }
                    }
                }
            }

            GavetaStandardCollapsibleHeader(
                title = stringResource(R.string.charts_title),
                subtitle = subtitle,
                collapseFraction = collapseFraction,
                animationsEnabled = animationsEnabled,
                blurState = blurState,
                blurEnabled = blurEnabled,
                fallbackCanvasColor = screenCanvas,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun SurfaceBox(
    backgroundColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
        color = backgroundColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
            content = content,
        )
    }
}
