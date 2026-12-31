// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.CategoryStorageUsage
import com.hellojuicystudio.gaveta.data.DailyActivityPoint
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApk
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAud
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDoc
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImg
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVid
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZip
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipDark
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

private val ChartCardShape = RoundedCornerShape(28.dp)

@Composable
private fun rememberChartProgress(triggerKey: Any): Float {
    val animationsEnabled = rememberAnimationsEnabled()
    val progress = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    LaunchedEffect(triggerKey, animationsEnabled) {
        if (animationsEnabled) {
            progress.snapTo(0f)
            progress.animateTo(targetValue = 1f, animationSpec = expressiveSpring())
        } else {
            progress.animateTo(targetValue = 1f, animationSpec = snap())
        }
    }
    return progress.value.coerceIn(0f, 1.05f)
}

@Composable
fun CategoryDonutChartCard(
    usages: List<CategoryStorageUsage>,
    totalBytes: Long,
    onEmptyAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val hasData = totalBytes > 0L && usages.any { it.totalBytes > 0L }
    val progress = rememberChartProgress(triggerKey = totalBytes).coerceIn(0f, 1f)
    val container = MaterialTheme.colorScheme.secondaryContainer
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer

    ElevatedCard(
        shape = ChartCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = container),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("chart_category_donut"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.home_chart_usage_title),
                style = MaterialTheme.typography.titleLarge,
                color = onContainer,
            )

            if (!hasData) {
                ExpressiveChartEmptyState(
                    iconRes = R.drawable.solar_pie_chart_outline,
                    shape = Cookie12Shape,
                    title = stringResource(R.string.home_chart_usage_empty_title),
                    subtitle = stringResource(R.string.home_chart_usage_empty_subtitle),
                    actionLabel = stringResource(R.string.home_continue_empty_action),
                    onAction = onEmptyAction,
                )
            } else {
                val trackColor = onContainer.copy(alpha = 0.14f)
                val slicePairs =
                    usages.map { usage ->
                        usage to chartCategoryColor(usage.category, extended.isDark)
                    }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier.size(134.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(134.dp)) {
                            val strokeWidth = 18.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            val topLeft = Offset(inset, inset)
                            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke,
                            )

                            val nonZeroSlices = slicePairs.filter { it.first.totalBytes > 0L }
                            val gapDegrees = if (nonZeroSlices.size > 1) 4f else 0f
                            val availableSweep = (360f - gapDegrees * nonZeroSlices.size).coerceAtLeast(1f)
                            val animatedSweepTotal = availableSweep * progress
                            var startAngle = -90f
                            var drawn = 0f

                            nonZeroSlices.forEach { (usage, color) ->
                                val rawSweep = (usage.totalBytes.toFloat() / totalBytes.toFloat()) * availableSweep
                                val remaining = (animatedSweepTotal - drawn).coerceAtLeast(0f)
                                val sweep = rawSweep.coerceAtMost(remaining)
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke,
                                    )
                                }
                                drawn += rawSweep
                                startAngle += rawSweep + gapDegrees
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = Formatters.formatBytes(totalBytes),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = onContainer,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(R.string.home_chart_usage_total),
                                style = MaterialTheme.typography.labelSmall,
                                color = onContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        slicePairs.forEach { (usage, color) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(chartCategoryLabelRes(usage.category)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = onContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Formatters.formatBytes(usage.totalBytes),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (usage.totalBytes > 0L) onContainer else onContainer.copy(alpha = 0.6f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyActivityChartCard(
    points: List<DailyActivityPoint>,
    onEmptyAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCount = points.sumOf { it.count }
    val hasData = points.isNotEmpty() && totalCount > 0
    val maxCount = (points.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val progress = rememberChartProgress(triggerKey = totalCount).coerceIn(0f, 1.05f)
    val container = MaterialTheme.colorScheme.secondaryContainer
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer

    ElevatedCard(
        shape = ChartCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = container),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("chart_weekly_activity"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.home_chart_activity_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = onContainer,
                )
                Text(
                    text = stringResource(R.string.home_chart_activity_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onContainer.copy(alpha = 0.78f),
                )
            }

            if (!hasData) {
                ExpressiveChartEmptyState(
                    iconRes = R.drawable.solar_calendar_outline,
                    shape = Flower6Shape,
                    title = stringResource(R.string.home_chart_activity_empty_title),
                    subtitle = stringResource(R.string.home_chart_activity_empty_subtitle),
                    actionLabel = stringResource(R.string.action_import_files),
                    onAction = onEmptyAction,
                )
            } else {
                val activeColor = MaterialTheme.colorScheme.tertiary
                val inactiveColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f)
                val baselineColor = onContainer.copy(alpha = 0.22f)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        points.forEach { point ->
                            Text(
                                text = if (point.count > 0) point.count.toString() else "",
                                style =
                                    MaterialTheme.typography.titleMedium.copy(
                                        fontSize = if (point.isToday) 16.sp else 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                color = if (point.isToday) activeColor else onContainer.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Canvas(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(114.dp),
                    ) {
                        val baselineY = size.height - 2.dp.toPx()
                        drawLine(
                            color = baselineColor,
                            start = Offset(0f, baselineY),
                            end = Offset(size.width, baselineY),
                            strokeWidth = 1.dp.toPx(),
                        )

                        val slotWidth = size.width / points.size.toFloat()
                        val barWidth = (slotWidth * 0.54f).coerceAtMost(30.dp.toPx())
                        val maxBarHeight = (baselineY - 8.dp.toPx()).coerceAtLeast(1f)
                        val minVisibleHeight = 6.dp.toPx()
                        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                        points.forEachIndexed { index, point ->
                            val ratio = point.count.toFloat() / maxCount.toFloat()
                            val targetHeight =
                                if (point.count > 0) {
                                    (ratio * maxBarHeight).coerceAtLeast(minVisibleHeight)
                                } else {
                                    4.dp.toPx()
                                }
                            val animatedHeight = (targetHeight * progress).coerceIn(0f, baselineY)
                            val left = slotWidth * index + (slotWidth - barWidth) / 2f
                            val top = baselineY - animatedHeight
                            drawRoundRect(
                                color = if (point.isToday) activeColor else inactiveColor,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, animatedHeight),
                                cornerRadius = radius,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        points.forEach { point ->
                            Text(
                                text = point.dateLabel,
                                style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                color = if (point.isToday) activeColor else onContainer.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LargestFilesChartCard(
    files: List<IndexedFileItem>,
    onFileClick: (IndexedFileItem) -> Unit,
    onEmptyAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxBytes = (files.maxOfOrNull { it.item.sizeBytes ?: 0L } ?: 0L).coerceAtLeast(1L)
    val signature = remember(files) { files.sumOf { it.item.sizeBytes ?: 0L } + files.size }
    val progress = rememberChartProgress(triggerKey = signature).coerceIn(0f, 1f)
    val container = MaterialTheme.colorScheme.secondaryContainer
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer

    ElevatedCard(
        shape = ChartCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = container),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("chart_largest_files"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.home_chart_largest_title),
                style = MaterialTheme.typography.titleLarge,
                color = onContainer,
            )

            if (files.isEmpty()) {
                ExpressiveChartEmptyState(
                    iconRes = R.drawable.solar_file_outline,
                    shape = Cookie12Shape,
                    title = stringResource(R.string.home_chart_largest_empty_title),
                    subtitle = stringResource(R.string.home_chart_largest_empty_subtitle),
                    actionLabel = stringResource(R.string.action_import_files),
                    onAction = onEmptyAction,
                )
            } else {
                val trackColor = onContainer.copy(alpha = 0.14f)
                val barStartColor = MaterialTheme.colorScheme.secondary
                val barEndColor = MaterialTheme.colorScheme.tertiary

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    files.forEachIndexed { index, indexed ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val sizeBytes = (indexed.item.sizeBytes ?: 0L).coerceAtLeast(0L)
                        val ratio = (sizeBytes.toFloat() / maxBytes.toFloat()).coerceIn(0f, 1f)

                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .expressivePressScale(interactionSource)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onFileClick(indexed) },
                                    )
                                    .padding(vertical = 2.dp)
                                    .testTag("largest_file_bar_$index"),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = indexed.item.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = onContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = Formatters.formatBytes(sizeBytes),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = onContainer,
                                    maxLines = 1,
                                )
                            }

                            Canvas(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(10.dp),
                            ) {
                                val corner = CornerRadius(size.height / 2f, size.height / 2f)
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset.Zero,
                                    size = size,
                                    cornerRadius = corner,
                                )
                                val filledWidth =
                                    (size.width * ratio * progress)
                                        .coerceAtLeast(if (ratio > 0f) size.height else 0f)
                                        .coerceAtMost(size.width)
                                if (filledWidth > 0f) {
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(listOf(barStartColor, barEndColor)),
                                        topLeft = Offset.Zero,
                                        size = Size(filledWidth, size.height),
                                        cornerRadius = corner,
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

@Composable
private fun ExpressiveChartEmptyState(
    iconRes: Int,
    shape: Shape,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OrganicIconBadge(
            iconRes = iconRes,
            shape = shape,
            containerColor = MaterialTheme.colorScheme.secondary,
            iconTint = MaterialTheme.colorScheme.onSecondary,
            sizeDp = 48,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = onContainer,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = onContainer.copy(alpha = 0.80f),
            )
        }
        FilledTonalButton(
            onClick = onAction,
            shape = CircleShape,
            colors =
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                    contentColor = onContainer,
                ),
            modifier = Modifier.height(48.dp),
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun chartCategoryColor(
    category: FileCategory,
    isDark: Boolean,
): Color =
    if (isDark) {
        when (category) {
            FileCategory.IMAGES -> GavetaCategoryImgDark
            FileCategory.VIDEOS -> GavetaCategoryVidDark
            FileCategory.DOCUMENTS -> GavetaCategoryDocDark
            FileCategory.AUDIO -> GavetaCategoryAudDark
            FileCategory.ARCHIVES -> GavetaCategoryZipDark
            FileCategory.APKS -> GavetaCategoryApkDark
            else -> GavetaCategoryImgDark
        }
    } else {
        when (category) {
            FileCategory.IMAGES -> GavetaCategoryImg
            FileCategory.VIDEOS -> GavetaCategoryVid
            FileCategory.DOCUMENTS -> GavetaCategoryDoc
            FileCategory.AUDIO -> GavetaCategoryAud
            FileCategory.ARCHIVES -> GavetaCategoryZip
            FileCategory.APKS -> GavetaCategoryApk
            else -> GavetaCategoryImg
        }
    }

private fun chartCategoryLabelRes(category: FileCategory): Int =
    when (category) {
        FileCategory.RECENT -> R.string.cat_recent
        FileCategory.DOCUMENTS -> R.string.cat_documents
        FileCategory.IMAGES -> R.string.cat_images
        FileCategory.VIDEOS -> R.string.cat_videos
        FileCategory.AUDIO -> R.string.cat_audio
        FileCategory.ARCHIVES -> R.string.cat_archives
        FileCategory.APKS -> R.string.cat_apks
        FileCategory.MORE -> R.string.cat_more
    }
