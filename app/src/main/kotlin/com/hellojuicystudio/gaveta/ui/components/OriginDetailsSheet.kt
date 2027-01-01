// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.Volume
import com.hellojuicystudio.gaveta.data.EnumeratedSourceSummary
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.SourceKind
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.ui.screens.ExpressiveWavyStorageProgress
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.tabularBold

private val OriginSheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val OriginSectionCardShape = RoundedCornerShape(24.dp)

/**
 * Material 3 Expressive ModalBottomSheet showing clean storage details for a tapped origin card.
 * - Omits technical state up front; shows origin name, wavy usage bar, and Total / Livre / Disponível
 *   in `bodyLarge` with SemiBold (600) values.
 * - Collapsible "Sobre estes números" section (collapsed by default) expands with spring physics
 *   to reveal StatFs capacity, enumerated sum, collection timestamp, and disclaimer in `bodySmall`.
 * - Shows "Nenhum arquivo enumerado ainda" + "Importar arquivos" when enumerated files == 0.
 * - Shows "Cobertura completa" strictly when enumerated sum equals reported used capacity (> 0).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginDetailsSheet(
    source: StorageSource,
    volume: Volume?,
    summary: EnumeratedSourceSummary?,
    onDismiss: () -> Unit,
    onImportFiles: () -> Unit,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var aboutExpanded by remember { mutableStateOf(false) }

    val isPrivate = source.kind == SourceKind.APP_PRIVATE
    val roleContainer = MaterialTheme.colorScheme.primaryContainer
    val roleOnContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val rolePrimary = MaterialTheme.colorScheme.primary
    val roleOnPrimary = MaterialTheme.colorScheme.onPrimary
    val iconRes = if (isPrivate) R.drawable.solar_storage_outline else R.drawable.solar_folder_open_outline

    val capacity = volume?.capacity
    val totalBytes = capacity?.totalBytes?.takeIf { it > 0L }
    val freeBytes = capacity?.freeBytes
    val availableBytes = capacity?.availableBytes ?: freeBytes
    val usedBytes =
        if (totalBytes != null && availableBytes != null) {
            (totalBytes - availableBytes).coerceIn(0L, totalBytes)
        } else {
            null
        }
    val progress =
        if (totalBytes != null && usedBytes != null) {
            (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }

    val enumeratedFileCount = summary?.fileCount ?: 0
    val enumeratedBytes = summary?.enumeratedBytes ?: 0L
    // "Cobertura completa" strictly when enumerated files exist AND enumerated sum equals reported used capacity
    val hasCompleteCoverage =
        enumeratedFileCount > 0 &&
            usedBytes != null &&
            usedBytes > 0L &&
            enumeratedBytes == usedBytes

    val hasOverlayHost = LocalOverlayBlurController.current != null
    RegisterOverlayBlur(active = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = OriginSheetTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = if (hasOverlayHost) Color.Transparent else Color.Black.copy(alpha = 0.32f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
        },
        modifier = Modifier.testTag("origin_details_sheet"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Origin header matching the card style (no technical state pill)
            ElevatedCard(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .expressiveDepthGradient(
                                containerColor = roleContainer,
                                primaryColor = rolePrimary,
                                onPrimaryColor = roleOnPrimary,
                                isDark = extended.isDark,
                                animationsEnabled = animationsEnabled,
                            ).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        OrganicIconBadge(
                            iconRes = iconRes,
                            shape = CircleShape,
                            containerColor = rolePrimary,
                            iconTint = roleOnPrimary,
                            sizeDp = 48,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = source.label,
                                style = MaterialTheme.typography.headlineSmall,
                                color = roleOnContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (usedBytes != null && totalBytes != null) {
                                Text(
                                    text =
                                        "${Formatters.formatBytesPrecise(usedBytes)} de ${Formatters.formatBytesPrecise(totalBytes)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = roleOnContainer.copy(alpha = 0.84f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (progress != null) {
                        ExpressiveWavyStorageProgress(
                            progress = progress,
                            fillColor = rolePrimary,
                            trackColor = roleOnContainer.copy(alpha = 0.16f),
                            animationsEnabled = animationsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    // Total, Livre e Disponível in bodyLarge with SemiBold (600) values
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OriginMetricRow(
                            label = stringResource(R.string.storage_total),
                            value = Formatters.formatBytesPrecise(totalBytes),
                            contentColor = roleOnContainer,
                        )
                        OriginMetricRow(
                            label = stringResource(R.string.storage_free),
                            value = Formatters.formatBytesPrecise(freeBytes),
                            contentColor = roleOnContainer,
                        )
                        OriginMetricRow(
                            label = stringResource(R.string.storage_available),
                            value = Formatters.formatBytesPrecise(availableBytes),
                            contentColor = roleOnContainer,
                        )
                    }
                }
            }

            // Empty enumerated state vs exact coverage badge
            if (enumeratedFileCount == 0) {
                ElevatedCard(
                    shape = OriginSectionCardShape,
                    colors =
                        CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("origin_empty_enumerated_card"),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OrganicIconBadge(
                            iconRes = R.drawable.solar_file_add_outline,
                            shape = Cookie12Shape,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                            sizeDp = 56,
                        )
                        Text(
                            text = stringResource(R.string.origin_empty_enumerated),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        FilledTonalButton(
                            onClick = {
                                onDismiss()
                                onImportFiles()
                            },
                            shape = CircleShape,
                            colors =
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            modifier =
                                Modifier
                                    .height(48.dp)
                                    .testTag("origin_import_files_button"),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_upload_outline),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_import_files),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            } else if (hasCompleteCoverage) {
                Row(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(extended.statusOkBg)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("origin_complete_coverage_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_check_circle_outline),
                        contentDescription = null,
                        tint = extended.statusOkText,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.storage_coverage_complete),
                        style = MaterialTheme.typography.labelLarge,
                        color = extended.statusOkText,
                    )
                }
            }

            // Collapsible "Sobre estes números" section (collapsed by default)
            val chevronRotation by animateFloatAsState(
                targetValue = if (aboutExpanded) 90f else 0f,
                animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
                label = "origin_about_chevron",
            )
            ElevatedCard(
                shape = OriginSectionCardShape,
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable { aboutExpanded = !aboutExpanded }
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .testTag("origin_about_numbers_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_info_outline),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.origin_about_numbers),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            painter = painterResource(R.drawable.solar_chevron_right_outline),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier =
                                Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = chevronRotation },
                        )
                    }

                    AnimatedVisibility(
                        visible = aboutExpanded,
                        enter =
                            if (animationsEnabled) {
                                expandVertically(animationSpec = expressiveSpring()) + fadeIn(expressiveSpring())
                            } else {
                                fadeIn(snap())
                            },
                        exit =
                            if (animationsEnabled) {
                                shrinkVertically(animationSpec = expressiveSpring()) + fadeOut(expressiveSpring())
                            } else {
                                fadeOut(snap())
                            },
                    ) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                            OriginDetailNoteRow(
                                label = stringResource(R.string.origin_statfs_reported),
                                value =
                                    if (totalBytes != null) {
                                        Formatters.formatBytesPrecise(totalBytes)
                                    } else {
                                        "Indisponível"
                                    },
                            )
                            OriginDetailNoteRow(
                                label = stringResource(R.string.origin_enumerated_sum),
                                value =
                                    "${Formatters.formatBytesPrecise(enumeratedBytes)} ($enumeratedFileCount arq.)",
                            )
                            val sampledAt = capacity?.sampledAt ?: summary?.sampledAt
                            if (sampledAt != null) {
                                OriginDetailNoteRow(
                                    label = stringResource(R.string.storage_sampled_at),
                                    value = Formatters.formatTimestamp(sampledAt),
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.storage_volume_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OriginMetricRow(
    label: String,
    value: String,
    contentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor.copy(alpha = 0.84f),
        )
        Text(
            text = value,
            style =
                MaterialTheme.typography.bodyLarge
                    .tabularBold()
                    .copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
        )
    }
}

@Composable
private fun OriginDetailNoteRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style =
                MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
