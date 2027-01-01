// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownDivider
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenu
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenuItem
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.MorphingCategoryBadge
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.OrganicPillShape
import com.hellojuicystudio.gaveta.ui.components.SquircleShape
import com.hellojuicystudio.gaveta.ui.components.expressiveDepthGradient
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.expressiveSpring
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.CategoryTonalFamily
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApk
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAud
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDoc
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImg
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnApkContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnApkContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnAudContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnAudContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnImgContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnImgContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnVidContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnVidContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnZipContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnZipContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVid
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZip
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.rememberAnimatedCardTitleStyle
import com.hellojuicystudio.gaveta.ui.theme.tabularBold

internal val FilesCategoryOrder =
    listOf(
        FileCategory.DOCUMENTS,
        FileCategory.IMAGES,
        FileCategory.VIDEOS,
        FileCategory.AUDIO,
        FileCategory.ARCHIVES,
        FileCategory.APKS,
    )

private val OverviewCardShape = RoundedCornerShape(28.dp)

@Composable
internal fun FilesCategoryGrid(
    countMap: Map<FileCategory, Int>,
    notesCount: Int,
    activeCategory: FileCategory?,
    onOpenCategory: (FileCategory) -> Unit,
    onOpenNotes: () -> Unit,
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
                        isSelected = activeCategory == category,
                        onClick = { onOpenCategory(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        FilesNotesShortcutCard(
            notesCount = notesCount,
            onClick = onOpenNotes,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FilesNotesShortcutCard(
    notesCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val isDark = extended.isDark
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val primaryColor = if (isDark) GavetaCategoryNotesDark else GavetaCategoryNotesLight
    val onPrimaryColor = if (isDark) GavetaCategoryNotesOnPrimaryDark else Color.White
    val containerColor = if (isDark) GavetaCategoryNotesContainerDark else GavetaCategoryNotesContainerLight
    val onContainerColor = if (isDark) GavetaCategoryOnNotesContainerDark else GavetaCategoryOnNotesContainerLight

    val countLabel =
        when (notesCount) {
            0 -> "Nenhuma nota"
            1 -> "1 nota"
            else -> "$notesCount notas"
        }
    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleLarge,
        )

    ElevatedCard(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = OverviewCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("files_cat_notes"),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = containerColor,
                        primaryColor = primaryColor,
                        onPrimaryColor = onPrimaryColor,
                        isDark = isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                    )
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MorphingCategoryBadge(
                iconRes = R.drawable.solar_document_outline,
                containerColor = primaryColor,
                iconTint = onPrimaryColor,
                morphedToCircle = isPressed,
                sizeDp = 44,
                animationsEnabled = animationsEnabled,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Notas",
                    style = titleStyle,
                    color = onContainerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelLarge.tabularBold(),
                    color = onContainerColor.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(R.drawable.solar_chevron_right_outline),
                contentDescription = null,
                tint = onContainerColor.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FilesCategoryShortcutCard(
    category: FileCategory,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val visual = filesCategoryVisual(category, extended.isDark)
    val countLabel = if (count == 1) "1 arquivo" else "$count arquivos"
    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleLarge,
        )

    ElevatedCard(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = OverviewCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("files_cat_${category.name.lowercase()}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = visual.containerColor,
                        primaryColor = visual.badgeColor,
                        onPrimaryColor = visual.badgeIconColor,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                    )
                    .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MorphingCategoryBadge(
                iconRes = visual.iconRes,
                containerColor = visual.badgeColor,
                iconTint = visual.badgeIconColor,
                morphedToCircle = isSelected || isPressed,
                sizeDp = 44,
                animationsEnabled = animationsEnabled,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(visual.labelRes),
                    style = titleStyle,
                    color = visual.onContainerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.bodyMedium.tabularBold(),
                    color = visual.onContainerColor.copy(alpha = 0.84f),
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
    onOpenDetails: () -> Unit,
    onConnectSafFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var originMenuExpanded by remember { mutableStateOf(false) }
    val isPrivate = source.kind == SourceKind.APP_PRIVATE
    val extended = LocalGavetaColors.current
    // Active origin card always uses the primary blue tonal family gradient
    val containerColor =
        if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val onContainerColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    val rolePrimary =
        if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else if (isPrivate) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondary
        }
    val roleOnPrimary =
        if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else if (isPrivate) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSecondary
        }
    val gradientPrimary =
        if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        }
    val gradientOnPrimary =
        if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    val iconRes = if (isPrivate) R.drawable.solar_storage_outline else R.drawable.solar_folder_open_outline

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

    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleLarge,
        )

    ElevatedCard(
        onClick = {
            if (source.isAccessible) {
                onSelect()
                onOpenDetails()
            } else {
                onConnectSafFolder()
            }
        },
        interactionSource = interactionSource,
        shape = OverviewCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("files_origin_${source.sourceId.value}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = containerColor,
                        primaryColor = gradientPrimary,
                        onPrimaryColor = gradientOnPrimary,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                        pulseGlow = isSelected && source.isAccessible,
                    )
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
                    shape = CircleShape,
                    containerColor = if (isSelected) rolePrimary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    iconTint = if (isSelected) roleOnPrimary else rolePrimary,
                    sizeDp = 44,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = source.label,
                        style = titleStyle,
                        color = onContainerColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = usageText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = onContainerColor.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isSelected && source.isAccessible) {
                    Icon(
                        painter = painterResource(R.drawable.solar_check_circle_outline),
                        contentDescription = "Origem selecionada",
                        tint = if (extended.isDark) Color.White else rolePrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Box {
                    IconButton(
                        onClick = { originMenuExpanded = true },
                        modifier =
                            Modifier
                                .size(48.dp)
                                .testTag("files_origin_menu_${source.sourceId.value}"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_more_vertical_outline),
                            contentDescription = stringResource(R.string.files_origin_options),
                            tint = onContainerColor.copy(alpha = 0.88f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    ExpressiveDropdownMenu(
                        expanded = originMenuExpanded,
                        onDismissRequest = { originMenuExpanded = false },
                    ) {
                        if (source.isAccessible) {
                            ExpressiveDropdownMenuItem(
                                text =
                                    stringResource(
                                        if (isSelected) R.string.files_origin_active else R.string.files_origin_select,
                                    ),
                                iconRes =
                                    if (isPrivate) {
                                        R.drawable.solar_storage_outline
                                    } else {
                                        R.drawable.solar_folder_open_outline
                                    },
                                selected = isSelected,
                                onClick = {
                                    originMenuExpanded = false
                                    onSelect()
                                },
                                testTag = "files_origin_menu_select_${source.sourceId.value}",
                            )
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.origin_details_action),
                                iconRes = R.drawable.solar_info_outline,
                                onClick = {
                                    originMenuExpanded = false
                                    onOpenDetails()
                                },
                                testTag = "files_origin_menu_details_${source.sourceId.value}",
                            )
                            ExpressiveDropdownDivider()
                        }
                        ExpressiveDropdownMenuItem(
                            text =
                                stringResource(
                                    if (!source.isAccessible) {
                                        R.string.files_origin_reconnect
                                    } else {
                                        R.string.files_connect_folder
                                    },
                                ),
                            iconRes = R.drawable.solar_folder_add_outline,
                            onClick = {
                                originMenuExpanded = false
                                onConnectSafFolder()
                            },
                            testTag = "files_origin_menu_connect_${source.sourceId.value}",
                        )
                    }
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
                ExpressiveWavyStorageProgress(
                    progress = progress,
                    fillColor = rolePrimary,
                    trackColor = onContainerColor.copy(alpha = 0.16f),
                    animationsEnabled = animationsEnabled,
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
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val extended = LocalGavetaColors.current
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val onContainerColor = MaterialTheme.colorScheme.onSurface
    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleLarge,
        )

    ElevatedCard(
        onClick = onConnectSafFolder,
        interactionSource = interactionSource,
        shape = OverviewCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("files_origin_connect_saf"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = containerColor,
                        primaryColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        onPrimaryColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                    )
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
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    iconTint = MaterialTheme.colorScheme.onSecondary,
                    sizeDp = 44,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.files_sd_or_saf_title),
                        style = titleStyle,
                        color = onContainerColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.files_sd_or_saf_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onContainerColor.copy(alpha = 0.82f),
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExpressiveWavyStorageProgress(
    progress: Float,
    fillColor: Color,
    trackColor: Color,
    animationsEnabled: Boolean = rememberAnimationsEnabled(),
    modifier: Modifier = Modifier,
) {
    val animated = remember { Animatable(if (animationsEnabled) 0f else progress.coerceIn(0f, 1f)) }
    LaunchedEffect(progress, animationsEnabled) {
        if (animationsEnabled) {
            animated.animateTo(progress.coerceIn(0f, 1f), animationSpec = expressiveSpring())
        } else {
            animated.animateTo(progress.coerceIn(0f, 1f), animationSpec = snap())
        }
    }
    LinearWavyProgressIndicator(
        progress = { animated.value.coerceIn(0f, 1f) },
        color = fillColor,
        trackColor = trackColor,
        amplitude = { value -> if (animationsEnabled && value > 0.02f && value < 0.99f) 0.55f else 0f },
        wavelength = 28.dp,
        waveSpeed = if (animationsEnabled) 14.dp else 0.dp,
        modifier = modifier,
    )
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
internal fun categoryTonalFamily(
    category: FileCategory,
    isDark: Boolean,
): CategoryTonalFamily =
    when (category) {
        // Documentos: Violeta (~290°)
        FileCategory.DOCUMENTS ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryDocDark,
                    onPrimary = GavetaCategoryDocOnPrimaryDark,
                    container = GavetaCategoryDocContainerDark,
                    onContainer = GavetaCategoryOnDocContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryDoc,
                    onPrimary = Color.White,
                    container = GavetaCategoryDocContainerLight,
                    onContainer = GavetaCategoryOnDocContainerLight,
                )
            }
        // Imagens: Teal (~180°)
        FileCategory.IMAGES ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryImgDark,
                    onPrimary = GavetaCategoryImgOnPrimaryDark,
                    container = GavetaCategoryImgContainerDark,
                    onContainer = GavetaCategoryOnImgContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryImg,
                    onPrimary = Color.White,
                    container = GavetaCategoryImgContainerLight,
                    onContainer = GavetaCategoryOnImgContainerLight,
                )
            }
        // Vídeos: Azul-índigo (~250°), mais claro que o primário
        FileCategory.VIDEOS ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryVidDark,
                    onPrimary = GavetaCategoryVidOnPrimaryDark,
                    container = GavetaCategoryVidContainerDark,
                    onContainer = GavetaCategoryOnVidContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryVid,
                    onPrimary = Color.White,
                    container = GavetaCategoryVidContainerLight,
                    onContainer = GavetaCategoryOnVidContainerLight,
                )
            }
        // Músicas: Rosa (~340°)
        FileCategory.AUDIO ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryAudDark,
                    onPrimary = GavetaCategoryAudOnPrimaryDark,
                    container = GavetaCategoryAudContainerDark,
                    onContainer = GavetaCategoryOnAudContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryAud,
                    onPrimary = Color.White,
                    container = GavetaCategoryAudContainerLight,
                    onContainer = GavetaCategoryOnAudContainerLight,
                )
            }
        // Compactados: Âmbar (~45°)
        FileCategory.ARCHIVES ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryZipDark,
                    onPrimary = GavetaCategoryZipOnPrimaryDark,
                    container = GavetaCategoryZipContainerDark,
                    onContainer = GavetaCategoryOnZipContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryZip,
                    onPrimary = Color.White,
                    container = GavetaCategoryZipContainerLight,
                    onContainer = GavetaCategoryOnZipContainerLight,
                )
            }
        // APKs: Verde (~140°)
        FileCategory.APKS ->
            if (isDark) {
                CategoryTonalFamily(
                    primary = GavetaCategoryApkDark,
                    onPrimary = GavetaCategoryApkOnPrimaryDark,
                    container = GavetaCategoryApkContainerDark,
                    onContainer = GavetaCategoryOnApkContainerDark,
                )
            } else {
                CategoryTonalFamily(
                    primary = GavetaCategoryApk,
                    onPrimary = Color.White,
                    container = GavetaCategoryApkContainerLight,
                    onContainer = GavetaCategoryOnApkContainerLight,
                )
            }
        // Recentes / Mais: azul primário do app
        FileCategory.RECENT, FileCategory.MORE ->
            CategoryTonalFamily(
                primary = MaterialTheme.colorScheme.primary,
                onPrimary = MaterialTheme.colorScheme.onPrimary,
                container = MaterialTheme.colorScheme.primaryContainer,
                onContainer = MaterialTheme.colorScheme.onPrimaryContainer,
            )
    }

@Composable
internal fun filesCategoryVisual(
    category: FileCategory,
    isDark: Boolean,
): FilesCategoryVisual {
    val family = categoryTonalFamily(category, isDark)
    return when (category) {
        FileCategory.DOCUMENTS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_documents,
                iconRes = R.drawable.solar_document_outline,
                shape = SquircleShape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.IMAGES ->
            FilesCategoryVisual(
                labelRes = R.string.cat_images,
                iconRes = R.drawable.solar_image_outline,
                shape = Cookie8Shape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.VIDEOS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_videos,
                iconRes = R.drawable.solar_video_outline,
                shape = OrganicPillShape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.AUDIO ->
            FilesCategoryVisual(
                labelRes = R.string.cat_audio,
                iconRes = R.drawable.solar_audio_outline,
                shape = Flower6Shape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.ARCHIVES ->
            FilesCategoryVisual(
                labelRes = R.string.cat_archives,
                iconRes = R.drawable.solar_archive_outline,
                shape = Clover4Shape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.APKS ->
            FilesCategoryVisual(
                labelRes = R.string.cat_apks,
                iconRes = R.drawable.solar_apk_outline,
                shape = Cookie12Shape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.RECENT ->
            FilesCategoryVisual(
                labelRes = R.string.cat_recent,
                iconRes = R.drawable.solar_history_outline,
                shape = SquircleShape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
        FileCategory.MORE ->
            FilesCategoryVisual(
                labelRes = R.string.cat_more,
                iconRes = R.drawable.solar_file_outline,
                shape = Flower6Shape,
                containerColor = family.container,
                onContainerColor = family.onContainer,
                badgeColor = family.primary,
                badgeIconColor = family.onPrimary,
            )
    }
}
