// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hellojuicystudio.gaveta.data.BreadcrumbEntry
import com.hellojuicystudio.gaveta.data.CategoryCount
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.GavetaResult
import com.hellojuicystudio.gaveta.data.HomeChartInsights
import com.hellojuicystudio.gaveta.data.HomeSuggestion
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.data.LastOpenedFile
import com.hellojuicystudio.gaveta.data.ReleaseCheckResult
import com.hellojuicystudio.gaveta.data.ReleaseRepository
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.data.StorageRepository
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.data.toPortugueseMessage
import com.hellojuicystudio.gaveta.core.model.FileId
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.core.model.Release
import com.hellojuicystudio.gaveta.core.model.SourceId
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

enum class GavetaTab {
    HOME,
    FILES,
    STORAGE,
    SETTINGS,
}

enum class DockSheetState {
    CLOSED,
    OPENING,
    OPEN,
    CLOSING,
}

sealed interface ReleaseUiState {
    data object Idle : ReleaseUiState

    data object Loading : ReleaseUiState

    data class Loaded(
        val releases: List<Release>,
        val message: String? = null,
    ) : ReleaseUiState

    data class Info(val message: String) : ReleaseUiState

    data class Error(val message: String) : ReleaseUiState
}

data class PendingOperationDialog(
    val mode: TransferMode,
    val items: List<FileItem>,
)

enum class TransferMode {
    COPY,
    MOVE,
}

data class TextPreviewState(
    val title: String,
    val content: String,
)

data class GavetaUiState(
    val currentTab: GavetaTab = GavetaTab.HOME,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sources: List<StorageSource> = emptyList(),
    val categoryCounts: List<CategoryCount> = emptyList(),
    val homeSuggestions: List<HomeSuggestion> = emptyList(),
    val recentFiles: List<IndexedFileItem> = emptyList(),
    val emptyFolderCount: Int = 0,
    val homeCharts: HomeChartInsights = HomeChartInsights(),
    val lastOpenedFile: LastOpenedFile? = null,
    val activeSource: StorageSource? = null,
    val breadcrumbs: List<BreadcrumbEntry> = emptyList(),
    val activeCategory: FileCategory? = null,
    val activeSuggestion: HomeSuggestion? = null,
    val searchQuery: String = "",
    val searchResults: List<IndexedFileItem> = emptyList(),
    val isSearching: Boolean = false,
    val isSearchExpanded: Boolean = false,
    val isSearchShrunk: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val searchError: String? = null,
    val items: List<FileItem> = emptyList(),
    val folderChildCounts: Map<String, Int> = emptyMap(),
    val categoryItems: List<IndexedFileItem> = emptyList(),
    val selectedFileIds: Set<String> = emptySet(),
    val isLoadingFiles: Boolean = false,
    val browserError: String? = null,
    val overview: StorageOverview? = null,
    val isLoadingOverview: Boolean = false,
    val includePrereleases: Boolean = false,
    val releaseState: ReleaseUiState = ReleaseUiState.Idle,
    val dockSheetState: DockSheetState = DockSheetState.CLOSED,
    val showNewFolderDialog: Boolean = false,
    val showNewNoteDialog: Boolean = false,
    val renameTarget: FileItem? = null,
    val deleteConfirmTargets: List<FileItem> = emptyList(),
    val transferDialog: PendingOperationDialog? = null,
    val textPreview: TextPreviewState? = null,
    val snackbarMessage: String? = null,
    val isBusy: Boolean = false,
)

class GavetaViewModel(
    private val storageRepository: StorageRepository,
    private val releaseRepository: ReleaseRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(GavetaUiState())
    val uiState: StateFlow<GavetaUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        refreshAll()
    }

    fun selectTab(tab: GavetaTab) {
        _uiState.update { state ->
            val nextDockState =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(
                currentTab = tab,
                selectedFileIds = emptySet(),
                dockSheetState = nextDockState,
                isSearchExpanded = false,
                isSearchShrunk = false,
            )
        }
        when (tab) {
            GavetaTab.HOME -> refreshHome()
            GavetaTab.FILES -> {
                refreshHome()
                if (_uiState.value.overview == null) refreshOverview()
                if (_uiState.value.activeCategory == null && _uiState.value.activeSource == null) {
                    val first = _uiState.value.sources.firstOrNull()
                    if (first != null) openSource(first)
                }
            }
            GavetaTab.STORAGE -> refreshOverview()
            GavetaTab.SETTINGS -> Unit
        }
    }

    fun openSearch() {
        _uiState.update { state ->
            val nextDockState =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(
                isSearchExpanded = true,
                isSearchShrunk = false,
                dockSheetState = nextDockState,
            )
        }
    }

    fun closeSearch() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                isSearchExpanded = false,
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                searchError = null,
            )
        }
    }

    fun setSearchShrunk(shrunk: Boolean) {
        _uiState.update { state ->
            if (state.isSearchExpanded || state.dockSheetState != DockSheetState.CLOSED) {
                if (state.isSearchShrunk) state.copy(isSearchShrunk = false) else state
            } else if (state.isSearchShrunk != shrunk) {
                state.copy(isSearchShrunk = shrunk)
            } else {
                state
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val hadQuery = _uiState.value.searchQuery.isNotEmpty()
        searchJob?.cancel()
        if (query.isEmpty()) {
            _uiState.update {
                it.copy(
                    searchQuery = "",
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null,
                    // Deleting everything returns smoothly to compact state
                    isSearchExpanded = if (hadQuery) false else it.isSearchExpanded,
                )
            }
            return
        }
        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    searchQuery = query,
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null,
                    isSearchExpanded = true,
                )
            }
            return
        }
        _uiState.update { state ->
            val nextDockState =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(
                searchQuery = query,
                isSearchExpanded = true,
                isSearchShrunk = false,
                isSearching = true,
                searchError = null,
                dockSheetState = nextDockState,
            )
        }
        searchJob =
            viewModelScope.launch {
                delay(160L)
                when (val res = storageRepository.searchFiles(query)) {
                    is GavetaResult.Success -> {
                        _uiState.update {
                            it.copy(
                                searchResults = res.data,
                                isSearching = false,
                                searchError = null,
                            )
                        }
                    }
                    is GavetaResult.Failure -> {
                        _uiState.update {
                            it.copy(
                                searchResults = emptyList(),
                                isSearching = false,
                                searchError = res.error.toPortugueseMessage(),
                            )
                        }
                    }
                }
            }
    }

    fun submitSearch() {
        val trimmed = _uiState.value.searchQuery.trim()
        if (trimmed.isNotEmpty()) {
            recordRecentSearch(trimmed)
        }
    }

    fun selectRecentSearch(query: String) {
        recordRecentSearch(query)
        onSearchQueryChange(query)
    }

    fun clearRecentSearches() {
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    fun onSearchResultClicked(item: FileItem) {
        val trimmed = _uiState.value.searchQuery.trim()
        if (trimmed.isNotEmpty()) {
            recordRecentSearch(trimmed)
        }
        if (item.type == FileItemType.DIRECTORY) {
            val source = _uiState.value.sources.find { it.sourceId == item.sourceId } ?: return
            searchJob?.cancel()
            _uiState.update {
                it.copy(
                    currentTab = GavetaTab.FILES,
                    activeCategory = null,
                    activeSuggestion = null,
                    activeSource = source,
                    breadcrumbs = listOf(BreadcrumbEntry(null, source.label), BreadcrumbEntry(item.fileId.value, item.name)),
                    selectedFileIds = emptySet(),
                    isSearchExpanded = false,
                    searchQuery = "",
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null,
                )
            }
            loadDirectory(source.sourceId, item.fileId)
        } else {
            openTextPreviewIfReadable(item)
        }
    }

    private fun recordRecentSearch(query: String) {
        _uiState.update { state ->
            val updated =
                (listOf(query) + state.recentSearches.filterNot { it.equals(query, ignoreCase = true) })
                    .take(6)
            state.copy(recentSearches = updated)
        }
    }

    fun clearSearch() {
        closeSearch()
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val snapshot = storageRepository.getHomeInsights(5)
            val currentSource = _uiState.value.activeSource
            val updatedActive = snapshot.sources.find { it.sourceId == currentSource?.sourceId } ?: snapshot.sources.firstOrNull()
            _uiState.update {
                it.copy(
                    sources = snapshot.sources,
                    categoryCounts = snapshot.categoryCounts,
                    homeSuggestions = snapshot.homeSuggestions,
                    recentFiles = snapshot.recentFiles,
                    emptyFolderCount = snapshot.emptyFolderCount,
                    homeCharts = snapshot.charts,
                    activeSource = updatedActive,
                    breadcrumbs =
                        if (updatedActive != null && it.breadcrumbs.isEmpty()) {
                            listOf(BreadcrumbEntry(null, updatedActive.label))
                        } else {
                            it.breadcrumbs
                        },
                )
            }
            if (updatedActive != null && _uiState.value.activeCategory == null && _uiState.value.activeSuggestion == null) {
                loadDirectory(updatedActive.sourceId, _uiState.value.breadcrumbs.lastOrNull()?.fileId?.let(::FileId))
            }
            refreshOverview()
        }
    }

    private fun refreshHome() {
        viewModelScope.launch {
            val snapshot = storageRepository.getHomeInsights(5)
            _uiState.update {
                it.copy(
                    sources = snapshot.sources,
                    categoryCounts = snapshot.categoryCounts,
                    homeSuggestions = snapshot.homeSuggestions,
                    recentFiles = snapshot.recentFiles,
                    emptyFolderCount = snapshot.emptyFolderCount,
                    homeCharts = snapshot.charts,
                )
            }
        }
    }

    fun openLastOpenedFile() {
        val last = _uiState.value.lastOpenedFile ?: return
        openTextPreviewIfReadable(last.item)
    }

    fun openRecentFile(indexed: IndexedFileItem) {
        recordLastOpened(indexed.item, indexed.sourceLabel)
        openTextPreviewIfReadable(indexed.item)
    }

    private fun recordLastOpened(
        item: FileItem,
        sourceLabel: String? = null,
    ) {
        val label =
            sourceLabel
                ?: _uiState.value.sources.find { it.sourceId == item.sourceId }?.label
                ?: "Espaço do app"
        _uiState.update {
            it.copy(lastOpenedFile = LastOpenedFile(item = item, sourceLabel = label, openedAt = Instant.now()))
        }
    }

    fun refreshOverview() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOverview = true) }
            val overview = storageRepository.getStorageOverview()
            _uiState.update { it.copy(overview = overview, isLoadingOverview = false) }
        }
    }

    fun openSource(source: StorageSource) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                currentTab = GavetaTab.FILES,
                activeCategory = null,
                activeSuggestion = null,
                activeSource = source,
                breadcrumbs = listOf(BreadcrumbEntry(null, source.label)),
                selectedFileIds = emptySet(),
                browserError = null,
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                searchError = null,
                dockSheetState =
                    if (it.dockSheetState == DockSheetState.OPEN) {
                        DockSheetState.CLOSING
                    } else {
                        it.dockSheetState
                    },
            )
        }
        loadDirectory(source.sourceId, null)
    }

    fun openSuggestion(suggestion: HomeSuggestion) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                currentTab = GavetaTab.FILES,
                activeCategory = null,
                activeSuggestion = suggestion,
                categoryItems = suggestion.items,
                selectedFileIds = emptySet(),
                isLoadingFiles = false,
                browserError = null,
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                searchError = null,
                dockSheetState =
                    if (it.dockSheetState == DockSheetState.OPEN) {
                        DockSheetState.CLOSING
                    } else {
                        it.dockSheetState
                    },
            )
        }
    }

    fun openCategory(category: FileCategory) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                currentTab = GavetaTab.FILES,
                activeCategory = category,
                activeSuggestion = null,
                selectedFileIds = emptySet(),
                isLoadingFiles = true,
                browserError = null,
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                searchError = null,
                dockSheetState =
                    if (it.dockSheetState == DockSheetState.OPEN) {
                        DockSheetState.CLOSING
                    } else {
                        it.dockSheetState
                    },
            )
        }
        viewModelScope.launch {
            when (val res = storageRepository.listAllByCategory(category)) {
                is GavetaResult.Success -> {
                    _uiState.update {
                        it.copy(
                            categoryItems = res.data,
                            isLoadingFiles = false,
                        )
                    }
                }
                is GavetaResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            categoryItems = emptyList(),
                            isLoadingFiles = false,
                            browserError = res.error.toPortugueseMessage(),
                        )
                    }
                }
            }
        }
    }

    fun onItemClicked(item: FileItem) {
        val state = _uiState.value
        if (state.selectedFileIds.isNotEmpty()) {
            toggleSelection(item)
            return
        }
        if (item.type == FileItemType.DIRECTORY) {
            val source = state.sources.find { it.sourceId == item.sourceId } ?: return
            _uiState.update {
                it.copy(
                    activeCategory = null,
                    activeSource = source,
                    breadcrumbs = it.breadcrumbs + BreadcrumbEntry(item.fileId.value, item.name),
                    selectedFileIds = emptySet(),
                )
            }
            loadDirectory(source.sourceId, item.fileId)
        } else {
            openTextPreviewIfReadable(item)
        }
    }

    fun toggleSelection(item: FileItem) {
        val key = "${item.sourceId.value}|${item.fileId.value}"
        _uiState.update { state ->
            val next =
                if (key in state.selectedFileIds) {
                    state.selectedFileIds - key
                } else {
                    state.selectedFileIds + key
                }
            state.copy(selectedFileIds = next)
        }
    }

    fun selectAllVisible() {
        _uiState.update { state ->
            val visible =
                when {
                    state.searchQuery.isNotBlank() -> state.searchResults.map { it.item }
                    state.activeSuggestion != null || state.activeCategory != null -> state.categoryItems.map { it.item }
                    else -> state.items
                }
            state.copy(selectedFileIds = visible.map { "${it.sourceId.value}|${it.fileId.value}" }.toSet())
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedFileIds = emptySet()) }
    }

    fun selectedItems(): List<FileItem> {
        val state = _uiState.value
        val sourceList =
            when {
                state.searchQuery.isNotBlank() -> state.searchResults.map { it.item }
                state.activeSuggestion != null || state.activeCategory != null -> state.categoryItems.map { it.item }
                else -> state.items
            }
        return sourceList.filter { "${it.sourceId.value}|${it.fileId.value}" in state.selectedFileIds }
    }

    fun navigateToBreadcrumb(index: Int) {
        val state = _uiState.value
        val source = state.activeSource ?: return
        if (index !in state.breadcrumbs.indices) return
        val newTrail = state.breadcrumbs.take(index + 1)
        _uiState.update {
            it.copy(
                activeCategory = null,
                activeSuggestion = null,
                breadcrumbs = newTrail,
                selectedFileIds = emptySet(),
            )
        }
        loadDirectory(source.sourceId, newTrail.last().fileId?.let(::FileId))
    }

    fun returnToFilesRoot() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                activeCategory = null,
                activeSuggestion = null,
                selectedFileIds = emptySet(),
                browserError = null,
            )
        }
        val active = _uiState.value.activeSource ?: _uiState.value.sources.firstOrNull()
        if (active != null && _uiState.value.items.isEmpty()) {
            loadDirectory(active.sourceId, _uiState.value.breadcrumbs.lastOrNull()?.fileId?.let(::FileId))
        }
    }

    fun navigateBackInBrowser(): Boolean {
        val state = _uiState.value
        if (state.dockSheetState == DockSheetState.OPEN) {
            requestCloseDockSheet()
            return true
        }
        if (state.dockSheetState == DockSheetState.OPENING || state.dockSheetState == DockSheetState.CLOSING) {
            return true
        }
        if (state.selectedFileIds.isNotEmpty()) {
            clearSelection()
            return true
        }
        if (state.isSearchExpanded || state.searchQuery.isNotBlank()) {
            closeSearch()
            return true
        }
        if (state.activeSuggestion != null) {
            _uiState.update { it.copy(activeSuggestion = null, currentTab = GavetaTab.HOME) }
            return true
        }
        if (state.activeCategory != null) {
            _uiState.update { it.copy(activeCategory = null, currentTab = GavetaTab.HOME) }
            return true
        }
        if (state.breadcrumbs.size > 1) {
            navigateToBreadcrumb(state.breadcrumbs.lastIndex - 1)
            return true
        }
        if (state.currentTab != GavetaTab.HOME) {
            selectTab(GavetaTab.HOME)
            return true
        }
        return false
    }

    fun refreshCurrentView() {
        val state = _uiState.value
        if (state.searchQuery.isNotBlank()) {
            onSearchQueryChange(state.searchQuery)
        } else if (state.activeSuggestion != null) {
            viewModelScope.launch {
                val updated = storageRepository.getHomeSuggestions()
                val match = updated.find { it.kind == state.activeSuggestion.kind }
                _uiState.update {
                    it.copy(
                        homeSuggestions = updated,
                        activeSuggestion = match,
                        categoryItems = match?.items.orEmpty(),
                    )
                }
            }
        } else if (state.activeCategory != null) {
            openCategory(state.activeCategory)
        } else {
            val source = state.activeSource ?: return
            loadDirectory(source.sourceId, state.breadcrumbs.lastOrNull()?.fileId?.let(::FileId))
        }
        refreshHome()
    }

    private fun loadDirectory(
        sourceId: SourceId,
        parentId: FileId?,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFiles = true, browserError = null) }
            when (val res = storageRepository.listChildren(sourceId, parentId)) {
                is GavetaResult.Success -> {
                    _uiState.update {
                        it.copy(
                            items = res.data,
                            isLoadingFiles = false,
                        )
                    }
                    val folderIds =
                        res.data
                            .filter { it.type == FileItemType.DIRECTORY }
                            .map { it.fileId }
                    if (folderIds.isNotEmpty()) {
                        val counts = storageRepository.countDirectChildren(sourceId, folderIds)
                        _uiState.update { state ->
                            if (state.activeSource?.sourceId == sourceId) {
                                state.copy(folderChildCounts = counts)
                            } else {
                                state
                            }
                        }
                    } else {
                        _uiState.update { it.copy(folderChildCounts = emptyMap()) }
                    }
                }
                is GavetaResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            items = emptyList(),
                            folderChildCounts = emptyMap(),
                            isLoadingFiles = false,
                            browserError = res.error.toPortugueseMessage(),
                        )
                    }
                }
            }
        }
    }

    fun requestToggleDockSheet() {
        _uiState.update { state ->
            when (state.dockSheetState) {
                DockSheetState.CLOSED ->
                    state.copy(
                        dockSheetState = DockSheetState.OPENING,
                        isSearchExpanded = false,
                        isSearchShrunk = false,
                    )
                DockSheetState.OPEN -> state.copy(dockSheetState = DockSheetState.CLOSING)
                // Ignore rapid taps while mid-transition
                DockSheetState.OPENING, DockSheetState.CLOSING -> state
            }
        }
    }

    fun onDockSheetOpened() {
        _uiState.update { state ->
            if (state.dockSheetState == DockSheetState.OPENING) {
                state.copy(dockSheetState = DockSheetState.OPEN)
            } else {
                state
            }
        }
    }

    fun requestCloseDockSheet() {
        _uiState.update { state ->
            if (state.dockSheetState == DockSheetState.OPEN) {
                state.copy(dockSheetState = DockSheetState.CLOSING)
            } else {
                state
            }
        }
    }

    fun onDockSheetClosed() {
        _uiState.update { state ->
            if (state.dockSheetState == DockSheetState.CLOSING) {
                state.copy(dockSheetState = DockSheetState.CLOSED)
            } else {
                state
            }
        }
    }

    fun openNewFolderDialog() =
        _uiState.update { state ->
            val nextDock =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(dockSheetState = nextDock, showNewFolderDialog = true)
        }

    fun dismissNewFolderDialog() = _uiState.update { it.copy(showNewFolderDialog = false) }

    fun openNewNoteDialog() =
        _uiState.update { state ->
            val nextDock =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(dockSheetState = nextDock, showNewNoteDialog = true)
        }

    fun dismissNewNoteDialog() = _uiState.update { it.copy(showNewNoteDialog = false) }

    fun requestRename(item: FileItem) = _uiState.update { it.copy(renameTarget = item) }

    fun dismissRename() = _uiState.update { it.copy(renameTarget = null) }

    fun requestDelete(items: List<FileItem>) {
        if (items.isNotEmpty()) {
            _uiState.update { it.copy(deleteConfirmTargets = items) }
        }
    }

    fun dismissDelete() = _uiState.update { it.copy(deleteConfirmTargets = emptyList()) }

    fun requestTransfer(
        mode: TransferMode,
        items: List<FileItem>,
    ) {
        if (items.isNotEmpty()) {
            _uiState.update { it.copy(transferDialog = PendingOperationDialog(mode, items)) }
        }
    }

    fun dismissTransfer() = _uiState.update { it.copy(transferDialog = null) }

    fun dismissTextPreview() = _uiState.update { it.copy(textPreview = null) }

    fun createFolder(name: String) {
        val state = _uiState.value
        val source = state.activeSource ?: state.sources.firstOrNull() ?: return
        val parentId = if (state.activeCategory == null) state.breadcrumbs.lastOrNull()?.fileId?.let(::FileId) else null
        viewModelScope.launch {
            _uiState.update { it.copy(showNewFolderDialog = false, isBusy = true) }
            when (val res = storageRepository.createFolder(source.sourceId, parentId, name)) {
                is GavetaResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            snackbarMessage = "Pasta criada.",
                            currentTab = GavetaTab.FILES,
                            activeCategory = null,
                            activeSource = source,
                        )
                    }
                    refreshCurrentView()
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun createTextNote(
        name: String,
        content: String,
    ) {
        val state = _uiState.value
        val source = state.activeSource ?: state.sources.firstOrNull() ?: return
        val parentId = if (state.activeCategory == null) state.breadcrumbs.lastOrNull()?.fileId?.let(::FileId) else null
        viewModelScope.launch {
            _uiState.update { it.copy(showNewNoteDialog = false, isBusy = true) }
            when (val res = storageRepository.createTextFile(source.sourceId, parentId, name, content)) {
                is GavetaResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            snackbarMessage = "Arquivo criado.",
                            currentTab = GavetaTab.FILES,
                            activeCategory = null,
                            activeSource = source,
                        )
                    }
                    refreshCurrentView()
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun onSafTreePicked(treeUriString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (val res = storageRepository.registerSafTree(treeUriString)) {
                is GavetaResult.Success -> {
                    refreshAll()
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = "Pasta SAF conectada.") }
                    openSource(res.data)
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun disconnectSafTree(sourceId: SourceId) {
        viewModelScope.launch {
            when (val res = storageRepository.removeSafTree(sourceId)) {
                is GavetaResult.Success -> {
                    _uiState.update { it.copy(snackbarMessage = "Pasta desconectada.") }
                    refreshAll()
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun importDocuments(uriStrings: List<String>) {
        if (uriStrings.isEmpty()) return
        val state = _uiState.value
        val source = state.activeSource ?: state.sources.firstOrNull() ?: return
        val parentId = if (state.activeCategory == null) state.breadcrumbs.lastOrNull()?.fileId?.let(::FileId) else null
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            var imported = 0
            var lastError: String? = null
            for (uri in uriStrings) {
                when (val res = storageRepository.importDocument(source.sourceId, parentId, uri)) {
                    is GavetaResult.Success -> imported++
                    is GavetaResult.Failure -> lastError = res.error.toPortugueseMessage()
                }
            }
            val msg =
                when {
                    imported == uriStrings.size -> "Importação verificada ($imported item(ns))."
                    imported > 0 -> "$imported importado(s); falha nos demais: ${lastError.orEmpty()}"
                    else -> lastError ?: "Não foi possível importar."
                }
            _uiState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = msg,
                    currentTab = GavetaTab.FILES,
                    activeCategory = null,
                    activeSource = source,
                )
            }
            refreshCurrentView()
        }
    }

    fun confirmRename(newName: String) {
        val target = _uiState.value.renameTarget ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(renameTarget = null, isBusy = true) }
            when (val res = storageRepository.renameItem(target, newName)) {
                is GavetaResult.Success -> {
                    _uiState.update {
                        it.copy(isBusy = false, selectedFileIds = emptySet(), snackbarMessage = "Item renomeado.")
                    }
                    refreshCurrentView()
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun confirmDelete() {
        val targets = _uiState.value.deleteConfirmTargets
        if (targets.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleteConfirmTargets = emptyList(), isBusy = true) }
            when (val res = storageRepository.deleteItems(targets)) {
                is GavetaResult.Success -> {
                    val deletedKeys = targets.map { "${it.sourceId.value}|${it.fileId.value}" }.toSet()
                    _uiState.update { state ->
                        val keepLast =
                            state.lastOpenedFile?.takeUnless {
                                "${it.item.sourceId.value}|${it.item.fileId.value}" in deletedKeys
                            }
                        state.copy(
                            isBusy = false,
                            selectedFileIds = emptySet(),
                            lastOpenedFile = keepLast,
                            snackbarMessage = "${res.data} item(ns) excluído(s).",
                        )
                    }
                    refreshCurrentView()
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = res.error.toPortugueseMessage()) }
                    refreshCurrentView()
                }
            }
        }
    }

    fun confirmTransfer(targetSource: StorageSource) {
        val dialog = _uiState.value.transferDialog ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(transferDialog = null, isBusy = true) }
            var ok = 0
            var errorText: String? = null
            for (item in dialog.items) {
                val res =
                    when (dialog.mode) {
                        TransferMode.COPY -> storageRepository.copyItem(item, targetSource.sourceId, null)
                        TransferMode.MOVE -> storageRepository.moveItemVerified(item, targetSource.sourceId, null)
                    }
                when (res) {
                    is GavetaResult.Success -> ok++
                    is GavetaResult.Failure -> errorText = res.error.toPortugueseMessage()
                }
            }
            val msg =
                when {
                    ok == dialog.items.size && dialog.mode == TransferMode.MOVE ->
                        "Movido e verificado por SHA-256 ($ok item(ns))."
                    ok == dialog.items.size ->
                        "Copiado e verificado ($ok item(ns))."
                    ok > 0 ->
                        "$ok concluído(s); falha nos demais: ${errorText.orEmpty()}"
                    else ->
                        errorText ?: "Operação falhou."
                }
            _uiState.update { it.copy(isBusy = false, selectedFileIds = emptySet(), snackbarMessage = msg) }
            refreshCurrentView()
        }
    }

    private fun openTextPreviewIfReadable(item: FileItem) {
        recordLastOpened(item)
        val mime = item.mimeType.orEmpty()
        val ext = item.name.substringAfterLast('.', "").lowercase()
        val isText = mime.startsWith("text/") || mime == "application/json" || ext in setOf("txt", "md", "json", "log", "csv", "xml")
        if (!isText) {
            _uiState.update { it.copy(snackbarMessage = "Pré-visualização disponível apenas para arquivos de texto.") }
            return
        }
        viewModelScope.launch {
            when (val res = storageRepository.readTextPreview(item)) {
                is GavetaResult.Success -> {
                    _uiState.update { it.copy(textPreview = TextPreviewState(item.name, res.data)) }
                }
                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(snackbarMessage = res.error.toPortugueseMessage()) }
                }
            }
        }
    }

    fun setIncludePrereleases(include: Boolean) {
        _uiState.update { it.copy(includePrereleases = include) }
    }

    fun checkUpdates() {
        val includePre = _uiState.value.includePrereleases
        viewModelScope.launch {
            _uiState.update { it.copy(releaseState = ReleaseUiState.Loading) }
            val nextState =
                when (val res = releaseRepository.fetchReleases(includePre)) {
                    is ReleaseCheckResult.Found -> ReleaseUiState.Loaded(res.releases)
                    ReleaseCheckResult.Empty ->
                        ReleaseUiState.Info("Nenhuma release publicada para o filtro selecionado.")
                    ReleaseCheckResult.NotModified ->
                        ReleaseUiState.Info("Sem novas releases desde a última consulta (HTTP 304).")
                    ReleaseCheckResult.RateLimited ->
                        ReleaseUiState.Error("Limite da API do GitHub atingido. Tente novamente mais tarde.")
                    is ReleaseCheckResult.Failure -> ReleaseUiState.Error(res.reason)
                }
            _uiState.update { it.copy(releaseState = nextState) }
        }
    }

    class Factory(
        private val storageRepository: StorageRepository,
        private val releaseRepository: ReleaseRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GavetaViewModel(storageRepository, releaseRepository) as T
    }
}
