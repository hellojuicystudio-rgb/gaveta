// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.NotePriority
import com.hellojuicystudio.gaveta.data.NoteSummary
import com.hellojuicystudio.gaveta.ui.theme.tabularBold

private val PinnedCardShape = RoundedCornerShape(24.dp)
private val PinnedPreviewTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val MonthlyGroupShape = RoundedCornerShape(28.dp)
private val MonthlyThumbnailShape = RoundedCornerShape(12.dp)
private val FabShape = RoundedCornerShape(16.dp)

private const val NEUTRAL_SHADOW_ALPHA = 0.18f
private val NEUTRAL_SHADOW_BLUR_RADIUS = 12.dp
private val NEUTRAL_SHADOW_OFFSET_Y = 2.dp

/**
 * Pure neutral drop shadow (black 18%, 12dp blur radius, 2dp vertical offset).
 * Never emits colored ambient/spot shadows.
 */
fun Modifier.neutralFloatingShadow(
    cornerRadius: Dp = 22.dp,
    isCircle: Boolean = false,
): Modifier =
    drawBehind {
        val blurPx = NEUTRAL_SHADOW_BLUR_RADIUS.toPx()
        val offsetYPx = NEUTRAL_SHADOW_OFFSET_Y.toPx()
        val cornerPx = cornerRadius.toPx()
        val shadowColor = Color.Black.copy(alpha = NEUTRAL_SHADOW_ALPHA).toArgb()
        drawIntoCanvas { canvas ->
            val paint =
                AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = shadowColor
                    maskFilter = BlurMaskFilter(blurPx.coerceAtLeast(1f), BlurMaskFilter.Blur.NORMAL)
                }
            if (isCircle) {
                val r = size.minDimension / 2f
                canvas.nativeCanvas.drawCircle(
                    size.width / 2f,
                    size.height / 2f + offsetYPx,
                    r,
                    paint,
                )
            } else {
                canvas.nativeCanvas.drawRoundRect(
                    0f,
                    offsetYPx,
                    size.width,
                    size.height + offsetYPx,
                    cornerPx,
                    cornerPx,
                    paint,
                )
            }
        }
    }

/**
 * Circular 44dp floating button directly over the canvas (no container strip, no blur).
 * Reserves a 48dp accessible touch target and renders a soft neutral black shadow.
 */
@Composable
fun NotesFloatingCircleButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    flipIconHorizontally: Boolean = false,
    badgeCount: Int = 0,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .size(48.dp)
                .expressivePressScale(interactionSource, animationsEnabled),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = iconTint,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier =
                Modifier
                    .size(44.dp)
                    .neutralFloatingShadow(isCircle = true)
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier =
                        Modifier
                            .size(21.dp)
                            .then(
                                if (flipIconHorizontally) {
                                    Modifier.graphicsLayer { scaleX = -1f }
                                } else {
                                    Modifier
                                },
                            ),
                )
            }
        }

        if (badgeCount > 0) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp),
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.tabularBold(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}

/**
 * Tonal FloatingActionButton for creating a new note, anchored above the black dock with
 * the exact same neutral shadow as the top floating circular buttons (zero colored shadow).
 */
@Composable
fun NotesNeutralTonalFab(
    onClick: () -> Unit,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .expressivePressScale(interactionSource, animationsEnabled)
                .neutralFloatingShadow(cornerRadius = 16.dp),
    ) {
        FloatingActionButton(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = FabShape,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier.testTag("notes_fab_new_note"),
        ) {
            Icon(
                painter = painterResource(R.drawable.solar_add_outline),
                contentDescription = "Nova nota",
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * Section header with primary leading Solar Outline icon, headlineSmall title, and optional chevron.
 */
@Composable
fun NotesSectionHeader(
    @DrawableRes iconRes: Int,
    title: String,
    modifier: Modifier = Modifier,
    onChevronClick: (() -> Unit)? = null,
    chevronContentDescription: String? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (onChevronClick != null) {
            IconButton(
                onClick = onChevronClick,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_chevron_right_outline),
                    contentDescription = chevronContentDescription ?: "Ver todas",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Pinned note card for the horizontal carousel:
 * - 24dp corners, `surfaceContainerHigh`, zero shadow, zero border, zero blur.
 * - 140dp real preview at top with top corners 24dp.
 * - Title in `titleMedium`, date in `labelMedium` (`onSurfaceVariant`), priority `AssistChip`:
 *   "Alta" in `tertiary`, "Média" in `secondaryContainer`, "Baixa" in `surfaceContainerHighest`.
 * - Long-press enters selection mode with circular check in top-right corner.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotesPinnedCarouselCard(
    note: NoteSummary,
    dateLabel: String,
    priority: NotePriority,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCyclePriority: () -> Unit,
    onUnpin: () -> Unit,
    onSetPriority: (NotePriority) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }
    val noteType = remember(note.indexedItem.item.name) { NoteFileType.fromFileName(note.indexedItem.item.name) }

    val cardBg =
        if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val previewBg =
        if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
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

    val chipContainerColor =
        when (priority) {
            NotePriority.HIGH -> MaterialTheme.colorScheme.tertiary
            NotePriority.MEDIUM -> MaterialTheme.colorScheme.secondaryContainer
            NotePriority.LOW -> MaterialTheme.colorScheme.surfaceContainerHighest
        }
    val chipLabelColor =
        when (priority) {
            NotePriority.HIGH -> MaterialTheme.colorScheme.onTertiary
            NotePriority.MEDIUM -> MaterialTheme.colorScheme.onSecondaryContainer
            NotePriority.LOW -> MaterialTheme.colorScheme.onSurfaceVariant
        }

    Surface(
        shape = PinnedCardShape,
        color = cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        modifier =
            modifier
                .width(236.dp)
                .expressivePressScale(interactionSource, animationsEnabled)
                .clip(PinnedCardShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .testTag("pinned_note_card_${note.indexedItem.item.fileId.value}"),
    ) {
        Box {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoteRealPreviewBox(
                    item = note.indexedItem.item,
                    noteType = noteType,
                    rawContent = note.rawContent,
                    isLoadingContent = false,
                    previewBg = previewBg,
                    animationsEnabled = animationsEnabled,
                    shape = PinnedPreviewTopShape,
                    height = 140.dp,
                    showFormatPill = false,
                    compactThumbnail = false,
                )

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = metaColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!isSelectionMode) {
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_more_vertical_outline),
                                        contentDescription = "Mais opções",
                                        tint = metaColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                ExpressiveDropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                ) {
                                    NoteActionMenuItems(
                                        isPinned = true,
                                        currentPriority = priority,
                                        onOpen = {
                                            menuExpanded = false
                                            onClick()
                                        },
                                        onTogglePin = {
                                            menuExpanded = false
                                            onUnpin()
                                        },
                                        onSetPriority = { p ->
                                            menuExpanded = false
                                            onSetPriority(p)
                                        },
                                        onDelete = {
                                            menuExpanded = false
                                            onDelete()
                                        },
                                    )
                                }
                            }
                        }
                    }

                    AssistChip(
                        onClick = onCyclePriority,
                        label = {
                            Text(
                                text = priority.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                            )
                        },
                        shape = CircleShape,
                        border = null,
                        colors =
                            AssistChipDefaults.assistChipColors(
                                containerColor = chipContainerColor,
                                labelColor = chipLabelColor,
                            ),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
            }

            // Selection check badge at top-right corner
            AnimatedVisibility(
                visible = isSelectionMode,
                enter = fadeIn(tween(REDUCED_MOTION_FADE_MS)),
                exit = fadeOut(tween(REDUCED_MOTION_FADE_MS)),
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
            ) {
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
                    modifier = Modifier.size(26.dp),
                ) {
                    if (isSelected) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selecionada",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Grouped monthly card:
 * - Single card with 28dp corners, `surfaceContainerHigh`, zero shadow, dividers in `outlineVariant`.
 * - Each item: 56dp thumbnail (12dp corners), `titleMedium` title, `bodyMedium` preview in
 *   `onSurfaceVariant`, minimum row height 72dp.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotesMonthlyGroupCard(
    notes: List<NoteSummary>,
    pinnedKeys: Set<String>,
    priorities: Map<String, NotePriority>,
    selectedFileIds: Set<String>,
    isSelectionMode: Boolean,
    animationsEnabled: Boolean,
    onNoteClick: (NoteSummary) -> Unit,
    onToggleSelect: (NoteSummary) -> Unit,
    onTogglePin: (NoteSummary) -> Unit,
    onSetPriority: (NoteSummary, NotePriority) -> Unit,
    onDeleteNote: (NoteSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MonthlyGroupShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            notes.forEachIndexed { index, note ->
                val isSelected = note.key in selectedFileIds
                val isPinned = note.key in pinnedKeys
                val notePriority = priorities[note.key] ?: NotePriority.MEDIUM
                val noteType = remember(note.indexedItem.item.name) { NoteFileType.fromFileName(note.indexedItem.item.name) }
                val interactionSource = remember { MutableInteractionSource() }
                var menuExpanded by remember { mutableStateOf(false) }

                val rowBg =
                    if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    }
                val titleColor =
                    if (isSelected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                val previewColor =
                    if (isSelected) {
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .background(rowBg)
                            .expressivePressScale(interactionSource, animationsEnabled)
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = ripple(),
                                onClick = {
                                    if (isSelectionMode) onToggleSelect(note) else onNoteClick(note)
                                },
                                onLongClick = { onToggleSelect(note) },
                            )
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
                            .testTag("note_card_${note.indexedItem.item.fileId.value}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NoteRealPreviewBox(
                        item = note.indexedItem.item,
                        noteType = noteType,
                        rawContent = note.rawContent,
                        isLoadingContent = false,
                        previewBg = MaterialTheme.colorScheme.surfaceContainer,
                        animationsEnabled = animationsEnabled,
                        shape = MonthlyThumbnailShape,
                        height = 56.dp,
                        showFormatPill = false,
                        compactThumbnail = true,
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = note.preview.ifBlank { noteType.label },
                            style = MaterialTheme.typography.bodyMedium,
                            color = previewColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier.padding(end = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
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
                                modifier = Modifier.size(24.dp),
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selecionada",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_more_vertical_outline),
                                    contentDescription = "Mais opções",
                                    tint = previewColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            ExpressiveDropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                NoteActionMenuItems(
                                    isPinned = isPinned,
                                    currentPriority = notePriority,
                                    onOpen = {
                                        menuExpanded = false
                                        onNoteClick(note)
                                    },
                                    onTogglePin = {
                                        menuExpanded = false
                                        onTogglePin(note)
                                    },
                                    onSetPriority = { p ->
                                        menuExpanded = false
                                        onSetPriority(note, p)
                                    },
                                    onDelete = {
                                        menuExpanded = false
                                        onDeleteNote(note)
                                    },
                                )
                            }
                        }
                    }
                }

                if (index < notes.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp,
                        modifier = Modifier.padding(start = 84.dp, end = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteActionMenuItems(
    isPinned: Boolean,
    currentPriority: NotePriority,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onSetPriority: (NotePriority) -> Unit,
    onDelete: () -> Unit,
) {
    ExpressiveDropdownMenuItem(
        text = "Abrir nota",
        iconRes = R.drawable.solar_document_outline,
        onClick = onOpen,
    )
    ExpressiveDropdownMenuItem(
        text = if (isPinned) "Desafixar" else "Fixar nota",
        iconRes = R.drawable.ic_pin_outline,
        onClick = onTogglePin,
    )
    if (isPinned) {
        ExpressiveDropdownDivider()
        NotePriority.entries.forEach { priority ->
            ExpressiveDropdownMenuItem(
                text = "Prioridade: ${priority.label}",
                iconRes = R.drawable.solar_info_outline,
                selected = priority == currentPriority,
                onClick = { onSetPriority(priority) },
            )
        }
    }
    ExpressiveDropdownDivider()
    ExpressiveDropdownMenuItem(
        text = "Excluir",
        iconRes = R.drawable.solar_trash_outline,
        destructive = true,
        onClick = onDelete,
    )
}
