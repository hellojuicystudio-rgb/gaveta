// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.animation.ValueAnimator
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.ui.DockSheetState
import com.hellojuicystudio.gaveta.ui.GavetaTab
import com.hellojuicystudio.gaveta.ui.theme.GavetaBlueOnPrimaryContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBlueOnPrimaryContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaBlueOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBlueOnPrimaryLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDoc
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryNotesOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnNotesContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnVidContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnVidContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVid
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaDockBorder
import com.hellojuicystudio.gaveta.ui.theme.GavetaOnVioletContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaOnVioletContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaSoftWhite
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletOnPrimaryLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletPrimaryLight
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import kotlin.math.roundToInt

const val DOCK_EXPAND_DURATION_MS = EMPHASIZED_DURATION_MS
const val SEARCH_EXPAND_DURATION_MS = EMPHASIZED_DURATION_MS
private const val DOCK_ICON_TRANSITION_MS = TAB_SWITCH_FADE_MS
val DockEaseOutEasing = EmphasizedEasing
private val FixedDockShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

@Composable
fun rememberAnimationsEnabled(): Boolean = remember { ValueAnimator.areAnimatorsEnabled() }

/**
 * Unified pure-black bottom Dock built with Material 3 SearchBar, NavigationBar, and NavigationBarItem.
 * Preserves the constant 28.dp top curvature, 4-state sheet machine, 300ms ease-out height morph,
 * ~120ms crossfade overlap, rotating +/X pill, and 250ms scroll-shrinking/expandable search bar.
 */
@Composable
fun GavetaDockContainer(
    dockSheetState: DockSheetState,
    currentTab: GavetaTab,
    searchQuery: String,
    searchResults: List<IndexedFileItem>,
    isSearching: Boolean,
    isSearchExpanded: Boolean,
    recentSearches: List<String>,
    searchError: String?,
    onSelectTab: (GavetaTab) -> Unit,
    onToggleSheet: () -> Unit,
    onSheetOpened: () -> Unit,
    onSheetClosed: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onSearchResultClick: (FileItem) -> Unit,
    selectedCount: Int,
    canShareSelected: Boolean,
    canMoveSelected: Boolean,
    onClearSelection: () -> Unit,
    onShareSelected: () -> Unit,
    onMoveSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onNewFolder: () -> Unit,
    onNewNote: () -> Unit,
    onImportFiles: () -> Unit,
    onConnectSaf: () -> Unit,
    isDocumentsScreenOpen: Boolean = false,
    aiAgentEnabled: Boolean = false,
    isAiResponding: Boolean = false,
    showSearchBarInUpperSlot: Boolean = true,
    onSendChatMessage: (String) -> Unit = {},
    onNewNoteWithType: (NoteFileType) -> Unit = { onNewNote() },
    blurEnabled: Boolean = false,
    blurState: BackdropBlurState? = null,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val focusManager = LocalFocusManager.current

    val expandProgress =
        remember {
            Animatable(
                if (dockSheetState == DockSheetState.OPEN || dockSheetState == DockSheetState.OPENING) 1f else 0f,
            )
        }

    LaunchedEffect(dockSheetState, animationsEnabled) {
        val spec =
            if (animationsEnabled) {
                tween<Float>(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)
            } else {
                tween<Float>(REDUCED_MOTION_FADE_MS)
            }
        when (dockSheetState) {
            DockSheetState.OPENING -> {
                focusManager.clearFocus()
                expandProgress.animateTo(1f, spec)
                onSheetOpened()
            }

            DockSheetState.CLOSING -> {
                expandProgress.animateTo(0f, spec)
                onSheetClosed()
            }

            DockSheetState.OPEN -> {
                if (expandProgress.value < 1f) expandProgress.snapTo(1f)
            }

            DockSheetState.CLOSED -> {
                if (expandProgress.value > 0f) expandProgress.snapTo(0f)
            }
        }
    }

    val p = expandProgress.value
    val isSearchInteractive = dockSheetState == DockSheetState.CLOSED
    val isSheetInteractive = dockSheetState == DockSheetState.OPEN
    val isNavInteractive = dockSheetState == DockSheetState.CLOSED || dockSheetState == DockSheetState.OPEN
    val hasCreationAction = currentTab == GavetaTab.HOME || currentTab == GavetaTab.FILES
    val density = LocalDensity.current
    val dockShiftPx = remember(density) { with(density) { 6.dp.toPx().roundToInt() } }

    val sheetAlpha = ((p - 0.12f) / 0.72f).coerceIn(0f, 1f)
    val upperSlotHeightFactor = (1f - p).coerceIn(0f, 1f)
    val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .imePadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val maxSheetHeight = (maxHeight * 0.70f).coerceAtLeast(240.dp)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Standalone action sheet panel rising cleanly above the dock — never contains a navigation dock inside it.
            if (p > 0.001f) {
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                val dismissThresholdPx = remember(density) { with(density) { 48.dp.toPx() } }
                LaunchedEffect(dockSheetState) {
                    if (dockSheetState == DockSheetState.CLOSED || dockSheetState == DockSheetState.CLOSING) {
                        dragOffsetY = 0f
                    }
                }
                Layout(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 8.dp)
                            .clipToBounds(),
                    content = {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                                    .heightIn(max = maxSheetHeight)
                                    .graphicsLayer { translationY = dragOffsetY.coerceAtLeast(0f) }
                                    .pointerInput(isSheetInteractive) {
                                        if (!isSheetInteractive) return@pointerInput
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                if (dragOffsetY >= dismissThresholdPx) {
                                                    dragOffsetY = 0f
                                                    onToggleSheet()
                                                } else {
                                                    dragOffsetY = 0f
                                                }
                                            },
                                            onDragCancel = { dragOffsetY = 0f },
                                            onVerticalDrag = { _, dragAmount ->
                                                dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                                            },
                                        )
                                    }.testTag("create_or_connect_sheet"),
                        ) {
                            CreateOrConnectSheetContent(
                                interactive = isSheetInteractive,
                                isDocumentsContext = isDocumentsScreenOpen,
                                isDark = extended.isDark,
                                animationsEnabled = animationsEnabled,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                showCloseButton = false,
                                bottomExtraPadding = 12.dp,
                                navBarBottomPadding = 0.dp,
                                onCloseSheet = onToggleSheet,
                                onNewFolder = onNewFolder,
                                onNewNote = onNewNote,
                                onNewNoteWithType = onNewNoteWithType,
                                onImportFiles = onImportFiles,
                                onConnectSaf = onConnectSaf,
                            )
                        }
                    },
                ) { measurables, constraints ->
                    val loose = constraints.copy(minHeight = 0)
                    val placeable = measurables.first().measure(loose)
                    val animatedHeight = (placeable.height * p.coerceIn(0f, 1f)).roundToInt().coerceAtLeast(0)
                    layout(constraints.maxWidth, animatedHeight) {
                        placeable.placeRelativeWithLayer(
                            x = 0,
                            y = animatedHeight - placeable.height,
                        ) {
                            alpha = sheetAlpha
                        }
                    }
                }
            }

            // Main bottom dock bar (always sits outside and below the action sheet).
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(FixedDockShape),
            ) {
                FloatingPillBackdrop(
                    blurState = blurState,
                    blurEnabled = blurEnabled,
                    fallbackCanvasColor = extended.dockContainer,
                    shape = FixedDockShape,
                    blurRadiusDp = 24.dp,
                    overlayColor = extended.dockContainer.copy(alpha = if (extended.isDark) 0.56f else 0.52f),
                    solidFallbackColor = extended.dockContainer,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = navBarBottomInset),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
                    ) {
                        // Upper slot (search + "+", full-width "+", selection bar, or chat composer) collapses while the sheet opens.
                        // Only clip during sheet morph so the light-mode neutral drop shadow is never clipped at rest.
                        if (upperSlotHeightFactor > 0.001f) {
                            Layout(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .then(if (p > 0.001f) Modifier.clipToBounds() else Modifier)
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                content = {
                                    val upperMode =
                                        when {
                                            selectedCount > 0 -> DockUpperMode.SELECTION
                                            aiAgentEnabled && currentTab == GavetaTab.AI_CHAT -> DockUpperMode.CHAT
                                            aiAgentEnabled -> DockUpperMode.SEARCH_ONLY
                                            !hasCreationAction -> DockUpperMode.SEARCH_ONLY
                                            !showSearchBarInUpperSlot -> DockUpperMode.ADD_ONLY_FULL
                                            else -> DockUpperMode.SEARCH_WITH_ADD
                                        }
                                    AnimatedContent(
                                        targetState = upperMode,
                                        transitionSpec = {
                                            if (animationsEnabled) {
                                                (
                                                    fadeIn(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)) +
                                                        expandVertically(
                                                            animationSpec = tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing),
                                                            expandFrom = Alignment.Bottom,
                                                        )
                                                ) togetherWith
                                                    (
                                                        fadeOut(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)) +
                                                            shrinkVertically(
                                                                animationSpec = tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing),
                                                                shrinkTowards = Alignment.Bottom,
                                                            )
                                                    )
                                            } else {
                                                fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith fadeOut(tween(REDUCED_MOTION_FADE_MS))
                                            }.using(SizeTransform(clip = false))
                                        },
                                        label = "dock_upper_mode",
                                    ) { mode ->
                                        when (mode) {
                                            DockUpperMode.SELECTION -> {
                                                SelectionDockBar(
                                                    selectedCount = selectedCount,
                                                    canShare = canShareSelected,
                                                    canMove = canMoveSelected,
                                                    dockSurfaceColor = extended.dockSurface,
                                                    dockBorderColor = extended.dockBorder,
                                                    contentColor = extended.dockContent,
                                                    mutedColor = extended.dockContentMuted,
                                                    accentColor = extended.dockTileAccent,
                                                    onClearSelection = onClearSelection,
                                                    onShare = onShareSelected,
                                                    onMove = onMoveSelected,
                                                    onDelete = onDeleteSelected,
                                                )
                                            }

                                            DockUpperMode.CHAT -> {
                                                ChatComposerDockSlot(
                                                    isResponding = isAiResponding,
                                                    enabled = isSearchInteractive,
                                                    blurEnabled = blurEnabled,
                                                    blurState = blurState,
                                                    isDark = extended.isDark,
                                                    accentColor = extended.dockTileAccent,
                                                    dockBorderColor = extended.dockBorder,
                                                    contentColor = extended.dockContent,
                                                    mutedColor = extended.dockContentMuted,
                                                    onSendMessage = onSendChatMessage,
                                                )
                                            }

                                            DockUpperMode.SEARCH_WITH_ADD -> {
                                                ExpandableDockSearchSlot(
                                                    searchQuery = searchQuery,
                                                    searchResults = searchResults,
                                                    isSearching = isSearching,
                                                    isExpanded = isSearchExpanded && isSearchInteractive,
                                                    recentSearches = recentSearches,
                                                    searchError = searchError,
                                                    enabled = isSearchInteractive,
                                                    animationsEnabled = animationsEnabled,
                                                    blurEnabled = blurEnabled,
                                                    blurState = blurState,
                                                    isDark = extended.isDark,
                                                    accentColor = extended.dockTileAccent,
                                                    dockSurfaceColor = extended.dockSurface,
                                                    dockBorderColor = extended.dockBorder,
                                                    contentColor = extended.dockContent,
                                                    mutedColor = extended.dockContentMuted,
                                                    onOpenSearch = onOpenSearch,
                                                    onCloseSearch = onCloseSearch,
                                                    onSearchQueryChange = onSearchQueryChange,
                                                    onSubmitSearch = onSubmitSearch,
                                                    onSelectRecentSearch = onSelectRecentSearch,
                                                    onClearRecentSearches = onClearRecentSearches,
                                                    onResultClick = onSearchResultClick,
                                                    trailingAction = {
                                                        DockAddActionPill(
                                                            progress = p,
                                                            enabled = isNavInteractive && hasCreationAction,
                                                            fullWidth = false,
                                                            inDockRow = false,
                                                            isDark = extended.isDark,
                                                            dockContainerColor = extended.dockContainer,
                                                            dockSurfaceColor = extended.dockSurface,
                                                            dockContentColor = extended.dockContent,
                                                            dockPillActiveColor = extended.dockPillActive,
                                                            blurEnabled = blurEnabled,
                                                            blurState = blurState,
                                                            testTag = "upper_add_button",
                                                            onClick = {
                                                                focusManager.clearFocus()
                                                                onToggleSheet()
                                                            },
                                                        )
                                                    },
                                                )
                                            }

                                            DockUpperMode.SEARCH_ONLY -> {
                                                ExpandableDockSearchSlot(
                                                    searchQuery = searchQuery,
                                                    searchResults = searchResults,
                                                    isSearching = isSearching,
                                                    isExpanded = isSearchExpanded && isSearchInteractive,
                                                    recentSearches = recentSearches,
                                                    searchError = searchError,
                                                    enabled = isSearchInteractive,
                                                    animationsEnabled = animationsEnabled,
                                                    blurEnabled = blurEnabled,
                                                    blurState = blurState,
                                                    isDark = extended.isDark,
                                                    accentColor = extended.dockTileAccent,
                                                    dockSurfaceColor = extended.dockSurface,
                                                    dockBorderColor = extended.dockBorder,
                                                    contentColor = extended.dockContent,
                                                    mutedColor = extended.dockContentMuted,
                                                    onOpenSearch = onOpenSearch,
                                                    onCloseSearch = onCloseSearch,
                                                    onSearchQueryChange = onSearchQueryChange,
                                                    onSubmitSearch = onSubmitSearch,
                                                    onSelectRecentSearch = onSelectRecentSearch,
                                                    onClearRecentSearches = onClearRecentSearches,
                                                    onResultClick = onSearchResultClick,
                                                    trailingAction = null,
                                                )
                                            }

                                            DockUpperMode.ADD_ONLY_FULL -> {
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 4.dp, bottom = 6.dp),
                                                ) {
                                                    DockAddActionPill(
                                                        progress = p,
                                                        enabled = isNavInteractive && hasCreationAction,
                                                        fullWidth = true,
                                                        inDockRow = false,
                                                        isDark = extended.isDark,
                                                        dockContainerColor = extended.dockContainer,
                                                        dockSurfaceColor = extended.dockSurface,
                                                        dockContentColor = extended.dockContent,
                                                        dockPillActiveColor = extended.dockPillActive,
                                                        blurEnabled = blurEnabled,
                                                        blurState = blurState,
                                                        testTag = "upper_add_full_button",
                                                        onClick = {
                                                            focusManager.clearFocus()
                                                            onToggleSheet()
                                                        },
                                                    )
                                                }
                                            }

                                            DockUpperMode.HIDDEN -> {
                                                Spacer(modifier = Modifier.fillMaxWidth())
                                            }
                                        }
                                    }
                                },
                            ) { measurables, constraints ->
                                val loose = constraints.copy(minHeight = 0)
                                val placeable = measurables.first().measure(loose)
                                val animatedHeight = (placeable.height * upperSlotHeightFactor).roundToInt().coerceAtLeast(0)
                                val upperAlpha = (1f - (p / 0.55f)).coerceIn(0f, 1f)
                                layout(constraints.maxWidth, animatedHeight) {
                                    placeable.placeRelativeWithLayer(
                                        x = 0,
                                        y = animatedHeight - placeable.height,
                                    ) {
                                        alpha = upperAlpha
                                    }
                                }
                            }
                        }

                        // Dynamic Material 3 NavigationBar:
                        // - Agent OFF: 3 items (Home, Arquivos, Configurações)
                        // - Agent ON: 5 positions (Home, Arquivos, "+" central, Agentes, Configurações)
                        AnimatedContent(
                            targetState = aiAgentEnabled,
                            transitionSpec = {
                                if (animationsEnabled) {
                                    (
                                        fadeIn(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)) +
                                            slideInVertically(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)) { dockShiftPx }
                                    ) togetherWith
                                        (
                                            fadeOut(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing)) +
                                                slideOutVertically(
                                                    tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing),
                                                ) { -dockShiftPx }
                                        )
                                } else {
                                    fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith fadeOut(tween(REDUCED_MOTION_FADE_MS))
                                }
                            },
                            label = "dock_nav_layout_transition",
                        ) { agentActive ->
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = extended.dockContent,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0.dp),
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(68.dp),
                            ) {
                                DockNavBarItem(
                                    label = stringResource(R.string.nav_home),
                                    outlineRes = R.drawable.solar_home_outline,
                                    boldRes = R.drawable.solar_home_bold,
                                    selected = currentTab == GavetaTab.HOME && p < 0.5f,
                                    enabled = isNavInteractive,
                                    animationsEnabled = animationsEnabled,
                                    contentColor = extended.dockContent,
                                    mutedColor = extended.dockContentMuted,
                                    indicatorColor = extended.dockIndicator,
                                    tag = "nav_home",
                                    onClick = { onSelectTab(GavetaTab.HOME) },
                                )
                                DockNavBarItem(
                                    label = stringResource(R.string.nav_files),
                                    outlineRes = R.drawable.solar_folder_outline,
                                    boldRes = R.drawable.solar_folder_bold,
                                    selected = currentTab == GavetaTab.FILES && p < 0.5f,
                                    enabled = isNavInteractive,
                                    animationsEnabled = animationsEnabled,
                                    contentColor = extended.dockContent,
                                    mutedColor = extended.dockContentMuted,
                                    indicatorColor = extended.dockIndicator,
                                    tag = "nav_files",
                                    onClick = { onSelectTab(GavetaTab.FILES) },
                                )

                                if (agentActive) {
                                    // Centered "+" stays visible for 5-slot symmetry; dimmed/disabled on screens without creation action (e.g. Ajustes).
                                    Box(
                                        modifier = Modifier.weight(1.15f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        DockAddActionPill(
                                            progress = p,
                                            enabled = isNavInteractive && hasCreationAction,
                                            fullWidth = false,
                                            inDockRow = true,
                                            isDark = extended.isDark,
                                            dockContainerColor = extended.dockContainer,
                                            dockSurfaceColor = extended.dockSurface,
                                            dockContentColor = extended.dockContent,
                                            dockPillActiveColor = extended.dockPillActive,
                                            blurEnabled = blurEnabled,
                                            blurState = blurState,
                                            testTag = "nav_add_button",
                                            onClick = {
                                                focusManager.clearFocus()
                                                onToggleSheet()
                                            },
                                        )
                                    }

                                    DockNavBarItem(
                                        label = stringResource(R.string.nav_chat),
                                        outlineRes = R.drawable.solar_info_outline,
                                        boldRes = R.drawable.solar_info_outline,
                                        selected = currentTab == GavetaTab.AI_CHAT && p < 0.5f,
                                        enabled = isNavInteractive,
                                        animationsEnabled = animationsEnabled,
                                        contentColor = extended.dockContent,
                                        mutedColor = extended.dockContentMuted,
                                        indicatorColor = extended.dockIndicator,
                                        tag = "nav_chat",
                                        onClick = { onSelectTab(GavetaTab.AI_CHAT) },
                                    )
                                }

                                DockNavBarItem(
                                    label = stringResource(R.string.nav_settings),
                                    outlineRes = R.drawable.solar_settings_outline,
                                    boldRes = R.drawable.solar_settings_bold,
                                    selected = currentTab == GavetaTab.SETTINGS && p < 0.5f,
                                    enabled = isNavInteractive,
                                    animationsEnabled = animationsEnabled,
                                    contentColor = extended.dockContent,
                                    mutedColor = extended.dockContentMuted,
                                    indicatorColor = extended.dockIndicator,
                                    tag = "nav_settings",
                                    onClick = { onSelectTab(GavetaTab.SETTINGS) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockAddActionPill(
    progress: Float,
    enabled: Boolean,
    fullWidth: Boolean,
    inDockRow: Boolean,
    isDark: Boolean,
    dockContainerColor: Color,
    dockSurfaceColor: Color,
    dockContentColor: Color,
    dockPillActiveColor: Color,
    blurEnabled: Boolean,
    blurState: BackdropBlurState?,
    testTag: String,
    onClick: () -> Unit,
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    val visualAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.36f,
        animationSpec = tween(durationMillis = DOCK_ICON_TRANSITION_MS, easing = EmphasizedEasing),
        label = "dock_add_enabled_alpha",
    )
    val restingPillColor = if (isDark) GavetaSoftWhite else dockSurfaceColor
    val expandedPillColor = if (inDockRow) dockSurfaceColor else dockPillActiveColor
    val pillColor = lerp(restingPillColor, expandedPillColor, safeProgress)
    val iconTint =
        lerp(
            if (isDark) dockContainerColor else dockContentColor,
            if (inDockRow) {
                dockContentColor
            } else if (isDark) {
                dockContainerColor
            } else {
                GavetaSoftWhite
            },
            safeProgress,
        )
    val sizeModifier =
        when {
            fullWidth -> Modifier.fillMaxWidth().height(54.dp)
            inDockRow -> Modifier.width(62.dp).height(42.dp)
            else -> Modifier.size(54.dp)
        }
    val shadowCornerRadius = if (inDockRow) 21.dp else 27.dp
    val isCircularShadow = !fullWidth && !inDockRow

    Box(
        modifier =
            Modifier
                .minimumInteractiveComponentSize()
                .then(sizeModifier)
                .graphicsLayer { alpha = visualAlpha }
                .then(
                    if (enabled) {
                        Modifier.neutralFloatingShadow(
                            cornerRadius = shadowCornerRadius,
                            isCircle = isCircularShadow,
                        )
                    } else {
                        Modifier
                    },
                ).clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        FloatingPillBackdrop(
            blurState = blurState,
            blurEnabled = blurEnabled,
            fallbackCanvasColor = dockContainerColor,
            shape = CircleShape,
            blurRadiusDp = 16.dp,
            overlayColor = pillColor.copy(alpha = if (isDark) 0.92f else 0.86f),
            solidFallbackColor = pillColor,
            modifier = Modifier.matchParentSize(),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.solar_add_outline),
                contentDescription =
                    if (safeProgress >= 0.5f) {
                        stringResource(R.string.action_close)
                    } else {
                        stringResource(R.string.nav_add)
                    },
                tint = iconTint,
                modifier =
                    Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = 45f * safeProgress },
            )
            if (fullWidth) {
                Text(
                    text = stringResource(R.string.nav_add),
                    style = MaterialTheme.typography.titleMedium,
                    color = iconTint,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun RowScope.DockNavBarItem(
    label: String,
    @DrawableRes outlineRes: Int,
    @DrawableRes boldRes: Int,
    selected: Boolean,
    enabled: Boolean,
    animationsEnabled: Boolean,
    contentColor: Color,
    mutedColor: Color,
    indicatorColor: Color,
    tag: String,
    onClick: () -> Unit,
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected && animationsEnabled) 1.08f else 1f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "dock_nav_scale_$tag",
    )
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        alwaysShowLabel = false,
        icon = {
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    if (animationsEnabled) {
                        fadeIn(tween(DOCK_ICON_TRANSITION_MS, easing = EmphasizedEasing)) togetherWith
                            fadeOut(tween(DOCK_ICON_TRANSITION_MS, easing = EmphasizedEasing))
                    } else {
                        fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith fadeOut(tween(REDUCED_MOTION_FADE_MS))
                    }
                },
                modifier =
                    Modifier.graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
                label = "dock_nav_icon_$tag",
            ) { isSelected ->
                Icon(
                    painter = painterResource(if (isSelected) boldRes else outlineRes),
                    contentDescription = label,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = contentColor,
                unselectedIconColor = mutedColor,
                selectedTextColor = contentColor,
                unselectedTextColor = mutedColor,
                indicatorColor = indicatorColor,
            ),
        modifier = Modifier.testTag(tag),
    )
}

@Composable
private fun MorphingUpperSlot(
    progress: Float,
    searchContent: @Composable () -> Unit,
    sheetContent: @Composable () -> Unit,
) {
    val safeP = progress.coerceIn(0f, 1f)
    val searchAlpha = (1f - (safeP / 0.55f)).coerceIn(0f, 1f)
    val sheetAlpha = ((safeP - 0.15f) / 0.70f).coerceIn(0f, 1f)

    Layout(
        modifier =
            Modifier
                .fillMaxWidth()
                .clipToBounds(),
        contents = listOf(searchContent, sheetContent),
    ) { (searchMeasurables, sheetMeasurables), constraints ->
        val loose = constraints.copy(minHeight = 0)
        val searchPlaceable = searchMeasurables.first().measure(loose)
        val sheetPlaceable = sheetMeasurables.first().measure(loose)

        val currentHeight =
            (searchPlaceable.height + (sheetPlaceable.height - searchPlaceable.height) * safeP)
                .roundToInt()
                .coerceAtLeast(0)

        layout(constraints.maxWidth, currentHeight) {
            if (searchAlpha > 0f) {
                searchPlaceable.placeRelativeWithLayer(
                    x = 0,
                    y = currentHeight - searchPlaceable.height,
                ) {
                    alpha = searchAlpha
                }
            }
            if (sheetAlpha > 0f) {
                sheetPlaceable.placeRelativeWithLayer(
                    x = 0,
                    y = currentHeight - sheetPlaceable.height,
                ) {
                    alpha = sheetAlpha
                }
            }
        }
    }
}

private enum class DockUpperMode {
    SEARCH_WITH_ADD,
    SEARCH_ONLY,
    ADD_ONLY_FULL,
    SELECTION,
    CHAT,
    HIDDEN,
}

@Composable
private fun ChatComposerDockSlot(
    isResponding: Boolean,
    enabled: Boolean,
    blurEnabled: Boolean,
    blurState: BackdropBlurState?,
    isDark: Boolean,
    accentColor: Color,
    dockBorderColor: Color,
    contentColor: Color,
    mutedColor: Color,
    onSendMessage: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var draft by remember { mutableStateOf("") }
    val canSend = draft.isNotBlank() && !isResponding && enabled

    val pillBg =
        if (isDark) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surface
        }

    fun submit() {
        val trimmed = draft.trim()
        if (trimmed.isNotEmpty() && !isResponding && enabled) {
            draft = ""
            onSendMessage(trimmed)
            focusManager.clearFocus()
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, dockBorderColor.copy(alpha = if (isDark) 0.55f else 0.72f)),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .neutralFloatingShadow(cornerRadius = 27.dp, isCircle = false)
                    .clip(CircleShape)
                    .testTag("dock_chat_composer"),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                FloatingPillBackdrop(
                    blurState = blurState,
                    blurEnabled = blurEnabled,
                    fallbackCanvasColor = pillBg,
                    shape = CircleShape,
                    blurRadiusDp = 20.dp,
                    overlayColor = pillBg.copy(alpha = if (isDark) 0.78f else 0.80f),
                    solidFallbackColor = pillBg,
                    modifier = Modifier.matchParentSize(),
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(start = 20.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Pergunte sobre seus arquivos…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { if (enabled) draft = it },
                            enabled = enabled,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = contentColor),
                            cursorBrush = SolidColor(accentColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submit() }),
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_chat_input"),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        enabled = canSend,
                        onClick = { submit() },
                        modifier =
                            Modifier
                                .size(48.dp)
                                .testTag("ai_chat_send_button"),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(38.dp)
                                    .neutralFloatingShadow(isCircle = true)
                                    .clip(CircleShape)
                                    .background(
                                        if (canSend) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isResponding) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = mutedColor,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Enviar mensagem",
                                    tint =
                                        if (canSend) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            mutedColor
                                        },
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpandableDockSearchSlot(
    searchQuery: String,
    searchResults: List<IndexedFileItem>,
    isSearching: Boolean,
    isExpanded: Boolean,
    recentSearches: List<String>,
    searchError: String?,
    enabled: Boolean,
    animationsEnabled: Boolean,
    blurEnabled: Boolean,
    blurState: BackdropBlurState?,
    isDark: Boolean,
    accentColor: Color,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    contentColor: Color,
    mutedColor: Color,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onResultClick: (FileItem) -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            focusRequester.requestFocus()
        } else {
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter =
                if (animationsEnabled) {
                    expandVertically(
                        animationSpec = tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing),
                        expandFrom = Alignment.Bottom,
                    ) + fadeIn(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing))
                } else {
                    fadeIn(tween(REDUCED_MOTION_FADE_MS))
                },
            exit =
                if (animationsEnabled) {
                    shrinkVertically(
                        animationSpec = tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing),
                        shrinkTowards = Alignment.Bottom,
                    ) + fadeOut(tween(EMPHASIZED_DURATION_MS, easing = EmphasizedEasing))
                } else {
                    fadeOut(tween(REDUCED_MOTION_FADE_MS))
                },
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
            ) {
                if (searchQuery.isBlank()) {
                    RecentSearchesPanel(
                        recentSearches = recentSearches,
                        dockSurfaceColor = dockSurfaceColor,
                        dockBorderColor = dockBorderColor,
                        contentColor = contentColor,
                        mutedColor = mutedColor,
                        onSelectRecent = onSelectRecentSearch,
                        onClearRecent = onClearRecentSearches,
                    )
                } else {
                    LiveSearchResultsPanel(
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        isSearching = isSearching,
                        searchError = searchError,
                        dockSurfaceColor = dockSurfaceColor,
                        dockBorderColor = dockBorderColor,
                        contentColor = contentColor,
                        mutedColor = mutedColor,
                        onResultClick = onResultClick,
                    )
                }
            }
        }

        val placeholderText = stringResource(R.string.dock_search_placeholder)
        val searchBg =
            if (isDark) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surface
            }

        // Redesigned M3 Expressive search pill above the dock — paired beside "+" when agent is off
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, dockBorderColor.copy(alpha = if (isDark) 0.55f else 0.72f)),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier =
                    Modifier
                        .weight(1f)
                        .height(54.dp)
                        .neutralFloatingShadow(cornerRadius = 27.dp, isCircle = false)
                        .clip(CircleShape)
                        .clickable(
                            enabled = enabled && !isExpanded,
                            onClick = onOpenSearch,
                        ).testTag("dock_search_bar"),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    FloatingPillBackdrop(
                        blurState = blurState,
                        blurEnabled = blurEnabled,
                        fallbackCanvasColor = searchBg,
                        shape = CircleShape,
                        blurRadiusDp = 20.dp,
                        overlayColor = searchBg.copy(alpha = if (isDark) 0.60f else 0.62f),
                        solidFallbackColor = searchBg,
                        modifier = Modifier.matchParentSize(),
                    )
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clipToBounds(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(start = 18.dp)
                                    .size(20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_search_outline),
                                contentDescription = if (isExpanded) null else placeholderText,
                                tint = if (isExpanded) accentColor else mutedColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        if (isExpanded) {
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp, end = 4.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = placeholderText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = mutedColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { if (enabled) onSearchQueryChange(it) },
                                    enabled = enabled,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = contentColor),
                                    cursorBrush = SolidColor(accentColor),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions =
                                        KeyboardActions(
                                            onSearch = {
                                                onSubmitSearch()
                                                focusManager.clearFocus()
                                            },
                                        ),
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .focusRequester(focusRequester)
                                            .testTag("dock_search_input"),
                                )
                            }
                            IconButton(
                                enabled = enabled,
                                onClick = {
                                    focusManager.clearFocus()
                                    onCloseSearch()
                                },
                                modifier =
                                    Modifier
                                        .padding(end = 4.dp)
                                        .size(48.dp)
                                        .testTag("dock_search_close"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_close_outline),
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = contentColor,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp, end = 18.dp),
                            )
                        }
                    }
                }
            }
            if (trailingAction != null && !isExpanded) {
                trailingAction()
            }
        }
    }
}

@Composable
private fun RecentSearchesPanel(
    recentSearches: List<String>,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    contentColor: Color,
    mutedColor: Color,
    onSelectRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.dock_search_recent),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = mutedColor,
            )
            if (recentSearches.isNotEmpty()) {
                TextButton(
                    onClick = onClearRecent,
                    modifier = Modifier.testTag("search_clear_recent"),
                ) {
                    Text(
                        text = stringResource(R.string.dock_search_clear_recent),
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor.copy(alpha = 0.9f),
                    )
                }
            }
        }

        if (recentSearches.isEmpty()) {
            Text(
                text = stringResource(R.string.dock_search_recent_empty),
                style = MaterialTheme.typography.bodySmall,
                color = mutedColor.copy(alpha = 0.85f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        } else {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                recentSearches.forEach { term ->
                    AssistChip(
                        onClick = { onSelectRecent(term) },
                        label = {
                            Text(
                                text = term,
                                color = contentColor,
                                maxLines = 1,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.solar_history_outline),
                                contentDescription = null,
                                tint = mutedColor,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors =
                            AssistChipDefaults.assistChipColors(
                                containerColor = dockSurfaceColor,
                                labelColor = contentColor,
                            ),
                        border = BorderStroke(1.dp, dockBorderColor.ifUnspecifiedFallback()),
                        shape = CircleShape,
                        modifier = Modifier.testTag("recent_search_${term.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveSearchResultsPanel(
    searchQuery: String,
    searchResults: List<IndexedFileItem>,
    isSearching: Boolean,
    searchError: String?,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    contentColor: Color,
    mutedColor: Color,
    onResultClick: (FileItem) -> Unit,
) {
    when {
        isSearching -> {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = contentColor,
                )
                Text(
                    text = "Filtrando…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                )
            }
        }

        searchError != null -> {
            Text(
                text = searchError,
                style = MaterialTheme.typography.bodyMedium,
                color = mutedColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            )
        }

        searchResults.isEmpty() -> {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_search_off_outline),
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Nenhum item encontrado para \"$searchQuery\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        else -> {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(
                    searchResults,
                    key = { "dock_s|${it.item.sourceId.value}|${it.item.fileId.value}" },
                ) { indexed ->
                    val item = indexed.item
                    val iconRes =
                        when {
                            item.type == FileItemType.DIRECTORY -> R.drawable.solar_folder_outline
                            Formatters.categoryFor(item) == FileCategory.IMAGES -> R.drawable.solar_image_outline
                            Formatters.categoryFor(item) == FileCategory.VIDEOS -> R.drawable.solar_video_outline
                            Formatters.categoryFor(item) == FileCategory.AUDIO -> R.drawable.solar_audio_outline
                            Formatters.categoryFor(item) == FileCategory.ARCHIVES -> R.drawable.solar_archive_outline
                            Formatters.categoryFor(item) == FileCategory.APKS -> R.drawable.solar_apk_outline
                            Formatters.categoryFor(item) == FileCategory.DOCUMENTS -> R.drawable.solar_document_outline
                            else -> R.drawable.solar_file_outline
                        }
                    val meta =
                        buildString {
                            if (item.type == FileItemType.DIRECTORY) {
                                append("Pasta")
                            } else {
                                append(Formatters.formatBytes(item.sizeBytes))
                            }
                            append(" • ")
                            append(indexed.sourceLabel)
                        }

                    Surface(
                        onClick = { onResultClick(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = dockSurfaceColor,
                        border = BorderStroke(1.dp, dockBorderColor.ifUnspecifiedFallback()),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("dock_search_result_${item.fileId.value}"),
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                tint = contentColor.copy(alpha = 0.9f),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mutedColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.solar_chevron_right_outline),
                                contentDescription = null,
                                tint = mutedColor,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ContextualSheetTileSpec(
    @DrawableRes val iconRes: Int,
    val label: String,
    val subtitle: String,
    val shape: Shape,
    val containerColor: Color,
    val onContainerColor: Color,
    val badgeColor: Color,
    val badgeIconColor: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
private fun CreateOrConnectSheetContent(
    interactive: Boolean,
    isDocumentsContext: Boolean,
    isDark: Boolean,
    animationsEnabled: Boolean,
    contentColor: Color,
    onNewFolder: () -> Unit,
    onNewNote: () -> Unit,
    onNewNoteWithType: (NoteFileType) -> Unit,
    onImportFiles: () -> Unit,
    onConnectSaf: () -> Unit,
    showCloseButton: Boolean = true,
    bottomExtraPadding: androidx.compose.ui.unit.Dp = 16.dp,
    navBarBottomPadding: androidx.compose.ui.unit.Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    onCloseSheet: () -> Unit = {},
) {
    val density = LocalDensity.current
    val slideOffsetPx = remember(density) { with(density) { 6.dp.toPx().roundToInt() } }

    // Fixed hue-rotated tonal families (no dynamic color, no pure white)
    val blueContainer = if (isDark) GavetaBluePrimaryContainerDark else GavetaBluePrimaryContainerLight
    val blueOnContainer = if (isDark) GavetaBlueOnPrimaryContainerDark else GavetaBlueOnPrimaryContainerLight
    val blueBadge = if (isDark) GavetaBluePrimaryDark else GavetaBluePrimaryLight
    val blueOnBadge = if (isDark) GavetaBlueOnPrimaryDark else GavetaBlueOnPrimaryLight

    val purpleContainer = if (isDark) GavetaCategoryDocContainerDark else GavetaCategoryDocContainerLight
    val purpleOnContainer = if (isDark) GavetaCategoryOnDocContainerDark else GavetaCategoryOnDocContainerLight
    val purpleBadge = if (isDark) GavetaCategoryDocDark else GavetaCategoryDoc
    val purpleOnBadge = if (isDark) GavetaCategoryDocOnPrimaryDark else GavetaSoftWhite

    val darkBlueContainer = if (isDark) GavetaCategoryVidContainerDark else GavetaCategoryVidContainerLight
    val darkBlueOnContainer = if (isDark) GavetaCategoryOnVidContainerDark else GavetaCategoryOnVidContainerLight
    val darkBlueBadge = if (isDark) GavetaCategoryVidDark else GavetaCategoryVid
    val darkBlueOnBadge = if (isDark) GavetaCategoryVidOnPrimaryDark else GavetaSoftWhite

    val violetContainer = if (isDark) GavetaVioletContainerDark else GavetaVioletContainerLight
    val violetOnContainer = if (isDark) GavetaOnVioletContainerDark else GavetaOnVioletContainerLight
    val violetBadge = if (isDark) GavetaVioletPrimaryDark else GavetaVioletPrimaryLight
    val violetOnBadge = if (isDark) GavetaVioletOnPrimaryDark else GavetaVioletOnPrimaryLight

    val skyBlueContainer = if (isDark) GavetaCategoryNotesContainerDark else GavetaCategoryNotesContainerLight
    val skyBlueOnContainer = if (isDark) GavetaCategoryOnNotesContainerDark else GavetaCategoryOnNotesContainerLight
    val skyBlueBadge = if (isDark) GavetaCategoryNotesDark else GavetaCategoryNotesLight
    val skyBlueOnBadge = if (isDark) GavetaCategoryNotesOnPrimaryDark else GavetaSoftWhite

    val homeTitle = stringResource(R.string.dock_menu_title)
    val docsTitle = "Criar documento"

    val homeTiles =
        listOf(
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_folder_add_outline,
                label = stringResource(R.string.action_create_folder),
                subtitle = "Na origem atual",
                shape = Cookie12Shape,
                containerColor = blueContainer,
                onContainerColor = blueOnContainer,
                badgeColor = blueBadge,
                badgeIconColor = blueOnBadge,
                tag = "sheet_new_folder",
                onClick = onNewFolder,
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_file_add_outline,
                label = stringResource(R.string.action_create_file),
                subtitle = "Arquivo .txt",
                shape = Flower6Shape,
                containerColor = darkBlueContainer,
                onContainerColor = darkBlueOnContainer,
                badgeColor = darkBlueBadge,
                badgeIconColor = darkBlueOnBadge,
                tag = "sheet_new_note",
                onClick = onNewNote,
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_upload_outline,
                label = stringResource(R.string.action_import_files),
                subtitle = "Verificar SHA-256",
                shape = Cookie8Shape,
                containerColor = violetContainer,
                onContainerColor = violetOnContainer,
                badgeColor = violetBadge,
                badgeIconColor = violetOnBadge,
                tag = "sheet_import_files",
                onClick = onImportFiles,
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_folder_outline,
                label = "Conectar pasta",
                subtitle = "Via SAF",
                shape = Clover4Shape,
                containerColor = skyBlueContainer,
                onContainerColor = skyBlueOnContainer,
                badgeColor = skyBlueBadge,
                badgeIconColor = skyBlueOnBadge,
                tag = "sheet_connect_saf",
                onClick = onConnectSaf,
            ),
        )

    val docsTiles =
        listOf(
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_document_outline,
                label = "Arquivo de texto (.txt)",
                subtitle = "Texto simples, sem formatação",
                shape = Cookie12Shape,
                containerColor = blueContainer,
                onContainerColor = blueOnContainer,
                badgeColor = blueBadge,
                badgeIconColor = blueOnBadge,
                tag = "sheet_doc_new_txt",
                onClick = { onNewNoteWithType(NoteFileType.TXT) },
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_rename_outline,
                label = "Markdown (.md)",
                subtitle = "Títulos, negrito, listas e prévia",
                shape = Flower6Shape,
                containerColor = purpleContainer,
                onContainerColor = purpleOnContainer,
                badgeColor = purpleBadge,
                badgeIconColor = purpleOnBadge,
                tag = "sheet_doc_new_md",
                onClick = { onNewNoteWithType(NoteFileType.MD) },
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_file_outline,
                label = "HTML (.html)",
                subtitle = "Editor de código e prévia segura",
                shape = Cookie8Shape,
                containerColor = darkBlueContainer,
                onContainerColor = darkBlueOnContainer,
                badgeColor = darkBlueBadge,
                badgeIconColor = darkBlueOnBadge,
                tag = "sheet_doc_new_html",
                onClick = { onNewNoteWithType(NoteFileType.HTML) },
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_folder_add_outline,
                label = stringResource(R.string.action_create_folder),
                subtitle = "Na origem atual",
                shape = Clover4Shape,
                containerColor = violetContainer,
                onContainerColor = violetOnContainer,
                badgeColor = violetBadge,
                badgeIconColor = violetOnBadge,
                tag = "sheet_doc_new_folder",
                onClick = onNewFolder,
            ),
            ContextualSheetTileSpec(
                iconRes = R.drawable.solar_upload_outline,
                label = stringResource(R.string.action_import_files),
                subtitle = "Verificar SHA-256",
                shape = Cookie12Shape,
                containerColor = skyBlueContainer,
                onContainerColor = skyBlueOnContainer,
                badgeColor = skyBlueBadge,
                badgeIconColor = skyBlueOnBadge,
                tag = "sheet_doc_import_files",
                onClick = onImportFiles,
            ),
        )

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = navBarBottomPadding + bottomExtraPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Centered drag handle
        Box(
            modifier =
                Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Left-aligned contextual title (dismisses via scrim tap, drag down, or back)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            AnimatedContent(
                targetState = if (isDocumentsContext) docsTitle else homeTitle,
                transitionSpec = {
                    if (animationsEnabled) {
                        (
                            fadeIn(tween(260, easing = EmphasizedEasing)) +
                                slideInVertically(tween(260, easing = EmphasizedEasing)) { slideOffsetPx }
                        ) togetherWith
                            (
                                fadeOut(tween(180, easing = EmphasizedEasing)) +
                                    slideOutVertically(tween(180, easing = EmphasizedEasing)) { -slideOffsetPx }
                            )
                    } else {
                        fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith
                            fadeOut(tween(REDUCED_MOTION_FADE_MS))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = "contextual_sheet_title",
            ) { titleText ->
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Wrap-content 2-column card grid placed directly below the title (no fixed max-height gap)
        AnimatedContent(
            targetState = isDocumentsContext,
            contentAlignment = Alignment.TopCenter,
            transitionSpec = {
                if (animationsEnabled) {
                    (
                        fadeIn(tween(280, easing = EmphasizedEasing)) +
                            slideInVertically(tween(280, easing = EmphasizedEasing)) { slideOffsetPx }
                    ) togetherWith
                        (
                            fadeOut(tween(190, easing = EmphasizedEasing)) +
                                slideOutVertically(tween(190, easing = EmphasizedEasing)) { -slideOffsetPx }
                        )
                } else {
                    fadeIn(tween(REDUCED_MOTION_FADE_MS)) togetherWith
                        fadeOut(tween(REDUCED_MOTION_FADE_MS))
                }.using(SizeTransform(clip = false))
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
            label = "contextual_sheet_grid",
        ) { docsMode ->
            ContextualTileGrid(
                tiles = if (docsMode) docsTiles else homeTiles,
                enabled = interactive,
            )
        }
    }
}

@Composable
private fun ContextualTileGrid(
    tiles: List<ContextualSheetTileSpec>,
    enabled: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        tiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowTiles.forEach { spec ->
                    DockActionTile(
                        iconRes = spec.iconRes,
                        label = spec.label,
                        subtitle = spec.subtitle,
                        shape = spec.shape,
                        containerColor = spec.containerColor,
                        onContainerColor = spec.onContainerColor,
                        badgeColor = spec.badgeColor,
                        badgeIconColor = spec.badgeIconColor,
                        enabled = enabled,
                        tag = spec.tag,
                        onClick = spec.onClick,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowTiles.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DockActionTile(
    @DrawableRes iconRes: Int,
    label: String,
    subtitle: String,
    shape: Shape,
    containerColor: Color,
    onContainerColor: Color,
    badgeColor: Color,
    badgeIconColor: Color,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    ElevatedCard(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        colors =
            CardDefaults.elevatedCardColors(
                containerColor = containerColor,
                contentColor = onContainerColor,
                disabledContainerColor = containerColor.copy(alpha = 0.6f),
                disabledContentColor = onContainerColor.copy(alpha = 0.6f),
            ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            modifier
                .expressivePressScale(interactionSource)
                .testTag(tag),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OrganicIconBadge(
                iconRes = iconRes,
                shape = shape,
                containerColor = badgeColor,
                iconTint = badgeIconColor,
                sizeDp = 44,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = onContainerColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = onContainerColor.copy(alpha = 0.80f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SelectionDockBar(
    selectedCount: Int,
    canShare: Boolean,
    canMove: Boolean,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    contentColor: Color,
    mutedColor: Color,
    accentColor: Color,
    onClearSelection: () -> Unit,
    onShare: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    val countLabel =
        if (selectedCount == 1) {
            stringResource(R.string.selection_count_single)
        } else {
            stringResource(R.string.selection_count_plural, selectedCount)
        }

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("dock_selection_bar"),
        shape = CircleShape,
        color = dockSurfaceColor,
        border = BorderStroke(1.dp, dockBorderColor.ifUnspecifiedFallback()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onClearSelection,
                colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("dock_selection_close"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_close_outline),
                    contentDescription = stringResource(R.string.action_clear_selection),
                    modifier = Modifier.size(20.dp),
                )
            }

            Text(
                text = countLabel,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            IconButton(
                onClick = onShare,
                enabled = canShare,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        contentColor = accentColor,
                        disabledContentColor = mutedColor.copy(alpha = 0.45f),
                    ),
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("dock_selection_share"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.action_share),
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(
                onClick = onMove,
                enabled = canMove,
                colors =
                    IconButtonDefaults.iconButtonColors(
                        contentColor = contentColor,
                        disabledContentColor = mutedColor.copy(alpha = 0.45f),
                    ),
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("dock_selection_move"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_move_outline),
                    contentDescription = stringResource(R.string.action_move),
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
                modifier =
                    Modifier
                        .size(48.dp)
                        .testTag("dock_selection_delete"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_trash_outline),
                    contentDescription = stringResource(R.string.action_delete),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun Color.ifUnspecifiedFallback(): Color = if (this == Color.Unspecified) GavetaDockBorder else this
