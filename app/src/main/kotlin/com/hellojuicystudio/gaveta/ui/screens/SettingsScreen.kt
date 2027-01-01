// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.BuildConfig
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.Release
import com.hellojuicystudio.gaveta.data.ApiKeyProvider
import com.hellojuicystudio.gaveta.data.ApiKeySummary
import com.hellojuicystudio.gaveta.data.BlurCompatibilityManager
import com.hellojuicystudio.gaveta.data.BlurSettingsState
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.ui.ReleaseUiState
import com.hellojuicystudio.gaveta.ui.components.Clover4Shape
import com.hellojuicystudio.gaveta.ui.components.Cookie8Shape
import com.hellojuicystudio.gaveta.ui.components.Flower6Shape
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardCollapsibleHeader
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardExpandedHeaderHeight
import com.hellojuicystudio.gaveta.ui.components.OrganicIconBadge
import com.hellojuicystudio.gaveta.ui.components.backdropBlurSource
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.components.rememberBackdropBlurState
import com.hellojuicystudio.gaveta.ui.components.rememberHeaderCollapseFraction
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDoc
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryDocOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImg
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryImgOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnDocContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnImgContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnImgContainerLight
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode
import kotlin.math.roundToInt

private val SettingsCardShape = RoundedCornerShape(28.dp)
private val SettingsInnerCardShape = RoundedCornerShape(18.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    blurState: BlurSettingsState,
    includePrereleases: Boolean,
    releaseState: ReleaseUiState,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleBlur: (Boolean) -> Unit,
    onBlurIntensityChange: (Float) -> Unit = {},
    onToggleDockBlur: (Boolean) -> Unit = {},
    onTogglePrereleases: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    aiAgentEnabled: Boolean = false,
    isAiPlaceholderMode: Boolean = true,
    onToggleAiAgent: (Boolean) -> Unit = {},
    apiKeys: List<ApiKeySummary> = ApiKeyProvider.entries.map { ApiKeySummary(provider = it) },
    isApiKeysScreenOpen: Boolean = false,
    apiKeyError: String? = null,
    onOpenApiKeys: () -> Unit = {},
    onCloseApiKeys: () -> Unit = {},
    onSaveApiKey: (ApiKeyProvider, String, String) -> Unit = { _, _, _ -> },
    onDeleteApiKey: (ApiKeyProvider) -> Unit = {},
    onClearApiKeyError: () -> Unit = {},
    blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (isApiKeysScreenOpen) {
        ApiKeysSubscreen(
            apiKeys = apiKeys,
            errorMessage = apiKeyError,
            onBack = onCloseApiKeys,
            onSaveKey = onSaveApiKey,
            onDeleteKey = onDeleteApiKey,
            onClearError = onClearApiKeyError,
            blurEnabled = blurEnabled,
            modifier = modifier,
        )
        return
    }

    val extended = LocalGavetaColors.current
    val isDark = extended.isDark
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val headerBlurState = rememberBackdropBlurState()
    val collapseFraction = rememberHeaderCollapseFraction(listState)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerClearance = statusBarTop + GavetaStandardExpandedHeaderHeight + 16.dp

    // Distinct M3 tonal family per section (Blue primary, Teal, Violet)
    val appearancePrimary = MaterialTheme.colorScheme.primary
    val appearanceOnPrimary = MaterialTheme.colorScheme.onPrimary

    val updatesPrimary = if (isDark) GavetaCategoryImgDark else GavetaCategoryImg
    val updatesOnPrimary = if (isDark) GavetaCategoryImgOnPrimaryDark else MaterialTheme.colorScheme.onSecondary
    val updatesContainer = if (isDark) GavetaCategoryImgContainerDark else GavetaCategoryImgContainerLight
    val updatesOnContainer = if (isDark) GavetaCategoryOnImgContainerDark else GavetaCategoryOnImgContainerLight

    val aboutPrimary = if (isDark) GavetaCategoryDocDark else GavetaCategoryDoc
    val aboutOnPrimary = if (isDark) GavetaCategoryDocOnPrimaryDark else MaterialTheme.colorScheme.onTertiary
    val aboutContainer = if (isDark) GavetaCategoryDocContainerDark else GavetaCategoryDocContainerLight
    val aboutOnContainer = if (isDark) GavetaCategoryOnDocContainerDark else GavetaCategoryOnDocContainerLight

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
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .backdropBlurSource(headerBlurState, blurEnabled),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        state = listState,
                        modifier =
                            Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxSize(),
                        contentPadding =
                            PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = headerClearance,
                                bottom = 28.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // 1. Aparência — Primary Blue tonal family
                        item(key = "settings_appearance") {
                            SettingsSectionCard(
                                title = stringResource(R.string.settings_theme),
                                iconRes = R.drawable.solar_palette_outline,
                                badgeShape = Cookie8Shape,
                                badgeContainer = appearancePrimary,
                                badgeContent = appearanceOnPrimary,
                            ) {
                                val options =
                                    listOf(
                                        Triple(ThemeMode.SYSTEM, R.string.settings_theme_system, "theme_system"),
                                        Triple(ThemeMode.LIGHT, R.string.settings_theme_light, "theme_light"),
                                        Triple(ThemeMode.DARK, R.string.settings_theme_dark, "theme_dark"),
                                    )
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    options.forEachIndexed { index, (mode, labelRes, tag) ->
                                        val isSelected = themeMode == mode
                                        val shape =
                                            when (index) {
                                                0 -> {
                                                    RoundedCornerShape(
                                                        topStart = 50.dp,
                                                        bottomStart = 50.dp,
                                                        topEnd = 6.dp,
                                                        bottomEnd = 6.dp,
                                                    )
                                                }

                                                options.lastIndex -> {
                                                    RoundedCornerShape(
                                                        topStart = 6.dp,
                                                        bottomStart = 6.dp,
                                                        topEnd = 50.dp,
                                                        bottomEnd = 50.dp,
                                                    )
                                                }

                                                else -> {
                                                    RoundedCornerShape(6.dp)
                                                }
                                            }
                                        SegmentedButton(
                                            selected = isSelected,
                                            onClick = { onSelectTheme(mode) },
                                            shape = shape,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            colors =
                                                SegmentedButtonDefaults.colors(
                                                    activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                    activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    activeBorderColor = MaterialTheme.colorScheme.secondaryContainer,
                                                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                                                    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                            icon = {},
                                            modifier =
                                                Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag(tag),
                                            label = {
                                                Text(
                                                    text = stringResource(labelRes),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            text = "Desfoque (vidro)",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color =
                                                if (blurState.isSupported) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                            modifier = Modifier.weight(1f),
                                        )
                                        Switch(
                                            checked = blurState.isSupported && blurState.isEnabled,
                                            onCheckedChange = onToggleBlur,
                                            enabled = blurState.isSupported,
                                            colors =
                                                SwitchDefaults.colors(
                                                    checkedThumbColor = appearanceOnPrimary,
                                                    checkedTrackColor = appearancePrimary,
                                                    checkedBorderColor = appearancePrimary,
                                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    disabledUncheckedThumbColor =
                                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                            alpha = 0.6f,
                                                        ),
                                                    disabledUncheckedTrackColor =
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(
                                                            alpha = 0.5f,
                                                        ),
                                                    disabledUncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                            modifier = Modifier.testTag("toggle_blur"),
                                        )
                                    }

                                    AnimatedVisibility(visible = blurState.isSupported && blurState.isEnabled) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(top = 4.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "Intensidade do desfoque",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "${(blurState.intensity * 100f).roundToInt()}%",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                                    color = appearancePrimary,
                                                )
                                            }
                                            Slider(
                                                value = blurState.intensity,
                                                onValueChange = onBlurIntensityChange,
                                                valueRange = BlurCompatibilityManager.MIN_INTENSITY..BlurCompatibilityManager.MAX_INTENSITY,
                                                colors =
                                                    SliderDefaults.colors(
                                                        thumbColor = appearancePrimary,
                                                        activeTrackColor = appearancePrimary,
                                                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    ),
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .testTag("blur_intensity_slider"),
                                            )

                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Desfoque da dock",
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Text(
                                                        text = "Usa a mesma intensidade global",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                                Switch(
                                                    checked = blurState.dockBlurEnabled,
                                                    onCheckedChange = onToggleDockBlur,
                                                    colors =
                                                        SwitchDefaults.colors(
                                                            checkedThumbColor = appearanceOnPrimary,
                                                            checkedTrackColor = appearancePrimary,
                                                            checkedBorderColor = appearancePrimary,
                                                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                            uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        ),
                                                    modifier = Modifier.testTag("toggle_dock_blur"),
                                                )
                                            }
                                        }
                                    }

                                    if (!blurState.isSupported) {
                                        Text(
                                            text = "Disponível no Android 12 ou superior. Neste dispositivo o efeito não é suportado.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.testTag("blur_unsupported_notice"),
                                        )
                                    } else if (blurState.autoDisabledNotice != null) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .testTag("blur_auto_disabled_notice"),
                                        ) {
                                            Text(
                                                text = blurState.autoDisabledNotice,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            )
                                        }
                                    } else {
                                        Text(
                                            text =
                                                "Ativado automaticamente no Android 12+. Pausa apenas se a memória " +
                                                    "ou a bateria estiverem realmente baixas.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        // 1b. Agente de IA (módulo opcional)
                        item(key = "settings_ai_agent") {
                            SettingsSectionCard(
                                title = "Agente de IA",
                                iconRes = R.drawable.solar_info_outline,
                                badgeShape = Flower6Shape,
                                badgeContainer = MaterialTheme.colorScheme.tertiary,
                                badgeContent = MaterialTheme.colorScheme.onTertiary,
                            ) {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "Mostrar aba Agentes na dock",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Switch(
                                        checked = aiAgentEnabled,
                                        onCheckedChange = onToggleAiAgent,
                                        colors =
                                            SwitchDefaults.colors(
                                                checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                                                checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                                                checkedBorderColor = MaterialTheme.colorScheme.tertiary,
                                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        modifier = Modifier.testTag("toggle_ai_agent"),
                                    )
                                }
                                Text(
                                    text =
                                        if (isAiPlaceholderMode) {
                                            "Módulo opcional (desativado por padrão). Enquanto o Firebase AI Logic não estiver ativado, a aba Agentes usa prévias locais baseadas nas suas categorias e arquivos recentes."
                                        } else {
                                            "Módulo opcional (desativado por padrão). Permite conversar sobre seus arquivos e revisar ações sugeridas antes de aplicar."
                                        },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // 1c. Chaves de API (armazenamento local protegido via Keystore)
                        item(key = "settings_api_keys") {
                            val configuredCount = apiKeys.count { it.isConfigured }
                            val interactionSource = remember { MutableInteractionSource() }
                            Surface(
                                onClick = onOpenApiKeys,
                                interactionSource = interactionSource,
                                shape = SettingsCardShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .expressivePressScale(interactionSource, animationsEnabled)
                                        .testTag("settings_api_keys_card"),
                            ) {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(44.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = CircleShape,
                                                ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Key,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = "Chaves de API",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Armazenadas de forma protegida neste aparelho",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text =
                                                if (configuredCount == 0) {
                                                    "Nenhuma configurada"
                                                } else {
                                                    "$configuredCount de ${apiKeys.size} configurada(s)"
                                                },
                                            style = MaterialTheme.typography.labelMedium,
                                            color =
                                                if (configuredCount > 0) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Abrir Chaves de API",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }

                        // 2. Atualizações — Teal tonal family
                        item(key = "settings_updates") {
                            SettingsSectionCard(
                                title = stringResource(R.string.settings_updates),
                                iconRes = R.drawable.solar_update_outline,
                                badgeShape = Flower6Shape,
                                badgeContainer = updatesPrimary,
                                badgeContent = updatesOnPrimary,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_updates_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_include_prerelease),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Switch(
                                        checked = includePrereleases,
                                        onCheckedChange = onTogglePrereleases,
                                        colors =
                                            SwitchDefaults.colors(
                                                checkedThumbColor = updatesOnPrimary,
                                                checkedTrackColor = updatesPrimary,
                                                checkedBorderColor = updatesPrimary,
                                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        modifier = Modifier.testTag("toggle_prerelease"),
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onCheckUpdates,
                                    enabled = releaseState !is ReleaseUiState.Loading,
                                    shape = CircleShape,
                                    colors =
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor = updatesContainer,
                                            contentColor = updatesOnContainer,
                                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("check_updates_button"),
                                ) {
                                    if (releaseState is ReleaseUiState.Loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = updatesOnContainer,
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.solar_update_outline),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = stringResource(R.string.action_check_updates),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }

                                when (releaseState) {
                                    ReleaseUiState.Idle -> {
                                        Unit
                                    }

                                    ReleaseUiState.Loading -> {
                                        Text(
                                            text = "Consultando GitHub Releases…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    is ReleaseUiState.Info -> {
                                        StatusBanner(
                                            iconRes = R.drawable.solar_check_circle_outline,
                                            text = releaseState.message,
                                            containerColor = updatesContainer,
                                            contentColor = updatesOnContainer,
                                        )
                                    }

                                    is ReleaseUiState.Error -> {
                                        StatusBanner(
                                            iconRes = R.drawable.solar_error_outline,
                                            text = releaseState.message,
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }

                                    is ReleaseUiState.Loaded -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            releaseState.releases.forEach { release ->
                                                ReleaseItemCard(release)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Sobre o Gaveta — Violet tonal family
                        item(key = "settings_about") {
                            SettingsSectionCard(
                                title = stringResource(R.string.settings_about),
                                iconRes = R.drawable.solar_info_outline,
                                badgeShape = Clover4Shape,
                                badgeContainer = aboutPrimary,
                                badgeContent = aboutOnPrimary,
                            ) {
                                Surface(
                                    shape = SettingsInnerCardShape,
                                    color = aboutContainer,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                ) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Gaveta ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = aboutOnContainer,
                                        )
                                    }
                                }

                                AboutInfoRow(
                                    label = stringResource(R.string.settings_license_label),
                                    value = stringResource(R.string.settings_license_value),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                AboutInfoRow(
                                    label = stringResource(R.string.settings_font_label),
                                    value = stringResource(R.string.settings_font_value),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                AboutInfoRow(
                                    label = stringResource(R.string.settings_icons_label),
                                    value = stringResource(R.string.settings_icons_value),
                                )

                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.settings_scope_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                GavetaStandardCollapsibleHeader(
                    title = stringResource(R.string.settings_title),
                    subtitle = stringResource(R.string.settings_subtitle),
                    collapseFraction = collapseFraction,
                    animationsEnabled = animationsEnabled,
                    blurState = headerBlurState,
                    blurEnabled = blurEnabled,
                    fallbackCanvasColor = extended.headerCanvas,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    @DrawableRes iconRes: Int,
    badgeShape: Shape,
    badgeContainer: Color,
    badgeContent: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrganicIconBadge(
                    iconRes = iconRes,
                    shape = badgeShape,
                    containerColor = badgeContainer,
                    iconTint = badgeContent,
                    sizeDp = 44,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun AboutInfoRow(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatusBanner(
    @DrawableRes iconRes: Int,
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsInnerCardShape,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp).padding(top = 1.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun ReleaseItemCard(release: Release) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsInnerCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = release.title ?: release.tag,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text =
                    buildString {
                        append("Tag: ${release.tag}")
                        if (release.isPrerelease) append(" • pré-lançamento")
                        release.publishedAt?.let { append(" • ${Formatters.formatTimestamp(it)}") }
                    },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Plain inert text only per docs/decisoes.md
            release.notes?.let { notes ->
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (release.assets.isNotEmpty()) {
                Text(
                    text = "${release.assets.size} asset(s) publicado(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
