// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.AppNotification
import com.hellojuicystudio.gaveta.data.CategoryCount
import com.hellojuicystudio.gaveta.data.FileCategory
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.data.HomeChartInsights
import com.hellojuicystudio.gaveta.data.HomeSuggestion
import com.hellojuicystudio.gaveta.data.IndexedFileItem
import com.hellojuicystudio.gaveta.data.LastOpenedFile
import com.hellojuicystudio.gaveta.data.NotificationGroup
import com.hellojuicystudio.gaveta.data.SourceKind
import com.hellojuicystudio.gaveta.data.StorageOverview
import com.hellojuicystudio.gaveta.data.StorageSource
import com.hellojuicystudio.gaveta.data.SuggestionKind
import com.hellojuicystudio.gaveta.ui.components.CategoryDonutChartCard
import com.hellojuicystudio.gaveta.ui.components.Clover4Shape
import com.hellojuicystudio.gaveta.ui.components.Cookie12Shape
import com.hellojuicystudio.gaveta.ui.components.Cookie8Shape
import com.hellojuicystudio.gaveta.ui.components.DynamicGreetingMessage
import com.hellojuicystudio.gaveta.ui.components.DynamicGreetingSlot
import com.hellojuicystudio.gaveta.ui.components.ExpressivePullToRefreshBox
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.GreetingToken
import com.hellojuicystudio.gaveta.ui.components.LargestFilesChartCard
import com.hellojuicystudio.gaveta.ui.components.MorphingCategoryBadge
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.OrganicPillShape
import com.hellojuicystudio.gaveta.ui.components.SquircleShape
import com.hellojuicystudio.gaveta.ui.components.TopScrollFadeEdge
import com.hellojuicystudio.gaveta.ui.components.WeeklyActivityChartCard
import com.hellojuicystudio.gaveta.ui.components.expressiveDepthGradient
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.expressiveSpring
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApk
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryApkDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAud
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryAudDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDoc
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImg
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryRec
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryRecDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVid
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryVidDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZip
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipDark
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.rememberAnimatedCardTitleStyle
import com.hellojuicystudio.gaveta.ui.theme.tabularBold
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MESSAGE_ROTATE_INTERVAL_MS = 4500L
private val LargeCardShape = RoundedCornerShape(28.dp)
private val ActionCardShape = RoundedCornerShape(32.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    sources: List<StorageSource>,
    categoryCounts: List<CategoryCount>,
    homeSuggestions: List<HomeSuggestion>,
    recentFiles: List<IndexedFileItem>,
    emptyFolderCount: Int,
    homeCharts: HomeChartInsights,
    lastOpenedFile: LastOpenedFile?,
    overview: StorageOverview?,
    notifications: List<AppNotification>,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onOpenSuggestion: (HomeSuggestion) -> Unit,
    onOpenLastOpened: () -> Unit,
    onOpenRecentFile: (IndexedFileItem) -> Unit,
    onConnectSafFolder: () -> Unit,
    onImportFiles: () -> Unit,
    isRefreshing: Boolean,
    refreshSucceededEvent: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    val countMap = categoryCounts.associate { it.category to it.count }

    val todayChip =
        remember {
            val fmt = DateTimeFormatter.ofPattern("d 'de' MMM", Locale.forLanguageTag("pt-BR"))
            LocalDate.now().format(fmt)
        }

    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val primaryVolume = overview?.volumes?.firstOrNull()?.capacity
    val usedPercent =
        remember(primaryVolume) {
            val total = primaryVolume?.totalBytes ?: 0L
            val avail = primaryVolume?.availableBytes ?: primaryVolume?.freeBytes ?: 0L
            if (total > 0L) (((total - avail).toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100) else null
        }

    val greetingTitle =
        remember {
            val hour = LocalTime.now().hour
            when {
                hour < 12 -> "Bom dia"
                hour < 18 -> "Boa tarde"
                else -> "Boa noite"
            }
        }

    val folderStateText =
        remember(sources) {
            val revokedCount = sources.count { !it.isAccessible }
            val safCount = sources.count { it.kind == SourceKind.SAF_TREE }
            when {
                revokedCount == 1 -> "1 pasta precisa de permissão."
                revokedCount > 1 -> "$revokedCount pastas precisam de permissão."
                safCount == 0 -> "Espaço do app pronto para uso."
                safCount == 1 -> "1 pasta conectada e pronta."
                else -> "$safCount pastas conectadas e prontas."
            }
        }

    val greetingMessage =
        remember(greetingTitle, sources, todayChip) {
            val revokedCount = sources.count { !it.isAccessible }
            val safCount = sources.count { it.kind == SourceKind.SAF_TREE }
            val secondaryTokens =
                when {
                    revokedCount == 1 ->
                        listOf(
                            GreetingToken.InlineIcon(R.drawable.solar_warning_outline, highlighted = true),
                            GreetingToken.Word("1 pasta", highlighted = true),
                            GreetingToken.Word("precisa de permissão."),
                        )
                    revokedCount > 1 ->
                        listOf(
                            GreetingToken.InlineIcon(R.drawable.solar_warning_outline, highlighted = true),
                            GreetingToken.Word("$revokedCount pastas", highlighted = true),
                            GreetingToken.Word("precisam de permissão."),
                        )
                    safCount == 0 ->
                        listOf(
                            GreetingToken.InlineIcon(R.drawable.solar_folder_open_outline, highlighted = true),
                            GreetingToken.Word("Espaço do app"),
                            GreetingToken.Word("pronto.", highlighted = true),
                        )
                    safCount == 1 ->
                        listOf(
                            GreetingToken.InlineIcon(R.drawable.solar_folder_open_outline, highlighted = true),
                            GreetingToken.Word("1 pasta", highlighted = true),
                            GreetingToken.Word("conectada e pronta."),
                        )
                    else ->
                        listOf(
                            GreetingToken.InlineIcon(R.drawable.solar_folder_open_outline, highlighted = true),
                            GreetingToken.Word("$safCount pastas", highlighted = true),
                            GreetingToken.Word("conectadas e prontas."),
                        )
                }
            DynamicGreetingMessage(
                id = "greeting",
                primaryTokens =
                    listOf(
                        GreetingToken.Word(greetingTitle, highlighted = false),
                        GreetingToken.InlineIcon(R.drawable.solar_folder_open_outline, highlighted = true),
                    ),
                secondaryTokens = secondaryTokens,
                chipLabel = todayChip,
                chipIconRes = R.drawable.solar_calendar_outline,
                isWarning = false,
            )
        }

    // Same single source of truth as NotificationsSheet (no duplicate or hardcoded notices)
    val importantNotices =
        remember(notifications) {
            notifications.map { note ->
                val iconRes =
                    when (note.group) {
                        NotificationGroup.STORAGE -> R.drawable.solar_storage_outline
                        NotificationGroup.CLEANUP -> R.drawable.solar_trash_outline
                        NotificationGroup.IMPORT ->
                            if (note.isWarning) R.drawable.solar_warning_outline else R.drawable.solar_check_circle_outline
                        NotificationGroup.ORIGINS -> R.drawable.solar_warning_outline
                        NotificationGroup.UPDATE -> R.drawable.solar_update_outline
                    }
                DynamicGreetingMessage(
                    id = "notif_${note.id}",
                    primaryTokens =
                        listOf(
                            GreetingToken.InlineIcon(iconRes, highlighted = true),
                            GreetingToken.Word(note.title, highlighted = true),
                        ),
                    secondaryTokens =
                        listOf(
                            GreetingToken.Word(note.detail),
                        ),
                    chipLabel = note.greetingChipLabel ?: note.actionLabel,
                    chipIconRes = if (note.isWarning) R.drawable.solar_warning_outline else iconRes,
                    isWarning = note.isWarning,
                )
            }
        }

    val helpfulTips =
        remember {
            listOf(
                DynamicGreetingMessage(
                    id = "tip_cleanup",
                    primaryTokens =
                        listOf(
                            GreetingToken.Word("Libere espaço", highlighted = true),
                            GreetingToken.InlineIcon(R.drawable.solar_trash_outline, highlighted = true),
                        ),
                    secondaryTokens =
                        listOf(
                            GreetingToken.Word("Apague"),
                            GreetingToken.InlineIcon(R.drawable.solar_image_outline, highlighted = true),
                            GreetingToken.Word("fotos,"),
                            GreetingToken.InlineIcon(R.drawable.solar_video_outline, highlighted = true),
                            GreetingToken.Word("vídeos ou arquivos antigos."),
                        ),
                    chipLabel = "Dica útil",
                    chipIconRes = R.drawable.solar_info_outline,
                    isWarning = false,
                ),
                DynamicGreetingMessage(
                    id = "tip_search",
                    primaryTokens =
                        listOf(
                            GreetingToken.Word("Busca rápida", highlighted = true),
                            GreetingToken.InlineIcon(R.drawable.solar_search_outline, highlighted = true),
                        ),
                    secondaryTokens =
                        listOf(
                            GreetingToken.Word("Filtre por"),
                            GreetingToken.InlineIcon(R.drawable.solar_file_outline, highlighted = true),
                            GreetingToken.Word("nome ou tipo, como"),
                            GreetingToken.Word("pdf ou zip.", highlighted = true),
                        ),
                    chipLabel = "Dica útil",
                    chipIconRes = R.drawable.solar_search_outline,
                    isWarning = false,
                ),
                DynamicGreetingMessage(
                    id = "tip_saf",
                    primaryTokens =
                        listOf(
                            GreetingToken.Word("Controle local", highlighted = true),
                            GreetingToken.InlineIcon(R.drawable.solar_folder_open_outline, highlighted = true),
                        ),
                    secondaryTokens =
                        listOf(
                            GreetingToken.Word("Conecte pastas pelo"),
                            GreetingToken.Word("seletor seguro", highlighted = true),
                            GreetingToken.Word("para ver seus gráficos."),
                        ),
                    chipLabel = "Privacidade local",
                    chipIconRes = R.drawable.solar_folder_outline,
                    isWarning = false,
                ),
            )
        }

    val messages =
        remember(greetingMessage, importantNotices, helpfulTips) {
            buildList {
                add(greetingMessage)
                if (importantNotices.isNotEmpty()) {
                    addAll(importantNotices)
                } else {
                    addAll(helpfulTips)
                }
            }
        }

    var currentMessageIndex by remember(messages.size) { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size, isPaused) {
        if (messages.size <= 1 || isPaused) return@LaunchedEffect
        while (true) {
            delay(MESSAGE_ROTATE_INTERVAL_MS)
            currentMessageIndex = (currentMessageIndex + 1) % messages.size
        }
    }

    val activeMessage = messages.getOrElse(currentMessageIndex) { greetingMessage }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(extended.dockContainer),
    ) {
        // Charcoal (#1C1C1E) content canvas above pure black (#000000) Dock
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
                val collapsedFraction = scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f)
                val density = LocalDensity.current
                val headlineLineHeight = MaterialTheme.typography.headlineLarge.lineHeight
                val bodyLargeLineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                val fixedGreetingHeight =
                    remember(density, headlineLineHeight, bodyLargeLineHeight) {
                        with(density) {
                            (headlineLineHeight * 2).toDp() + 6.dp + (bodyLargeLineHeight * 2).toDp() + 2.dp + 48.dp
                        }
                    }
                val fixedGreetingHeightPx =
                    remember(density, fixedGreetingHeight) {
                        with(density) { (fixedGreetingHeight + 12.dp).toPx() }
                    }
                LaunchedEffect(fixedGreetingHeightPx) {
                    scrollBehavior.state.heightOffsetLimit = -fixedGreetingHeightPx
                }

                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                ) {
                    // Pinned Material 3 TopAppBar driven by exitUntilCollapsedScrollBehavior (solid charcoal, no blur/glass)
                    TopAppBar(
                        title = {
                            Text(
                                text = greetingTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .padding(start = 10.dp)
                                        .graphicsLayer {
                                            alpha = ((collapsedFraction - 0.30f) / 0.70f).coerceIn(0f, 1f)
                                        },
                            )
                        },
                        navigationIcon = {
                            Box(
                                modifier =
                                    Modifier
                                        .padding(start = 16.dp)
                                        .size(44.dp)
                                        .clip(SquircleShape)
                                        .background(extended.brandBlue)
                                        .testTag("home_logo_circle"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "G",
                                    style =
                                        MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                        ),
                                    color = extended.brandBlueOnFill,
                                )
                            }
                        },
                        actions = {
                            val bellInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier.padding(end = 12.dp),
                                contentAlignment = Alignment.TopEnd,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .expressivePressScale(bellInteraction, animationsEnabled)
                                            .minimumInteractiveComponentSize()
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .clickable(
                                                interactionSource = bellInteraction,
                                                indication = null,
                                                onClick = onOpenNotifications,
                                            )
                                            .testTag("home_notifications_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_bell_outline),
                                        contentDescription = stringResource(R.string.home_notifications),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                if (unreadNotificationCount > 0) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .padding(top = 6.dp, end = 6.dp)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .testTag("home_notifications_badge"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.tabularBold().copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        },
                        windowInsets = WindowInsets.statusBars,
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = extended.headerCanvas,
                                scrolledContainerColor = extended.headerCanvas,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                    )

                    // Fixed-height rotating greeting slot that collapses smoothly under the TopAppBar on scroll down
                    val expandFraction = (1f - collapsedFraction).coerceIn(0f, 1f)
                    Layout(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(extended.headerCanvas)
                                .clipToBounds(),
                        content = {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 6.dp)
                                        .height(fixedGreetingHeight)
                                        .graphicsLayer {
                                            alpha = (1f - collapsedFraction * 1.45f).coerceIn(0f, 1f)
                                        }
                                        .pointerInput(messages.size) {
                                            awaitEachGesture {
                                                awaitFirstDown(requireUnconsumed = false)
                                                isPaused = true
                                                waitForUpOrCancellation()
                                                isPaused = false
                                            }
                                        }
                                        .testTag("home_rotating_message"),
                            ) {
                                DynamicGreetingSlot(
                                    message = activeMessage,
                                    animationsEnabled = animationsEnabled,
                                    onChipClick = onOpenNotifications,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        },
                    ) { measurables, constraints ->
                        val placeable = measurables.first().measure(constraints.copy(minHeight = 0))
                        val collapsedHeight = (placeable.height * expandFraction).toInt().coerceAtLeast(0)
                        layout(constraints.maxWidth, collapsedHeight) {
                            if (collapsedHeight > 0) {
                                placeable.placeRelative(0, collapsedHeight - placeable.height)
                            }
                        }
                    }

                    ExpressivePullToRefreshBox(
                        isRefreshing = isRefreshing,
                        refreshSucceededEvent = refreshSucceededEvent,
                        onRefresh = onRefresh,
                        animationsEnabled = animationsEnabled,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                        ) {

                    // 2. Continuar de onde parou — Primary (Blue) tonal role
                    item(key = "home_continue") {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SectionHeader(
                                title = stringResource(R.string.home_continue),
                                accentColor = MaterialTheme.colorScheme.primary,
                            )
                            if (lastOpenedFile != null) {
                                ContinueCard(
                                    lastOpened = lastOpenedFile,
                                    onClick = onOpenLastOpened,
                                )
                            } else {
                                ConnectFolderEmptyCard(onConnectSafFolder = onConnectSafFolder)
                            }
                        }
                    }

                    // 3. Sugestões de limpeza — Tertiary (Violet/Lilac) tonal role
                    item(key = "home_cleanup") {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SectionHeader(
                                title = stringResource(R.string.home_cleanup_suggestions),
                                accentColor = MaterialTheme.colorScheme.tertiary,
                            )
                            if (homeSuggestions.isEmpty()) {
                                ExpressiveEmptySectionCard(
                                    iconRes = R.drawable.solar_check_circle_outline,
                                    shape = Cookie12Shape,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    onContainerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    badgeColor = MaterialTheme.colorScheme.tertiary,
                                    badgeIconColor = MaterialTheme.colorScheme.onTertiary,
                                    title = stringResource(R.string.home_cleanup_empty_title),
                                    subtitle = stringResource(R.string.home_cleanup_empty_subtitle),
                                    tag = "home_cleanup_empty_card",
                                )
                            } else {
                                homeSuggestions.forEach { suggestion ->
                                    CleanupSuggestionCard(
                                        suggestion = suggestion,
                                        onClick = { onOpenSuggestion(suggestion) },
                                    )
                                }
                            }
                        }
                    }

                    // 4. Visão dos arquivos (Gráficos) — Secondary (Teal) + Tertiary (Violet)
                    item(key = "home_charts") {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SectionHeader(
                                title = "Visão dos arquivos",
                                accentColor = MaterialTheme.colorScheme.secondary,
                            )
                            CategoryDonutChartCard(
                                usages = homeCharts.categoryUsages,
                                totalBytes = homeCharts.totalCategorizedBytes,
                                onEmptyAction = onConnectSafFolder,
                            )
                            WeeklyActivityChartCard(
                                points = homeCharts.weeklyActivity,
                                onEmptyAction = onImportFiles,
                            )
                            LargestFilesChartCard(
                                files = homeCharts.largestFiles,
                                onFileClick = onOpenRecentFile,
                                onEmptyAction = onImportFiles,
                            )
                        }
                    }

                    // 5. Arquivos recentes
                    item(key = "home_recent") {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SectionHeader(
                                title = stringResource(R.string.home_recent_files),
                                accentColor = MaterialTheme.colorScheme.primary,
                            )
                            if (recentFiles.isEmpty()) {
                                ExpressiveEmptySectionCard(
                                    iconRes = R.drawable.solar_history_outline,
                                    shape = Flower6Shape,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    onContainerColor = MaterialTheme.colorScheme.onSurface,
                                    badgeColor = MaterialTheme.colorScheme.primary,
                                    badgeIconColor = MaterialTheme.colorScheme.onPrimary,
                                    title = stringResource(R.string.home_recent_empty_title),
                                    subtitle = stringResource(R.string.home_recent_empty_subtitle),
                                    actionLabel = stringResource(R.string.action_import_files),
                                    onAction = onImportFiles,
                                    tag = "home_recent_empty_card",
                                )
                            } else {
                                RecentFilesCard(
                                    files = recentFiles,
                                    onClickFile = onOpenRecentFile,
                                )
                            }
                        }
                    }

                    // 6. Categorias — Connected M3 Expressive ButtonGroup cluster with organic icons and bold counts
                    item(key = "home_categories") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                SectionHeader(
                                    title = stringResource(R.string.home_categories),
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            CategoryButtonGroupStrip(
                                countMap = countMap,
                                onOpenCategory = onOpenCategory,
                            )
                        }
                    }
                    }
                        TopScrollFadeEdge(
                            canvasColor = extended.headerCanvas,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    accentColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 2.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = 6.dp, height = 18.dp)
                    .clip(CircleShape)
                    .background(accentColor),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun DynamicGreetingMessage.primaryTextPlain(): String =
    primaryTokens.filterIsInstance<GreetingToken.Word>().joinToString(" ") { it.text }

private fun DynamicGreetingMessage.secondaryTextPlain(): String =
    secondaryTokens.filterIsInstance<GreetingToken.Word>().joinToString(" ") { it.text }

@Composable
private fun ContinueCard(
    lastOpened: LastOpenedFile,
    onClick: () -> Unit,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val titleStyle = rememberAnimatedCardTitleStyle(interactionSource, animationsEnabled)
    val (iconRes, _) = fileIconAndShape(lastOpened.item)
    val timeText =
        remember(lastOpened.openedAt) {
            val fmt = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("pt-BR"))
            val local = lastOpened.openedAt.atZone(ZoneId.systemDefault())
            "Aberto às ${fmt.format(local)}"
        }

    ElevatedCard(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = LargeCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("home_continue_card"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        onPrimaryColor = MaterialTheme.colorScheme.onPrimary,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                        pulseGlow = true,
                    )
                    .padding(20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrganicIconBadge(
                iconRes = iconRes,
                shape = Flower6Shape,
                containerColor = MaterialTheme.colorScheme.primary,
                iconTint = MaterialTheme.colorScheme.onPrimary,
                sizeDp = 48,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lastOpened.item.name,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$timeText • ${lastOpened.sourceLabel}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onClick,
                shape = CircleShape,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier =
                    Modifier
                        .height(48.dp)
                        .testTag("home_continue_action_button"),
            ) {
                Text(
                    text = stringResource(R.string.home_continue_action),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    painter = painterResource(R.drawable.solar_chevron_right_outline),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ConnectFolderEmptyCard(onConnectSafFolder: () -> Unit) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val titleStyle = rememberAnimatedCardTitleStyle(interactionSource, animationsEnabled)
    ElevatedCard(
        onClick = onConnectSafFolder,
        interactionSource = interactionSource,
        shape = LargeCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("home_continue_empty_card"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        onPrimaryColor = MaterialTheme.colorScheme.onPrimary,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                    )
                    .padding(20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrganicIconBadge(
                iconRes = R.drawable.solar_folder_add_outline,
                shape = Cookie12Shape,
                containerColor = MaterialTheme.colorScheme.primary,
                iconTint = MaterialTheme.colorScheme.onPrimary,
                sizeDp = 48,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.home_continue_empty_title),
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = stringResource(R.string.home_continue_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f),
                )
            }
            Button(
                onClick = onConnectSafFolder,
                shape = CircleShape,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier =
                    Modifier
                        .height(48.dp)
                        .testTag("home_connect_folder_button"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.solar_folder_add_outline),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_continue_empty_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun CleanupSuggestionCard(
    suggestion: HomeSuggestion,
    onClick: () -> Unit,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val titleStyle = rememberAnimatedCardTitleStyle(interactionSource, animationsEnabled)
    val iconRes =
        when (suggestion.kind) {
            SuggestionKind.LARGE_FILES -> R.drawable.solar_storage_outline
            SuggestionKind.DUPLICATES -> R.drawable.solar_copy_outline
            SuggestionKind.RECENT_FILES -> R.drawable.solar_history_outline
        }
    val shape =
        when (suggestion.kind) {
            SuggestionKind.LARGE_FILES -> Cookie12Shape
            SuggestionKind.DUPLICATES -> Flower6Shape
            SuggestionKind.RECENT_FILES -> Cookie12Shape
        }

    ElevatedCard(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = LargeCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("suggestion_${suggestion.kind.name.lowercase()}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        primaryColor = MaterialTheme.colorScheme.tertiary,
                        onPrimaryColor = MaterialTheme.colorScheme.onTertiary,
                        isDark = extended.isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                        pulseGlow = true,
                    )
                    .padding(20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrganicIconBadge(
                iconRes = iconRes,
                shape = shape,
                containerColor = MaterialTheme.colorScheme.tertiary,
                iconTint = MaterialTheme.colorScheme.onTertiary,
                sizeDp = 48,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = suggestion.title,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = suggestion.metricText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.80f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onClick,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                shape = CircleShape,
                modifier =
                    Modifier
                        .height(48.dp)
                        .testTag("suggestion_action_${suggestion.kind.name.lowercase()}"),
            ) {
                Text(
                    text = suggestion.actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveEmptySectionCard(
    @DrawableRes iconRes: Int,
    shape: Shape,
    containerColor: Color,
    onContainerColor: Color,
    badgeColor: Color,
    badgeIconColor: Color,
    title: String,
    subtitle: String,
    tag: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val titleStyle = rememberAnimatedCardTitleStyle(interactionSource, animationsEnabled)
    val isNeutralSurface = containerColor == MaterialTheme.colorScheme.surfaceContainerHigh
    val gradientPrimary = if (isNeutralSurface) MaterialTheme.colorScheme.surfaceContainerHighest else badgeColor
    val gradientOnPrimary = if (isNeutralSurface) MaterialTheme.colorScheme.surfaceContainerLow else badgeIconColor
    val cardModifier =
        Modifier
            .fillMaxWidth()
            .then(if (onAction != null) Modifier.expressivePressScale(interactionSource, animationsEnabled) else Modifier)
            .testTag(tag)
    if (onAction != null) {
        ElevatedCard(
            onClick = onAction,
            interactionSource = interactionSource,
            shape = LargeCardShape,
            colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
            modifier = cardModifier,
        ) {
            ExpressiveEmptySectionCardBody(
                iconRes = iconRes,
                shape = shape,
                containerColor = containerColor,
                onContainerColor = onContainerColor,
                badgeColor = badgeColor,
                badgeIconColor = badgeIconColor,
                gradientPrimary = gradientPrimary,
                gradientOnPrimary = gradientOnPrimary,
                isDark = extended.isDark,
                animationsEnabled = animationsEnabled,
                isPressed = isPressed,
                title = title,
                titleStyle = titleStyle,
                subtitle = subtitle,
                actionLabel = actionLabel,
                onAction = onAction,
            )
        }
    } else {
        ElevatedCard(
            shape = LargeCardShape,
            colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
            modifier = cardModifier,
        ) {
            ExpressiveEmptySectionCardBody(
                iconRes = iconRes,
                shape = shape,
                containerColor = containerColor,
                onContainerColor = onContainerColor,
                badgeColor = badgeColor,
                badgeIconColor = badgeIconColor,
                gradientPrimary = gradientPrimary,
                gradientOnPrimary = gradientOnPrimary,
                isDark = extended.isDark,
                animationsEnabled = animationsEnabled,
                isPressed = false,
                title = title,
                titleStyle = titleStyle,
                subtitle = subtitle,
                actionLabel = null,
                onAction = null,
            )
        }
    }
}

@Composable
private fun ExpressiveEmptySectionCardBody(
    @DrawableRes iconRes: Int,
    shape: Shape,
    containerColor: Color,
    onContainerColor: Color,
    badgeColor: Color,
    badgeIconColor: Color,
    gradientPrimary: Color,
    gradientOnPrimary: Color,
    isDark: Boolean,
    animationsEnabled: Boolean,
    isPressed: Boolean,
    title: String,
    titleStyle: androidx.compose.ui.text.TextStyle,
    subtitle: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .expressiveDepthGradient(
                        containerColor = containerColor,
                        primaryColor = gradientPrimary,
                        onPrimaryColor = gradientOnPrimary,
                        isDark = isDark,
                        animationsEnabled = animationsEnabled,
                        isPressed = isPressed,
                    )
                    .padding(20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrganicIconBadge(
                iconRes = iconRes,
                shape = shape,
                containerColor = badgeColor,
                iconTint = badgeIconColor,
                sizeDp = 48,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = titleStyle,
                    color = onContainerColor,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onContainerColor.copy(alpha = 0.80f),
                )
            }
            if (actionLabel != null && onAction != null) {
                FilledTonalButton(
                    onClick = onAction,
                    shape = CircleShape,
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = badgeColor.copy(alpha = 0.22f),
                            contentColor = onContainerColor,
                        ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

@Composable
private fun RecentFilesCard(
    files: List<IndexedFileItem>,
    onClickFile: (IndexedFileItem) -> Unit,
) {
    val extended = LocalGavetaColors.current
    ElevatedCard(
        shape = LargeCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("home_recent_files_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            files.forEachIndexed { index, indexed ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = if (extended.isDark) 0.35f else 0.18f),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                val animationsEnabled = rememberAnimationsEnabled()
                val interactionSource = remember { MutableInteractionSource() }
                val titleStyle =
                    rememberAnimatedCardTitleStyle(
                        interactionSource = interactionSource,
                        animationsEnabled = animationsEnabled,
                        baseStyle = MaterialTheme.typography.titleMedium,
                    )
                val cat = Formatters.categoryFor(indexed.item) ?: FileCategory.MORE
                val (_, iconRes, lightTint) = categoryMeta(cat)
                val iconTint = categoryTintForMode(cat, extended.isDark, lightTint)
                val subtitle =
                    buildString {
                        append(Formatters.formatBytes(indexed.item.sizeBytes))
                        if (indexed.item.modifiedAt != null) {
                            append(" • ")
                            append(Formatters.formatTimestamp(indexed.item.modifiedAt))
                        } else {
                            append(" • ")
                            append(indexed.sourceLabel)
                        }
                    }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .expressivePressScale(interactionSource, animationsEnabled)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onClickFile(indexed) },
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .testTag("recent_file_${indexed.item.fileId.value}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OrganicIconBadge(
                        iconRes = iconRes,
                        shape = categoryOrganicShape(cat),
                        containerColor = iconTint.copy(alpha = 0.18f),
                        iconTint = iconTint,
                        sizeDp = 42,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = indexed.item.name,
                            style = titleStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.solar_chevron_right_outline),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryButtonGroupStrip(
    countMap: Map<FileCategory, Int>,
    onOpenCategory: (FileCategory) -> Unit,
) {
    val entries = FileCategory.entries
    val animationsEnabled = rememberAnimationsEnabled()

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.testTag("home_categories_strip"),
    ) {
        itemsIndexed(entries, key = { _, cat -> cat.name }) { index, category ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val (labelRes, iconRes, _) = categoryMeta(category)
            val (containerColor, onContainerColor, badgeBg, badgeFg) = categoryExpressiveColors(category)

            val isFirst = index == 0
            val isLast = index == entries.lastIndex
            val innerCorner by animateDpAsState(
                targetValue = if (isPressed) 28.dp else 12.dp,
                animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
                label = "cat_btn_corner_${category.name}",
            )
            val startRadius = if (isFirst) 28.dp else innerCorner
            val endRadius = if (isLast) 28.dp else innerCorner
            val itemShape =
                RoundedCornerShape(
                    topStart = startRadius,
                    bottomStart = startRadius,
                    topEnd = endRadius,
                    bottomEnd = endRadius,
                )

            val extended = LocalGavetaColors.current
            Surface(
                onClick = { onOpenCategory(category) },
                interactionSource = interactionSource,
                shape = itemShape,
                color = Color.Transparent,
                modifier =
                    Modifier
                        .expressivePressScale(interactionSource, animationsEnabled)
                        .testTag("category_${category.name.lowercase()}"),
            ) {
                Row(
                    modifier =
                        Modifier
                            .expressiveDepthGradient(
                                containerColor = containerColor,
                                primaryColor = badgeBg,
                                onPrimaryColor = badgeFg,
                                isDark = extended.isDark,
                                animationsEnabled = animationsEnabled,
                                isPressed = isPressed,
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MorphingCategoryBadge(
                        iconRes = iconRes,
                        containerColor = badgeBg,
                        iconTint = badgeFg,
                        morphedToCircle = isPressed,
                        sizeDp = 38,
                        animationsEnabled = animationsEnabled,
                    )
                    Column {
                        Text(
                            text = (countMap[category] ?: 0).toString(),
                            style = MaterialTheme.typography.titleLarge.tabularBold().copy(fontSize = 20.sp),
                            color = onContainerColor,
                            maxLines = 1,
                        )
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = onContainerColor.copy(alpha = 0.82f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryRoleColors(
    val container: Color,
    val onContainer: Color,
    val badgeBg: Color,
    val badgeFg: Color,
)

@Composable
private fun categoryExpressiveColors(category: FileCategory): CategoryRoleColors {
    val family = categoryTonalFamily(category, LocalGavetaColors.current.isDark)
    return CategoryRoleColors(
        container = family.container,
        onContainer = family.onContainer,
        badgeBg = family.primary,
        badgeFg = family.onPrimary,
    )
}

private fun categoryOrganicShape(category: FileCategory): Shape =
    when (category) {
        FileCategory.IMAGES -> Cookie8Shape
        FileCategory.VIDEOS -> OrganicPillShape
        FileCategory.AUDIO -> Flower6Shape
        FileCategory.DOCUMENTS -> SquircleShape
        FileCategory.ARCHIVES -> Clover4Shape
        FileCategory.APKS -> Cookie12Shape
        FileCategory.RECENT -> SquircleShape
        FileCategory.MORE -> Flower6Shape
    }

private fun fileIconAndShape(item: FileItem): Pair<Int, Shape> {
    val category = Formatters.categoryFor(item) ?: FileCategory.MORE
    val (_, iconRes, _) = categoryMeta(category)
    return iconRes to categoryOrganicShape(category)
}

private fun categoryTintForMode(
    category: FileCategory,
    isDark: Boolean,
    lightFallback: Color,
): Color =
    if (!isDark) {
        lightFallback
    } else {
        when (category) {
            FileCategory.RECENT -> GavetaCategoryRecDark
            FileCategory.DOCUMENTS -> GavetaCategoryDocDark
            FileCategory.IMAGES -> GavetaCategoryImgDark
            FileCategory.VIDEOS -> GavetaCategoryVidDark
            FileCategory.AUDIO -> GavetaCategoryAudDark
            FileCategory.ARCHIVES -> GavetaCategoryZipDark
            FileCategory.APKS -> GavetaCategoryApkDark
            FileCategory.MORE -> GavetaCategoryRecDark
        }
    }

fun categoryMeta(category: FileCategory): Triple<Int, Int, Color> =
    when (category) {
        FileCategory.RECENT -> Triple(R.string.cat_recent, R.drawable.solar_history_outline, GavetaCategoryRec)
        FileCategory.DOCUMENTS -> Triple(R.string.cat_documents, R.drawable.solar_document_outline, GavetaCategoryDoc)
        FileCategory.IMAGES -> Triple(R.string.cat_images, R.drawable.solar_image_outline, GavetaCategoryImg)
        FileCategory.VIDEOS -> Triple(R.string.cat_videos, R.drawable.solar_video_outline, GavetaCategoryVid)
        FileCategory.AUDIO -> Triple(R.string.cat_audio, R.drawable.solar_audio_outline, GavetaCategoryAud)
        FileCategory.ARCHIVES -> Triple(R.string.cat_archives, R.drawable.solar_archive_outline, GavetaCategoryZip)
        FileCategory.APKS -> Triple(R.string.cat_apks, R.drawable.solar_apk_outline, GavetaCategoryApk)
        FileCategory.MORE -> Triple(R.string.cat_more, R.drawable.solar_more_outline, GavetaCategoryRec)
    }
