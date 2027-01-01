// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.NoteMetaStore
import com.hellojuicystudio.gaveta.data.NotePriority
import com.hellojuicystudio.gaveta.data.NoteSummary
import com.hellojuicystudio.gaveta.data.NotesSortOption
import com.hellojuicystudio.gaveta.data.sortedByOption
import com.hellojuicystudio.gaveta.ui.NoteCollectionFolder
import com.hellojuicystudio.gaveta.ui.components.Cookie8Shape
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenu
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenuItem
import com.hellojuicystudio.gaveta.ui.components.FolderReferenceCard
import com.hellojuicystudio.gaveta.ui.components.NotesFloatingCircleButton
import com.hellojuicystudio.gaveta.ui.components.NotesMonthlyGroupCard
import com.hellojuicystudio.gaveta.ui.components.NotesNeutralTonalFab
import com.hellojuicystudio.gaveta.ui.components.NotesPinnedCarouselCard
import com.hellojuicystudio.gaveta.ui.components.NotesSectionHeader
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBrLocale = Locale.forLanguageTag("pt-BR")
private val NoteDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", PtBrLocale)
private val MonthNameFormatter = DateTimeFormatter.ofPattern("MMMM", PtBrLocale)
private val MonthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", PtBrLocale)

private data class MonthlyNotesGroup(
    val yearMonth: YearMonth,
    val label: String,
    val notes: List<NoteSummary>,
)

private fun formatNoteDate(instant: Instant): String =
    runCatching {
        instant.atZone(ZoneId.systemDefault()).format(NoteDateFormatter)
    }.getOrDefault("")

private fun buildMonthlyGroups(
    notes: List<NoteSummary>,
    sortOption: NotesSortOption,
): List<MonthlyNotesGroup> {
    val zone = ZoneId.systemDefault()
    val currentYear = YearMonth.now(zone).year
    val grouped = notes.groupBy { YearMonth.from(it.modifiedAt.atZone(zone)) }
    val monthKeys =
        when (sortOption) {
            NotesSortOption.RECENT -> grouped.keys.sortedDescending()
            NotesSortOption.NAME_ASC, NotesSortOption.NAME_DESC -> grouped.keys.sortedDescending()
        }
    return monthKeys.map { ym ->
        val rawLabel =
            if (ym.year == currentYear) {
                ym.format(MonthNameFormatter)
            } else {
                ym.format(MonthYearFormatter)
            }
        val capitalized = rawLabel.replaceFirstChar { it.titlecase(PtBrLocale) }
        MonthlyNotesGroup(
            yearMonth = ym,
            label = capitalized,
            notes = grouped[ym].orEmpty().sortedByOption(sortOption),
        )
    }
}

/**
 * Rebuilt Material 3 Expressive Notes screen:
 * - Floating 44dp circular buttons directly over the canvas (Back, Bell with badge, 3-dots menu)
 *   with soft neutral black shadow (18% opacity, 6dp/12dp blur, 2dp offset) and ZERO blur.
 * - Centered scrolling title "Notas" (`titleLarge`) and count (`bodyMedium`, `onSurfaceVariant`).
 * - "Fixadas" horizontal carousel (24dp cards, 140dp real top preview, priority `AssistChip`).
 * - "Coleções" horizontal carousel with user folder silhouettes (`FolderReferenceCard`).
 * - Monthly grouped note lists inside single 28dp cards with 56dp thumbnails and `outlineVariant` dividers.
 * - Tonal FAB in bottom-right corner above the black dock with neutral shadow (no duplicate top "+" button).
 */
@Composable
fun NotesScreen(
    notes: List<NoteSummary>,
    collections: List<NoteCollectionFolder>,
    isLoading: Boolean,
    selectedFileIds: Set<String>,
    sortOption: NotesSortOption,
    unreadNotificationCount: Int,
    onChangeSort: (NotesSortOption) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCollectionFolder: (FileItem) -> Unit,
    onOpenFilesRoot: () -> Unit,
    onRenameFolder: (FileItem) -> Unit,
    onDeleteFolder: (FileItem) -> Unit,
    onBack: () -> Unit,
    onOpenNote: (NoteSummary) -> Unit,
    onNewNote: () -> Unit,
    onToggleSelect: (FileItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: (List<FileItem>) -> Unit,
    @Suppress("UNUSED_PARAMETER") blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val pinnedRowState = rememberLazyListState()
    val noteMetaStore = remember(context) { NoteMetaStore(context) }

    var pinnedKeys by remember(noteMetaStore) { mutableStateOf(noteMetaStore.loadPinnedKeys()) }
    var priorities by remember(noteMetaStore) { mutableStateOf(noteMetaStore.loadPriorities()) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val isSelectionMode = selectedFileIds.isNotEmpty()
    val sortedNotes = remember(notes, sortOption) { notes.sortedByOption(sortOption) }
    val pinnedNotes = remember(sortedNotes, pinnedKeys) { sortedNotes.filter { it.key in pinnedKeys } }
    val monthlyGroups = remember(sortedNotes, sortOption) { buildMonthlyGroups(sortedNotes, sortOption) }

    fun togglePin(note: NoteSummary) {
        val willPin = note.key !in pinnedKeys
        pinnedKeys = noteMetaStore.setPinned(note.key, willPin)
        if (willPin && note.key !in priorities) {
            noteMetaStore.setPriority(note.key, NotePriority.MEDIUM)
            priorities = priorities + (note.key to NotePriority.MEDIUM)
        }
    }

    fun setPriority(
        note: NoteSummary,
        priority: NotePriority,
    ) {
        noteMetaStore.setPriority(note.key, priority)
        priorities = priorities + (note.key to priority)
    }

    BackHandler {
        if (isSelectionMode) {
            onClearSelection()
        } else {
            onBack()
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val notesCanvas = MaterialTheme.colorScheme.surfaceContainer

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
        color = notesCanvas,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Scrollable content (title & count scroll with the list, zero container strip)
        when {
            isLoading && sortedNotes.isEmpty() -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(top = statusBarTop + 72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier =
                        Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            top = statusBarTop + 56.dp,
                            bottom = 96.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    // Centered scrolling title & count (no background strip)
                    item(key = "notes_scrolling_title") {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text =
                                    if (isSelectionMode) {
                                        "${selectedFileIds.size} selecionada(s)"
                                    } else {
                                        "Notas"
                                    },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text =
                                    when {
                                        isSelectionMode -> "Toque para ajustar seleção"
                                        sortedNotes.size == 1 -> "1 nota"
                                        else -> "${sortedNotes.size} notas"
                                    },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Section: Fixadas (pinned horizontal carousel)
                    item(key = "notes_section_pinned") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            NotesSectionHeader(
                                iconRes = R.drawable.ic_pin_outline,
                                title = "Fixadas",
                                onChevronClick =
                                    if (pinnedNotes.size > 1) {
                                        {
                                            scope.launch {
                                                pinnedRowState.animateScrollToItem(pinnedNotes.lastIndex)
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                chevronContentDescription = "Ver todas as notas fixadas",
                            )
                            if (pinnedNotes.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = null,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                ) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        OrganicIconBadge(
                                            iconRes = R.drawable.ic_pin_outline,
                                            shape = Cookie8Shape,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            iconTint = MaterialTheme.colorScheme.primary,
                                            sizeDp = 44,
                                        )
                                        Text(
                                            text = "Fixe uma nota pelo menu de três pontos para acessá-la aqui.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            } else {
                                LazyRow(
                                    state = pinnedRowState,
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        items = pinnedNotes,
                                        key = { "pinned_${it.key}" },
                                    ) { note ->
                                        val notePriority = priorities[note.key] ?: NotePriority.MEDIUM
                                        NotesPinnedCarouselCard(
                                            note = note,
                                            dateLabel = formatNoteDate(note.modifiedAt),
                                            priority = notePriority,
                                            isSelected = note.key in selectedFileIds,
                                            isSelectionMode = isSelectionMode,
                                            animationsEnabled = animationsEnabled,
                                            onClick = {
                                                if (isSelectionMode) {
                                                    onToggleSelect(note.indexedItem.item)
                                                } else {
                                                    onOpenNote(note)
                                                }
                                            },
                                            onLongClick = { onToggleSelect(note.indexedItem.item) },
                                            onCyclePriority = { setPriority(note, notePriority.next()) },
                                            onUnpin = { togglePin(note) },
                                            onSetPriority = { p -> setPriority(note, p) },
                                            onDelete = { onDeleteSelected(listOf(note.indexedItem.item)) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section: Coleções (horizontal carousel of real user folders)
                    item(key = "notes_section_collections") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            NotesSectionHeader(
                                iconRes = R.drawable.solar_folder_outline,
                                title = "Coleções",
                                onChevronClick = onOpenFilesRoot,
                                chevronContentDescription = "Ver todas as coleções",
                            )
                            if (collections.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = null,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                ) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        OrganicIconBadge(
                                            iconRes = R.drawable.solar_folder_outline,
                                            shape = Cookie8Shape,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            sizeDp = 44,
                                        )
                                        Text(
                                            text = "Crie pastas em Arquivos para organizar suas coleções.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    itemsIndexed(
                                        items = collections,
                                        key = { _, entry -> "col_${entry.folder.sourceId.value}|${entry.folder.fileId.value}" },
                                    ) { index, entry ->
                                        Box(modifier = Modifier.width(188.dp)) {
                                            FolderReferenceCard(
                                                item = entry.folder,
                                                roleIndex = index,
                                                childCount = entry.childCount,
                                                selected = false,
                                                selectionMode = false,
                                                onClick = { onOpenCollectionFolder(entry.folder) },
                                                onLongClick = { onOpenCollectionFolder(entry.folder) },
                                                onRename = { onRenameFolder(entry.folder) },
                                                onDelete = { onDeleteFolder(entry.folder) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Monthly grouped sections (e.g. "Junho") or empty state CTA
                    if (monthlyGroups.isEmpty()) {
                        item(key = "notes_empty_state") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 32.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                OrganicIconBadge(
                                    iconRes = R.drawable.solar_document_outline,
                                    shape = Cookie8Shape,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    sizeDp = 76,
                                )
                                Text(
                                    text = "Nenhuma nota ainda",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Crie notas em .txt, .md ou .html com salvamento automático.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                FilledTonalButton(
                                    onClick = onNewNote,
                                    shape = CircleShape,
                                    colors =
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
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
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Nova nota",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = monthlyGroups,
                            key = { "month_${it.yearMonth}" },
                        ) { group ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                NotesSectionHeader(
                                    iconRes = R.drawable.solar_calendar_outline,
                                    title = group.label,
                                )
                                NotesMonthlyGroupCard(
                                    notes = group.notes,
                                    pinnedKeys = pinnedKeys,
                                    priorities = priorities,
                                    selectedFileIds = selectedFileIds,
                                    isSelectionMode = isSelectionMode,
                                    animationsEnabled = animationsEnabled,
                                    onNoteClick = onOpenNote,
                                    onToggleSelect = { note -> onToggleSelect(note.indexedItem.item) },
                                    onTogglePin = ::togglePin,
                                    onSetPriority = ::setPriority,
                                    onDeleteNote = { note -> onDeleteSelected(listOf(note.indexedItem.item)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dedicated floating overlay layer: circular 44dp buttons with neutral shadow, zero container strip, zero blur
        Row(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 8.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            NotesFloatingCircleButton(
                iconRes = R.drawable.solar_arrow_right_outline,
                contentDescription = stringResource(R.string.files_back),
                onClick = { if (isSelectionMode) onClearSelection() else onBack() },
                animationsEnabled = animationsEnabled,
                flipIconHorizontally = true,
                testTag = "notes_back_button",
            )

            if (isSelectionMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotesFloatingCircleButton(
                        iconRes = R.drawable.solar_check_square_outline,
                        contentDescription = "Selecionar todas",
                        onClick = onSelectAll,
                        animationsEnabled = animationsEnabled,
                        testTag = "notes_select_all",
                    )
                    NotesFloatingCircleButton(
                        iconRes = R.drawable.solar_trash_outline,
                        contentDescription = stringResource(R.string.action_delete),
                        onClick = {
                            val targets =
                                sortedNotes
                                    .filter { it.key in selectedFileIds }
                                    .map { it.indexedItem.item }
                            onDeleteSelected(targets)
                        },
                        animationsEnabled = animationsEnabled,
                        iconTint = MaterialTheme.colorScheme.error,
                        testTag = "notes_delete_selected",
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotesFloatingCircleButton(
                        iconRes = R.drawable.solar_bell_outline,
                        contentDescription = "Avisos",
                        onClick = onOpenNotifications,
                        animationsEnabled = animationsEnabled,
                        badgeCount = unreadNotificationCount,
                        testTag = "notes_notifications_button",
                    )
                    Box {
                        NotesFloatingCircleButton(
                            iconRes = R.drawable.solar_more_vertical_outline,
                            contentDescription = "Ordenar notas",
                            onClick = { sortMenuExpanded = true },
                            animationsEnabled = animationsEnabled,
                            testTag = "notes_sort_button",
                        )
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
        }

        // Tonal FAB floating at bottom-right above the black dock with neutral shadow
        NotesNeutralTonalFab(
            onClick = onNewNote,
            animationsEnabled = animationsEnabled,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp),
        )
    }
    }
    }
}
