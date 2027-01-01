// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.data.ApiKeyProvider
import com.hellojuicystudio.gaveta.data.ApiKeySummary
import com.hellojuicystudio.gaveta.ui.components.GavetaBackButton
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardCollapsibleHeader
import com.hellojuicystudio.gaveta.ui.components.GavetaStandardExpandedHeaderHeight
import com.hellojuicystudio.gaveta.ui.components.backdropBlurSource
import com.hellojuicystudio.gaveta.ui.components.expressivePressScale
import com.hellojuicystudio.gaveta.ui.components.neutralFloatingShadow
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.components.rememberBackdropBlurState
import com.hellojuicystudio.gaveta.ui.components.rememberHeaderCollapseFraction
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors

private val ProviderCardShape = RoundedCornerShape(24.dp)
private val SheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeysSubscreen(
    apiKeys: List<ApiKeySummary>,
    errorMessage: String?,
    onBack: () -> Unit,
    onSaveKey: (provider: ApiKeyProvider, rawKey: String, customName: String) -> Unit,
    onDeleteKey: (provider: ApiKeyProvider) -> Unit,
    onClearError: () -> Unit,
    blurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val headerBlurState = rememberBackdropBlurState()
    val collapseFraction = rememberHeaderCollapseFraction(listState)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerClearance = statusBarTop + GavetaStandardExpandedHeaderHeight + 16.dp

    var editingProvider by remember { mutableStateOf<ApiKeyProvider?>(null) }
    var deleteConfirmSummary by remember { mutableStateOf<ApiKeySummary?>(null) }

    BackHandler(onBack = onBack)

    val displayList =
        remember(apiKeys) {
            if (apiKeys.isNotEmpty()) {
                apiKeys
            } else {
                ApiKeyProvider.entries.map { ApiKeySummary(provider = it) }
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "api_keys_security_info") {
                            Surface(
                                shape = ProviderCardShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        text =
                                            "As chaves são criptografadas com AES-GCM usando o Android Keystore " +
                                                "e excluídas do backup automático. Nenhuma chamada de rede é feita nesta etapa.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            item(key = "api_keys_error_banner") {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .testTag("api_keys_error_banner"),
                                ) {
                                    Text(
                                        text = errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    )
                                }
                            }
                        }

                        items(displayList, key = { it.provider.storageKey }) { summary ->
                            ApiProviderCard(
                                summary = summary,
                                animationsEnabled = animationsEnabled,
                                onClick = {
                                    onClearError()
                                    editingProvider = summary.provider
                                },
                            )
                        }
                    }
                }

                GavetaStandardCollapsibleHeader(
                    title = "Chaves de API",
                    subtitle = "Armazenadas de forma protegida neste aparelho",
                    collapseFraction = collapseFraction,
                    animationsEnabled = animationsEnabled,
                    blurState = headerBlurState,
                    blurEnabled = blurEnabled,
                    fallbackCanvasColor = extended.headerCanvas,
                    leadingAction = {
                        GavetaBackButton(
                            onClick = onBack,
                            contentDescription = "Voltar para Ajustes",
                            modifier = Modifier.testTag("api_keys_back_button"),
                        )
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }

    editingProvider?.let { provider ->
        val summary =
            displayList.find { it.provider == provider }
                ?: ApiKeySummary(provider = provider)
        ApiKeyEditorBottomSheet(
            summary = summary,
            errorMessage = errorMessage,
            onSave = { rawKey, customName ->
                onSaveKey(provider, rawKey, customName)
                editingProvider = null
            },
            onRequestDelete = {
                deleteConfirmSummary = summary
            },
            onDismiss = {
                editingProvider = null
            },
        )
    }

    deleteConfirmSummary?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmSummary = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text("Remover chave?") },
            text = {
                Text("A chave protegida de ${target.displayName} será apagada deste aparelho.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKey(target.provider)
                        deleteConfirmSummary = null
                        editingProvider = null
                    },
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    modifier =
                        Modifier
                            .neutralFloatingShadow(cornerRadius = 24.dp)
                            .testTag("confirm_delete_api_key_button"),
                ) {
                    Text("Remover")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteConfirmSummary = null },
                    modifier = Modifier.testTag("cancel_delete_api_key_button"),
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun ApiProviderCard(
    summary: ApiKeySummary,
    animationsEnabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = ProviderCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier =
            Modifier
                .fillMaxWidth()
                .expressivePressScale(interactionSource, animationsEnabled)
                .testTag("api_provider_card_${summary.provider.storageKey}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (summary.isConfigured) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint =
                        if (summary.isConfigured) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = summary.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (summary.isConfigured) "Configurada" else "Não configurada",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color =
                            if (summary.isConfigured) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                    if (summary.isConfigured && !summary.maskedPreview.isNullOrEmpty()) {
                        Text(
                            text = summary.maskedPreview,
                            style =
                                MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontFeatureSettings = "tnum",
                                ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("api_provider_masked_${summary.provider.storageKey}"),
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Editar ${summary.displayName}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApiKeyEditorBottomSheet(
    summary: ApiKeySummary,
    errorMessage: String?,
    onSave: (rawKey: String, customName: String) -> Unit,
    onRequestDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Intentionally kept strictly in ephemeral local state so exiting clears it from screen memory.
    var keyInput by remember(summary.provider) { mutableStateOf("") }
    var showKey by remember(summary.provider) { mutableStateOf(false) }
    var customName by remember(summary.provider, summary.customName) { mutableStateOf(summary.customName) }

    DisposableEffect(Unit) {
        onDispose {
            keyInput = ""
            showKey = false
        }
    }

    val closeAndWipe = {
        keyInput = ""
        showKey = false
        onDismiss()
    }

    val canSave = keyInput.trim().isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = closeAndWipe,
        sheetState = sheetState,
        shape = SheetTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = summary.displayName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        if (summary.isConfigured && !summary.maskedPreview.isNullOrEmpty()) {
                            "Chave atual: ${summary.maskedPreview}. Cole uma nova chave para substituir."
                        } else {
                            summary.provider.hintText
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (summary.provider == ApiKeyProvider.OTHER) {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Nome do provedor") },
                    placeholder = { Text("Ex.: Anthropic, Groq, Mistral") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("api_key_custom_name_input"),
                )
            }

            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("Chave de API") },
                placeholder = { Text("Cole sua chave aqui") },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                trailingIcon = {
                    IconButton(
                        onClick = { showKey = !showKey },
                        modifier =
                            Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("api_key_toggle_visibility"),
                    ) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showKey) "Ocultar chave" else "Mostrar chave",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("api_key_value_input"),
            )

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            Button(
                onClick = {
                    val trimmedKey = keyInput.trim()
                    val trimmedName = customName.trim()
                    keyInput = ""
                    showKey = false
                    if (trimmedKey.isNotEmpty()) {
                        onSave(trimmedKey, trimmedName)
                    }
                },
                enabled = canSave,
                shape = CircleShape,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .then(if (canSave) Modifier.neutralFloatingShadow(cornerRadius = 25.dp) else Modifier)
                        .testTag("api_key_save_button"),
            ) {
                Text("Salvar")
            }

            if (summary.isConfigured) {
                TextButton(
                    onClick = onRequestDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("api_key_delete_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Remover chave")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
