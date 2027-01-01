// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hellojuicystudio.gaveta.core.model.FileId
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.core.model.Release
import com.hellojuicystudio.gaveta.core.model.SourceId
import com.hellojuicystudio.gaveta.data.AiAgentPreferenceStore
import com.hellojuicystudio.gaveta.data.AiAgentRepository
import com.hellojuicystudio.gaveta.data.AiChatMessage
import com.hellojuicystudio.gaveta.data.AiProposedAction
import com.hellojuicystudio.gaveta.data.AiWorkspaceSnapshot
import com.hellojuicystudio.gaveta.data.ApiKeyProvider
import com.hellojuicystudio.gaveta.data.ApiKeyStore
import com.hellojuicystudio.gaveta.data.ApiKeyStoreResult
import com.hellojuicystudio.gaveta.data.ApiKeySummary
import com.hellojuicystudio.gaveta.data.AppNotification
import com.hellojuicystudio.gaveta.data.BlurCompatibilityManager
import com.hellojuicystudio.gaveta.data.BlurSettingsState
import com.hellojuicystudio.gaveta.data.BreadcrumbEntry
import com.hellojuicystudio.gaveta.data.CategoryCount
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.FilePreviewLoader
import com.hellojuicystudio.gaveta.data.GavetaResult
import com.hellojuicystudio.gaveta.data.HomeChartInsights
import com.hellojuicystudio.gaveta.data.HomeSuggestion
import com.hellojuicystudio.gaveta.data.ImportNotificationEvent
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.data.LastOpenedFile
import com.hellojuicystudio.gaveta.data.NoteDraft
import com.hellojuicystudio.gaveta.data.NoteDraftStore
import com.hellojuicystudio.gaveta.data.NoteSummary
import com.hellojuicystudio.gaveta.data.NotesSortOption
import com.hellojuicystudio.gaveta.data.NotificationAction
import com.hellojuicystudio.gaveta.data.ReleaseCheckResult
import com.hellojuicystudio.gaveta.data.ReleaseRepository
import com.hellojuicystudio.gaveta.data.ShareableFile
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.data.StorageRepository
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.data.ThemePreferenceStore
import com.hellojuicystudio.gaveta.data.buildAppNotifications
import com.hellojuicystudio.gaveta.data.buildNoteSummary
import com.hellojuicystudio.gaveta.data.toPortugueseMessage
import com.hellojuicystudio.gaveta.ui.components.NoteFileType
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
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
    AI_CHAT,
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

    data class Info(
        val message: String,
    ) : ReleaseUiState

    data class Error(
        val message: String,
    ) : ReleaseUiState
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
    val themeMode: ThemeMode = ThemeMode.DARK,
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
    val recentSearches: List<String> = emptyList(),
    val searchError: String? = null,
    val items: List<FileItem> = emptyList(),
    val folderChildCounts: Map<String, Int> = emptyMap(),
    val folderPreviewItems: Map<String, List<FileItem>> = emptyMap(),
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
    val viewerItem: FileItem? = null,
    val snackbarMessage: String? = null,
    val isBusy: Boolean = false,
    val isNotificationsSheetOpen: Boolean = false,
    val notifications: List<AppNotification> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val lastScanAt: Instant? = null,
    val importEvents: List<ImportNotificationEvent> = emptyList(),
    val lastUpdateCheckedAt: Instant? = null,
    val readNotificationIds: Set<String> = emptySet(),
    val dismissedNotificationIds: Set<String> = emptySet(),
    val originDetailsSource: StorageSource? = null,
    val isRefreshing: Boolean = false,
    val refreshSucceededEvent: Int = 0,
    val refreshFailedEvent: Int = 0,
    val blurState: BlurSettingsState = BlurSettingsState(),
    val noteDraft: NoteDraft? = null,
    val notes: List<NoteSummary> = emptyList(),
    val noteCollections: List<NoteCollectionFolder> = emptyList(),
    val isLoadingNotes: Boolean = false,
    val notesSortOption: NotesSortOption = NotesSortOption.RECENT,
    val editingNote: NoteSummary? = null,
    val initialNewNoteType: NoteFileType? = null,
    val aiAgentEnabled: Boolean = false,
    val isAiPlaceholderMode: Boolean = true,
    val aiMessages: List<AiChatMessage> = emptyList(),
    val isAiResponding: Boolean = false,
    val aiSessions: List<AiChatSession> = emptyList(),
    val activeAiSessionId: String? = null,
    val isAiSidebarOpen: Boolean = false,
    val apiKeys: List<ApiKeySummary> = ApiKeyProvider.entries.map { ApiKeySummary(provider = it) },
    val isApiKeysScreenOpen: Boolean = false,
    val apiKeyError: String? = null,
)

data class AiChatSession(
    val id: String,
    val title: String,
    val messages: List<AiChatMessage>,
    val updatedAt: Instant = Instant.now(),
)

data class NoteCollectionFolder(
    val folder: FileItem,
    val childCount: Int,
)

class GavetaViewModel(
    private val storageRepository: StorageRepository,
    private val releaseRepository: ReleaseRepository,
    val previewLoader: FilePreviewLoader,
    private val blurManager: BlurCompatibilityManager,
    private val draftStore: NoteDraftStore,
    private val themeStore: ThemePreferenceStore,
    private val aiPreferenceStore: AiAgentPreferenceStore,
    private val aiAgentRepository: AiAgentRepository,
    private val apiKeyStore: ApiKeyStore,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            GavetaUiState(
                themeMode = themeStore.loadThemeMode(),
                blurState = blurManager.loadInitialState(),
                noteDraft = draftStore.loadDraft(),
                aiAgentEnabled = aiPreferenceStore.loadEnabled(),
                isAiPlaceholderMode = aiAgentRepository.isPlaceholderMode,
            ),
        )
    val uiState: StateFlow<GavetaUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null
    private var refreshJob: Job? = null

    init {
        refreshAll()
    }

    fun setBlurEnabled(enabled: Boolean) {
        val next = blurManager.setUserEnabled(enabled)
        _uiState.update { it.copy(blurState = next) }
    }

    fun setBlurIntensity(intensity: Float) {
        val next = blurManager.setIntensity(intensity)
        _uiState.update { it.copy(blurState = next) }
    }

    fun setDockBlurEnabled(enabled: Boolean) {
        val next = blurManager.setDockBlurEnabled(enabled)
        _uiState.update { it.copy(blurState = next) }
    }

    fun onLowMemoryTrim() {
        val next = blurManager.onLowMemoryTrim()
        _uiState.update { it.copy(blurState = next) }
    }

    fun saveNoteDraft(
        fileName: String,
        title: String,
        body: String,
    ) {
        draftStore.saveDraft(fileName, title, body)
        _uiState.update { it.copy(noteDraft = draftStore.loadDraft()) }
    }

    fun clearNoteDraft() {
        draftStore.clearDraft()
        _uiState.update { it.copy(noteDraft = null) }
    }

    fun openApiKeysScreen() {
        _uiState.update { it.copy(isApiKeysScreenOpen = true, apiKeyError = null) }
        refreshApiKeys()
    }

    fun closeApiKeysScreen() {
        _uiState.update { it.copy(isApiKeysScreenOpen = false, apiKeyError = null) }
    }

    fun clearApiKeyError() {
        _uiState.update { it.copy(apiKeyError = null) }
    }

    fun refreshApiKeys() {
        viewModelScope.launch {
            when (val res = apiKeyStore.loadSummaries()) {
                is ApiKeyStoreResult.Success -> {
                    _uiState.update { it.copy(apiKeys = res.data, apiKeyError = null) }
                }

                is ApiKeyStoreResult.Error -> {
                    _uiState.update { it.copy(apiKeyError = res.message) }
                }
            }
        }
    }

    fun saveApiKey(
        provider: ApiKeyProvider,
        rawKey: String,
        customName: String,
    ) {
        viewModelScope.launch {
            when (val res = apiKeyStore.saveKey(provider, rawKey, customName)) {
                is ApiKeyStoreResult.Success -> {
                    _uiState.update {
                        it.copy(
                            apiKeys = res.data,
                            apiKeyError = null,
                            snackbarMessage = "Chave salva de forma protegida.",
                        )
                    }
                }

                is ApiKeyStoreResult.Error -> {
                    _uiState.update { it.copy(apiKeyError = res.message) }
                }
            }
        }
    }

    fun deleteApiKey(provider: ApiKeyProvider) {
        viewModelScope.launch {
            when (val res = apiKeyStore.deleteKey(provider)) {
                is ApiKeyStoreResult.Success -> {
                    _uiState.update {
                        it.copy(
                            apiKeys = res.data,
                            apiKeyError = null,
                            snackbarMessage = "Chave removida deste aparelho.",
                        )
                    }
                }

                is ApiKeyStoreResult.Error -> {
                    _uiState.update { it.copy(apiKeyError = res.message) }
                }
            }
        }
    }

    fun toggleAiAgent(enabled: Boolean) {
        aiPreferenceStore.saveEnabled(enabled)
        _uiState.update { state ->
            state.copy(
                aiAgentEnabled = enabled,
                isAiSidebarOpen = if (!enabled) false else state.isAiSidebarOpen,
                currentTab = if (!enabled && state.currentTab == GavetaTab.AI_CHAT) GavetaTab.HOME else state.currentTab,
            )
        }
    }

    fun openAiSidebar() {
        if (!_uiState.value.aiAgentEnabled) return
        _uiState.update { it.copy(isAiSidebarOpen = true) }
    }

    fun closeAiSidebar() {
        _uiState.update { it.copy(isAiSidebarOpen = false) }
    }

    fun startNewAiChat() {
        _uiState.update {
            it.copy(
                activeAiSessionId = null,
                aiMessages = emptyList(),
                isAiSidebarOpen = false,
            )
        }
    }

    fun selectAiSession(sessionId: String) {
        _uiState.update { state ->
            val session = state.aiSessions.find { it.id == sessionId } ?: return@update state
            state.copy(
                activeAiSessionId = session.id,
                aiMessages = session.messages,
                isAiSidebarOpen = false,
            )
        }
    }

    fun sendAiMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _uiState.value.isAiResponding) return
        val userMsg = AiChatMessage(isUser = true, text = trimmed)
        val now = Instant.now()
        val sessionId =
            _uiState.value.activeAiSessionId ?: java.util.UUID
                .randomUUID()
                .toString()
        _uiState.update { state ->
            val updatedMessages = state.aiMessages + userMsg
            val existingSession = state.aiSessions.find { it.id == sessionId }
            val sessionTitle =
                existingSession?.title
                    ?: buildAiSessionTitle(trimmed)
            val updatedSession =
                AiChatSession(
                    id = sessionId,
                    title = sessionTitle,
                    messages = updatedMessages,
                    updatedAt = now,
                )
            val nextSessions =
                (listOf(updatedSession) + state.aiSessions.filterNot { it.id == sessionId })
                    .sortedByDescending { it.updatedAt }
            state.copy(
                activeAiSessionId = sessionId,
                aiMessages = updatedMessages,
                aiSessions = nextSessions,
                isAiResponding = true,
            )
        }
        viewModelScope.launch {
            val state = _uiState.value
            val snapshot =
                AiWorkspaceSnapshot(
                    categoryCounts = state.categoryCounts,
                    recentFiles = state.recentFiles,
                    suggestions = state.homeSuggestions,
                    emptyFolderCount = state.emptyFolderCount,
                )
            val reply = aiAgentRepository.respond(trimmed, snapshot)
            val replyAt = Instant.now()
            _uiState.update { current ->
                val targetSession = current.aiSessions.find { it.id == sessionId }
                val updatedSessionMessages =
                    if (targetSession != null) targetSession.messages + reply else current.aiMessages + reply
                val updatedSession =
                    AiChatSession(
                        id = sessionId,
                        title = targetSession?.title ?: buildAiSessionTitle(trimmed),
                        messages = updatedSessionMessages,
                        updatedAt = replyAt,
                    )
                val nextSessions =
                    (listOf(updatedSession) + current.aiSessions.filterNot { it.id == sessionId })
                        .sortedByDescending { it.updatedAt }
                current.copy(
                    aiMessages =
                        if (current.activeAiSessionId == sessionId) {
                            updatedSessionMessages
                        } else {
                            current.aiMessages
                        },
                    aiSessions = nextSessions,
                    isAiResponding = false,
                )
            }
        }
    }

    private fun buildAiSessionTitle(prompt: String): String {
        val singleLine = prompt.replace(Regex("\\s+"), " ").trim()
        return if (singleLine.length <= 44) singleLine else singleLine.take(43).trimEnd() + "…"
    }

    fun applyAiAction(action: AiProposedAction) {
        when (action) {
            is AiProposedAction.OpenCategory -> {
                openCategory(action.category)
            }

            is AiProposedAction.CreateFolder -> {
                createFolder(action.folderName)
            }

            is AiProposedAction.OpenSuggestion -> {
                val match = _uiState.value.homeSuggestions.find { it.kind == action.kind }
                if (match != null) {
                    openSuggestion(match)
                } else {
                    selectTab(GavetaTab.FILES)
                }
            }
        }
    }

    fun selectTab(tab: GavetaTab) {
        if (tab == GavetaTab.AI_CHAT && !_uiState.value.aiAgentEnabled) return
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
                isAiSidebarOpen = if (tab != GavetaTab.AI_CHAT) false else state.isAiSidebarOpen,
            )
        }
        when (tab) {
            GavetaTab.HOME -> {
                refreshHome()
            }

            GavetaTab.FILES -> {
                refreshHome()
                if (_uiState.value.overview == null) refreshOverview()
                if (_uiState.value.activeCategory == null && _uiState.value.activeSource == null) {
                    val first = _uiState.value.sources.firstOrNull()
                    if (first != null) openSource(first)
                }
            }

            GavetaTab.AI_CHAT -> {
                refreshHome()
            }

            GavetaTab.SETTINGS -> {
                Unit
            }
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
            openFileViewer(item)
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
        themeStore.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun openFileViewer(item: FileItem) {
        recordLastOpened(item)
        _uiState.update { it.copy(viewerItem = item, isSearchExpanded = false) }
    }

    fun closeFileViewer() {
        _uiState.update { it.copy(viewerItem = null) }
    }

    fun editFileFromViewer(item: FileItem) {
        val source = _uiState.value.sources.find { it.sourceId == item.sourceId }
        val sourceLabel = source?.label ?: "Espaço do app"
        val capabilities =
            source?.capabilities
                ?: com.hellojuicystudio.gaveta.data.SourceCapabilities(
                    canCreateFolder = true,
                    canCreateFile = true,
                    canRename = true,
                    canCopy = true,
                    canMove = true,
                    canDelete = true,
                    canImport = true,
                )
        viewModelScope.launch {
            val raw =
                when (val res = storageRepository.readTextPreview(item, maxChars = 65536)) {
                    is GavetaResult.Success -> res.data
                    is GavetaResult.Failure -> ""
                }
            val summary =
                buildNoteSummary(
                    IndexedFileItem(
                        item = item,
                        sourceLabel = sourceLabel,
                        capabilities = capabilities,
                    ),
                    raw,
                )
            _uiState.update {
                it.copy(
                    viewerItem = null,
                    editingNote = summary,
                    initialNewNoteType = null,
                    showNewNoteDialog = true,
                )
            }
        }
    }

    fun setNotesSortOption(option: NotesSortOption) {
        _uiState.update { it.copy(notesSortOption = option) }
    }

    fun openExistingNote(note: NoteSummary) {
        _uiState.update { state ->
            val nextDock =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(
                dockSheetState = nextDock,
                editingNote = note,
                initialNewNoteType = null,
                showNewNoteDialog = true,
            )
        }
    }

    fun refreshNotes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingNotes = true) }
            when (val res = storageRepository.listAllByCategory(FileCategory.DOCUMENTS)) {
                is GavetaResult.Success -> {
                    val noteItems =
                        res.data.filter { indexed ->
                            val lowerName = indexed.item.name.lowercase()
                            val mime =
                                indexed.item.mimeType
                                    ?.lowercase()
                                    .orEmpty()
                            lowerName.endsWith(".txt") ||
                                lowerName.endsWith(".md") ||
                                lowerName.endsWith(".html") ||
                                mime == "text/plain" ||
                                mime == "text/markdown" ||
                                mime == "text/html"
                        }
                    val summaries =
                        noteItems.map { indexed ->
                            val raw =
                                when (val preview = storageRepository.readTextPreview(indexed.item, 8192)) {
                                    is GavetaResult.Success -> preview.data
                                    is GavetaResult.Failure -> ""
                                }
                            buildNoteSummary(indexed, raw)
                        }
                    val collectionFolders = mutableListOf<NoteCollectionFolder>()
                    val sources = _uiState.value.sources
                    for (source in sources) {
                        val rootRes = storageRepository.listChildren(source.sourceId, null)
                        if (rootRes is GavetaResult.Success) {
                            val dirs = rootRes.data.filter { it.type == FileItemType.DIRECTORY }
                            for (dir in dirs) {
                                val count =
                                    when (val childRes = storageRepository.listChildren(source.sourceId, dir.fileId)) {
                                        is GavetaResult.Success -> childRes.data.size
                                        is GavetaResult.Failure -> 0
                                    }
                                collectionFolders.add(NoteCollectionFolder(folder = dir, childCount = count))
                            }
                        }
                    }
                    _uiState.update {
                        it.copy(
                            notes = summaries,
                            noteCollections = collectionFolders,
                            isLoadingNotes = false,
                        )
                    }
                }

                is GavetaResult.Failure -> {
                    _uiState.update { it.copy(isLoadingNotes = false) }
                }
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun refreshAll() {
        refreshNotes()
        viewModelScope.launch {
            val snapshot = storageRepository.getHomeInsights(5)
            val currentSource = _uiState.value.activeSource
            val updatedActive = snapshot.sources.find { it.sourceId == currentSource?.sourceId } ?: snapshot.sources.firstOrNull()
            _uiState.update {
                recomputeNotifications(
                    it.copy(
                        sources = snapshot.sources,
                        categoryCounts = snapshot.categoryCounts,
                        homeSuggestions = snapshot.homeSuggestions,
                        recentFiles = snapshot.recentFiles,
                        emptyFolderCount = snapshot.emptyFolderCount,
                        homeCharts = snapshot.charts,
                        lastScanAt = Instant.now(),
                        activeSource = updatedActive,
                        breadcrumbs =
                            if (updatedActive != null && it.breadcrumbs.isEmpty()) {
                                listOf(BreadcrumbEntry(null, updatedActive.label))
                            } else {
                                it.breadcrumbs
                            },
                    ),
                )
            }
            if (updatedActive != null && _uiState.value.activeCategory == null && _uiState.value.activeSuggestion == null) {
                loadDirectory(
                    updatedActive.sourceId,
                    _uiState.value.breadcrumbs
                        .lastOrNull()
                        ?.fileId
                        ?.let(::FileId),
                )
            }
            refreshOverview()
        }
    }

    /**
     * Triggered by pull-to-refresh gesture on Home, Arquivos, or Gráficos.
     * Refreshes origins, file counts, charts, cleanup suggestions, overview, and active folder/category.
     */
    fun pullToRefresh() {
        if (refreshJob?.isActive == true) return
        refreshNotes()
        refreshJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true) }
                try {
                    val snapshot = storageRepository.getHomeInsights(5)
                    val overview = storageRepository.getStorageOverview()
                    val current = _uiState.value
                    val updatedActive =
                        snapshot.sources.find { it.sourceId == current.activeSource?.sourceId }
                            ?: snapshot.sources.firstOrNull()

                    var refreshedItems = current.items
                    var refreshedChildCounts = current.folderChildCounts
                    var refreshedPreviewItems = current.folderPreviewItems
                    var refreshedCategoryItems = current.categoryItems
                    var refreshedSuggestion = current.activeSuggestion
                    var browserError: String? = null
                    var activeReloadFailed = false

                    if (current.currentTab == GavetaTab.FILES) {
                        when {
                            current.activeSuggestion != null -> {
                                val match = snapshot.homeSuggestions.find { it.kind == current.activeSuggestion.kind }
                                refreshedSuggestion = match
                                refreshedCategoryItems = match?.items.orEmpty()
                            }

                            current.activeCategory != null -> {
                                when (val res = storageRepository.listAllByCategory(current.activeCategory)) {
                                    is GavetaResult.Success -> {
                                        refreshedCategoryItems = res.data
                                    }

                                    is GavetaResult.Failure -> {
                                        browserError = res.error.toPortugueseMessage()
                                        activeReloadFailed = true
                                    }
                                }
                            }

                            updatedActive != null -> {
                                val parentId =
                                    current.breadcrumbs
                                        .lastOrNull()
                                        ?.fileId
                                        ?.let(::FileId)
                                when (val res = storageRepository.listChildren(updatedActive.sourceId, parentId)) {
                                    is GavetaResult.Success -> {
                                        refreshedItems = res.data
                                        val folderIds =
                                            res.data
                                                .filter { it.type == FileItemType.DIRECTORY }
                                                .map { it.fileId }
                                        refreshedChildCounts =
                                            if (folderIds.isNotEmpty()) {
                                                storageRepository
                                                    .countDirectChildren(updatedActive.sourceId, folderIds)
                                            } else {
                                                emptyMap()
                                            }
                                        refreshedPreviewItems =
                                            if (folderIds.isNotEmpty()) {
                                                storageRepository
                                                    .listFolderPreviewItems(updatedActive.sourceId, folderIds, maxPerFolder = 3)
                                            } else {
                                                emptyMap()
                                            }
                                    }

                                    is GavetaResult.Failure -> {
                                        browserError = res.error.toPortugueseMessage()
                                        activeReloadFailed = true
                                    }
                                }
                            }
                        }
                    }

                    _uiState.update { state ->
                        recomputeNotifications(
                            state.copy(
                                sources = snapshot.sources,
                                categoryCounts = snapshot.categoryCounts,
                                homeSuggestions = snapshot.homeSuggestions,
                                recentFiles = snapshot.recentFiles,
                                emptyFolderCount = snapshot.emptyFolderCount,
                                homeCharts = snapshot.charts,
                                overview = overview,
                                lastScanAt = Instant.now(),
                                activeSource = updatedActive,
                                activeSuggestion = refreshedSuggestion,
                                items = refreshedItems,
                                folderChildCounts = refreshedChildCounts,
                                folderPreviewItems = refreshedPreviewItems,
                                categoryItems = refreshedCategoryItems,
                                browserError = if (current.currentTab == GavetaTab.FILES) browserError else state.browserError,
                                isRefreshing = false,
                                isLoadingOverview = false,
                                refreshSucceededEvent =
                                    if (activeReloadFailed) state.refreshSucceededEvent else state.refreshSucceededEvent + 1,
                                refreshFailedEvent =
                                    if (activeReloadFailed) state.refreshFailedEvent + 1 else state.refreshFailedEvent,
                            ),
                        )
                    }
                } catch (ce: CancellationException) {
                    _uiState.update { it.copy(isRefreshing = false) }
                    throw ce
                } catch (_: Throwable) {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            isLoadingOverview = false,
                            refreshFailedEvent = it.refreshFailedEvent + 1,
                        )
                    }
                }
            }
    }

    private fun refreshHome() {
        viewModelScope.launch {
            val snapshot = storageRepository.getHomeInsights(5)
            _uiState.update {
                recomputeNotifications(
                    it.copy(
                        sources = snapshot.sources,
                        categoryCounts = snapshot.categoryCounts,
                        homeSuggestions = snapshot.homeSuggestions,
                        recentFiles = snapshot.recentFiles,
                        emptyFolderCount = snapshot.emptyFolderCount,
                        homeCharts = snapshot.charts,
                        lastScanAt = Instant.now(),
                    ),
                )
            }
        }
    }

    fun openLastOpenedFile() {
        val last = _uiState.value.lastOpenedFile ?: return
        openFileViewer(last.item)
    }

    fun openRecentFile(indexed: IndexedFileItem) {
        recordLastOpened(indexed.item, indexed.sourceLabel)
        openFileViewer(indexed.item)
    }

    private fun recordLastOpened(
        item: FileItem,
        sourceLabel: String? = null,
    ) {
        val label =
            sourceLabel
                ?: _uiState.value.sources
                    .find { it.sourceId == item.sourceId }
                    ?.label
                ?: "Espaço do app"
        _uiState.update {
            it.copy(lastOpenedFile = LastOpenedFile(item = item, sourceLabel = label, openedAt = Instant.now()))
        }
    }

    fun refreshOverview() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOverview = true) }
            val overview = storageRepository.getStorageOverview()
            _uiState.update {
                recomputeNotifications(it.copy(overview = overview, isLoadingOverview = false))
            }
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
            openFileViewer(item)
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

    fun resolveShareableFiles(items: List<FileItem>): List<ShareableFile> =
        items
            .filter { it.type == FileItemType.FILE }
            .mapNotNull { previewLoader.resolveShareUri(it) }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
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
            loadDirectory(
                active.sourceId,
                _uiState.value.breadcrumbs
                    .lastOrNull()
                    ?.fileId
                    ?.let(::FileId),
            )
        }
    }

    fun navigateBackInBrowser(): Boolean {
        val state = _uiState.value
        if (state.isApiKeysScreenOpen) {
            closeApiKeysScreen()
            return true
        }
        if (state.isAiSidebarOpen) {
            closeAiSidebar()
            return true
        }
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
        if (state.viewerItem != null) {
            closeFileViewer()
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
        refreshNotes()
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
            loadDirectory(
                source.sourceId,
                state.breadcrumbs
                    .lastOrNull()
                    ?.fileId
                    ?.let(::FileId),
            )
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
                        val previews = storageRepository.listFolderPreviewItems(sourceId, folderIds, maxPerFolder = 3)
                        _uiState.update { state ->
                            if (state.activeSource?.sourceId == sourceId) {
                                state.copy(
                                    folderChildCounts = counts,
                                    folderPreviewItems = previews,
                                )
                            } else {
                                state
                            }
                        }
                    } else {
                        _uiState.update { it.copy(folderChildCounts = emptyMap(), folderPreviewItems = emptyMap()) }
                    }
                }

                is GavetaResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            items = emptyList(),
                            folderChildCounts = emptyMap(),
                            folderPreviewItems = emptyMap(),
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
                DockSheetState.CLOSED -> {
                    state.copy(
                        dockSheetState = DockSheetState.OPENING,
                        isSearchExpanded = false,
                    )
                }

                DockSheetState.OPEN -> {
                    state.copy(dockSheetState = DockSheetState.CLOSING)
                }

                // Ignore rapid taps while mid-transition
                DockSheetState.OPENING, DockSheetState.CLOSING -> {
                    state
                }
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

    fun openNewNoteDialog(initialType: NoteFileType? = null) =
        _uiState.update { state ->
            val nextDock =
                if (state.dockSheetState == DockSheetState.OPEN) {
                    DockSheetState.CLOSING
                } else {
                    state.dockSheetState
                }
            state.copy(
                dockSheetState = nextDock,
                editingNote = null,
                initialNewNoteType = initialType,
                showNewNoteDialog = true,
                noteDraft = draftStore.loadDraft(),
            )
        }

    fun dismissNewNoteDialog() =
        _uiState.update {
            it.copy(
                showNewNoteDialog = false,
                editingNote = null,
                initialNewNoteType = null,
            )
        }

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

    fun createFolder(name: String) {
        val state = _uiState.value
        val source = state.activeSource ?: state.sources.firstOrNull() ?: return
        val parentId =
            if (state.activeCategory == null) {
                state.breadcrumbs
                    .lastOrNull()
                    ?.fileId
                    ?.let(::FileId)
            } else {
                null
            }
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
        overwrite: Boolean = false,
    ) {
        val state = _uiState.value
        val editing = state.editingNote
        val targetSourceId =
            editing?.indexedItem?.item?.sourceId
                ?: (state.activeSource ?: state.sources.firstOrNull())?.sourceId
                ?: return
        val parentId =
            if (editing != null) {
                editing.indexedItem.item.parentId
            } else if (state.activeCategory != null) {
                null
            } else {
                state.breadcrumbs
                    .lastOrNull()
                    ?.fileId
                    ?.let(::FileId)
            }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    showNewNoteDialog = false,
                    editingNote = null,
                    initialNewNoteType = null,
                    isBusy = true,
                )
            }
            when (
                val res =
                    storageRepository.createTextFile(
                        sourceId = targetSourceId,
                        parentId = parentId,
                        name = name,
                        content = content,
                        overwrite = overwrite,
                    )
            ) {
                is GavetaResult.Success -> {
                    if (editing == null) draftStore.clearDraft()
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            noteDraft = if (editing == null) null else it.noteDraft,
                            snackbarMessage =
                                when {
                                    editing != null -> "Arquivo salvo."
                                    overwrite -> "Arquivo substituído."
                                    else -> "Arquivo criado."
                                },
                            currentTab = GavetaTab.FILES,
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
        val parentId =
            if (state.activeCategory == null) {
                state.breadcrumbs
                    .lastOrNull()
                    ?.fileId
                    ?.let(::FileId)
            } else {
                null
            }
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
            val completedAt = Instant.now()
            val event =
                ImportNotificationEvent(
                    id = "import_${completedAt.toEpochMilli()}",
                    sourceLabel = source.label,
                    totalCount = uriStrings.size,
                    verifiedCount = imported,
                    failedCount = (uriStrings.size - imported).coerceAtLeast(0),
                    failedReason = lastError,
                    completedAt = completedAt,
                )
            val msg =
                when {
                    imported == uriStrings.size -> "Importação verificada ($imported item(ns))."
                    imported > 0 -> "$imported importado(s); falha nos demais: ${lastError.orEmpty()}"
                    else -> lastError ?: "Não foi possível importar."
                }
            _uiState.update {
                recomputeNotifications(
                    it.copy(
                        isBusy = false,
                        snackbarMessage = msg,
                        currentTab = GavetaTab.FILES,
                        activeCategory = null,
                        activeSource = source,
                        importEvents = (listOf(event) + it.importEvents).take(5),
                    ),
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
                    ok == dialog.items.size && dialog.mode == TransferMode.MOVE -> {
                        "Movido e verificado por SHA-256 ($ok item(ns))."
                    }

                    ok == dialog.items.size -> {
                        "Copiado e verificado ($ok item(ns))."
                    }

                    ok > 0 -> {
                        "$ok concluído(s); falha nos demais: ${errorText.orEmpty()}"
                    }

                    else -> {
                        errorText ?: "Operação falhou."
                    }
                }
            _uiState.update { it.copy(isBusy = false, selectedFileIds = emptySet(), snackbarMessage = msg) }
            refreshCurrentView()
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
                    is ReleaseCheckResult.Found -> {
                        ReleaseUiState.Loaded(res.releases)
                    }

                    ReleaseCheckResult.Empty -> {
                        ReleaseUiState.Info("Nenhuma release publicada para o filtro selecionado.")
                    }

                    ReleaseCheckResult.NotModified -> {
                        ReleaseUiState.Info("Sem novas releases desde a última consulta (HTTP 304).")
                    }

                    ReleaseCheckResult.RateLimited -> {
                        ReleaseUiState.Error("Limite da API do GitHub atingido. Tente novamente mais tarde.")
                    }

                    is ReleaseCheckResult.Failure -> {
                        ReleaseUiState.Error(res.reason)
                    }
                }
            _uiState.update {
                recomputeNotifications(
                    it.copy(
                        releaseState = nextState,
                        lastUpdateCheckedAt = Instant.now(),
                    ),
                )
            }
        }
    }

    fun openNotificationsSheet() {
        _uiState.update { it.copy(isNotificationsSheetOpen = true) }
    }

    fun closeNotificationsSheet() {
        _uiState.update { it.copy(isNotificationsSheetOpen = false) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            val allIds = state.readNotificationIds + state.notifications.map { it.id }
            recomputeNotifications(state.copy(readNotificationIds = allIds))
        }
    }

    fun dismissNotification(id: String) {
        _uiState.update { state ->
            recomputeNotifications(
                state.copy(
                    dismissedNotificationIds = state.dismissedNotificationIds + id,
                    readNotificationIds = state.readNotificationIds + id,
                ),
            )
        }
    }

    fun openOriginDetails(source: StorageSource) {
        _uiState.update { it.copy(originDetailsSource = source) }
        if (_uiState.value.overview == null) {
            refreshOverview()
        }
    }

    fun closeOriginDetails() {
        _uiState.update { it.copy(originDetailsSource = null) }
    }

    fun handleNotificationAction(
        notification: AppNotification,
        onReconnectSaf: () -> Unit,
    ) {
        _uiState.update { state ->
            recomputeNotifications(
                state.copy(
                    isNotificationsSheetOpen = false,
                    readNotificationIds = state.readNotificationIds + notification.id,
                ),
            )
        }
        when (val action = notification.action) {
            NotificationAction.OpenStorage -> {
                val targetSource =
                    _uiState.value.activeSource?.takeIf { it.isAccessible }
                        ?: _uiState.value.sources.firstOrNull { it.isAccessible }
                selectTab(GavetaTab.FILES)
                if (targetSource != null) {
                    openOriginDetails(targetSource)
                }
            }

            is NotificationAction.ReviewSuggestion -> {
                val match = _uiState.value.homeSuggestions.find { it.kind == action.kind }
                if (match != null) {
                    openSuggestion(match)
                } else {
                    selectTab(GavetaTab.FILES)
                }
            }

            NotificationAction.OpenImportDestination -> {
                selectTab(GavetaTab.FILES)
            }

            NotificationAction.ReconnectOrigin -> {
                onReconnectSaf()
            }

            NotificationAction.OpenUpdates -> {
                selectTab(GavetaTab.SETTINGS)
            }
        }
    }

    private fun recomputeNotifications(state: GavetaUiState): GavetaUiState {
        val latestRelease = (state.releaseState as? ReleaseUiState.Loaded)?.releases?.firstOrNull()
        val list =
            buildAppNotifications(
                sources = state.sources,
                overview = state.overview,
                homeSuggestions = state.homeSuggestions,
                importEvents = state.importEvents,
                latestRelease = latestRelease,
                lastScanAt = state.lastScanAt,
                updateCheckedAt = state.lastUpdateCheckedAt,
                readIds = state.readNotificationIds,
                dismissedIds = state.dismissedNotificationIds,
            )
        return state.copy(
            notifications = list,
            unreadNotificationCount = list.count { it.isUnread },
        )
    }

    class Factory(
        private val storageRepository: StorageRepository,
        private val releaseRepository: ReleaseRepository,
        private val previewLoader: FilePreviewLoader,
        private val blurManager: BlurCompatibilityManager,
        private val draftStore: NoteDraftStore,
        private val themeStore: ThemePreferenceStore,
        private val aiPreferenceStore: AiAgentPreferenceStore,
        private val aiAgentRepository: AiAgentRepository,
        private val apiKeyStore: ApiKeyStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GavetaViewModel(
                storageRepository = storageRepository,
                releaseRepository = releaseRepository,
                previewLoader = previewLoader,
                blurManager = blurManager,
                draftStore = draftStore,
                themeStore = themeStore,
                aiPreferenceStore = aiPreferenceStore,
                aiAgentRepository = aiAgentRepository,
                apiKeyStore = apiKeyStore,
            ) as T
    }
}
