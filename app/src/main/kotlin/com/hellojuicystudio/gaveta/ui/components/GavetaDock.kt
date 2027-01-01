// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.animation.ValueAnimator
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.ui.DockSheetState
import com.hellojuicystudio.gaveta.ui.GavetaTab
import com.hellojuicystudio.gaveta.ui.theme.GavetaDockBorder
import com.hellojuicystudio.gaveta.ui.theme.GavetaDockIconInactive
import com.hellojuicystudio.gaveta.ui.theme.GavetaDockPillWhite
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import kotlin.math.roundToInt

const val DOCK_EXPAND_DURATION_MS = 300
const val SEARCH_EXPAND_DURATION_MS = 250
private const val DOCK_ICON_TRANSITION_MS = 200
val DockEaseOutEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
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
    isSearchShrunk: Boolean,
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
                expressiveSpring<Float>()
            } else {
                snap()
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

    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(FixedDockShape),
        shape = FixedDockShape,
        color = extended.dockContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
            ) {
                MorphingUpperSlot(
                    progress = p,
                    searchContent = {
                        AnimatedContent(
                            targetState = selectedCount > 0,
                            transitionSpec = {
                                if (animationsEnabled) {
                                    (fadeIn(tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing)) +
                                        expandVertically(
                                            animationSpec = tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing),
                                            expandFrom = Alignment.Bottom,
                                        )) togetherWith
                                        (fadeOut(tween(180, easing = DockEaseOutEasing)) +
                                            shrinkVertically(
                                                animationSpec = tween(180, easing = DockEaseOutEasing),
                                                shrinkTowards = Alignment.Bottom,
                                            ))
                                } else {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                }
                            },
                            label = "dock_upper_mode",
                        ) { isSelecting ->
                            if (isSelecting) {
                                SelectionDockBar(
                                    selectedCount = selectedCount,
                                    canShare = canShareSelected,
                                    canMove = canMoveSelected,
                                    dockSurfaceColor = extended.dockSurface,
                                    dockBorderColor = extended.dockBorder,
                                    accentColor = extended.dockTileAccent,
                                    onClearSelection = onClearSelection,
                                    onShare = onShareSelected,
                                    onMove = onMoveSelected,
                                    onDelete = onDeleteSelected,
                                )
                            } else {
                                ExpandableDockSearchSlot(
                                    searchQuery = searchQuery,
                                    searchResults = searchResults,
                                    isSearching = isSearching,
                                    isExpanded = isSearchExpanded && isSearchInteractive,
                                    isShrunk = isSearchShrunk && !isSearchExpanded,
                                    recentSearches = recentSearches,
                                    searchError = searchError,
                                    enabled = isSearchInteractive,
                                    animationsEnabled = animationsEnabled,
                                    accentColor = extended.dockTileAccent,
                                    dockSurfaceColor = extended.dockSurface,
                                    dockBorderColor = extended.dockBorder,
                                    onOpenSearch = onOpenSearch,
                                    onCloseSearch = onCloseSearch,
                                    onSearchQueryChange = onSearchQueryChange,
                                    onSubmitSearch = onSubmitSearch,
                                    onSelectRecentSearch = onSelectRecentSearch,
                                    onClearRecentSearches = onClearRecentSearches,
                                    onResultClick = onSearchResultClick,
                                )
                            }
                        }
                    },
                    sheetContent = {
                        CreateOrConnectSheetContent(
                            interactive = isSheetInteractive,
                            monoAccent = extended.dockTileAccent,
                            dockSurfaceColor = extended.dockSurface,
                            dockBorderColor = extended.dockBorder,
                            onNewFolder = onNewFolder,
                            onNewNote = onNewNote,
                            onImportFiles = onImportFiles,
                            onConnectSaf = onConnectSaf,
                        )
                    },
                )

                // Material 3 NavigationBar + NavigationBarItem with centered fixed + / X pill
                NavigationBar(
                    containerColor = extended.dockContainer,
                    contentColor = Color.White,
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
                        tag = "nav_files",
                        onClick = { onSelectTab(GavetaTab.FILES) },
                    )

                    // Fixed centered + pill rotating 45 deg into X in place
                    Box(
                        modifier = Modifier.weight(1.15f),
                        contentAlignment = Alignment.Center,
                    ) {
                        val pillColor = lerp(GavetaDockPillWhite, extended.dockPillActive, p.coerceIn(0f, 1f))
                        Box(
                            modifier =
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .width(62.dp)
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .background(pillColor)
                                    .clickable(enabled = isNavInteractive, onClick = onToggleSheet)
                                    .testTag("nav_add_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.solar_add_outline),
                                contentDescription =
                                    if (p >= 0.5f) {
                                        stringResource(R.string.action_close)
                                    } else {
                                        stringResource(R.string.nav_add)
                                    },
                                tint = extended.dockContainer,
                                modifier =
                                    Modifier
                                        .size(24.dp)
                                        .graphicsLayer { rotationZ = 45f * p },
                            )
                        }
                    }

                    DockNavBarItem(
                        label = stringResource(R.string.nav_charts),
                        outlineRes = R.drawable.solar_pie_chart_outline,
                        boldRes = R.drawable.solar_pie_chart_bold,
                        selected = currentTab == GavetaTab.CHARTS && p < 0.5f,
                        enabled = isNavInteractive,
                        animationsEnabled = animationsEnabled,
                        tag = "nav_charts",
                        onClick = { onSelectTab(GavetaTab.CHARTS) },
                    )
                    DockNavBarItem(
                        label = stringResource(R.string.nav_settings),
                        outlineRes = R.drawable.solar_settings_outline,
                        boldRes = R.drawable.solar_settings_bold,
                        selected = currentTab == GavetaTab.SETTINGS && p < 0.5f,
                        enabled = isNavInteractive,
                        animationsEnabled = animationsEnabled,
                        tag = "nav_settings",
                        onClick = { onSelectTab(GavetaTab.SETTINGS) },
                    )
                }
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
                        (fadeIn(tween(DOCK_ICON_TRANSITION_MS, easing = DockEaseOutEasing)) +
                            scaleIn(
                                animationSpec = tween(DOCK_ICON_TRANSITION_MS, easing = DockEaseOutEasing),
                                initialScale = 0.90f,
                            )) togetherWith
                            (fadeOut(tween(DOCK_ICON_TRANSITION_MS, easing = DockEaseOutEasing)) +
                                scaleOut(
                                    animationSpec = tween(DOCK_ICON_TRANSITION_MS, easing = DockEaseOutEasing),
                                    targetScale = 0.90f,
                                ))
                    } else {
                        fadeIn(tween(150)) togetherWith fadeOut(tween(150))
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
                selectedIconColor = Color.White,
                unselectedIconColor = GavetaDockIconInactive,
                selectedTextColor = Color.White,
                unselectedTextColor = GavetaDockIconInactive,
                indicatorColor = Color.White.copy(alpha = 0.14f),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpandableDockSearchSlot(
    searchQuery: String,
    searchResults: List<IndexedFileItem>,
    isSearching: Boolean,
    isExpanded: Boolean,
    isShrunk: Boolean,
    recentSearches: List<String>,
    searchError: String?,
    enabled: Boolean,
    animationsEnabled: Boolean,
    accentColor: Color,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onResultClick: (FileItem) -> Unit,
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
                        animationSpec = tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing),
                        expandFrom = Alignment.Bottom,
                    ) + fadeIn(tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing))
                } else {
                    fadeIn(snap())
                },
            exit =
                if (animationsEnabled) {
                    shrinkVertically(
                        animationSpec = tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing),
                        shrinkTowards = Alignment.Bottom,
                    ) + fadeOut(tween(180, easing = DockEaseOutEasing))
                } else {
                    fadeOut(snap())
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
                        onResultClick = onResultClick,
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val targetWidth = if (isShrunk && !isExpanded) 48.dp else maxWidth
            val animatedWidth by animateDpAsState(
                targetValue = targetWidth,
                animationSpec =
                    if (animationsEnabled) {
                        tween(SEARCH_EXPAND_DURATION_MS, easing = DockEaseOutEasing)
                    } else {
                        snap()
                    },
                label = "m3_search_width",
            )

            if (isShrunk && !isExpanded && animatedWidth <= 64.dp) {
                Box(
                    modifier =
                        Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(dockSurfaceColor)
                            .clickable(enabled = enabled, onClick = onOpenSearch)
                            .testTag("dock_search_collapsed"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_search_outline),
                        contentDescription = stringResource(R.string.dock_search_placeholder),
                        tint = GavetaDockIconInactive,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                // Material 3 SearchBar full-width at rest; smoothly collapses when scrolled down
                SearchBar(
                    modifier =
                        Modifier
                            .width(animatedWidth)
                            .clip(CircleShape)
                            .background(dockSurfaceColor)
                            .testTag("dock_search_bar"),
                    inputField = {
                        SearchBarDefaults.InputField(
                            query = searchQuery,
                            onQueryChange = { if (enabled) onSearchQueryChange(it) },
                            onSearch = {
                                onSubmitSearch()
                                focusManager.clearFocus()
                            },
                            expanded = isExpanded,
                            onExpandedChange = { wantExpand ->
                                if (wantExpand && enabled) {
                                    onOpenSearch()
                                }
                            },
                            enabled = enabled,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.dock_search_placeholder),
                                    color = GavetaDockIconInactive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.solar_search_outline),
                                    contentDescription = null,
                                    tint = if (isExpanded) Color.White else GavetaDockIconInactive,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailingIcon =
                                if (isExpanded) {
                                    {
                                        IconButton(
                                            enabled = enabled,
                                            onClick = {
                                                focusManager.clearFocus()
                                                onCloseSearch()
                                            },
                                            modifier = Modifier.testTag("dock_search_close"),
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.solar_close_outline),
                                                contentDescription = stringResource(R.string.action_close),
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                } else {
                                    null
                                },
                            colors =
                                SearchBarDefaults.inputFieldColors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = accentColor,
                                    focusedContainerColor = dockSurfaceColor,
                                    unfocusedContainerColor = dockSurfaceColor,
                                    disabledContainerColor = dockSurfaceColor,
                                    focusedLeadingIconColor = Color.White,
                                    unfocusedLeadingIconColor = GavetaDockIconInactive,
                                    focusedTrailingIconColor = Color.White,
                                    unfocusedTrailingIconColor = GavetaDockIconInactive,
                                    focusedPlaceholderColor = GavetaDockIconInactive,
                                    unfocusedPlaceholderColor = GavetaDockIconInactive,
                                ),
                            modifier =
                                Modifier
                                    .focusRequester(focusRequester)
                                    .testTag("dock_search_input"),
                        )
                    },
                    expanded = false,
                    onExpandedChange = { wantExpand ->
                        if (wantExpand && enabled) onOpenSearch()
                    },
                    shape = CircleShape,
                    colors =
                        SearchBarDefaults.colors(
                            containerColor = dockSurfaceColor,
                            dividerColor = Color.Transparent,
                        ),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    windowInsets = WindowInsets(0.dp),
                ) {}
            }
        }
    }
}

@Composable
private fun RecentSearchesPanel(
    recentSearches: List<String>,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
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
                color = GavetaDockIconInactive,
            )
            if (recentSearches.isNotEmpty()) {
                TextButton(
                    onClick = onClearRecent,
                    modifier = Modifier.testTag("search_clear_recent"),
                ) {
                    Text(
                        text = stringResource(R.string.dock_search_clear_recent),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }

        if (recentSearches.isEmpty()) {
            Text(
                text = stringResource(R.string.dock_search_recent_empty),
                style = MaterialTheme.typography.bodySmall,
                color = GavetaDockIconInactive.copy(alpha = 0.85f),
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
                                color = Color.White,
                                maxLines = 1,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.solar_history_outline),
                                contentDescription = null,
                                tint = GavetaDockIconInactive,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors =
                            AssistChipDefaults.assistChipColors(
                                containerColor = dockSurfaceColor,
                                labelColor = Color.White,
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
                    color = Color.White,
                )
                Text(
                    text = "Filtrando…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GavetaDockIconInactive,
                )
            }
        }
        searchError != null -> {
            Text(
                text = searchError,
                style = MaterialTheme.typography.bodyMedium,
                color = GavetaDockIconInactive,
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
                    tint = GavetaDockIconInactive,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Nenhum item encontrado para \"$searchQuery\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GavetaDockIconInactive,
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
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GavetaDockIconInactive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.solar_chevron_right_outline),
                                contentDescription = null,
                                tint = GavetaDockIconInactive,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOrConnectSheetContent(
    interactive: Boolean,
    monoAccent: Color,
    dockSurfaceColor: Color,
    dockBorderColor: Color,
    onNewFolder: () -> Unit,
    onNewNote: () -> Unit,
    onImportFiles: () -> Unit,
    onConnectSaf: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.dock_menu_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DockActionTile(
                iconRes = R.drawable.solar_folder_add_outline,
                label = stringResource(R.string.action_create_folder),
                subtitle = "Na origem atual",
                shape = Cookie12Shape,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                badgeColor = MaterialTheme.colorScheme.primary,
                badgeIconColor = MaterialTheme.colorScheme.onPrimary,
                enabled = interactive,
                tag = "sheet_new_folder",
                onClick = onNewFolder,
                modifier = Modifier.weight(1f),
            )
            DockActionTile(
                iconRes = R.drawable.solar_file_add_outline,
                label = stringResource(R.string.action_create_file),
                subtitle = "Arquivo .txt",
                shape = Flower6Shape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                badgeColor = MaterialTheme.colorScheme.secondary,
                badgeIconColor = MaterialTheme.colorScheme.onSecondary,
                enabled = interactive,
                tag = "sheet_new_note",
                onClick = onNewNote,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DockActionTile(
                iconRes = R.drawable.solar_upload_outline,
                label = stringResource(R.string.action_import_files),
                subtitle = "Verificar SHA-256",
                shape = Cookie12Shape,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                badgeColor = MaterialTheme.colorScheme.tertiary,
                badgeIconColor = MaterialTheme.colorScheme.onTertiary,
                enabled = interactive,
                tag = "sheet_import_files",
                onClick = onImportFiles,
                modifier = Modifier.weight(1f),
            )
            DockActionTile(
                iconRes = R.drawable.solar_folder_outline,
                label = stringResource(R.string.action_connect_saf),
                subtitle = "Via SAF",
                shape = Flower6Shape,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                badgeColor = MaterialTheme.colorScheme.primary,
                badgeIconColor = MaterialTheme.colorScheme.onPrimary,
                enabled = interactive,
                tag = "sheet_connect_saf",
                onClick = onConnectSaf,
                modifier = Modifier.weight(1f),
            )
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
                    .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OrganicIconBadge(
                iconRes = iconRes,
                shape = shape,
                containerColor = badgeColor,
                iconTint = badgeIconColor,
                sizeDp = 48,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = onContainerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = onContainerColor.copy(alpha = 0.80f),
                    maxLines = 1,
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
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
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
                color = Color.White,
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
                        disabledContentColor = GavetaDockIconInactive.copy(alpha = 0.45f),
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
                        contentColor = Color.White,
                        disabledContentColor = GavetaDockIconInactive.copy(alpha = 0.45f),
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
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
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

private fun Color.ifUnspecifiedFallback(): Color =
    if (this == Color.Unspecified) GavetaDockBorder else this
