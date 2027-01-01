// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.FilePreviewKind
import com.hellojuicystudio.gaveta.data.FilePreviewLoader
import com.hellojuicystudio.gaveta.data.FilePreviewResult
import com.hellojuicystudio.gaveta.data.HtmlThumbnailCache
import com.hellojuicystudio.gaveta.ui.theme.rememberAnimatedCardTitleStyle
import com.hellojuicystudio.gaveta.ui.theme.tabularBold
import java.util.Locale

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
        0 -> {
            FolderTonalPalette(
                containerColor = scheme.primaryContainer,
                bandColor = scheme.primary,
                onBandColor = scheme.onPrimary,
            )
        }

        1 -> {
            FolderTonalPalette(
                containerColor = scheme.secondaryContainer,
                bandColor = scheme.secondary,
                onBandColor = scheme.onSecondary,
            )
        }

        else -> {
            FolderTonalPalette(
                containerColor = scheme.tertiaryContainer,
                bandColor = scheme.tertiary,
                onBandColor = scheme.onTertiary,
            )
        }
    }
}

/**
 * Folder card drawn with a custom Compose Path silhouette:
 * - Rounded top-left tab and 24.dp rounded body corners.
 * - Upper region shows up to 3 real file previews peeking out behind the front band
 *   (images, PDF first page, Markdown snippet, HTML thumbnail, text snippet).
 * - Lower front band blurs peeking content behind it via RenderEffect when [blurEnabled] is true.
 * - Empty folders render zero peeking documents and display "Vazia".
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
    previewItems: List<FileItem> = emptyList(),
    previewLoader: FilePreviewLoader? = null,
    blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val palette = folderPaletteForIndex(roleIndex)
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }
    val folderBlurState = rememberBackdropBlurState()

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
    val docPreviewCount = if (effectiveCount == 0) 0 else maxOf(previewItems.size, effectiveCount).coerceAtMost(3)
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
        // Folder silhouette with two-tone division and optional blur on the front band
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
            // Recorded layer containing background + peeking real previews so the front band can blur them
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .backdropBlurSource(folderBlurState, blurEnabled),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(palette.containerColor),
                )
                if (docPreviewCount > 0) {
                    PeekingDocumentsStack(
                        count = docPreviewCount,
                        previewItems = previewItems,
                        previewLoader = previewLoader,
                        bandColor = palette.bandColor,
                        containerColor = palette.containerColor,
                        lineColor = palette.onBandColor.copy(alpha = 0.80f),
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = FolderCardBandHeight - 24.dp)
                                .fillMaxWidth()
                                .height(86.dp),
                    )
                }
            }

            // Lower front band: blurred translucent overlay when blurEnabled is true, solid tonal band otherwise
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(FolderCardBandHeight),
            ) {
                FloatingPillBackdrop(
                    blurState = null,
                    blurEnabled = false,
                    fallbackCanvasColor = palette.bandColor,
                    shape = RectangleShape,
                    blurRadiusDp = 16.dp,
                    overlayColor = palette.bandColor.copy(alpha = 0.80f),
                    solidFallbackColor = palette.bandColor,
                    modifier = Modifier.matchParentSize(),
                )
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
                                    ).testTag("file_menu_${item.fileId.value}"),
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
                        ).border(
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
    previewItems: List<FileItem>,
    previewLoader: FilePreviewLoader?,
    bandColor: Color,
    containerColor: Color,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    val backDocColor = lerp(bandColor, containerColor, 0.28f)
    val midDocColor = lerp(bandColor, containerColor, 0.14f)
    val frontDocColor = MaterialTheme.colorScheme.surfaceContainerLow

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (count >= 3) {
            MiniDocumentSheet(
                fileItem = previewItems.getOrNull(2),
                previewLoader = previewLoader,
                sheetColor = backDocColor,
                borderColor = containerColor,
                lineColor = lineColor,
                rotationDeg = -11f,
                offsetX = (-34).dp,
                offsetY = 6.dp,
                width = 58.dp,
                height = 70.dp,
            )
        }
        if (count >= 2) {
            MiniDocumentSheet(
                fileItem = previewItems.getOrNull(1),
                previewLoader = previewLoader,
                sheetColor = midDocColor,
                borderColor = containerColor,
                lineColor = lineColor,
                rotationDeg = 10f,
                offsetX = 32.dp,
                offsetY = 4.dp,
                width = 58.dp,
                height = 70.dp,
            )
        }
        MiniDocumentSheet(
            fileItem = previewItems.getOrNull(0),
            previewLoader = previewLoader,
            sheetColor = frontDocColor,
            borderColor = containerColor,
            lineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            rotationDeg = if (count == 1) -3f else 1.5f,
            offsetX = if (count == 1) 0.dp else (-2).dp,
            offsetY = 0.dp,
            width = 66.dp,
            height = 76.dp,
        )
    }
}

@Composable
private fun MiniDocumentSheet(
    fileItem: FileItem?,
    previewLoader: FilePreviewLoader?,
    sheetColor: Color,
    borderColor: Color,
    lineColor: Color,
    rotationDeg: Float,
    offsetX: Dp,
    offsetY: Dp,
    width: Dp,
    height: Dp,
) {
    val context = LocalContext.current
    val isDark = com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors.current.isDark
    val htmlBgArgb = sheetColor.toArgb()
    val ext =
        remember(fileItem?.name) {
            fileItem
                ?.name
                ?.substringAfterLast('.', "")
                ?.lowercase(Locale.ROOT)
                .orEmpty()
        }
    val isHtml = ext == "html" || ext == "htm"
    val isMarkdown = ext == "md"
    var previewBitmap by remember(fileItem) { mutableStateOf<Bitmap?>(null) }
    var textSnippet by remember(fileItem) { mutableStateOf<String?>(null) }

    LaunchedEffect(fileItem, previewLoader, isDark) {
        if (fileItem == null || previewLoader == null) return@LaunchedEffect
        val kind = previewLoader.previewKindFor(fileItem)
        when {
            isHtml -> {
                val cached = HtmlThumbnailCache.peekMemory(fileItem, 160, 180, isDark)
                if (cached != null) {
                    previewBitmap = cached
                } else {
                    val html = previewLoader.loadDocumentText(fileItem, maxChars = 4096).orEmpty()
                    val rendered =
                        if (html.isNotBlank()) {
                            HtmlThumbnailCache.getOrRender(
                                context = context,
                                item = fileItem,
                                htmlContent = html,
                                widthPx = 160,
                                heightPx = 180,
                                backgroundArgb = htmlBgArgb,
                                isDark = isDark,
                            )
                        } else {
                            null
                        }
                    if (rendered != null) {
                        previewBitmap = rendered
                    } else if (html.isNotBlank()) {
                        textSnippet =
                            html
                                .replace(Regex("<[^>]+>"), " ")
                                .replace(Regex("\\s+"), " ")
                                .trim()
                                .take(120)
                    }
                }
            }

            kind == FilePreviewKind.IMAGE ||
                kind == FilePreviewKind.VIDEO ||
                kind == FilePreviewKind.PDF ||
                kind == FilePreviewKind.APK -> {
                val result = previewLoader.loadPreview(fileItem, targetSizePx = 160)
                if (result is FilePreviewResult.Thumbnail) {
                    previewBitmap = result.bitmap
                }
            }

            kind == FilePreviewKind.TEXT -> {
                val result = previewLoader.loadPreview(fileItem, targetSizePx = 160)
                if (result is FilePreviewResult.TextSnippet) {
                    textSnippet = result.preview
                }
            }

            else -> {
                Unit
            }
        }
    }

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
                ),
    ) {
        val bmp = previewBitmap
        val snippet = textSnippet
        when {
            bmp != null -> {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = fileItem?.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            !snippet.isNullOrBlank() -> {
                Text(
                    text = snippet.replace(Regex("^#+\\s*"), ""),
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            fontSize = 6.5.sp,
                            lineHeight = 8.5.sp,
                            fontWeight = if (isMarkdown) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                )
            }

            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                ) {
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
    }
}
