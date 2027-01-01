// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.ui.theme.rememberAnimatedCardTitleStyle
import com.hellojuicystudio.gaveta.ui.theme.tabularBold

private val FolderCardTabHeight = 16.dp
private val FolderCardBodyHeight = 148.dp
private val FolderCardBandHeight = 68.dp
private val FolderCardDocumentShape = RoundedCornerShape(8.dp)

private data class FolderTonalPalette(
    val containerColor: Color,
    val bandColor: Color,
    val onBandColor: Color,
)

@Composable
private fun folderPaletteForIndex(roleIndex: Int): FolderTonalPalette {
    val scheme = MaterialTheme.colorScheme
    return when (roleIndex % 3) {
        0 ->
            FolderTonalPalette(
                containerColor = scheme.primaryContainer,
                bandColor = scheme.primary,
                onBandColor = scheme.onPrimary,
            )
        1 ->
            FolderTonalPalette(
                containerColor = scheme.secondaryContainer,
                bandColor = scheme.secondary,
                onBandColor = scheme.onSecondary,
            )
        else ->
            FolderTonalPalette(
                containerColor = scheme.tertiaryContainer,
                bandColor = scheme.tertiary,
                onBandColor = scheme.onTertiary,
            )
    }
}

/**
 * Folder card drawn with a custom Compose Path silhouette:
 * - Rounded top-left tab and 24.dp rounded body corners.
 * - Two solid tonal regions separated by a crisp straight line (no blur or glass):
 *   upper region in the role's container tone with up to 3 tilted overlapping 8.dp
 *   document rectangles peeking out, and lower band in the role's main tone with
 *   onPrimary/onRole titleMedium name, labelLarge count ("Vazia" when empty), and
 *   a 40.dp three-dots action button.
 * - Scales to 0.97 with M3 Expressive spring on press and shows a circular check
 *   badge in the top-right corner during batch selection.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderReferenceCard(
    item: FileItem,
    roleIndex: Int,
    childCount: Int?,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = folderPaletteForIndex(roleIndex)
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }

    val cornerRadius by animateDpAsState(
        targetValue = if (selectionMode && selected) 32.dp else 24.dp,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "folder_corner_morph",
    )
    val referenceFolderShape =
        remember(cornerRadius) {
            folderTabShape(
                tabWidthFraction = 0.42f,
                tabHeightDp = FolderCardTabHeight.value,
                cornerRadiusDp = cornerRadius.value,
                shoulderWidthDp = 22f,
            )
        }
    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleMedium,
        )

    val effectiveCount = (childCount ?: 0).coerceAtLeast(0)
    val docPreviewCount = effectiveCount.coerceAtMost(3)
    val countText =
        when (effectiveCount) {
            0 -> "Vazia"
            1 -> "1 item"
            else -> "$effectiveCount itens"
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(FolderCardBodyHeight + FolderCardTabHeight)
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("file_row_${item.fileId.value}"),
    ) {
        // Folder silhouette with two-tone straight division
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(referenceFolderShape)
                    .background(palette.containerColor)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = onClick,
                        onLongClick = onLongClick,
                    ),
        ) {
            // Peeking documents rising from behind the lower band's straight top edge
            if (docPreviewCount > 0) {
                PeekingDocumentsStack(
                    count = docPreviewCount,
                    bandColor = palette.bandColor,
                    containerColor = palette.containerColor,
                    lineColor = palette.onBandColor.copy(alpha = 0.80f),
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = FolderCardBandHeight - 16.dp)
                            .fillMaxWidth()
                            .height(78.dp),
                )
            }

            // Solid lower band with straight top edge separating the two folder parts
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(FolderCardBandHeight)
                        .background(palette.bandColor),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = titleStyle,
                            color = palette.onBandColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.labelLarge.tabularBold(),
                            color = palette.onBandColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box {
                        Box(
                            modifier =
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        onClick = { menuExpanded = true },
                                    )
                                    .testTag("file_menu_${item.fileId.value}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_more_vertical_outline),
                                contentDescription = stringResource(R.string.files_folder_options),
                                tint = palette.onBandColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        ExpressiveDropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_rename),
                                iconRes = R.drawable.solar_rename_outline,
                                onClick = {
                                    menuExpanded = false
                                    onRename()
                                },
                                testTag = "folder_menu_rename_${item.fileId.value}",
                            )
                            ExpressiveDropdownDivider()
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_delete),
                                iconRes = R.drawable.solar_trash_outline,
                                destructive = true,
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
                                testTag = "folder_menu_delete_${item.fileId.value}",
                            )
                        }
                    }
                }
            }
        }

        // Batch selection indicator at the top-right corner of the folder card
        if (selectionMode) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = FolderCardTabHeight + 6.dp, end = 8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        )
                        .border(
                            width = 1.5.dp,
                            color =
                                if (selected) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selecionado",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PeekingDocumentsStack(
    count: Int,
    bandColor: Color,
    containerColor: Color,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    // Solid tonal steps strictly interpolated from the active Material 3 role (no blur/glass).
    val backDocColor = lerp(bandColor, containerColor, 0.28f)
    val midDocColor = lerp(bandColor, containerColor, 0.14f)
    val frontDocColor = bandColor

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (count >= 3) {
            MiniDocumentSheet(
                sheetColor = backDocColor,
                borderColor = containerColor,
                lineColor = lineColor,
                rotationDeg = -10f,
                offsetX = (-34).dp,
                offsetY = 6.dp,
                width = 58.dp,
                height = 68.dp,
            )
        }
        if (count >= 2) {
            MiniDocumentSheet(
                sheetColor = midDocColor,
                borderColor = containerColor,
                lineColor = lineColor,
                rotationDeg = 9f,
                offsetX = 32.dp,
                offsetY = 4.dp,
                width = 58.dp,
                height = 68.dp,
            )
        }
        MiniDocumentSheet(
            sheetColor = frontDocColor,
            borderColor = containerColor,
            lineColor = lineColor,
            rotationDeg = if (count == 1) -3f else 1.5f,
            offsetX = if (count == 1) 0.dp else (-2).dp,
            offsetY = 0.dp,
            width = 64.dp,
            height = 72.dp,
        )
    }
}

@Composable
private fun MiniDocumentSheet(
    sheetColor: Color,
    borderColor: Color,
    lineColor: Color,
    rotationDeg: Float,
    offsetX: Dp,
    offsetY: Dp,
    width: Dp,
    height: Dp,
) {
    Box(
        modifier =
            Modifier
                .offset(x = offsetX, y = offsetY)
                .graphicsLayer { rotationZ = rotationDeg }
                .size(width = width, height = height)
                .clip(FolderCardDocumentShape)
                .background(sheetColor)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = FolderCardDocumentShape,
                )
                .padding(horizontal = 8.dp, vertical = 9.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(0.70f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(lineColor),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(lineColor),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(0.86f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(lineColor),
            )
            Spacer(modifier = Modifier.height(1.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(0.55f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(lineColor),
            )
        }
    }
}
