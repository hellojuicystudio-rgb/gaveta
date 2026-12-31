// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.Volume
import com.hellojuicystudio.gaveta.data.EnumeratedSourceSummary
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.SourceKind
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.ui.components.Clover4Shape
import com.hellojuicystudio.gaveta.ui.components.Cookie12Shape
import com.hellojuicystudio.gaveta.ui.components.Cookie8Shape
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.OrganicPillShape
import com.hellojuicystudio.gaveta.ui.components.SquircleShape
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.expressiveSpring
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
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

internal val FilesCategoryOrder =
    listOf(
        FileCategory.DOCUMENTS,
        FileCategory.IMAGES,
        FileCategory.VIDEOS,
        FileCategory.AUDIO,
        FileCategory.ARCHIVES,
        FileCategory.APKS,
    )

private val FilesCardShape = RoundedCornerShape(24.dp)

@Composable
internal fun FilesCategoryGrid(
    countMap: Map<FileCategory, Int>,
    onOpenCategory: (FileCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FilesCategoryOrder.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { category ->
                    FilesCategoryShortcutCard(
                        category = category,
                        count = countMap[category] ?: 0,
                        onClick = { onOpenCategory(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FilesCategoryShortcutCard(
    category: FileCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val visual = filesCategoryVisual(category, extended.isDark)
    val countLabel = if (count == 1) "1 arquivo" else "$count arquivos"

    ElevatedCard(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = FilesCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = visual.containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .expressivePressScale(interactionSource)
                .testTag("files_cat_${category.name.lowercase()}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OrganicIconBadge(
                iconRes = visual.iconRes,
                shape = visual.shape,
                containerColor = visual.badgeColor,
                iconTint = visual.badgeIconColor,
                sizeDp = 44,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(visual.labelRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = visual.onContainerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = visual.onContainerColor.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun FilesOriginCard(
    source: StorageSource,
    isSelected: Boolean,
    volume: Volume?,
    summary: EnumeratedSourceSummary?,
    onSelect: () -> Unit,
    onConnectSafFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPrivate = source.kind == SourceKind.APP_PRIVATE
    val containerColor =
        when {
            isSelected && isPrivate -> MaterialTheme.colorScheme.primaryContainer
            isSelected && !isPrivate -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val onContainerColor =
        when {
            isSelected && isPrivate -> MaterialTheme.colorScheme.onPrimaryContainer
            isSelected && !isPrivate -> MaterialTheme.colorScheme.onSecondaryContainer
            else -> MaterialTheme.colorScheme.onSurface
        }
    val rolePrimary = if (isPrivate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val roleOnPrimary = if (isPrivate) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary
    val iconRes = if (isPrivate) R.drawable.solar_storage_outline else R.drawable.solar_folder_open_outline
    val badgeShape = if (isPrivate) Cookie12Shape else Flower6Shape

    val capacity = volume?.capacity
    val totalBytes = capacity?.totalBytes?.takeIf { it > 0L }
    val freeBytes = capacity?.availableBytes ?: capacity?.freeBytes
    val usedBytes =
        if (totalBytes != null && freeBytes != null) {
            (totalBytes - freeBytes).coerceIn(0L, totalBytes)
        } else {
            null
        }
    val progress =
        if (totalBytes != null && usedBytes != null) {
            (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }

    val usageText =
        when {
            !source.isAccessible -> stringResource(R.string.files_source_revoked)
            totalBytes != null && usedBytes != null ->
                "${Formatters.formatBytesPrecise(usedBytes)} de ${Formatters.formatBytesPrecise(totalBytes)}"
            summary != null -> {
                val itemCount = summary.fileCount + summary.folderCount
                val itemLabel = if (itemCount == 1) "1 item" else "$itemCount itens"
                "${Formatters.formatBytesPrecise(summary.enumeratedBytes)} • $itemLabel"
            }
            else -> "Pronto para uso"
        }

    ElevatedCard(
        onClick = {
            if (source.isAccessible) {
                onSelect()
            } else {
                onConnectSafFolder()
            }
        },
        interactionSource = interactionSource,
        shape = FilesCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource)
                .testTag("files_origin_${source.sourceId.value}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrganicIconBadge(
                    iconRes = iconRes,
                    shape = badgeShape,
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
                        style = MaterialTheme.typography.titleMedium,
                        color = onContainerColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = usageText,
                        style = MaterialTheme.typography.bodySmall,
                        color = onContainerColor.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isSelected && source.isAccessible) {
                    Icon(
                        painter = painterResource(R.drawable.solar_check_circle_outline),
                        contentDescription = "Origem selecionada",
                        tint = rolePrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            if (!source.isAccessible) {
                FilledTonalButton(
                    onClick = onConnectSafFolder,
                    shape = CircleShape,
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = rolePrimary.copy(alpha = 0.22f),
                            contentColor = onContainerColor,
                        ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier =
                        Modifier
                            .height(48.dp)
                            .testTag("files_reconnect_saf_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_folder_add_outline),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.files_connect_folder),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else if (progress != null) {
                RoundedLinearProgressBar(
                    progress = progress,
                    fillColor = rolePrimary,
                    trackColor = onContainerColor.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun FilesDisconnectedOriginCard(
    onConnectSafFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val onContainerColor = MaterialTheme.colorScheme.onSurface

    ElevatedCard(
        onClick = onConnectSafFolder,
        interactionSource = interactionSource,
        shape = FilesCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource)
                .testTag("files_origin_connect_saf"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrganicIconBadge(
                    iconRes = R.drawable.solar_folder_add_outline,
                    shape = Flower6Shape,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    iconTint = MaterialTheme.colorScheme.onSecondary,
                    sizeDp = 48,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.files_sd_or_saf_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = onContainerColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.files_sd_or_saf_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = onContainerColor.copy(alpha = 0.80f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FilledTonalButton(
                onClick = onConnectSafFolder,
                shape = CircleShape,
                colors =
                    ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier =
                    Modifier
                        .height(48.dp)
                        .testTag("files_connect_saf_button"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_folder_add_outline),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.files_connect_folder),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun RoundedLinearProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val animated = remember { Animatable(if (animationsEnabled) 0f else progress) }
    LaunchedEffect(progress, animationsEnabled) {
        if (animationsEnabled) {
            animated.animateTo(progress.coerceIn(0f, 1f), animationSpec = expressiveSpring())
        } else {
            animated.animateTo(progress.coerceIn(0f, 1f), animationSpec = snap())
        }
    }
    Canvas(
        modifier =
            modifier
                .height(8.dp),
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = radius,
        )
        val fraction = animated.value.coerceIn(0f, 1f)
        val fillWidth = (size.width * fraction).coerceAtLeast(if (fraction > 0f) size.height else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset.Zero,
                size = Size(fillWidth.coerceAtMost(size.width), size.height),
                cornerRadius = radius,
            )
        }
    }
}

internal data class FilesCategoryVisual(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val shape: Shape,
    val containerColor: Color,
    val onContainerColor: Color,
    val badgeColor: Color,
    val badgeIconColor: Color,
)

@Composable
internal fun filesCategoryVisual(
    category: FileCategory,
    isDark: Boolean,
): FilesCategoryVisual =
    when (category) {
        FileCategory.DOCUMENTS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_documents,
                iconRes = R.drawable.solar_document_outline,
                shape = SquircleShape,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                badgeColor = if (isDark) GavetaCategoryDocDark else GavetaCategoryDoc,
                badgeIconColor = MaterialTheme.colorScheme.onTertiary,
            )
        FileCategory.IMAGES ->
            FilesCategoryVisual(
                labelRes = R.string.cat_images,
                iconRes = R.drawable.solar_image_outline,
                shape = Cookie8Shape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                badgeColor = if (isDark) GavetaCategoryImgDark else GavetaCategoryImg,
                badgeIconColor = MaterialTheme.colorScheme.onSecondary,
            )
        FileCategory.VIDEOS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_videos,
                iconRes = R.drawable.solar_video_outline,
                shape = OrganicPillShape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                badgeColor = if (isDark) GavetaCategoryVidDark else GavetaCategoryVid,
                badgeIconColor = MaterialTheme.colorScheme.onSecondary,
            )
        FileCategory.AUDIO ->
            FilesCategoryVisual(
                labelRes = R.string.cat_audio,
                iconRes = R.drawable.solar_audio_outline,
                shape = Flower6Shape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                badgeColor = if (isDark) GavetaCategoryAudDark else GavetaCategoryAud,
                badgeIconColor = MaterialTheme.colorScheme.onSecondary,
            )
        FileCategory.ARCHIVES ->
            FilesCategoryVisual(
                labelRes = R.string.cat_archives,
                iconRes = R.drawable.solar_archive_outline,
                shape = Clover4Shape,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                badgeColor = if (isDark) GavetaCategoryZipDark else GavetaCategoryZip,
                badgeIconColor = MaterialTheme.colorScheme.onTertiary,
            )
        FileCategory.APKS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_apks,
                iconRes = R.drawable.solar_apk_outline,
                shape = Cookie12Shape,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                badgeColor = if (isDark) GavetaCategoryApkDark else GavetaCategoryApk,
                badgeIconColor = MaterialTheme.colorScheme.onTertiary,
            )
        FileCategory.RECENT ->
            FilesCategoryVisual(
                labelRes = R.string.cat_recent,
                iconRes = R.drawable.solar_history_outline,
                shape = SquircleShape,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                badgeColor = MaterialTheme.colorScheme.primary,
                badgeIconColor = MaterialTheme.colorScheme.onPrimary,
            )
        FileCategory.MORE ->
            FilesCategoryVisual(
                labelRes = R.string.cat_more,
                iconRes = R.drawable.solar_file_outline,
                shape = Flower6Shape,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                badgeColor = MaterialTheme.colorScheme.primary,
                badgeIconColor = MaterialTheme.colorScheme.onPrimary,
            )
    }
