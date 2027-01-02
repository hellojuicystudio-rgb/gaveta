// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.data.AllFilesAccess
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.ShareableFile
import com.hellojuicystudio.gaveta.ui.components.AllFilesAccessBanner
import com.hellojuicystudio.gaveta.ui.components.AllFilesAccessSheet
import com.hellojuicystudio.gaveta.ui.components.DOCK_EXPAND_DURATION_MS
import com.hellojuicystudio.gaveta.ui.components.DockEaseOutEasing
import com.hellojuicystudio.gaveta.ui.components.EmphasizedEasing
import com.hellojuicystudio.gaveta.ui.components.GavetaDockContainer
import com.hellojuicystudio.gaveta.ui.components.LocalBlurIntensity
import com.hellojuicystudio.gaveta.ui.components.LocalMenuBackdropState
import com.hellojuicystudio.gaveta.ui.components.LocalMenuBlurEnabled
import com.hellojuicystudio.gaveta.ui.components.NoteEditorSheet
import com.hellojuicystudio.gaveta.ui.components.NotificationsSheet
import com.hellojuicystudio.gaveta.ui.components.OriginDetailsSheet
import com.hellojuicystudio.gaveta.ui.components.OverlayBlurHost
import com.hellojuicystudio.gaveta.ui.components.REDUCED_MOTION_FADE_MS
import com.hellojuicystudio.gaveta.ui.components.RegisterOverlayBlur
import com.hellojuicystudio.gaveta.ui.components.SCREEN_TRANSITION_MS
import com.hellojuicystudio.gaveta.ui.components.backdropBlurSource
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.components.rememberBackdropBlurState
import com.hellojuicystudio.gaveta.ui.screens.AiChatHistorySidebarOverlay
import com.hellojuicystudio.gaveta.ui.screens.AiChatScreen
import com.hellojuicystudio.gaveta.ui.screens.BrowserScreen
import com.hellojuicystudio.gaveta.ui.screens.FileViewerScreen
import com.hellojuicystudio.gaveta.ui.screens.HomeScreen
import com.hellojuicystudio.gaveta.ui.screens.SettingsScreen
import com.hellojuicystudio.gaveta.ui.theme.GavetaTheme
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode

@Composable
fun GavetaApp(viewModel: GavetaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val animationsEnabled = rememberAnimationsEnabled()
    val noShareableMessage = stringResource(R.string.selection_no_shareable_files)
    val shareErrorMessage = stringResource(R.string.selection_share_error)
    val shareChooserTitle = stringResource(R.string.action_share)
    val refreshErrorText = stringResource(R.string.refresh_error_message)
    val refreshRetryText = stringResource(R.string.refresh_retry_action)
    val isDocumentsTabOpen = state.currentTab == GavetaTab.FILES && state.activeCategory == FileCategory.DOCUMENTS

    val safTreeLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                viewModel.onSafTreePicked(uri.toString())
            }
        }

    // Acesso a todas as pastas (sem root): fluxo principal do Gaveta.
    // Android 11+ concede nas configurações; ao voltar, ON_RESUME revalida.
    var hasAllFilesAccess by remember { mutableStateOf(AllFilesAccess.hasAccess(context)) }
    // Sheet de autorização: estado só da sessão (remember, NÃO rememberSaveable —
    // antes o "dispensado" sobrevivia à morte do processo e o pedido nunca voltava,
    // sem ponto de reentrada). "Agora não" esconde até fechar o app; o banner
    // permanente reabre o sheet a qualquer momento.
    var allFilesSheetVisible by remember { mutableStateOf(!AllFilesAccess.hasAccess(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    val granted = AllFilesAccess.hasAccess(context)
                    if (granted && !hasAllFilesAccess) {
                        viewModel.refreshAll()
                    }
                    if (granted) {
                        allFilesSheetVisible = false
                    }
                    hasAllFilesAccess = granted
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val legacyPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            hasAllFilesAccess = AllFilesAccess.hasAccess(context)
            if (hasAllFilesAccess) {
                allFilesSheetVisible = false
                viewModel.refreshAll()
            }
        }
    val requestAllFilesAccess: () -> Unit = {
        if (AllFilesAccess.usesSettingsScreen) {
            try {
                context.startActivity(AllFilesAccess.appSettingsIntent(context))
            } catch (_: ActivityNotFoundException) {
                runCatching { context.startActivity(AllFilesAccess.allFilesSettingsIntent()) }
            }
        } else {
            legacyPermissionLauncher.launch(AllFilesAccess.legacyRuntimePermissions)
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

    LaunchedEffect(state.refreshFailedEvent) {
        if (state.refreshFailedEvent > 0) {
            val result =
                snackbarHostState.showSnackbar(
                    message = refreshErrorText,
                    actionLabel = refreshRetryText,
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.pullToRefresh()
            }
        }
    }

    val shouldInterceptBack =
        state.isApiKeysScreenOpen ||
            state.isAiSidebarOpen ||
            state.viewerItem != null ||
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
        val isBlurEnabled = state.blurState.isEnabled && state.blurState.isSupported
        val dockBlurState = rememberBackdropBlurState()
        val windowBgColor = MaterialTheme.colorScheme.background.toArgb()

        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(windowBgColor))
            }
        }

        // OverlayBlurHost blurs/dims root screen only behind modal sheets and dialogs;
        // dropdown menus never register here and blur strictly their own menu area.
        CompositionLocalProvider(
            LocalMenuBackdropState provides dockBlurState,
            LocalMenuBlurEnabled provides isBlurEnabled,
            LocalBlurIntensity provides state.blurState.intensity,
        ) {
            OverlayBlurHost(
                blurEnabled = isBlurEnabled,
                modifier = Modifier.fillMaxSize(),
                overlays = {
                    if (!hasAllFilesAccess && allFilesSheetVisible) {
                        AllFilesAccessSheet(
                            onPermit = {
                                // Fecha antes de sair: ao voltar sem conceder, o sheet
                                // não reabre em loop; fica o banner de reentrada.
                                allFilesSheetVisible = false
                                requestAllFilesAccess()
                            },
                            onLater = { allFilesSheetVisible = false },
                            onSafOnly = {
                                allFilesSheetVisible = false
                                safTreeLauncher.launch(null)
                            },
                            onDismiss = { allFilesSheetVisible = false },
                        )
                    }

                    if (state.isNotificationsSheetOpen) {
                        NotificationsSheet(
                            notifications = state.notifications,
                            unreadCount = state.unreadNotificationCount,
                            onDismissSheet = viewModel::closeNotificationsSheet,
                            onMarkAllRead = viewModel::markAllNotificationsRead,
                            onDismissNotification = viewModel::dismissNotification,
                            onActionClick = { notification ->
                                viewModel.handleNotificationAction(
                                    notification = notification,
                                    onReconnectSaf = { safTreeLauncher.launch(null) },
                                )
                            },
                        )
                    }

                    state.originDetailsSource?.let { source ->
                        val matchingVolume = state.overview?.volumes?.find { it.sourceId == source.sourceId }
                        val matchingSummary = state.overview?.summaries?.find { it.sourceId == source.sourceId }
                        OriginDetailsSheet(
                            source = source,
                            volume = matchingVolume,
                            summary = matchingSummary,
                            onDismiss = viewModel::closeOriginDetails,
                            onImportFiles = {
                                viewModel.closeOriginDetails()
                                importDocsLauncher.launch(arrayOf("*/*"))
                            },
                        )
                    }

                    if (state.showNewFolderDialog) {
                        RegisterOverlayBlur(active = true)
                        NameInputDialog(
                            title = stringResource(R.string.action_create_folder),
                            initialValue = "",
                            label = "Nome da pasta",
                            confirmLabel = "Criar",
                            onConfirm = viewModel::createFolder,
                            onDismiss = viewModel::dismissNewFolderDialog,
                        )
                    }

                    state.renameTarget?.let { target ->
                        RegisterOverlayBlur(active = true)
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
                        RegisterOverlayBlur(active = true)
                        AlertDialog(
                            onDismissRequest = viewModel::dismissDelete,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        RegisterOverlayBlur(active = true)
                        AlertDialog(
                            onDismissRequest = viewModel::dismissTransfer,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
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
                },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Layered Box lets screen content extend physically behind the translucent/blurred Dock.
                    val density = LocalDensity.current
                    var dockHeightPx by remember { mutableIntStateOf(0) }
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(extended.dockContainer),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .backdropBlurSource(dockBlurState, isBlurEnabled),
                        ) {
                            val transitionOffsetPx = with(LocalDensity.current) { 8.dp.roundToPx() }
                            AnimatedContent(
                                targetState = state.currentTab,
                                transitionSpec = {
                                    if (animationsEnabled) {
                                        (
                                            fadeIn(tween(SCREEN_TRANSITION_MS, easing = EmphasizedEasing)) +
                                                slideInVertically(
                                                    tween(SCREEN_TRANSITION_MS, easing = EmphasizedEasing),
                                                ) { transitionOffsetPx }
                                        ) togetherWith
                                            (
                                                fadeOut(tween(SCREEN_TRANSITION_MS, easing = EmphasizedEasing)) +
                                                    slideOutVertically(
                                                        tween(SCREEN_TRANSITION_MS, easing = EmphasizedEasing),
                                                    ) { -transitionOffsetPx }
                                            )
                                    } else {
                                        fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith fadeOut(tween(REDUCED_MOTION_FADE_MS))
                                    }
                                },
                                label = "gaveta_tab_transition",
                            ) { tab ->
                                when (tab) {
                                    GavetaTab.HOME -> {
                                        HomeScreen(
                                            sources = state.sources,
                                            categoryCounts = state.categoryCounts,
                                            homeSuggestions = state.homeSuggestions,
                                            recentFiles = state.recentFiles,
                                            emptyFolderCount = state.emptyFolderCount,
                                            homeCharts = state.homeCharts,
                                            lastOpenedFile = state.lastOpenedFile,
                                            overview = state.overview,
                                            notifications = state.notifications,
                                            unreadNotificationCount = state.unreadNotificationCount,
                                            onOpenNotifications = viewModel::openNotificationsSheet,
                                            onOpenCategory = viewModel::openCategory,
                                            onOpenSuggestion = viewModel::openSuggestion,
                                            onOpenLastOpened = viewModel::openLastOpenedFile,
                                            onOpenRecentFile = viewModel::openRecentFile,
                                            onConnectSafFolder = { safTreeLauncher.launch(null) },
                                            onImportFiles = { importDocsLauncher.launch(arrayOf("*/*")) },
                                            isRefreshing = state.isRefreshing,
                                            refreshSucceededEvent = state.refreshSucceededEvent,
                                            onRefresh = viewModel::pullToRefresh,
                                            blurEnabled = isBlurEnabled,
                                        )
                                    }

                                    GavetaTab.FILES -> {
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
                                            folderPreviewItems = state.folderPreviewItems,
                                            categoryItems = state.categoryItems,
                                            selectedFileIds = state.selectedFileIds,
                                            isLoading = state.isLoadingFiles || state.isBusy,
                                            errorMessage = state.browserError,
                                            onSelectSource = viewModel::openSource,
                                            onOpenOriginDetails = viewModel::openOriginDetails,
                                            onOpenCategory = viewModel::openCategory,
                                            onBackToFilesRoot = viewModel::returnToFilesRoot,
                                            onConnectSafFolder = { safTreeLauncher.launch(null) },
                                            onNewFolder = viewModel::openNewFolderDialog,
                                            onItemClick = viewModel::onItemClicked,
                                            onToggleSelect = viewModel::toggleSelection,
                                            onSelectAll = viewModel::selectAllVisible,
                                            onClearSelection = viewModel::clearSelection,
                                            onBreadcrumbClick = viewModel::navigateToBreadcrumb,
                                            isRefreshing = state.isRefreshing,
                                            refreshSucceededEvent = state.refreshSucceededEvent,
                                            onRefresh = viewModel::pullToRefresh,
                                            onRename = viewModel::requestRename,
                                            onCopy = { viewModel.requestTransfer(TransferMode.COPY, it) },
                                            onMove = { viewModel.requestTransfer(TransferMode.MOVE, it) },
                                            onDelete = viewModel::requestDelete,
                                            selectedItemsProvider = viewModel::selectedItems,
                                            previewLoader = viewModel.previewLoader,
                                            blurEnabled = isBlurEnabled,
                                        )
                                    }

                                    GavetaTab.AI_CHAT -> {
                                        AiChatScreen(
                                            messages = state.aiMessages,
                                            isResponding = state.isAiResponding,
                                            isPlaceholderMode = state.isAiPlaceholderMode,
                                            userName = stringResource(R.string.home_default_user),
                                            onSendMessage = viewModel::sendAiMessage,
                                            onApplyAction = viewModel::applyAiAction,
                                            onOpenSidebar = viewModel::openAiSidebar,
                                            onNewChat = viewModel::startNewAiChat,
                                        )
                                    }

                                    GavetaTab.SETTINGS -> {
                                        SettingsScreen(
                                            themeMode = state.themeMode,
                                            blurState = state.blurState,
                                            includePrereleases = state.includePrereleases,
                                            releaseState = state.releaseState,
                                            onSelectTheme = viewModel::setThemeMode,
                                            onToggleBlur = viewModel::setBlurEnabled,
                                            onBlurIntensityChange = viewModel::setBlurIntensity,
                                            onToggleDockBlur = viewModel::setDockBlurEnabled,
                                            onTogglePrereleases = viewModel::setIncludePrereleases,
                                            onCheckUpdates = viewModel::checkUpdates,
                                            aiAgentEnabled = state.aiAgentEnabled,
                                            isAiPlaceholderMode = state.isAiPlaceholderMode,
                                            onToggleAiAgent = viewModel::toggleAiAgent,
                                            apiKeys = state.apiKeys,
                                            isApiKeysScreenOpen = state.isApiKeysScreenOpen,
                                            apiKeyError = state.apiKeyError,
                                            onOpenApiKeys = viewModel::openApiKeysScreen,
                                            onCloseApiKeys = viewModel::closeApiKeysScreen,
                                            onSaveApiKey = viewModel::saveApiKey,
                                            onDeleteApiKey = viewModel::deleteApiKey,
                                            onClearApiKeyError = viewModel::clearApiKeyError,
                                            blurEnabled = isBlurEnabled,
                                        )
                                    }
                                }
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
                                        fadeIn(tween(DOCK_EXPAND_DURATION_MS, easing = EmphasizedEasing))
                                    } else {
                                        fadeIn(tween(REDUCED_MOTION_FADE_MS))
                                    },
                                exit =
                                    if (animationsEnabled) {
                                        fadeOut(tween(DOCK_EXPAND_DURATION_MS, easing = EmphasizedEasing))
                                    } else {
                                        fadeOut(tween(REDUCED_MOTION_FADE_MS))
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
                                            ).testTag("dock_scrim"),
                                )
                            }

                            if (!hasAllFilesAccess && !allFilesSheetVisible) {
                                AllFilesAccessBanner(
                                    onClick = { allFilesSheetVisible = true },
                                    modifier =
                                        Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(
                                                start = 16.dp,
                                                end = 16.dp,
                                                bottom = with(density) { dockHeightPx.toDp() } + 12.dp,
                                            ),
                                )
                            }

                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(
                                            start = 16.dp,
                                            end = 16.dp,
                                            bottom = with(density) { dockHeightPx.toDp() } + 12.dp,
                                        ),
                            ) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    actionColor = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(16.dp),
                                )
                            }
                        }

                        // Unified Dock container overlaid at bottom so real content scrolls behind its blurred glass layer
                        val selectedItemsList =
                            remember(state.selectedFileIds, state.items, state.categoryItems, state.searchResults, state.searchQuery) {
                                viewModel.selectedItems()
                            }
                        val canShareOrMove = selectedItemsList.isNotEmpty() && selectedItemsList.all { it.type == FileItemType.FILE }
                        GavetaDockContainer(
                            dockSheetState = state.dockSheetState,
                            currentTab = state.currentTab,
                            searchQuery = state.searchQuery,
                            searchResults = state.searchResults,
                            isSearching = state.isSearching,
                            isSearchExpanded = state.isSearchExpanded,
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
                            selectedCount = state.selectedFileIds.size,
                            canShareSelected = canShareOrMove,
                            canMoveSelected = canShareOrMove,
                            onClearSelection = viewModel::clearSelection,
                            onShareSelected = {
                                val shareable = viewModel.resolveShareableFiles(selectedItemsList)
                                if (shareable.isEmpty()) {
                                    viewModel.showMessage(noShareableMessage)
                                } else if (!launchShareChooser(context, shareable, shareChooserTitle)) {
                                    viewModel.showMessage(shareErrorMessage)
                                }
                            },
                            onMoveSelected = { viewModel.requestTransfer(TransferMode.MOVE, selectedItemsList) },
                            onDeleteSelected = { viewModel.requestDelete(selectedItemsList) },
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
                            isDocumentsScreenOpen = isDocumentsTabOpen,
                            aiAgentEnabled = state.aiAgentEnabled,
                            isAiResponding = state.isAiResponding,
                            onSendChatMessage = viewModel::sendAiMessage,
                            onNewNoteWithType = { viewModel.openNewNoteDialog(it) },
                            blurEnabled = isBlurEnabled && state.blurState.dockBlurEnabled,
                            blurState = dockBlurState,
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .onSizeChanged { size ->
                                        if (state.dockSheetState == DockSheetState.CLOSED) {
                                            dockHeightPx = size.height
                                        }
                                    },
                        )
                    }

                    // Previous AI chats sidebar sits strictly above both screen content and the dock.
                    AiChatHistorySidebarOverlay(
                        isOpen = state.isAiSidebarOpen && state.aiAgentEnabled,
                        sessions = state.aiSessions,
                        activeSessionId = state.activeAiSessionId,
                        onSelectSession = viewModel::selectAiSession,
                        onNewChat = viewModel::startNewAiChat,
                        onDismiss = viewModel::closeAiSidebar,
                    )

                    AnimatedVisibility(
                        visible = state.viewerItem != null,
                        enter = fadeIn(tween(if (animationsEnabled) 220 else REDUCED_MOTION_FADE_MS)),
                        exit = fadeOut(tween(if (animationsEnabled) 180 else REDUCED_MOTION_FADE_MS)),
                    ) {
                        state.viewerItem?.let { item ->
                            val ext = remember(item.name) { item.name.substringAfterLast('.', "").lowercase() }
                            val isEditable = ext == "txt" || ext == "md" || ext == "html" || ext == "htm"
                            FileViewerScreen(
                                item = item,
                                previewLoader = viewModel.previewLoader,
                                onBack = viewModel::closeFileViewer,
                                onEdit = if (isEditable) ({ viewModel.editFileFromViewer(item) }) else null,
                                onShare = {
                                    val shareable = viewModel.resolveShareableFiles(listOf(item))
                                    if (shareable.isEmpty()) {
                                        viewModel.showMessage(noShareableMessage)
                                    } else if (!launchShareChooser(context, shareable, shareChooserTitle)) {
                                        viewModel.showMessage(shareErrorMessage)
                                    }
                                },
                                onRename = {
                                    viewModel.requestRename(item)
                                },
                                onDelete = {
                                    viewModel.closeFileViewer()
                                    viewModel.requestDelete(listOf(item))
                                },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.showNewNoteDialog,
                        enter = fadeIn(tween(if (animationsEnabled) 220 else REDUCED_MOTION_FADE_MS)),
                        exit = fadeOut(tween(if (animationsEnabled) 180 else REDUCED_MOTION_FADE_MS)),
                    ) {
                        val isDocsCategory = state.currentTab == GavetaTab.FILES && state.activeCategory == FileCategory.DOCUMENTS
                        val existingFileNames =
                            remember(state.items, state.notes, isDocsCategory) {
                                if (isDocsCategory) {
                                    state.notes.map { it.indexedItem.item.name }.toSet()
                                } else {
                                    state.items
                                        .asSequence()
                                        .filter { it.type == FileItemType.FILE }
                                        .map { it.name }
                                        .toSet()
                                }
                            }
                        NoteEditorSheet(
                            editingNote = state.editingNote,
                            initialDraft = state.noteDraft,
                            existingFileNames = existingFileNames,
                            blurEnabled = isBlurEnabled,
                            onSaveDraft = viewModel::saveNoteDraft,
                            onClearDraft = viewModel::clearNoteDraft,
                            onSaveNote = viewModel::createTextNote,
                            onDismiss = viewModel::dismissNewNoteDialog,
                            initialNoteType = state.initialNewNoteType,
                        )
                    }
                }
            }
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
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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

private fun launchShareChooser(
    context: android.content.Context,
    files: List<ShareableFile>,
    chooserTitle: String,
): Boolean =
    runCatching {
        val sendIntent =
            if (files.size == 1) {
                val single = files.first()
                Intent(Intent.ACTION_SEND).apply {
                    type = single.mimeType
                    putExtra(Intent.EXTRA_STREAM, single.uri)
                    clipData = ClipData.newRawUri(null, single.uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                val uris = ArrayList(files.map { it.uri })
                val commonMime =
                    files
                        .map { it.mimeType }
                        .distinct()
                        .singleOrNull() ?: "*/*"
                val clip = ClipData.newRawUri(null, uris.first())
                uris.drop(1).forEach { clip.addItem(ClipData.Item(it)) }
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = commonMime
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                    clipData = clip
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
        val chooser = Intent.createChooser(sendIntent, chooserTitle)
        if (context !is Activity) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)
