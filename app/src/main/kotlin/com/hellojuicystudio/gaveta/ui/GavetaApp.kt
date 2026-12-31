// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.ui.components.DOCK_EXPAND_DURATION_MS
import com.hellojuicystudio.gaveta.ui.components.DockEaseOutEasing
import com.hellojuicystudio.gaveta.ui.components.GavetaDockContainer
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.screens.BrowserScreen
import com.hellojuicystudio.gaveta.ui.screens.HomeScreen
import com.hellojuicystudio.gaveta.ui.screens.SettingsScreen
import com.hellojuicystudio.gaveta.ui.screens.StorageScreen
import com.hellojuicystudio.gaveta.ui.theme.GavetaTheme
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode

@Composable
fun GavetaApp(viewModel: GavetaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val animationsEnabled = rememberAnimationsEnabled()

    val safTreeLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                viewModel.onSafTreePicked(uri.toString())
            }
        }

    val importDocsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importDocuments(uris.map { it.toString() })
            }
        }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    val shouldInterceptBack =
        state.dockSheetState != DockSheetState.CLOSED ||
            state.isSearchExpanded ||
            state.currentTab != GavetaTab.HOME ||
            state.selectedFileIds.isNotEmpty() ||
            state.searchQuery.isNotBlank() ||
            state.breadcrumbs.size > 1
    BackHandler(enabled = shouldInterceptBack) {
        viewModel.navigateBackInBrowser()
    }

    val effectiveDark =
        when (state.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !effectiveDark
            controller.isAppearanceLightNavigationBars = false
        }
    }

    GavetaTheme(themeMode = state.themeMode) {
        val extended = LocalGavetaColors.current

        // Vertical Column ensures main content, scrim, and bottom Dock/Sheet never overlap.
        // As the Dock shrinks or the Sheet expands, the weight(1f) content area rises/lowers seamlessly.
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(extended.dockContainer),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
            ) {
                when (state.currentTab) {
                    GavetaTab.HOME ->
                        HomeScreen(
                            sources = state.sources,
                            categoryCounts = state.categoryCounts,
                            homeSuggestions = state.homeSuggestions,
                            recentFiles = state.recentFiles,
                            emptyFolderCount = state.emptyFolderCount,
                            homeCharts = state.homeCharts,
                            lastOpenedFile = state.lastOpenedFile,
                            overview = state.overview,
                            onOpenCategory = viewModel::openCategory,
                            onOpenSuggestion = viewModel::openSuggestion,
                            onOpenLastOpened = viewModel::openLastOpenedFile,
                            onOpenRecentFile = viewModel::openRecentFile,
                            onConnectSafFolder = { safTreeLauncher.launch(null) },
                            onImportFiles = { importDocsLauncher.launch(arrayOf("*/*")) },
                            onRefresh = viewModel::refreshAll,
                            onSearchShrinkChange = viewModel::setSearchShrunk,
                        )
                    GavetaTab.FILES ->
                        BrowserScreen(
                            sources = state.sources,
                            categoryCounts = state.categoryCounts,
                            overview = state.overview,
                            activeSource = state.activeSource,
                            activeCategory = state.activeCategory,
                            activeSuggestion = state.activeSuggestion,
                            breadcrumbs = state.breadcrumbs,
                            items = state.items,
                            folderChildCounts = state.folderChildCounts,
                            categoryItems = state.categoryItems,
                            selectedFileIds = state.selectedFileIds,
                            isLoading = state.isLoadingFiles || state.isBusy,
                            errorMessage = state.browserError,
                            onSelectSource = viewModel::openSource,
                            onOpenCategory = viewModel::openCategory,
                            onBackToFilesRoot = viewModel::returnToFilesRoot,
                            onConnectSafFolder = { safTreeLauncher.launch(null) },
                            onNewFolder = viewModel::openNewFolderDialog,
                            onOpenSearch = viewModel::openSearch,
                            onItemClick = viewModel::onItemClicked,
                            onToggleSelect = viewModel::toggleSelection,
                            onSelectAll = viewModel::selectAllVisible,
                            onClearSelection = viewModel::clearSelection,
                            onBreadcrumbClick = viewModel::navigateToBreadcrumb,
                            onRefresh = viewModel::refreshCurrentView,
                            onRename = viewModel::requestRename,
                            onCopy = { viewModel.requestTransfer(TransferMode.COPY, it) },
                            onMove = { viewModel.requestTransfer(TransferMode.MOVE, it) },
                            onDelete = viewModel::requestDelete,
                            selectedItemsProvider = viewModel::selectedItems,
                            onSearchShrinkChange = viewModel::setSearchShrunk,
                        )
                    GavetaTab.STORAGE ->
                        StorageScreen(
                            overview = state.overview,
                            isLoading = state.isLoadingOverview,
                            onRefresh = viewModel::refreshOverview,
                            onSearchShrinkChange = viewModel::setSearchShrunk,
                        )
                    GavetaTab.SETTINGS ->
                        SettingsScreen(
                            themeMode = state.themeMode,
                            includePrereleases = state.includePrereleases,
                            releaseState = state.releaseState,
                            onSelectTheme = viewModel::setThemeMode,
                            onTogglePrereleases = viewModel::setIncludePrereleases,
                            onCheckUpdates = viewModel::checkUpdates,
                            onSearchShrinkChange = viewModel::setSearchShrunk,
                        )
                }

                // Scrim strictly covers content above the unified Dock; dismisses open sheet or expanded search
                val showScrim =
                    state.dockSheetState == DockSheetState.OPENING ||
                        state.dockSheetState == DockSheetState.OPEN ||
                        state.isSearchExpanded
                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrim,
                    enter =
                        if (animationsEnabled) {
                            fadeIn(tween(DOCK_EXPAND_DURATION_MS, easing = DockEaseOutEasing))
                        } else {
                            fadeIn(snap())
                        },
                    exit =
                        if (animationsEnabled) {
                            fadeOut(tween(DOCK_EXPAND_DURATION_MS, easing = DockEaseOutEasing))
                        } else {
                            fadeOut(snap())
                        },
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.42f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (state.isSearchExpanded) {
                                            viewModel.closeSearch()
                                        } else {
                                            viewModel.requestCloseDockSheet()
                                        }
                                    },
                                )
                                .testTag("dock_scrim"),
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            // Unified Dock container: persistent nav row + compact/shrinking/expanded search + action sheet
            GavetaDockContainer(
                dockSheetState = state.dockSheetState,
                currentTab = state.currentTab,
                searchQuery = state.searchQuery,
                searchResults = state.searchResults,
                isSearching = state.isSearching,
                isSearchExpanded = state.isSearchExpanded,
                isSearchShrunk = state.isSearchShrunk,
                recentSearches = state.recentSearches,
                searchError = state.searchError,
                onSelectTab = viewModel::selectTab,
                onToggleSheet = viewModel::requestToggleDockSheet,
                onSheetOpened = viewModel::onDockSheetOpened,
                onSheetClosed = viewModel::onDockSheetClosed,
                onOpenSearch = viewModel::openSearch,
                onCloseSearch = viewModel::closeSearch,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSubmitSearch = viewModel::submitSearch,
                onSelectRecentSearch = viewModel::selectRecentSearch,
                onClearRecentSearches = viewModel::clearRecentSearches,
                onSearchResultClick = viewModel::onSearchResultClicked,
                onNewFolder = viewModel::openNewFolderDialog,
                onNewNote = viewModel::openNewNoteDialog,
                onImportFiles = {
                    viewModel.requestCloseDockSheet()
                    importDocsLauncher.launch(arrayOf("*/*"))
                },
                onConnectSaf = {
                    viewModel.requestCloseDockSheet()
                    safTreeLauncher.launch(null)
                },
            )
        }

        if (state.showNewFolderDialog) {
            NameInputDialog(
                title = stringResource(R.string.action_create_folder),
                initialValue = "",
                label = "Nome da pasta",
                confirmLabel = "Criar",
                onConfirm = viewModel::createFolder,
                onDismiss = viewModel::dismissNewFolderDialog,
            )
        }

        if (state.showNewNoteDialog) {
            NewNoteDialog(
                onConfirm = viewModel::createTextNote,
                onDismiss = viewModel::dismissNewNoteDialog,
            )
        }

        state.renameTarget?.let { target ->
            NameInputDialog(
                title = stringResource(R.string.action_rename),
                initialValue = target.name,
                label = "Novo nome",
                confirmLabel = "Salvar",
                onConfirm = viewModel::confirmRename,
                onDismiss = viewModel::dismissRename,
            )
        }

        if (state.deleteConfirmTargets.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = viewModel::dismissDelete,
                title = { Text(stringResource(R.string.delete_confirm_title)) },
                text = {
                    Text(
                        "${stringResource(R.string.delete_confirm_message)}\n\n" +
                            "Itens: ${state.deleteConfirmTargets.size}",
                    )
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::confirmDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("confirm_delete_button"),
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissDelete) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
            )
        }

        state.transferDialog?.let { transfer ->
            AlertDialog(
                onDismissRequest = viewModel::dismissTransfer,
                title = {
                    Text(
                        if (transfer.mode == TransferMode.MOVE) {
                            stringResource(R.string.move_confirm_title)
                        } else {
                            "Escolher destino para cópia"
                        },
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (transfer.mode == TransferMode.MOVE) {
                            Text(
                                text = stringResource(R.string.move_confirm_message),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        state.sources.forEach { source ->
                            Surface(
                                onClick = { viewModel.confirmTransfer(source) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_folder_outline),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(source.label, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = viewModel::dismissTransfer) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
            )
        }

        state.textPreview?.let { preview ->
            AlertDialog(
                onDismissRequest = viewModel::dismissTextPreview,
                title = { Text(preview.title) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = preview.content.ifEmpty { "(Arquivo vazio)" },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissTextPreview) {
                        Text(stringResource(R.string.action_close))
                    }
                },
            )
        }
    }
}

@Composable
private fun NameInputDialog(
    title: String,
    initialValue: String,
    label: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("name_input_field"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank(),
                modifier = Modifier.testTag("dialog_confirm_button"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun NewNoteDialog(
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_create_file)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do arquivo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_name_field"),
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Conteúdo") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("note_content_field"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, content) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("note_save_button"),
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
