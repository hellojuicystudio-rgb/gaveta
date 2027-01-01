// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import com.hellojuicystudio.gaveta.data.FilePreviewKind
import com.hellojuicystudio.gaveta.data.FilePreviewLoader
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.HomeSuggestion
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.data.SourceKind
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.ui.components.Cookie12Shape
import com.hellojuicystudio.gaveta.ui.components.DocumentPreviewAreaHeight
import com.hellojuicystudio.gaveta.ui.components.DocumentPreviewCard
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownDivider
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenu
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenuItem
import com.hellojuicystudio.gaveta.ui.components.ExpressivePullToRefreshBox
import com.hellojuicystudio.gaveta.ui.components.ExpressivePullToRefreshOverlayIndicator
import com.hellojuicystudio.gaveta.ui.components.ExpressiveScanLoadingOverlay
import com.hellojuicystudio.gaveta.ui.components.FilePreviewThumbnail
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.FolderReferenceCard
import com.hellojuicystudio.gaveta.ui.components.GavetaBackButton
import com.hellojuicystudio.gaveta.ui.components.GavetaHeaderTonalIconButton
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardCollapsibleHeader
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardExpandedHeaderHeight
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.PillToCookieChipShape
import com.hellojuicystudio.gaveta.ui.components.backdropBlurSource
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.expressiveSpring
import com.hellojuicystudio.gaveta.ui.components.folderTabShape
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.components.rememberBackdropBlurState
import com.hellojuicystudio.gaveta.ui.components.rememberHeaderCollapseFraction
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.rememberAnimatedCardTitleStyle
import com.hellojuicystudio.gaveta.ui.theme.tabularBold
import androidx.compose.ui.text.lerp as lerpTextStyle

private val MiniFolderTabShape =
    folderTabShape(
        tabWidthFraction = 0.44f,
        tabHeightDp = 7f,
        cornerRadiusDp = 10f,
        shoulderWidthDp = 10f,
    )

private enum class BrowserSortOption(
    val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    NAME_ASC(R.string.files_sort_name_asc, R.drawable.ic_sort_alpha_asc_outline),
    NAME_DESC(R.string.files_sort_name_desc, R.drawable.ic_sort_alpha_desc_outline),
    RECENT(R.string.files_sort_recent, R.drawable.solar_history_outline),
    SIZE_DESC(R.string.files_sort_size, R.drawable.solar_storage_outline),
}

private enum class BrowserViewMode(
    val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    LIST(R.string.files_view_list, R.drawable.ic_view_list_outline),
    GRID(R.string.files_view_grid, R.drawable.ic_view_grid_outline),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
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
    folderPreviewItems: Map<String, List<FileItem>> = emptyMap(),
    categoryItems: List<IndexedFileItem>,
    selectedFileIds: Set<String>,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectSource: (StorageSource) -> Unit,
    onOpenOriginDetails: (StorageSource) -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onBackToFilesRoot: () -> Unit,
    onConnectSafFolder: () -> Unit,
    onNewFolder: () -> Unit,
    onItemClick: (FileItem) -> Unit,
    onToggleSelect: (FileItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    onRefresh: () -> Unit,
    onRename: (FileItem) -> Unit,
    onCopy: (List<FileItem>) -> Unit,
    onMove: (List<FileItem>) -> Unit,
    onDelete: (List<FileItem>) -> Unit,
    selectedItemsProvider: () -> List<FileItem>,
    previewLoader: FilePreviewLoader,
    blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val blurState = rememberBackdropBlurState()

    var sortOption by remember { mutableStateOf(BrowserSortOption.NAME_ASC) }
    var viewMode by remember { mutableStateOf(BrowserViewMode.LIST) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val isSelectionMode = selectedFileIds.isNotEmpty()
    val isIndexedListMode = activeCategory != null || activeSuggestion != null
    val isFolderPage = !isIndexedListMode && !isSelectionMode && breadcrumbs.size > 1
    val isRootOverview = !isIndexedListMode && !isSelectionMode && !isFolderPage

    val countMap = remember(categoryCounts) { categoryCounts.associate { it.category to it.count } }
    val volumeBySource = remember(overview) { overview?.volumes?.associateBy { it.sourceId }.orEmpty() }
    val summaryBySource = remember(overview) { overview?.summaries?.associateBy { it.sourceId }.orEmpty() }
    val hasSafSource = remember(sources) { sources.any { it.kind == SourceKind.SAF_TREE } }

    val usedSpaceSubtitle by remember(overview) {
        androidx.compose.runtime.derivedStateOf {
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

                else -> {
                    null
                }
            }
        }
    }

    val sortedItems by remember(items, sortOption) {
        androidx.compose.runtime.derivedStateOf { sortFileItems(items, sortOption) }
    }
    val sortedCategoryItems by remember(categoryItems, sortOption) {
        androidx.compose.runtime.derivedStateOf { sortIndexedItems(categoryItems, sortOption) }
    }

    val headerTitle =
        when {
            isSelectionMode -> "${selectedFileIds.size} selecionado(s)"
            activeSuggestion != null -> activeSuggestion.title
            activeCategory != null -> stringResource(filesCategoryVisual(activeCategory, extended.isDark).labelRes)
            isFolderPage -> breadcrumbs.last().label
            else -> stringResource(R.string.files_title)
        }
    val headerSubtitle =
        when {
            isSelectionMode -> {
                "Toque para ajustar seleção"
            }

            activeSuggestion != null -> {
                "Sugestão • ${activeSuggestion.metricText}"
            }

            activeCategory != null -> {
                "Resultados em todas as origens"
            }

            isFolderPage -> {
                when {
                    isLoading -> null
                    sortedItems.isEmpty() -> "Pasta vazia"
                    sortedItems.size == 1 -> "1 item"
                    else -> "${sortedItems.size} itens"
                }
            }

            else -> {
                usedSpaceSubtitle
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
                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val headerClearance = statusBarTop + GavetaStandardExpandedHeaderHeight + 16.dp
                val collapseFraction = rememberHeaderCollapseFraction(listState)

                val pullRefreshState =
                    androidx.compose.material3.pulltorefresh
                        .rememberPullToRefreshState()
                // Full-width scrolling layer recorded for RenderEffect backdrop blur behind the header
                ExpressivePullToRefreshBox(
                    isRefreshing = isRefreshing,
                    refreshSucceededEvent = refreshSucceededEvent,
                    onRefresh = onRefresh,
                    state = pullRefreshState,
                    showOverlayIndicator = false,
                    animationsEnabled = animationsEnabled,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .backdropBlurSource(blurState, blurEnabled),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier =
                                Modifier
                                    .widthIn(max = 640.dp)
                                    .fillMaxSize(),
                            contentPadding = PaddingValues(top = headerClearance, bottom = 24.dp),
                        ) {
                            if (isRootOverview) {
                                // 1. Atalhos por tipo — 2-column grid of 28dp category cards
                                item(key = "category_grid") {
                                    FilesCategoryGrid(
                                        countMap = countMap,
                                        activeCategory = activeCategory,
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
                                        onOpenDetails = { onOpenOriginDetails(source) },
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

                            // 3. Selected source folder/file section header (hidden on indexed lists and dedicated folder pages)
                            if (!isIndexedListMode && !isFolderPage) {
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
                                    item(key = "loading_spacer") {
                                        Spacer(modifier = Modifier.height(140.dp))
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
                                    if (viewMode == BrowserViewMode.GRID) {
                                        val gridRows = sortedCategoryItems.chunked(2)
                                        itemsIndexed(
                                            gridRows,
                                            key = { rowIndex, row -> "cat_grid_${rowIndex}_${row.first().item.fileId.value}" },
                                        ) { rowIndex, row ->
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 20.dp)
                                                        .padding(top = if (rowIndex == 0) 6.dp else 12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                row.forEach { indexed ->
                                                    val key = "${indexed.item.sourceId.value}|${indexed.item.fileId.value}"
                                                    ExpressiveBrowserGridItem(
                                                        item = indexed.item,
                                                        previewLoader = previewLoader,
                                                        sourceBadge = indexed.sourceLabel,
                                                        selected = key in selectedFileIds,
                                                        selectionMode = isSelectionMode,
                                                        onClick = { onItemClick(indexed.item) },
                                                        onLongClick = { onToggleSelect(indexed.item) },
                                                        onRename = { onRename(indexed.item) },
                                                        onCopy = { onCopy(listOf(indexed.item)) },
                                                        onMove = { onMove(listOf(indexed.item)) },
                                                        onDelete = { onDelete(listOf(indexed.item)) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                if (row.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    } else {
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
                                                previewLoader = previewLoader,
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
                                }

                                else -> {
                                    val folderItems = sortedItems.filter { it.type == FileItemType.DIRECTORY }
                                    val fileItems = sortedItems.filter { it.type != FileItemType.DIRECTORY }

                                    if (folderItems.isNotEmpty()) {
                                        val folderRows = folderItems.chunked(2)
                                        itemsIndexed(
                                            folderRows,
                                            key = { rowIndex, row -> "folder_row_${rowIndex}_${row.first().fileId.value}" },
                                        ) { rowIndex, row ->
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 20.dp)
                                                        .padding(
                                                            top = if (rowIndex == 0) 6.dp else 12.dp,
                                                            bottom =
                                                                if (rowIndex == folderRows.lastIndex &&
                                                                    fileItems.isNotEmpty()
                                                                ) {
                                                                    12.dp
                                                                } else {
                                                                    0.dp
                                                                },
                                                        ),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                row.forEachIndexed { colIndex, folder ->
                                                    val roleIndex = rowIndex * 2 + colIndex
                                                    val key = "${folder.sourceId.value}|${folder.fileId.value}"
                                                    FolderReferenceCard(
                                                        item = folder,
                                                        roleIndex = roleIndex,
                                                        childCount = folderChildCounts[key],
                                                        previewItems = folderPreviewItems[key].orEmpty(),
                                                        previewLoader = previewLoader,
                                                        blurEnabled = blurEnabled,
                                                        selected = key in selectedFileIds,
                                                        selectionMode = isSelectionMode,
                                                        onClick = { onItemClick(folder) },
                                                        onLongClick = { onToggleSelect(folder) },
                                                        onRename = { onRename(folder) },
                                                        onDelete = { onDelete(listOf(folder)) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                if (row.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    if (viewMode == BrowserViewMode.GRID) {
                                        val fileRows = fileItems.chunked(2)
                                        itemsIndexed(
                                            fileRows,
                                            key = { rowIndex, row -> "file_grid_${rowIndex}_${row.first().fileId.value}" },
                                        ) { rowIndex, row ->
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 20.dp)
                                                        .padding(top = if (rowIndex == 0) 4.dp else 12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                row.forEach { item ->
                                                    val key = "${item.sourceId.value}|${item.fileId.value}"
                                                    ExpressiveBrowserGridItem(
                                                        item = item,
                                                        previewLoader = previewLoader,
                                                        sourceBadge = null,
                                                        selected = key in selectedFileIds,
                                                        selectionMode = isSelectionMode,
                                                        onClick = { onItemClick(item) },
                                                        onLongClick = { onToggleSelect(item) },
                                                        onRename = { onRename(item) },
                                                        onCopy = { onCopy(listOf(item)) },
                                                        onMove = { onMove(listOf(item)) },
                                                        onDelete = { onDelete(listOf(item)) },
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                }
                                                if (row.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    } else {
                                        itemsIndexed(
                                            fileItems,
                                            key = { _, entry -> "${entry.sourceId.value}|${entry.fileId.value}" },
                                        ) { index, item ->
                                            val key = "${item.sourceId.value}|${item.fileId.value}"
                                            if (index > 0) {
                                                HorizontalDivider(
                                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f),
                                                    modifier = Modifier.padding(start = 84.dp, end = 20.dp),
                                                )
                                            }
                                            ExpressiveBrowserListItem(
                                                item = item,
                                                previewLoader = previewLoader,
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
                    ExpressiveScanLoadingOverlay(
                        isLoading = isLoading,
                        label = "Lendo arquivos...",
                        animationsEnabled = animationsEnabled,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                GavetaStandardCollapsibleHeader(
                    title = headerTitle,
                    subtitle = headerSubtitle,
                    collapseFraction = collapseFraction,
                    animationsEnabled = animationsEnabled,
                    blurState = blurState,
                    blurEnabled = blurEnabled,
                    fallbackCanvasColor = extended.headerCanvas,
                    useMediumTitle = activeCategory == FileCategory.DOCUMENTS || isFolderPage,
                    modifier = Modifier.align(Alignment.TopCenter),
                    leadingAction =
                        if ((isIndexedListMode || isFolderPage) && !isSelectionMode) {
                            {
                                GavetaBackButton(
                                    onClick = {
                                        if (isFolderPage) {
                                            onBreadcrumbClick(breadcrumbs.lastIndex - 1)
                                        } else {
                                            onBackToFilesRoot()
                                        }
                                    },
                                    contentDescription = stringResource(R.string.files_back),
                                    animationsEnabled = animationsEnabled,
                                    modifier = Modifier.testTag("browser_back_to_root"),
                                )
                            }
                        } else {
                            null
                        },
                    trailingActions = {
                        if (isSelectionMode) {
                            GavetaHeaderTonalIconButton(
                                onClick = onSelectAll,
                                animationsEnabled = animationsEnabled,
                                modifier = Modifier.testTag("browser_select_all"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_select_all_outline),
                                    contentDescription = stringResource(R.string.action_select_all),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Box {
                            GavetaHeaderTonalIconButton(
                                onClick = { sortMenuExpanded = true },
                                animationsEnabled = animationsEnabled,
                                modifier = Modifier.testTag("files_header_sort_button"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_more_vertical_outline),
                                    contentDescription = stringResource(R.string.files_sort),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            ExpressiveDropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                            ) {
                                BrowserSortOption.entries.forEach { option ->
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(option.labelRes),
                                        iconRes = option.iconRes,
                                        selected = option == sortOption,
                                        onClick = {
                                            sortOption = option
                                            sortMenuExpanded = false
                                        },
                                        testTag = "files_sort_${option.name.lowercase()}",
                                    )
                                }
                                ExpressiveDropdownDivider()
                                BrowserViewMode.entries.forEach { mode ->
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(mode.labelRes),
                                        iconRes = mode.iconRes,
                                        selected = mode == viewMode,
                                        onClick = {
                                            viewMode = mode
                                            sortMenuExpanded = false
                                        },
                                        testTag = "files_view_${mode.name.lowercase()}",
                                    )
                                }
                                ExpressiveDropdownDivider()
                                ExpressiveDropdownMenuItem(
                                    text = stringResource(R.string.action_select_all),
                                    iconRes = R.drawable.solar_select_all_outline,
                                    enabled =
                                        if (isIndexedListMode) {
                                            sortedCategoryItems.isNotEmpty()
                                        } else {
                                            sortedItems.isNotEmpty()
                                        },
                                    onClick = {
                                        sortMenuExpanded = false
                                        onSelectAll()
                                    },
                                    testTag = "files_menu_select_all",
                                )
                                if (isSelectionMode) {
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.action_delete),
                                        iconRes = R.drawable.solar_trash_outline,
                                        destructive = true,
                                        onClick = {
                                            sortMenuExpanded = false
                                            val targets = selectedItemsProvider()
                                            if (targets.isNotEmpty()) {
                                                onDelete(targets)
                                            }
                                        },
                                        testTag = "files_menu_delete_selected",
                                    )
                                }
                            }
                        }
                    },
                )

                ExpressivePullToRefreshOverlayIndicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshing,
                    refreshSucceededEvent = refreshSucceededEvent,
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun BrowserBreadcrumbsRow(
    breadcrumbs: List<BreadcrumbEntry>,
    onBreadcrumbClick: (Int) -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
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
            val isActive = idx == breadcrumbs.lastIndex
            val chipMorph by animateFloatAsState(
                targetValue = if (isActive) 1f else 0f,
                animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
                label = "breadcrumb_chip_morph_$idx",
            )
            val chipShape = remember(chipMorph) { PillToCookieChipShape(chipMorph) }
            Surface(
                onClick = { onBreadcrumbClick(idx) },
                shape = chipShape,
                color =
                    if (isActive) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    },
            ) {
                Text(
                    text = crumb.label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        if (isActive) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveBrowserListItem(
    item: FileItem,
    previewLoader: FilePreviewLoader,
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
    val animationsEnabled = rememberAnimationsEnabled()
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isDirectory = item.type == FileItemType.DIRECTORY
    val category = Formatters.categoryFor(item) ?: FileCategory.MORE
    val catVisual = filesCategoryVisual(category, extended.isDark)
    val titleStyle =
        rememberAnimatedCardTitleStyle(
            interactionSource = interactionSource,
            animationsEnabled = animationsEnabled,
            baseStyle = MaterialTheme.typography.titleMedium,
        )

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
                style = titleStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            Box(modifier = Modifier.size(56.dp)) {
                Box(
                    modifier =
                        Modifier
                            .size(52.dp)
                            .align(Alignment.Center),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isDirectory) {
                        val folderStart = MaterialTheme.colorScheme.primaryContainer
                        val folderEnd =
                            lerp(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primary,
                                if (extended.isDark) 0.24f else 0.14f,
                            )
                        Box(
                            modifier =
                                Modifier
                                    .size(52.dp)
                                    .clip(MiniFolderTabShape)
                                    .background(Brush.linearGradient(listOf(folderStart, folderEnd)), MiniFolderTabShape)
                                    .padding(top = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_folder_outline),
                                    contentDescription = null,
                                    tint = if (extended.isDark) folderStart else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    } else {
                        FilePreviewThumbnail(
                            item = item,
                            previewLoader = previewLoader,
                            fallbackIconRes = catVisual.iconRes,
                            fallbackShape = Flower6Shape,
                            fallbackContainerColor = catVisual.containerColor,
                            fallbackIconTint = catVisual.onContainerColor,
                            size = 52.dp,
                        )
                    }
                }

                if (selectionMode) {
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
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
                            contentDescription = stringResource(R.string.files_item_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            testTag = "file_menu_rename_${item.fileId.value}",
                        )
                        if (!isDirectory) {
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_copy),
                                iconRes = R.drawable.solar_copy_outline,
                                onClick = {
                                    menuExpanded = false
                                    onCopy()
                                },
                                testTag = "file_menu_copy_${item.fileId.value}",
                            )
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_move),
                                iconRes = R.drawable.solar_move_outline,
                                onClick = {
                                    menuExpanded = false
                                    onMove()
                                },
                                testTag = "file_menu_move_${item.fileId.value}",
                            )
                        }
                        ExpressiveDropdownDivider()
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_delete),
                            iconRes = R.drawable.solar_trash_outline,
                            destructive = true,
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                            testTag = "file_menu_delete_${item.fileId.value}",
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
                .expressivePressScale(interactionSource, animationsEnabled)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(horizontal = 4.dp)
                .testTag("file_row_${item.fileId.value}"),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveBrowserGridItem(
    item: FileItem,
    previewLoader: FilePreviewLoader,
    sourceBadge: String?,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    var menuExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isDirectory = item.type == FileItemType.DIRECTORY
    val category = Formatters.categoryFor(item) ?: FileCategory.MORE
    val catVisual = filesCategoryVisual(category, extended.isDark)
    val subtitle =
        if (isDirectory) {
            "Pasta"
        } else {
            sourceBadge ?: Formatters.formatBytes(item.sizeBytes)
        }

    val lowerName = item.name.lowercase()
    val isPreviewableNote =
        !isDirectory &&
            (lowerName.endsWith(".txt") || lowerName.endsWith(".md") || lowerName.endsWith(".html") || lowerName.endsWith(".htm"))

    if (isPreviewableNote) {
        val docKey =
            remember(item.sourceId, item.fileId, item.modifiedAt, item.sizeBytes) {
                "${item.sourceId.value}|${item.fileId.value}|${item.modifiedAt?.toEpochMilli() ?: 0L}|${item.sizeBytes ?: -1L}"
            }
        var docText by remember(docKey) { mutableStateOf<String?>(null) }
        var isLoadingDoc by remember(docKey) { mutableStateOf(true) }
        androidx.compose.runtime.LaunchedEffect(docKey) {
            docText = previewLoader.loadDocumentText(item, 8192)
            isLoadingDoc = false
        }
        val dateText =
            remember(item.modifiedAt) {
                Formatters.formatTimestamp(item.modifiedAt).ifBlank { subtitle }
            }
        DocumentPreviewCard(
            item = item,
            title = item.name,
            dateLabel = dateText,
            rawContent = docText,
            isLoadingContent = isLoadingDoc,
            isSelected = selected,
            isSelectionMode = selectionMode,
            onClick = onClick,
            onLongClick = onLongClick,
            testTag = "file_grid_${item.fileId.value}",
            modifier = modifier,
            menuContent = { dismissMenu ->
                ExpressiveDropdownMenuItem(
                    text = stringResource(R.string.action_rename),
                    iconRes = R.drawable.solar_rename_outline,
                    onClick = {
                        dismissMenu()
                        onRename()
                    },
                )
                ExpressiveDropdownMenuItem(
                    text = stringResource(R.string.action_copy),
                    iconRes = R.drawable.solar_copy_outline,
                    onClick = {
                        dismissMenu()
                        onCopy()
                    },
                )
                ExpressiveDropdownMenuItem(
                    text = stringResource(R.string.action_move),
                    iconRes = R.drawable.solar_move_outline,
                    onClick = {
                        dismissMenu()
                        onMove()
                    },
                )
                ExpressiveDropdownDivider()
                ExpressiveDropdownMenuItem(
                    text = stringResource(R.string.action_delete),
                    iconRes = R.drawable.solar_trash_outline,
                    destructive = true,
                    onClick = {
                        dismissMenu()
                        onDelete()
                    },
                )
            },
        )
        return
    }

    val previewKind =
        remember(item.sourceId, item.fileId, item.name, item.mimeType) {
            previewLoader.previewKindFor(item)
        }
    val isVisualMedia =
        !isDirectory && (previewKind == FilePreviewKind.IMAGE || previewKind == FilePreviewKind.VIDEO)

    if (isVisualMedia) {
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .expressivePressScale(interactionSource, animationsEnabled)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                        onLongClick = onLongClick,
                    ).testTag("file_grid_${item.fileId.value}"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                FilePreviewThumbnail(
                    item = item,
                    previewLoader = previewLoader,
                    fallbackIconRes = catVisual.iconRes,
                    fallbackShape = Flower6Shape,
                    fallbackContainerColor = catVisual.containerColor,
                    fallbackIconTint = catVisual.onContainerColor,
                    size = 64.dp,
                    fillContainer = true,
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxSize(),
                )
                if (selectionMode) {
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.88f)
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
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_more_vertical_outline),
                            contentDescription = stringResource(R.string.files_item_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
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
                        )
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_copy),
                            iconRes = R.drawable.solar_copy_outline,
                            onClick = {
                                menuExpanded = false
                                onCopy()
                            },
                        )
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_move),
                            iconRes = R.drawable.solar_move_outline,
                            onClick = {
                                menuExpanded = false
                                onMove()
                            },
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
                        )
                    }
                }
            }
        }
        return
    }

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors =
            CardDefaults.elevatedCardColors(
                containerColor =
                    if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
            ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .expressivePressScale(interactionSource, animationsEnabled)
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).testTag("file_grid_${item.fileId.value}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(DocumentPreviewAreaHeight)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                FilePreviewThumbnail(
                    item = item,
                    previewLoader = previewLoader,
                    fallbackIconRes = catVisual.iconRes,
                    fallbackShape = Flower6Shape,
                    fallbackContainerColor = catVisual.containerColor,
                    fallbackIconTint = catVisual.onContainerColor,
                    size = 96.dp,
                )
                if (selectionMode) {
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_more_vertical_outline),
                            contentDescription = stringResource(R.string.files_item_options),
                            tint =
                                if (selected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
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
                        )
                        if (!isDirectory) {
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_copy),
                                iconRes = R.drawable.solar_copy_outline,
                                onClick = {
                                    menuExpanded = false
                                    onCopy()
                                },
                            )
                            ExpressiveDropdownMenuItem(
                                text = stringResource(R.string.action_move),
                                iconRes = R.drawable.solar_move_outline,
                                onClick = {
                                    menuExpanded = false
                                    onMove()
                                },
                            )
                        }
                        ExpressiveDropdownDivider()
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_delete),
                            iconRes = R.drawable.solar_trash_outline,
                            destructive = true,
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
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
            BrowserSortOption.NAME_ASC -> {
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenBy { it.name.lowercase() }
            }

            BrowserSortOption.NAME_DESC -> {
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenByDescending { it.name.lowercase() }
            }

            BrowserSortOption.RECENT -> {
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.modifiedAt?.toEpochMilli() ?: 0L }
            }

            BrowserSortOption.SIZE_DESC -> {
                compareBy<FileItem> { it.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.sizeBytes ?: -1L }
                    .thenBy { it.name.lowercase() }
            }
        }
    return items.sortedWith(comparator)
}

private fun sortIndexedItems(
    items: List<IndexedFileItem>,
    option: BrowserSortOption,
): List<IndexedFileItem> {
    val comparator: Comparator<IndexedFileItem> =
        when (option) {
            BrowserSortOption.NAME_ASC -> {
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenBy { it.item.name.lowercase() }
            }

            BrowserSortOption.NAME_DESC -> {
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.name.lowercase() }
            }

            BrowserSortOption.RECENT -> {
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.modifiedAt?.toEpochMilli() ?: 0L }
            }

            BrowserSortOption.SIZE_DESC -> {
                compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                    .thenByDescending { it.item.sizeBytes ?: -1L }
                    .thenBy { it.item.name.lowercase() }
            }
        }
    return items.sortedWith(comparator)
}
