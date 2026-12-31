// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.data.BreadcrumbEntry
import com.hellojuicystudio.gaveta.data.CategoryCount
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.HomeSuggestion
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.data.SourceKind
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.ui.components.Cookie12Shape
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.ObserveScrollDirection
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

private enum class BrowserSortOption(
    val labelRes: Int,
) {
    NAME_ASC(R.string.files_sort_name_asc),
    NAME_DESC(R.string.files_sort_name_desc),
    RECENT(R.string.files_sort_recent),
    SIZE_DESC(R.string.files_sort_size),
}

@Composable
fun BrowserScreen(
    sources: List<StorageSource>,
    categoryCounts: List<CategoryCount>,
    overview: StorageOverview?,
    activeSource: StorageSource?,
    activeCategory: FileCategory?,
    activeSuggestion: HomeSuggestion?,
    breadcrumbs: List<BreadcrumbEntry>,
    items: List<FileItem>,
    folderChildCounts: Map<String, Int>,
    categoryItems: List<IndexedFileItem>,
    selectedFileIds: Set<String>,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectSource: (StorageSource) -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onBackToFilesRoot: () -> Unit,
    onConnectSafFolder: () -> Unit,
    onNewFolder: () -> Unit,
    onOpenSearch: () -> Unit,
    onItemClick: (FileItem) -> Unit,
    onToggleSelect: (FileItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onRename: (FileItem) -> Unit,
    onCopy: (List<FileItem>) -> Unit,
    onMove: (List<FileItem>) -> Unit,
    onDelete: (List<FileItem>) -> Unit,
    selectedItemsProvider: () -> List<FileItem>,
    onSearchShrinkChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val listState = rememberLazyListState()
    ObserveScrollDirection(listState = listState, onShrinkChange = onSearchShrinkChange)

    var sortOption by remember { mutableStateOf(BrowserSortOption.NAME_ASC) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val isSelectionMode = selectedFileIds.isNotEmpty()
    val isIndexedListMode = activeCategory != null || activeSuggestion != null
    val isRootOverview = !isIndexedListMode && !isSelectionMode

    val countMap = remember(categoryCounts) { categoryCounts.associate { it.category to it.count } }
    val volumeBySource = remember(overview) { overview?.volumes?.associateBy { it.sourceId }.orEmpty() }
    val summaryBySource = remember(overview) { overview?.summaries?.associateBy { it.sourceId }.orEmpty() }
    val hasSafSource = remember(sources) { sources.any { it.kind == SourceKind.SAF_TREE } }

    val usedSpaceSubtitle =
        remember(overview) {
            val primaryCap = overview?.volumes?.firstOrNull()?.capacity
            val total = primaryCap?.totalBytes?.takeIf { it > 0L }
            val free = primaryCap?.availableBytes ?: primaryCap?.freeBytes
            when {
                total != null && free != null -> {
                    val used = (total - free).coerceIn(0L, total)
                    "${Formatters.formatBytesPrecise(used)} de ${Formatters.formatBytesPrecise(total)} usados"
                }
                overview != null && overview.summaries.isNotEmpty() -> {
                    val sumBytes = overview.summaries.sumOf { it.enumeratedBytes }
                    if (sumBytes > 0L) "${Formatters.formatBytesPrecise(sumBytes)} usados" else null
                }
                else -> null
            }
        }

    val sortedItems = remember(items, sortOption) { sortFileItems(items, sortOption) }
    val sortedCategoryItems = remember(categoryItems, sortOption) { sortIndexedItems(categoryItems, sortOption) }

    val headerTitle =
        when {
            isSelectionMode -> "${selectedFileIds.size} selecionado(s)"
            activeSuggestion != null -> activeSuggestion.title
            activeCategory != null -> stringResource(filesCategoryVisual(activeCategory, extended.isDark).labelRes)
            else -> stringResource(R.string.files_title)
        }
    val headerSubtitle =
        when {
            isSelectionMode -> "Toque para ajustar seleção"
            activeSuggestion != null -> "Sugestão • ${activeSuggestion.metricText}"
            activeCategory != null -> "Resultados em todas as origens"
            else -> usedSpaceSubtitle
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
                    // Header
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(start = if (isSelectionMode || isIndexedListMode) 8.dp else 20.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isSelectionMode) {
                            IconButton(
                                onClick = onClearSelection,
                                modifier = Modifier.testTag("browser_clear_selection"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_close_outline),
                                    contentDescription = stringResource(R.string.action_clear_selection),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        } else if (isIndexedListMode) {
                            IconButton(
                                onClick = onBackToFilesRoot,
                                modifier = Modifier.testTag("browser_back_to_root"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_chevron_right_outline),
                                    contentDescription = stringResource(R.string.files_back),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.graphicsLayer { rotationZ = 180f },
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = headerTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (headerSubtitle != null) {
                                Text(
                                    text = headerSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        if (isSelectionMode) {
                            SelectionHeaderActions(
                                selectedItemsProvider = selectedItemsProvider,
                                onSelectAll = onSelectAll,
                                onCopy = onCopy,
                                onMove = onMove,
                                onDelete = onDelete,
                            )
                        } else {
                            FilledTonalIconButton(
                                onClick = onOpenSearch,
                                colors =
                                    IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .testTag("files_header_search_button"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_search_outline),
                                    contentDescription = stringResource(R.string.dock_search_placeholder),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box {
                                FilledTonalIconButton(
                                    onClick = { sortMenuExpanded = true },
                                    colors =
                                        IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                    modifier =
                                        Modifier
                                            .size(48.dp)
                                            .testTag("files_header_sort_button"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_more_vertical_outline),
                                        contentDescription = stringResource(R.string.files_sort),
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false },
                                ) {
                                    BrowserSortOption.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(option.labelRes)) },
                                            trailingIcon =
                                                if (option == sortOption) {
                                                    {
                                                        Icon(
                                                            painter = painterResource(R.drawable.solar_check_circle_outline),
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(20.dp),
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                            onClick = {
                                                sortOption = option
                                                sortMenuExpanded = false
                                            },
                                        )
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_refresh)) },
                                        leadingIcon = {
                                            Icon(
                                                painter = painterResource(R.drawable.solar_refresh_outline),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        onClick = {
                                            sortMenuExpanded = false
                                            onRefresh()
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Unified scrollable charcoal canvas
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    ) {
                        if (isRootOverview) {
                            // 1. Atalhos por tipo — 2-column grid of 24dp category cards
                            item(key = "category_grid") {
                                FilesCategoryGrid(
                                    countMap = countMap,
                                    onOpenCategory = onOpenCategory,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                )
                            }

                            // 2. Origens de armazenamento
                            item(key = "origins_header") {
                                Text(
                                    text = stringResource(R.string.files_origins_section),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 22.dp)
                                            .padding(top = 24.dp, bottom = 10.dp),
                                )
                            }

                            itemsIndexed(
                                sources,
                                key = { _, src -> "origin_${src.sourceId.value}" },
                            ) { _, source ->
                                FilesOriginCard(
                                    source = source,
                                    isSelected = source.sourceId == activeSource?.sourceId,
                                    volume = volumeBySource[source.sourceId],
                                    summary = summaryBySource[source.sourceId],
                                    onSelect = { onSelectSource(source) },
                                    onConnectSafFolder = onConnectSafFolder,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 20.dp)
                                            .padding(bottom = 12.dp),
                                )
                            }

                            if (!hasSafSource) {
                                item(key = "origin_saf_placeholder") {
                                    FilesDisconnectedOriginCard(
                                        onConnectSafFolder = onConnectSafFolder,
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 20.dp)
                                                .padding(bottom = 12.dp),
                                    )
                                }
                            }
                        }

                        // 3. Selected source folder/file section header
                        if (!isIndexedListMode) {
                            item(key = "folder_section_header") {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = activeSource?.label ?: stringResource(R.string.files_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    FilledTonalButton(
                                        onClick = onNewFolder,
                                        shape = CircleShape,
                                        colors =
                                            ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                        modifier =
                                            Modifier
                                                .height(48.dp)
                                                .testTag("files_new_folder_button"),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.solar_folder_add_outline),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.files_new_folder),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            if (breadcrumbs.size > 1) {
                                item(key = "breadcrumbs") {
                                    BrowserBreadcrumbsRow(
                                        breadcrumbs = breadcrumbs,
                                        onBreadcrumbClick = onBreadcrumbClick,
                                    )
                                }
                            }
                        }

                        // List body
                        when {
                            isLoading -> {
                                item(key = "loading") {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 48.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                            errorMessage != null -> {
                                item(key = "error") {
                                    EmptyBrowserState(
                                        iconRes = R.drawable.solar_error_outline,
                                        title = "Não foi possível listar",
                                        subtitle = errorMessage,
                                        actionLabel = stringResource(R.string.action_retry),
                                        onAction = onRefresh,
                                    )
                                }
                            }
                            isIndexedListMode && sortedCategoryItems.isEmpty() -> {
                                item(key = "empty_category") {
                                    EmptyBrowserState(
                                        iconRes = R.drawable.solar_folder_open_outline,
                                        title =
                                            if (activeSuggestion != null) {
                                                "Nenhum item para revisar"
                                            } else {
                                                stringResource(R.string.empty_category_title)
                                            },
                                        subtitle =
                                            if (activeSuggestion != null) {
                                                "Não há mais arquivos correspondentes nesta sugestão."
                                            } else {
                                                stringResource(R.string.empty_category_subtitle)
                                            },
                                        actionLabel = stringResource(R.string.files_connect_folder),
                                        onAction = onConnectSafFolder,
                                    )
                                }
                            }
                            !isIndexedListMode && sortedItems.isEmpty() -> {
                                item(key = "empty_folder") {
                                    EmptyBrowserState(
                                        iconRes = R.drawable.solar_folder_open_outline,
                                        title = stringResource(R.string.empty_folder_title),
                                        subtitle = stringResource(R.string.empty_folder_subtitle),
                                        actionLabel = stringResource(R.string.files_new_folder),
                                        onAction = onNewFolder,
                                    )
                                }
                            }
                            isIndexedListMode -> {
                                itemsIndexed(
                                    sortedCategoryItems,
                                    key = { _, entry -> "${entry.item.sourceId.value}|${entry.item.fileId.value}" },
                                ) { index, indexed ->
                                    val key = "${indexed.item.sourceId.value}|${indexed.item.fileId.value}"
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f),
                                            modifier = Modifier.padding(start = 76.dp, end = 20.dp),
                                        )
                                    }
                                    ExpressiveBrowserListItem(
                                        item = indexed.item,
                                        sourceBadge = indexed.sourceLabel,
                                        childCount = null,
                                        selected = key in selectedFileIds,
                                        selectionMode = isSelectionMode,
                                        onClick = { onItemClick(indexed.item) },
                                        onLongClick = { onToggleSelect(indexed.item) },
                                        onRename = { onRename(indexed.item) },
                                        onCopy = { onCopy(listOf(indexed.item)) },
                                        onMove = { onMove(listOf(indexed.item)) },
                                        onDelete = { onDelete(listOf(indexed.item)) },
                                    )
                                }
                            }
                            else -> {
                                itemsIndexed(
                                    sortedItems,
                                    key = { _, entry -> "${entry.sourceId.value}|${entry.fileId.value}" },
                                ) { index, item ->
                                    val key = "${item.sourceId.value}|${item.fileId.value}"
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f),
                                            modifier = Modifier.padding(start = 76.dp, end = 20.dp),
                                        )
                                    }
                                    ExpressiveBrowserListItem(
                                        item = item,
                                        sourceBadge = null,
                                        childCount = folderChildCounts[key],
                                        selected = key in selectedFileIds,
                                        selectionMode = isSelectionMode,
                                        onClick = { onItemClick(item) },
                                        onLongClick = { onToggleSelect(item) },
                                        onRename = { onRename(item) },
                                        onCopy = { onCopy(listOf(item)) },
                                        onMove = { onMove(listOf(item)) },
                                        onDelete = { onDelete(listOf(item)) },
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
private fun SelectionHeaderActions(
    selectedItemsProvider: () -> List<FileItem>,
    onSelectAll: () -> Unit,
    onCopy: (List<FileItem>) -> Unit,
    onMove: (List<FileItem>) -> Unit,
    onDelete: (List<FileItem>) -> Unit,
) {
    IconButton(
        onClick = onSelectAll,
        modifier = Modifier.testTag("browser_select_all"),
    ) {
        Icon(
            painter = painterResource(R.drawable.solar_select_all_outline),
            contentDescription = stringResource(R.string.action_select_all),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
    val chosen = selectedItemsProvider()
    if (chosen.all { it.type == FileItemType.FILE }) {
        IconButton(
            onClick = { onCopy(chosen) },
            modifier = Modifier.testTag("browser_copy_selected"),
        ) {
            Icon(
                painter = painterResource(R.drawable.solar_copy_outline),
                contentDescription = stringResource(R.string.action_copy),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(
            onClick = { onMove(chosen) },
            modifier = Modifier.testTag("browser_move_selected"),
        ) {
            Icon(
                painter = painterResource(R.drawable.solar_move_outline),
                contentDescription = stringResource(R.string.action_move),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
    IconButton(
        onClick = { onDelete(chosen) },
        modifier = Modifier.testTag("browser_delete_selected"),
    ) {
        Icon(
            painter = painterResource(R.drawable.solar_trash_outline),
            contentDescription = stringResource(R.string.action_delete),
            tint = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun BrowserBreadcrumbsRow(
    breadcrumbs: List<BreadcrumbEntry>,
    onBreadcrumbClick: (Int) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        breadcrumbs.forEachIndexed { idx, crumb ->
            if (idx > 0) {
                Icon(
                    painter = painterResource(R.drawable.solar_chevron_right_outline),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            Surface(
                onClick = { onBreadcrumbClick(idx) },
                shape = CircleShape,
                color =
                    if (idx == breadcrumbs.lastIndex) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    },
            ) {
                Text(
                    text = crumb.label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        if (idx == breadcrumbs.lastIndex) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveBrowserListItem(
    item: FileItem,
    sourceBadge: String?,
    childCount: Int?,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    val extended = LocalGavetaColors.current
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isDirectory = item.type == FileItemType.DIRECTORY
    val category = Formatters.categoryFor(item) ?: FileCategory.MORE
    val catVisual = filesCategoryVisual(category, extended.isDark)

    val supportingText =
        buildString {
            if (isDirectory) {
                if (item.modifiedAt != null) {
                    append(Formatters.formatTimestamp(item.modifiedAt))
                } else {
                    append("Pasta")
                }
                if (childCount != null) {
                    append(" • ")
                    append(if (childCount == 1) "1 item" else "$childCount itens")
                }
            } else {
                append(Formatters.formatBytes(item.sizeBytes))
                if (sourceBadge != null) {
                    append(" • ")
                    append(sourceBadge)
                } else if (item.modifiedAt != null) {
                    append(" • ")
                    append(Formatters.formatTimestamp(item.modifiedAt))
                }
            }
        }

    ListItem(
        headlineContent = {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            if (selectionMode) {
                Icon(
                    painter =
                        painterResource(
                            if (selected) {
                                R.drawable.solar_check_square_outline
                            } else {
                                R.drawable.solar_square_outline
                            },
                        ),
                    contentDescription = if (selected) "Selecionado" else "Não selecionado",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            } else if (isDirectory) {
                OrganicIconBadge(
                    iconRes = R.drawable.solar_folder_outline,
                    shape = Cookie12Shape,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    sizeDp = 44,
                )
            } else {
                OrganicIconBadge(
                    iconRes = catVisual.iconRes,
                    shape = Flower6Shape,
                    containerColor = catVisual.containerColor,
                    iconTint = catVisual.onContainerColor,
                    sizeDp = 44,
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("file_menu_${item.fileId.value}"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_more_vertical_outline),
                            contentDescription = "Opções do item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_rename)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.solar_rename_outline),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            },
                        )
                        if (!isDirectory) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_copy)) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_copy_outline),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onCopy()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_move)) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_move_outline),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onMove()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.solar_trash_outline),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
                if (isDirectory && !selectionMode) {
                    Icon(
                        painter = painterResource(R.drawable.solar_chevron_right_outline),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        colors =
            ListItemDefaults.colors(
                containerColor =
                    if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    } else {
                        Color.Transparent
                    },
            ),
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 4.dp)
                .testTag("file_row_${item.fileId.value}"),
    )
}

@Composable
private fun EmptyBrowserState(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OrganicIconBadge(
            iconRes = iconRes,
            shape = Cookie12Shape,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            sizeDp = 64,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FilledTonalButton(
            onClick = onAction,
            shape = CircleShape,
            colors =
                ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier =
                Modifier
                    .height(48.dp)
                    .testTag("files_empty_action_button"),
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun sortFileItems(
    items: List<FileItem>,
    option: BrowserSortOption,
): List<FileItem> {
    val comparator: Comparator<FileItem> =
        when (option) {
            BrowserSortOption.NAME_ASC ->
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenBy { it.name.lowercase() }
            BrowserSortOption.NAME_DESC ->
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenByDescending { it.name.lowercase() }
            BrowserSortOption.RECENT ->
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.modifiedAt?.toEpochMilli() ?: 0L }
            BrowserSortOption.SIZE_DESC ->
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.sizeBytes ?: -1L }
                    .thenBy { it.name.lowercase() }
        }
    return items.sortedWith(comparator)
}

private fun sortIndexedItems(
    items: List<IndexedFileItem>,
    option: BrowserSortOption,
): List<IndexedFileItem> {
    val comparator: Comparator<IndexedFileItem> =
        when (option) {
            BrowserSortOption.NAME_ASC ->
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenBy { it.item.name.lowercase() }
            BrowserSortOption.NAME_DESC ->
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.name.lowercase() }
            BrowserSortOption.RECENT ->
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.modifiedAt?.toEpochMilli() ?: 0L }
            BrowserSortOption.SIZE_DESC ->
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.sizeBytes ?: -1L }
                    .thenBy { it.item.name.lowercase() }
        }
    return items.sortedWith(comparator)
}
