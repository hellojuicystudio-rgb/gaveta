// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.lerp as lerpTextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.HomeChartInsights
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.ui.components.CategoryDonutChartCard
import com.hellojuicystudio.gaveta.ui.components.ExpressivePullToRefreshBox
import com.hellojuicystudio.gaveta.ui.components.LargestFilesChartCard
import com.hellojuicystudio.gaveta.ui.components.TopScrollFadeEdge
import com.hellojuicystudio.gaveta.ui.components.WeeklyActivityChartCard
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

/**
 * Dedicated Gráficos tab replacing the former technical Armazenamento screen in the dock.
 * Displays visual category distribution, weekly activity, and largest files using the same
 * charcoal canvas, pure-black dock, and collapsing Material 3 TopAppBar as Home and Files.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ChartsScreen(
    homeCharts: HomeChartInsights,
    onFileClick: (IndexedFileItem) -> Unit,
    onConnectSafFolder: () -> Unit,
    onImportFiles: () -> Unit,
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    val defaultSubtitle = stringResource(R.string.charts_subtitle_default)
    val subtitle =
        remember(homeCharts.totalCategorizedBytes, defaultSubtitle) {
            if (homeCharts.totalCategorizedBytes > 0L) {
                "${Formatters.formatBytesPrecise(homeCharts.totalCategorizedBytes)} distribuídos por categoria"
            } else {
                defaultSubtitle
            }
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(extended.dockContainer),
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            color = extended.headerCanvas,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                ) {
                    val collapseFraction = scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f)
                    val animatedTitleStyle =
                        lerpTextStyle(
                            start = MaterialTheme.typography.headlineLarge,
                            stop = MaterialTheme.typography.titleLarge,
                            fraction = collapseFraction,
                        )
                    LargeFlexibleTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.charts_title),
                                style = animatedTitleStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        subtitle = {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        windowInsets = WindowInsets.statusBars,
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = extended.headerCanvas,
                                scrolledContainerColor = extended.headerCanvas,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                subtitleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        scrollBehavior = scrollBehavior,
                    )

                    ExpressivePullToRefreshBox(
                        isRefreshing = isRefreshing,
                        refreshSucceededEvent = refreshSucceededEvent,
                        onRefresh = onRefresh,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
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
                        TopScrollFadeEdge(
                            canvasColor = extended.headerCanvas,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                }
            }
        }
    }
}
