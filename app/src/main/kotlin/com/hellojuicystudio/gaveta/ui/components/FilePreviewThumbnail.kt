// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.FilePreviewKind
import com.hellojuicystudio.gaveta.data.FilePreviewLoader
import com.hellojuicystudio.gaveta.data.FilePreviewResult

private val PreviewShape = RoundedCornerShape(12.dp)

/**
 * Fixed-aspect-ratio preview slot for files:
 * - Images & Videos: async rounded 12.dp bitmap thumbnail (videos include play badge)
 * - PDFs: first page rendered onto white paper thumbnail
 * - APKs: extracted app icon bitmap
 * - Text: first lines in small typography with onSurfaceVariant
 * - Other types: organic icon badge for the category
 *
 * Placeholder occupies the exact same dimensions to prevent layout jumps while loading.
 */
@Composable
fun FilePreviewThumbnail(
    item: FileItem,
    previewLoader: FilePreviewLoader,
    @DrawableRes fallbackIconRes: Int,
    fallbackShape: Shape,
    fallbackContainerColor: Color,
    fallbackIconTint: Color,
    size: Dp = 52.dp,
    fillContainer: Boolean = false,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val previewShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val targetPx =
        remember(size, fillContainer, density) {
            if (fillContainer) {
                with(density) { 180.dp.roundToPx() }.coerceIn(256, 512)
            } else {
                with(density) { (size * 1.6f).roundToPx() }.coerceIn(96, 256)
            }
        }
    val kind = remember(item.sourceId, item.fileId, item.name, item.mimeType) { previewLoader.previewKindFor(item) }
    val cacheIdentity = remember(item.sourceId, item.fileId, item.modifiedAt, item.sizeBytes, targetPx) {
        Triple(item.sourceId.value, item.fileId.value, "${item.modifiedAt?.toEpochMilli() ?: 0L}_${item.sizeBytes ?: -1L}_$targetPx")
    }

    var state by remember(cacheIdentity) {
        mutableStateOf<FilePreviewResult?>(previewLoader.peekCached(item, targetPx))
    }

    LaunchedEffect(cacheIdentity) {
        if (state == null && kind != FilePreviewKind.NONE) {
            state = previewLoader.loadPreview(item, targetPx)
        }
    }

    val boxSizeModifier = if (fillContainer) Modifier.fillMaxSize() else Modifier.size(size)
    Box(
        modifier = modifier.then(boxSizeModifier),
        contentAlignment = Alignment.Center,
    ) {
        when (kind) {
            FilePreviewKind.NONE -> {
                OrganicIconBadge(
                    iconRes = fallbackIconRes,
                    shape = fallbackShape,
                    containerColor = fallbackContainerColor,
                    iconTint = fallbackIconTint,
                    sizeDp = size.value.toInt(),
                )
            }
            FilePreviewKind.IMAGE, FilePreviewKind.VIDEO -> {
                when (val current = state) {
                    is FilePreviewResult.Thumbnail -> {
                        val imageBitmap = remember(current.bitmap) { current.bitmap.asImageBitmap() }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(previewShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (kind == FilePreviewKind.VIDEO) {
                                Box(
                                    modifier =
                                        Modifier
                                            .align(Alignment.Center)
                                            .size(20.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.Black.copy(alpha = 0.56f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = com.hellojuicystudio.gaveta.ui.theme.GavetaSoftWhite,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                    null -> {
                        PreviewPlaceholder(
                            iconRes = fallbackIconRes,
                            iconTint = fallbackIconTint.copy(alpha = 0.55f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = previewShape,
                        )
                    }
                    else -> {
                        OrganicIconBadge(
                            iconRes = fallbackIconRes,
                            shape = fallbackShape,
                            containerColor = fallbackContainerColor,
                            iconTint = fallbackIconTint,
                            sizeDp = size.value.toInt(),
                        )
                    }
                }
            }
            FilePreviewKind.PDF -> {
                when (val current = state) {
                    is FilePreviewResult.Thumbnail -> {
                        val imageBitmap = remember(current.bitmap) { current.bitmap.asImageBitmap() }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(PreviewShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                        shape = PreviewShape,
                                    ),
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    null -> {
                        PreviewPlaceholder(
                            iconRes = fallbackIconRes,
                            iconTint = fallbackIconTint.copy(alpha = 0.55f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                    else -> {
                        OrganicIconBadge(
                            iconRes = fallbackIconRes,
                            shape = fallbackShape,
                            containerColor = fallbackContainerColor,
                            iconTint = fallbackIconTint,
                            sizeDp = size.value.toInt(),
                        )
                    }
                }
            }
            FilePreviewKind.APK -> {
                when (val current = state) {
                    is FilePreviewResult.Thumbnail -> {
                        val imageBitmap = remember(current.bitmap) { current.bitmap.asImageBitmap() }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(PreviewShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    null -> {
                        PreviewPlaceholder(
                            iconRes = fallbackIconRes,
                            iconTint = fallbackIconTint.copy(alpha = 0.55f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                    else -> {
                        OrganicIconBadge(
                            iconRes = fallbackIconRes,
                            shape = fallbackShape,
                            containerColor = fallbackContainerColor,
                            iconTint = fallbackIconTint,
                            sizeDp = size.value.toInt(),
                        )
                    }
                }
            }
            FilePreviewKind.TEXT -> {
                when (val current = state) {
                    is FilePreviewResult.TextSnippet -> {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(PreviewShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                                        shape = PreviewShape,
                                    )
                                    .padding(5.dp),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            Text(
                                text = current.preview,
                                style =
                                    MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 6.5.sp,
                                        lineHeight = 8.sp,
                                    ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    null -> {
                        PreviewPlaceholder(
                            iconRes = fallbackIconRes,
                            iconTint = fallbackIconTint.copy(alpha = 0.55f),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    }
                    else -> {
                        OrganicIconBadge(
                            iconRes = fallbackIconRes,
                            shape = fallbackShape,
                            containerColor = fallbackContainerColor,
                            iconTint = fallbackIconTint,
                            sizeDp = size.value.toInt(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewPlaceholder(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    containerColor: Color,
    shape: Shape = PreviewShape,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(shape)
                .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
    }
}
