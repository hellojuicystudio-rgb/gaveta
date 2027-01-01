// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.HtmlThumbnailCache
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

private val DocCardShape = RoundedCornerShape(24.dp)
private val DocPreviewTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
val DocumentPreviewAreaHeight = 120.dp
private const val DOC_PREVIEW_ASPECT_RATIO = 1.18f

/**
 * Document card with real type-specific preview inside a fixed 120.dp area:
 * - Surface `surfaceContainerHigh`, 24.dp corners, zero border, zero blur, zero colored shadow.
 * - Title in `titleMedium`, date in `labelMedium`, three-dots menu in `IconButton`.
 * - `.txt`: first lines in monospace `bodySmall` (`onSurfaceVariant`) with vertical fade on last line.
 * - `.md`: rendered Markdown (`titleSmall` bold headings, tonal bullet markers, checklists, no raw syntax).
 * - `.html`: cached thumbnail rendered by sandboxed JS-free, network-blocked WebView.
 * - Unavailable preview: category icon inside an organic shape badge.
 * - Fixed 120.dp placeholder prevents layout jumps while loading.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DocumentPreviewCard(
    item: FileItem,
    title: String,
    dateLabel: String,
    rawContent: String?,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    menuContent: (@Composable (dismissMenu: () -> Unit) -> Unit)? = null,
    footerBadge: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    isLoadingContent: Boolean = false,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }

    val cardBg =
        if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val titleColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    val metaColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    val previewBg =
        if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    val noteType = remember(item.name) { NoteFileType.fromFileName(item.name) }

    Surface(
        shape = DocCardShape,
        color = cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (animationsEnabled) {
                        Modifier.expressivePressScale(interactionSource, animationsEnabled)
                    } else {
                        Modifier
                    },
                ).clip(DocCardShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Full-width top preview with consistent aspect ratio and zero side clipping
            NoteRealPreviewBox(
                item = item,
                noteType = noteType,
                rawContent = rawContent,
                isLoadingContent = isLoadingContent,
                previewBg = previewBg,
                animationsEnabled = animationsEnabled,
                shape = DocPreviewTopShape,
                height = DocumentPreviewAreaHeight,
                aspectRatio = DOC_PREVIEW_ASPECT_RATIO,
                showFormatPill = true,
                compactThumbnail = false,
            )

            // Header row: titleMedium + labelMedium date + optional footer badge + 3-dots IconButton
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = metaColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (footerBadge != null) {
                            footerBadge()
                        }
                    }
                }

                if (isSelectionMode) {
                    Surface(
                        shape = CircleShape,
                        color =
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.padding(end = 4.dp).size(24.dp),
                    ) {
                        if (isSelected) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionado",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                } else if (menuContent != null) {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_more_vertical_outline),
                                contentDescription = "Mais opções",
                                tint = metaColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        ExpressiveDropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            menuContent { menuExpanded = false }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun NoteRealPreviewBox(
    item: FileItem,
    noteType: NoteFileType,
    rawContent: String?,
    isLoadingContent: Boolean,
    previewBg: Color,
    animationsEnabled: Boolean,
    shape: RoundedCornerShape,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = null,
    showFormatPill: Boolean = true,
    compactThumbnail: Boolean = false,
) {
    val sizeModifier =
        when {
            compactThumbnail -> Modifier.size(height)
            aspectRatio != null -> Modifier.fillMaxWidth().aspectRatio(aspectRatio)
            else -> Modifier.fillMaxWidth().height(height)
        }
    BoxWithConstraints(
        modifier =
            modifier
                .then(sizeModifier)
                .clip(shape)
                .background(previewBg),
    ) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val isDark = LocalGavetaColors.current.isDark
        val bgArgb = remember(previewBg) { previewBg.toArgb() }
        val cardWidthDp = maxWidth
        val cardHeightDp =
            if (aspectRatio != null && cardWidthDp.value.isFinite() && cardWidthDp > 0.dp) {
                cardWidthDp / aspectRatio
            } else {
                height
            }
        val thumbWidthPx =
            remember(density, compactThumbnail, cardWidthDp) {
                val target = if (compactThumbnail) 64.dp else cardWidthDp.coerceIn(140.dp, 320.dp)
                with(density) { target.roundToPx() }.coerceIn(96, 560)
            }
        val thumbHeightPx =
            remember(density, cardHeightDp) {
                with(density) { cardHeightDp.roundToPx() }.coerceIn(96, 480)
            }

        var htmlBitmap by remember(item.sourceId, item.fileId, item.modifiedAt, item.sizeBytes, isDark, thumbWidthPx, thumbHeightPx) {
            mutableStateOf<Bitmap?>(
                if (noteType == NoteFileType.HTML) {
                    HtmlThumbnailCache.peekMemory(item, thumbWidthPx, thumbHeightPx, isDark)
                } else {
                    null
                },
            )
        }
        var htmlAttempted by remember(item.sourceId, item.fileId, item.modifiedAt, item.sizeBytes, isDark, thumbWidthPx, thumbHeightPx) {
            mutableStateOf(htmlBitmap != null)
        }

        LaunchedEffect(
            noteType,
            item.sourceId,
            item.fileId,
            item.modifiedAt,
            item.sizeBytes,
            rawContent,
            isDark,
            thumbWidthPx,
            thumbHeightPx,
        ) {
            if (noteType == NoteFileType.HTML && !rawContent.isNullOrBlank() && !htmlAttempted) {
                htmlBitmap =
                    HtmlThumbnailCache.getOrRender(
                        context = context,
                        item = item,
                        htmlContent = rawContent,
                        widthPx = thumbWidthPx,
                        heightPx = thumbHeightPx,
                        backgroundArgb = bgArgb,
                        isDark = isDark,
                    )
                htmlAttempted = true
            }
        }

        val previewStateKey =
            when {
                isLoadingContent -> "loading"
                noteType == NoteFileType.HTML && htmlBitmap != null -> "html_ready"
                noteType == NoteFileType.HTML && !htmlAttempted && !rawContent.isNullOrBlank() -> "loading"
                rawContent.isNullOrBlank() -> "empty"
                noteType == NoteFileType.MD -> "md_ready"
                else -> "txt_ready"
            }

        Crossfade(
            targetState = previewStateKey,
            animationSpec = tween(if (animationsEnabled) 200 else REDUCED_MOTION_FADE_MS),
            label = "doc_preview_crossfade",
            modifier = Modifier.fillMaxSize(),
        ) { stateKey ->
            when (stateKey) {
                "loading" -> {
                    // Fixed-proportion placeholder (zero layout jump)
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f))
                                .padding(if (compactThumbnail) 8.dp else 14.dp),
                        verticalArrangement = Arrangement.spacedBy(if (compactThumbnail) 6.dp else 10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(if (compactThumbnail) 6.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(0.92f)
                                    .height(if (compactThumbnail) 5.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.10f)),
                        )
                        if (!compactThumbnail) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth(0.78f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.10f)),
                            )
                        }
                    }
                }

                "html_ready" -> {
                    val bmp = htmlBitmap
                    if (bmp != null && !bmp.isRecycled) {
                        val imgBmp = remember(bmp) { bmp.asImageBitmap() }
                        Image(
                            bitmap = imgBmp,
                            contentDescription = "Prévia da página HTML",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        DocumentFallbackOrganicIcon(noteType, badgeSizeDp = if (compactThumbnail) 36 else 56)
                    }
                }

                "md_ready" -> {
                    if (compactThumbnail) {
                        DocumentFallbackOrganicIcon(noteType, badgeSizeDp = 36)
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CompactMarkdownCardPreview(
                                markdown = rawContent.orEmpty(),
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                            BottomFadeOverlay(color = previewBg, modifier = Modifier.align(Alignment.BottomCenter))
                        }
                    }
                }

                "txt_ready" -> {
                    if (compactThumbnail) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = rawContent.orEmpty().trim(),
                                style =
                                    MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.sp,
                                        lineHeight = 11.sp,
                                    ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 4,
                                overflow = TextOverflow.Clip,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = rawContent.orEmpty().trimEnd(),
                                style =
                                    MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 18.sp,
                                    ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 6,
                                overflow = TextOverflow.Clip,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                            BottomFadeOverlay(color = previewBg, modifier = Modifier.align(Alignment.BottomCenter))
                        }
                    }
                }

                else -> {
                    DocumentFallbackOrganicIcon(noteType, badgeSizeDp = if (compactThumbnail) 36 else 56)
                }
            }
        }

        // Subtle format pill at top-end corner strictly inside preview area
        if (showFormatPill) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.90f),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
            ) {
                Text(
                    text = noteType.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun BottomFadeOverlay(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, color),
                        ),
                ),
    )
}

@Composable
private fun DocumentFallbackOrganicIcon(
    noteType: NoteFileType,
    badgeSizeDp: Int = 56,
) {
    val iconRes =
        when (noteType) {
            NoteFileType.HTML -> R.drawable.solar_file_outline
            else -> R.drawable.solar_document_outline
        }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        OrganicIconBadge(
            iconRes = iconRes,
            shape = Cookie8Shape,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            sizeDp = badgeSizeDp,
        )
    }
}

/**
 * Compact Markdown card preview rendering headings in `titleSmall` bold, lists with tonal
 * bullet markers, checklists, and inline bold/italic/code — never exposing raw Markdown syntax.
 */
@Composable
private fun CompactMarkdownCardPreview(
    markdown: String,
    modifier: Modifier = Modifier,
) {
    val lines = remember(markdown) { markdown.replace("\r\n", "\n").split('\n').take(7) }
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trimStart()
            when {
                trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val heading = trimmed.dropWhile { it == '#' }.trimStart()
                    Text(
                        text = compactInlineMarkdown(heading, primary, codeBg, isBoldBase = true),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") ||
                    trimmed.startsWith("[x] ") || trimmed.startsWith("[X] ") -> {
                    val text =
                        trimmed
                            .removePrefix("- [x] ")
                            .removePrefix("- [X] ")
                            .removePrefix("[x] ")
                            .removePrefix("[X] ")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(9.dp),
                            )
                        }
                        Text(
                            text = compactInlineMarkdown(text, primary, codeBg),
                            style =
                                MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                            color = onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                trimmed.startsWith("- [ ] ") || trimmed.startsWith("[ ] ") -> {
                    val text = trimmed.removePrefix("- [ ] ").removePrefix("[ ] ")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                        Text(
                            text = compactInlineMarkdown(text, primary, codeBg),
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    val text = trimmed.drop(2)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(primary),
                        )
                        Text(
                            text = compactInlineMarkdown(text, primary, codeBg),
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                rawLine.isBlank() -> {
                    Spacer(modifier = Modifier.height(2.dp))
                }

                else -> {
                    Text(
                        text = compactInlineMarkdown(rawLine, primary, codeBg),
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun compactInlineMarkdown(
    text: String,
    accentColor: Color,
    codeBg: Color,
    isBoldBase: Boolean = false,
): AnnotatedString =
    buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i + 2) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        append(text.substring(i + 2, end))
                        pop()
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }

                text[i] == '*' -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        pushStyle(
                            SpanStyle(
                                fontStyle = FontStyle.Italic,
                                fontWeight = if (isBoldBase) FontWeight.Bold else null,
                            ),
                        )
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append('*')
                        i++
                    }
                }

                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > i + 1) {
                        pushStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = codeBg,
                                color = accentColor,
                            ),
                        )
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append('`')
                        i++
                    }
                }

                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
