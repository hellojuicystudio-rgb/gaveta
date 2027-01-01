// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.data.AiChatMessage
import com.hellojuicystudio.gaveta.data.AiProposedAction
import com.hellojuicystudio.gaveta.ui.AiChatSession
import com.hellojuicystudio.gaveta.ui.components.EmphasizedEasing
import com.hellojuicystudio.gaveta.ui.components.GavetaHeaderTonalIconButton
import com.hellojuicystudio.gaveta.ui.components.REDUCED_MOTION_FADE_MS
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.neutralFloatingShadow
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaBluePrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaBlueSolidFill
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaVioletPrimaryLight
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

private const val GRADIENT_CYCLE_DURATION_MS = 7000
private const val GRADIENT_STATE_TRANSITION_MS = 900
private const val SIDEBAR_WIDTH_DP = 304
private const val SIDEBAR_ANIMATION_MS = 280
private const val SIDEBAR_SCRIM_ALPHA = 0.40f

private data class AiSuggestionPrompt(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val icon: ImageVector,
)

@Composable
fun AiChatScreen(
    messages: List<AiChatMessage>,
    isResponding: Boolean,
    isPlaceholderMode: Boolean,
    userName: String,
    onSendMessage: (String) -> Unit,
    onApplyAction: (AiProposedAction) -> Unit,
    onOpenSidebar: () -> Unit,
    onNewChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerClearance = statusBarTop + 68.dp
    val isDarkCanvas = extended.headerCanvas.luminance() < 0.5f

    val suggestions =
        remember {
            listOf(
                AiSuggestionPrompt(
                    title = "Resumo dos arquivos",
                    subtitle = "Veja como suas categorias estão distribuídas",
                    prompt = "Resumo dos meus arquivos",
                    icon = Icons.Rounded.AutoAwesome,
                ),
                AiSuggestionPrompt(
                    title = "Sugestões de limpeza",
                    subtitle = "Encontre itens grandes e pastas vazias",
                    prompt = "Sugestões de limpeza",
                    icon = Icons.Rounded.CleaningServices,
                ),
                AiSuggestionPrompt(
                    title = "Organizar documentos",
                    subtitle = "Ideias de pastas para seus textos e PDFs",
                    prompt = "Organizar documentos",
                    icon = Icons.Rounded.FolderOpen,
                ),
                AiSuggestionPrompt(
                    title = "Ver fotos e vídeos",
                    subtitle = "Acesse rapidamente suas mídias recentes",
                    prompt = "Ver fotos e vídeos",
                    icon = Icons.Rounded.PhotoLibrary,
                ),
            )
        }

    LaunchedEffect(messages.size, isResponding) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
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
            Box(modifier = Modifier.fillMaxSize()) {
                // Background-only gradient layer: dissolves purple into charcoal canvas
                // and smoothly drifts toward blue while the AI is responding.
                AiAnimatedGradientBackground(
                    canvasColor = extended.headerCanvas,
                    isDarkCanvas = isDarkCanvas,
                    isResponding = isResponding,
                    isEmptyState = messages.isEmpty(),
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LazyColumn(
                        state = listState,
                        modifier =
                            Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .weight(1f),
                        contentPadding =
                            PaddingValues(
                                start = 18.dp,
                                end = 18.dp,
                                top = headerClearance,
                                bottom = 24.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (messages.isEmpty()) {
                            item(key = "ai_empty_hero") {
                                AiEmptyStateHero(
                                    userName = userName,
                                    isDarkCanvas = isDarkCanvas,
                                    isPlaceholderMode = isPlaceholderMode,
                                    suggestions = suggestions,
                                    animationsEnabled = animationsEnabled,
                                    onSelectPrompt = { prompt ->
                                        if (!isResponding) onSendMessage(prompt)
                                    },
                                )
                            }
                        } else {
                            if (isPlaceholderMode) {
                                item(key = "ai_placeholder_banner") {
                                    AiPlaceholderNoticeBanner()
                                }
                            }
                            items(messages, key = { it.id }) { message ->
                                AiChatBubble(
                                    message = message,
                                    isDarkCanvas = isDarkCanvas,
                                    onApplyAction = onApplyAction,
                                )
                            }
                        }

                        if (isResponding) {
                            item(key = "ai_typing") {
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = if (isDarkCanvas) GavetaBluePrimaryDark else GavetaBlueSolidFill,
                                    )
                                    Text(
                                        text = "Analisando seus arquivos…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating header layer: hamburger menu button only (never a back arrow).
                Row(
                    modifier =
                        Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    GavetaHeaderTonalIconButton(
                        onClick = onOpenSidebar,
                        animationsEnabled = animationsEnabled,
                        modifier = Modifier.testTag("ai_chat_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Abrir histórico de conversas",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    if (messages.isNotEmpty()) {
                        GavetaHeaderTonalIconButton(
                            onClick = onNewChat,
                            animationsEnabled = animationsEnabled,
                            modifier = Modifier.testTag("ai_chat_new_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Nova conversa",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen overlay sidebar for previous AI chats.
 * Rendered above the dock in GavetaApp so background content and dock cannot receive touches.
 */
@Composable
fun AiChatHistorySidebarOverlay(
    isOpen: Boolean,
    sessions: List<AiChatSession>,
    activeSessionId: String?,
    onSelectSession: (String) -> Unit,
    onNewChat: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val isDarkCanvas = extended.headerCanvas.luminance() < 0.5f

    BackHandler(enabled = isOpen, onBack = onDismiss)

    Box(modifier = modifier.fillMaxSize()) {
        // 40% black dimming scrim covering the entire screen including the dock.
        AnimatedVisibility(
            visible = isOpen,
            enter =
                fadeIn(
                    animationSpec =
                        tween(
                            durationMillis = if (animationsEnabled) SIDEBAR_ANIMATION_MS else REDUCED_MOTION_FADE_MS,
                            easing = EmphasizedEasing,
                        ),
                ),
            exit =
                fadeOut(
                    animationSpec =
                        tween(
                            durationMillis = if (animationsEnabled) 220 else REDUCED_MOTION_FADE_MS,
                            easing = EmphasizedEasing,
                        ),
                ),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = SIDEBAR_SCRIM_ALPHA))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss,
                        )
                        .testTag("ai_sidebar_scrim"),
            )
        }

        // Left-edge drawer with rounded inner edge (28dp) using the canvas charcoal color.
        AnimatedVisibility(
            visible = isOpen,
            enter =
                if (animationsEnabled) {
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = SIDEBAR_ANIMATION_MS, easing = EmphasizedEasing),
                        initialOffsetX = { fullWidth -> -fullWidth },
                    ) + fadeIn(tween(durationMillis = 180))
                } else {
                    fadeIn(tween(durationMillis = REDUCED_MOTION_FADE_MS))
                },
            exit =
                if (animationsEnabled) {
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = EmphasizedEasing),
                        targetOffsetX = { fullWidth -> -fullWidth },
                    ) + fadeOut(tween(durationMillis = 160))
                } else {
                    fadeOut(tween(durationMillis = REDUCED_MOTION_FADE_MS))
                },
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            Surface(
                modifier =
                    Modifier
                        .width(SIDEBAR_WIDTH_DP.dp)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("ai_history_sidebar"),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                color = extended.headerCanvas,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Conversas",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Mais recentes no topo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        GavetaHeaderTonalIconButton(
                            onClick = onNewChat,
                            animationsEnabled = animationsEnabled,
                            modifier = Modifier.testTag("ai_sidebar_new_chat_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Nova conversa",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    Spacer(modifier = Modifier.height(12.dp))

                    if (sessions.isEmpty()) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(30.dp),
                                )
                                Text(
                                    text = "Nenhuma conversa anterior",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Suas conversas aparecerão aqui por título assim que você enviar a primeira mensagem.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        val sortedSessions =
                            remember(sessions) {
                                sessions.sortedByDescending { it.updatedAt }
                            }
                        LazyColumn(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                        ) {
                            items(sortedSessions, key = { it.id }) { session ->
                                val isSelected = session.id == activeSessionId
                                val accentLilac =
                                    if (isDarkCanvas) GavetaCategoryDocDark else GavetaVioletPrimaryLight
                                Surface(
                                    onClick = { onSelectSession(session.id) },
                                    shape = RoundedCornerShape(18.dp),
                                    color =
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        } else {
                                            Color.Transparent
                                        },
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .testTag("ai_sidebar_session_item"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) {
                                                            accentLilac
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                        },
                                                    ),
                                        )
                                        Text(
                                            text = session.title,
                                            style =
                                                MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                ),
                                            color =
                                                if (isSelected) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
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
}

@Composable
private fun AiAnimatedGradientBackground(
    canvasColor: Color,
    isDarkCanvas: Boolean,
    isResponding: Boolean,
    isEmptyState: Boolean,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeBlend by animateFloatAsState(
        targetValue = if (isResponding) 1f else 0f,
        animationSpec = tween(durationMillis = GRADIENT_STATE_TRANSITION_MS, easing = FastOutSlowInEasing),
        label = "ai_gradient_active_blend",
    )

    val driftProgress =
        if (isResponding && animationsEnabled) {
            val infiniteTransition = rememberInfiniteTransition(label = "ai_gradient_drift")
            val progress by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(durationMillis = GRADIENT_CYCLE_DURATION_MS, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                label = "ai_gradient_phase",
            )
            progress
        } else {
            0f
        }

    val idleTopAlpha = if (isEmptyState) 0.92f else 0.48f
    val idleMidAlpha = if (isEmptyState) 0.46f else 0.20f

    val purpleTop =
        if (isDarkCanvas) {
            GavetaCategoryDocContainerDark.copy(alpha = idleTopAlpha)
        } else {
            GavetaVioletContainerLight.copy(alpha = if (isEmptyState) 0.95f else 0.55f)
        }
    val purpleMid =
        if (isDarkCanvas) {
            GavetaCategoryDocDark.copy(alpha = idleMidAlpha * 0.42f)
        } else {
            GavetaVioletPrimaryLight.copy(alpha = if (isEmptyState) 0.16f else 0.08f)
        }

    val blueTop =
        if (isDarkCanvas) {
            GavetaBluePrimaryContainerDark.copy(alpha = if (isEmptyState) 0.95f else 0.62f)
        } else {
            GavetaBluePrimaryContainerLight.copy(alpha = if (isEmptyState) 0.95f else 0.62f)
        }
    val blueMid =
        if (isDarkCanvas) {
            GavetaBlueSolidFill.copy(alpha = if (isEmptyState) 0.26f else 0.16f)
        } else {
            GavetaBlueSolidFill.copy(alpha = if (isEmptyState) 0.18f else 0.10f)
        }

    Box(
        modifier =
            modifier.drawBehind {
                drawRect(color = canvasColor)

                val colorMix = (activeBlend * (0.35f + 0.65f * driftProgress)).coerceIn(0f, 1f)
                val topColor = lerp(purpleTop, blueTop, colorMix)
                val midColor = lerp(purpleMid, blueMid, colorMix)

                // Vertical dissolve: saturated top fading smoothly into the charcoal canvas.
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            0.0f to topColor,
                            0.38f to midColor,
                            0.74f to canvasColor.copy(alpha = 0f),
                        ),
                )

                // Soft drifting radial glow behind the top area only while AI works.
                val centerX = size.width * (0.5f + 0.14f * (driftProgress - 0.5f) * 2f * activeBlend)
                val centerY = size.height * (0.14f + 0.06f * driftProgress * activeBlend)
                val radius = size.maxDimension * (0.58f + 0.08f * driftProgress * activeBlend)
                val glowColor =
                    lerp(
                        if (isDarkCanvas) GavetaCategoryDocDark else GavetaVioletPrimaryLight,
                        if (isDarkCanvas) GavetaBluePrimaryDark else GavetaBlueSolidFill,
                        colorMix,
                    ).copy(alpha = (if (isEmptyState) 0.24f else 0.14f) + 0.10f * activeBlend)

                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(centerX, centerY),
                            radius = radius,
                        ),
                    radius = radius,
                    center = Offset(centerX, centerY),
                )
            },
    )
}

@Composable
private fun AiEmptyStateHero(
    userName: String,
    isDarkCanvas: Boolean,
    isPlaceholderMode: Boolean,
    suggestions: List<AiSuggestionPrompt>,
    animationsEnabled: Boolean,
    onSelectPrompt: (String) -> Unit,
) {
    val lilacHighlight = if (isDarkCanvas) GavetaCategoryDocDark else GavetaVioletPrimaryLight
    val greetingText =
        remember(userName, lilacHighlight) {
            buildAnnotatedString {
                append("Hello ")
                withStyle(SpanStyle(color = lilacHighlight, fontWeight = FontWeight.SemiBold)) {
                    append(userName)
                }
                append("\nMay I help you?")
            }
        }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = greetingText,
            style =
                MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.5).sp,
                ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("ai_empty_greeting"),
        )

        if (isPlaceholderMode) {
            AiPlaceholderNoticeBanner()
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = lilacHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Assistente do Gaveta",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                suggestions.forEach { item ->
                    AiSuggestionCard(
                        item = item,
                        lilacHighlight = lilacHighlight,
                        animationsEnabled = animationsEnabled,
                        onClick = { onSelectPrompt(item.prompt) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AiSuggestionCard(
    item: AiSuggestionPrompt,
    lilacHighlight: Color,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("ai_suggestion_card"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = lilacHighlight,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AiPlaceholderNoticeBanner() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("ai_placeholder_notice"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Modo demonstração local: respostas geradas a partir das suas categorias e arquivos recentes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessage,
    isDarkCanvas: Boolean,
    onApplyAction: (AiProposedAction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape =
                RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (message.isUser) 20.dp else 6.dp,
                    bottomEnd = if (message.isUser) 6.dp else 20.dp,
                ),
            color =
                if (message.isUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (message.isPlaceholder) {
                    Text(
                        text = "PRÉVIA LOCAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDarkCanvas) GavetaCategoryDocDark else GavetaVioletPrimaryLight,
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                        if (message.isUser) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
            }
        }

        if (message.suggestedActions.isNotEmpty()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                message.suggestedActions.forEach { action ->
                    val label =
                        when (action) {
                            is AiProposedAction.OpenCategory -> action.label
                            is AiProposedAction.CreateFolder -> action.label
                            is AiProposedAction.OpenSuggestion -> action.label
                        }
                    AssistChip(
                        onClick = { onApplyAction(action) },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        colors =
                            AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        border = null,
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ai_action_chip"),
                    )
                }
            }
        }
    }
}
