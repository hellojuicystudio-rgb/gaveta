// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.Volume
import com.hellojuicystudio.gaveta.data.EnumeratedSourceSummary
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.ui.components.ObserveScrollDirection
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

@Composable
fun StorageScreen(
    overview: StorageOverview?,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSearchShrinkChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val listState = rememberLazyListState()
    ObserveScrollDirection(listState = listState, onShrinkChange = onSearchShrinkChange)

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
                            .statusBarsPadding(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.storage_title),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Capacidade do volume e totais enumerados",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("storage_refresh_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_refresh_outline),
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    if (isLoading && overview == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            item {
                                Text(
                                    text = stringResource(R.string.storage_volume_section),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_info_outline),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.storage_volume_disclaimer),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            items(overview?.volumes.orEmpty(), key = { it.volumeId.value }) { volume ->
                                VolumeCard(volume)
                            }

                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.storage_enumerated_section),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            items(overview?.summaries.orEmpty(), key = { it.sourceId.value }) { summary ->
                                EnumeratedSummaryCard(summary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeCard(volume: Volume) {
    val extended = LocalGavetaColors.current
    val cap = volume.capacity
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = extended.contentSheet),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.solar_storage_outline),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = volume.name ?: volume.volumeId.value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (cap == null) {
                Text(
                    text = "Snapshot de capacidade indisponível.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val total = cap.totalBytes ?: 0L
                val avail = cap.availableBytes ?: cap.freeBytes ?: 0L
                val ratio = if (total > 0L) ((total - avail).toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Spacer(modifier = Modifier.height(14.dp))
                MetricRow(stringResource(R.string.storage_total), Formatters.formatBytes(cap.totalBytes))
                MetricRow(stringResource(R.string.storage_free), Formatters.formatBytes(cap.freeBytes))
                MetricRow(stringResource(R.string.storage_available), Formatters.formatBytes(cap.availableBytes))
                MetricRow(stringResource(R.string.storage_sampled_at), Formatters.formatTimestamp(cap.sampledAt))
            }
        }
    }
}

@Composable
private fun EnumeratedSummaryCard(summary: EnumeratedSourceSummary) {
    val extended = LocalGavetaColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = extended.contentSheet),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_folder_outline),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = summary.sourceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (summary.isPartial) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    extended.statusOkBg
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter =
                            painterResource(
                                if (summary.isPartial) {
                                    R.drawable.solar_warning_outline
                                } else {
                                    R.drawable.solar_check_circle_outline
                                },
                            ),
                        contentDescription = null,
                        tint =
                            if (summary.isPartial) {
                                MaterialTheme.colorScheme.error
                            } else {
                                extended.statusOkText
                            },
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text =
                            if (summary.isPartial) {
                                stringResource(R.string.storage_coverage_partial)
                            } else {
                                stringResource(R.string.storage_coverage_complete)
                            },
                        style = MaterialTheme.typography.labelSmall,
                        color =
                            if (summary.isPartial) {
                                MaterialTheme.colorScheme.error
                            } else {
                                extended.statusOkText
                            },
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            MetricRow("Arquivos enumerados", summary.fileCount.toString())
            MetricRow("Pastas enumeradas", summary.folderCount.toString())
            MetricRow("Soma conhecida", Formatters.formatBytes(summary.enumeratedBytes))
            MetricRow(stringResource(R.string.storage_sampled_at), Formatters.formatTimestamp(summary.sampledAt))
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
