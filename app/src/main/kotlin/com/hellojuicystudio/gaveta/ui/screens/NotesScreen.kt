// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.NoteSummary
import com.hellojuicystudio.gaveta.data.NotesSortOption
import com.hellojuicystudio.gaveta.data.sortedByOption
import com.hellojuicystudio.gaveta.ui.components.BottomScrollFadeEdge
import com.hellojuicystudio.gaveta.ui.components.Cookie8Shape
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenu
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenuItem
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.REDUCED_MOTION_FADE_MS
import com.hellojuicystudio.gaveta.ui.components.TopScrollFadeEdge
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.expressiveSpring
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val NoteCardShape = RoundedCornerShape(24.dp)
private val NoteDateFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("pt-BR"))

private fun formatNoteDate(instant: Instant): String =
    runCatching {
        instant.atZone(ZoneId.systemDefault()).format(NoteDateFormatter)
    }.getOrDefault("")

@Composable
fun NotesScreen(
    notes: List<NoteSummary>,
    isLoading: Boolean,
    selectedFileIds: Set<String>,
    sortOption: NotesSortOption,
    onChangeSort: (NotesSortOption) -> Unit,
    onBack: () -> Unit,
    onOpenNote: (NoteSummary) -> Unit,
    onNewNote: () -> Unit,
    onToggleSelect: (FileItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: (List<FileItem>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val isDark = extended.isDark
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val isSelectionMode = selectedFileIds.isNotEmpty()
    val sortedNotes = remember(notes, sortOption) { notes.sortedByOption(sortOption) }

    val notesPrimary = if (isDark) GavetaCategoryNotesDark else GavetaCategoryNotesLight
    val notesOnPrimary = if (isDark) GavetaCategoryNotesOnPrimaryDark else Color.White
    val notesContainer = if (isDark) GavetaCategoryNotesContainerDark else GavetaCategoryNotesContainerLight
    val notesOnContainer = if (isDark) GavetaCategoryOnNotesContainerDark else GavetaCategoryOnNotesContainerLight

    BackHandler {
        if (isSelectionMode) {
            onClearSelection()
        } else {
            onBack()
        }
    }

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
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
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
                    // Header with back button, headlineMedium "Notas" (or selection count), and sort menu
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                if (isSelectionMode) onClearSelection() else onBack()
                            },
                            modifier = Modifier.testTag("notes_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.files_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp),
                            )
                        }

                        Text(
                            text =
                                if (isSelectionMode) {
                                    "${selectedFileIds.size} selecionada(s)"
                                } else {
                                    "Notas"
                                },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp),
                        )

                        if (isSelectionMode) {
                            IconButton(
                                onClick = onSelectAll,
                                modifier = Modifier.testTag("notes_select_all"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_check_square_outline),
                                    contentDescription = "Selecionar todas",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val targets =
                                        sortedNotes
                                            .filter { it.key in selectedFileIds }
                                            .map { it.indexedItem.item }
                                    onDeleteSelected(targets)
                                },
                                modifier = Modifier.testTag("notes_delete_selected"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_trash_outline),
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        } else {
                            Box {
                                IconButton(
                                    onClick = { sortMenuExpanded = true },
                                    modifier = Modifier.testTag("notes_sort_button"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_more_vertical_outline),
                                        contentDescription = "Ordenar notas",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                ExpressiveDropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false },
                                ) {
                                    NotesSortOption.entries.forEach { option ->
                                        val iconRes =
                                            when (option) {
                                                NotesSortOption.RECENT -> R.drawable.solar_history_outline
                                                NotesSortOption.NAME_ASC -> R.drawable.ic_sort_alpha_asc_outline
                                                NotesSortOption.NAME_DESC -> R.drawable.ic_sort_alpha_desc_outline
                                            }
                                        ExpressiveDropdownMenuItem(
                                            text = option.label,
                                            iconRes = iconRes,
                                            selected = sortOption == option,
                                            onClick = {
                                                sortMenuExpanded = false
                                                onChangeSort(option)
                                            },
                                            testTag = "notes_sort_${option.name.lowercase()}",
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Body: loading, empty state, or 24dp note cards list with 16dp scroll fades
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                    ) {
                        when {
                            isLoading && sortedNotes.isEmpty() -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            sortedNotes.isEmpty() -> {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 32.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    OrganicIconBadge(
                                        iconRes = R.drawable.solar_document_outline,
                                        shape = Cookie8Shape,
                                        containerColor = notesContainer,
                                        iconTint = notesPrimary,
                                        sizeDp = 92,
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text(
                                        text = "Nenhuma nota ainda",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Crie notas de texto ou listas de tarefas com salvamento automático.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(22.dp))
                                    FilledTonalButton(
                                        onClick = onNewNote,
                                        shape = CircleShape,
                                        colors =
                                            ButtonDefaults.filledTonalButtonColors(
                                                containerColor = notesContainer,
                                                contentColor = notesOnContainer,
                                            ),
                                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                        modifier =
                                            Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("notes_empty_new_button"),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.solar_add_outline),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text(
                                            text = "Nova nota",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                            else -> {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        items = sortedNotes,
                                        key = { it.key },
                                    ) { note ->
                                        NoteListCard(
                                            note = note,
                                            isSelected = note.key in selectedFileIds,
                                            isSelectionMode = isSelectionMode,
                                            checklistTint = notesPrimary,
                                            checklistBadgeContainer = notesContainer,
                                            checklistBadgeContent = notesOnContainer,
                                            checkFill = notesPrimary,
                                            checkTint = notesOnPrimary,
                                            animationsEnabled = animationsEnabled,
                                            onClick = {
                                                if (isSelectionMode) {
                                                    onToggleSelect(note.indexedItem.item)
                                                } else {
                                                    onOpenNote(note)
                                                }
                                            },
                                            onLongClick = { onToggleSelect(note.indexedItem.item) },
                                        )
                                    }
                                }
                                TopScrollFadeEdge(
                                    canvasColor = extended.headerCanvas,
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )
                                BottomScrollFadeEdge(
                                    canvasColor = extended.headerCanvas,
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteListCard(
    note: NoteSummary,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    checklistTint: Color,
    checklistBadgeContainer: Color,
    checklistBadgeContent: Color,
    checkFill: Color,
    checkTint: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val cardBg by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        animationSpec =
            if (animationsEnabled) {
                expressiveSpring()
            } else {
                tween(REDUCED_MOTION_FADE_MS)
            },
        label = "note_card_bg",
    )
    val titleColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    val previewColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Surface(
        shape = NoteCardShape,
        color = cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .clip(NoteCardShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .testTag("note_card_${note.indexedItem.item.fileId.value}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                AnimatedVisibility(
                    visible = isSelectionMode,
                    enter = fadeIn(tween(REDUCED_MOTION_FADE_MS)),
                    exit = fadeOut(tween(REDUCED_MOTION_FADE_MS)),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) checkFill else MaterialTheme.colorScheme.surfaceContainerHighest,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(24.dp),
                    ) {
                        if (isSelected) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionada",
                                    tint = checkTint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (note.preview.isNotEmpty()) {
                Text(
                    text = note.preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = previewColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatNoteDate(note.modifiedAt),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = previewColor,
                    maxLines = 1,
                )

                if (note.hasChecklist) {
                    Surface(
                        shape = CircleShape,
                        color = checklistBadgeContainer,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_check_square_outline),
                                contentDescription = null,
                                tint = checklistTint,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = note.checklistLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = checklistBadgeContent,
                            )
                        }
                    }
                }
            }
        }
    }
}
