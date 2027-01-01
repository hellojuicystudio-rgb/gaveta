// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.data.FilePreviewKind
import com.hellojuicystudio.gaveta.data.FilePreviewLoader
import com.hellojuicystudio.gaveta.data.Formatters
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownDivider
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenu
import com.hellojuicystudio.gaveta.ui.components.ExpressiveDropdownMenuItem
import com.hellojuicystudio.gaveta.ui.components.GavetaBackButton
import com.hellojuicystudio.gaveta.ui.components.GavetaHeaderTonalIconButton
import com.hellojuicystudio.gaveta.ui.components.MarkdownPreviewContent
import com.hellojuicystudio.gaveta.ui.components.SandboxedHtmlPreview
import com.hellojuicystudio.gaveta.ui.components.neutralFloatingShadow
import com.hellojuicystudio.gaveta.ui.components.rememberAnimationsEnabled
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import java.util.Locale

private enum class ViewerContentMode {
    IMAGE,
    PDF,
    MARKDOWN,
    HTML,
    TEXT,
    OTHER,
}

@Composable
fun FileViewerScreen(
    item: FileItem,
    previewLoader: FilePreviewLoader,
    onBack: () -> Unit,
    onEdit: (() -> Unit)?,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalGavetaColors.current
    val animationsEnabled = rememberAnimationsEnabled()
    var menuExpanded by remember { mutableStateOf(false) }

    val ext = remember(item.name) { item.name.substringAfterLast('.', "").lowercase(Locale.ROOT) }
    val viewerMode =
        remember(item, ext) {
            when {
                previewLoader.previewKindFor(item) == FilePreviewKind.IMAGE -> ViewerContentMode.IMAGE
                previewLoader.previewKindFor(item) == FilePreviewKind.PDF -> ViewerContentMode.PDF
                ext == "md" -> ViewerContentMode.MARKDOWN
                ext == "html" || ext == "htm" -> ViewerContentMode.HTML
                previewLoader.previewKindFor(item) == FilePreviewKind.TEXT -> ViewerContentMode.TEXT
                else -> ViewerContentMode.OTHER
            }
        }

    var isLoading by remember(item) { mutableStateOf(true) }
    var imageBitmap by remember(item) { mutableStateOf<Bitmap?>(null) }
    var pdfPageBitmap by remember(item) { mutableStateOf<Bitmap?>(null) }
    var pdfPageCount by remember(item) { mutableIntStateOf(0) }
    var pdfCurrentPage by remember(item) { mutableIntStateOf(0) }
    var textContent by remember(item) { mutableStateOf<String?>(null) }
    var showRawSource by remember(item) { mutableStateOf(false) }
    var htmlJsEnabled by remember(item) { mutableStateOf(false) }

    LaunchedEffect(item, viewerMode) {
        isLoading = true
        when (viewerMode) {
            ViewerContentMode.IMAGE -> {
                imageBitmap = previewLoader.loadFullImage(item, maxDimPx = 1800)
            }

            ViewerContentMode.PDF -> {
                val count = previewLoader.loadPdfPageCount(item)
                pdfPageCount = count
                pdfCurrentPage = 0
                pdfPageBitmap = if (count > 0) previewLoader.loadPdfPage(item, 0, maxDimPx = 1440) else null
            }

            ViewerContentMode.MARKDOWN, ViewerContentMode.HTML, ViewerContentMode.TEXT -> {
                textContent = previewLoader.loadDocumentText(item, maxChars = 32 * 1024)
            }

            ViewerContentMode.OTHER -> {
                Unit
            }
        }
        isLoading = false
    }

    LaunchedEffect(item, viewerMode, pdfCurrentPage) {
        if (viewerMode == ViewerContentMode.PDF && pdfPageCount > 0) {
            isLoading = true
            pdfPageBitmap = previewLoader.loadPdfPage(item, pdfCurrentPage, maxDimPx = 1440)
            isLoading = false
        }
    }

    BackHandler { onBack() }

    if (viewerMode == ViewerContentMode.HTML && !showRawSource) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            if (isLoading && textContent == null) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                SandboxedHtmlPreview(
                    html = textContent.orEmpty(),
                    jsEnabled = false,
                    onToggleJs = { },
                    showSecurityBanner = false,
                    fullScreen = true,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Minimal floating overlay: back button (left) + 3-dots menu (right)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GavetaBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.files_back),
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.testTag("viewer_back_button"),
                )

                Box {
                    GavetaHeaderTonalIconButton(
                        onClick = { menuExpanded = true },
                        animationsEnabled = animationsEnabled,
                        modifier = Modifier.testTag("viewer_more_menu"),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.solar_more_vertical_outline),
                            contentDescription = stringResource(R.string.files_item_options),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    ExpressiveDropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        ExpressiveDropdownMenuItem(
                            text = "Ver código",
                            iconRes = R.drawable.solar_file_outline,
                            onClick = {
                                menuExpanded = false
                                showRawSource = true
                            },
                            testTag = "viewer_menu_toggle_source",
                        )
                        if (onEdit != null) {
                            ExpressiveDropdownMenuItem(
                                text = "Editar arquivo",
                                iconRes = R.drawable.solar_rename_outline,
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                },
                                testTag = "viewer_menu_edit",
                            )
                        }
                        ExpressiveDropdownDivider()
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_share),
                            iconRes = R.drawable.solar_upload_outline,
                            onClick = {
                                menuExpanded = false
                                onShare()
                            },
                            testTag = "viewer_menu_share",
                        )
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_rename),
                            iconRes = R.drawable.solar_rename_outline,
                            onClick = {
                                menuExpanded = false
                                onRename()
                            },
                            testTag = "viewer_menu_rename",
                        )
                        ExpressiveDropdownDivider()
                        ExpressiveDropdownMenuItem(
                            text = stringResource(R.string.action_delete),
                            iconRes = R.drawable.solar_trash_outline,
                            destructive = true,
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                            testTag = "viewer_menu_delete",
                        )
                    }
                }
            }
        }
        return
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(extended.headerCanvas)
                .statusBarsPadding()
                .navigationBarsPadding(),
    ) {
        // Dedicated viewer header: standardized back button, filename (hidden for HTML), 3-dots menu
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GavetaBackButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.files_back),
                animationsEnabled = animationsEnabled,
                modifier = Modifier.testTag("viewer_back_button"),
            )

            if (viewerMode != ViewerContentMode.HTML) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${Formatters.formatBytes(item.sizeBytes)} • ${Formatters.formatTimestamp(item.modifiedAt)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Box {
                GavetaHeaderTonalIconButton(
                    onClick = { menuExpanded = true },
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.testTag("viewer_more_menu"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_more_vertical_outline),
                        contentDescription = stringResource(R.string.files_item_options),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
                ExpressiveDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (viewerMode == ViewerContentMode.HTML) {
                        ExpressiveDropdownMenuItem(
                            text = if (showRawSource) "Prévia" else "Ver código",
                            iconRes = R.drawable.solar_file_outline,
                            onClick = {
                                menuExpanded = false
                                showRawSource = !showRawSource
                            },
                            testTag = "viewer_menu_toggle_source",
                        )
                    }
                    if (onEdit != null) {
                        ExpressiveDropdownMenuItem(
                            text = "Editar arquivo",
                            iconRes = R.drawable.solar_rename_outline,
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                            testTag = "viewer_menu_edit",
                        )
                    }
                    ExpressiveDropdownMenuItem(
                        text = stringResource(R.string.action_share),
                        iconRes = R.drawable.solar_upload_outline,
                        onClick = {
                            menuExpanded = false
                            onShare()
                        },
                        testTag = "viewer_menu_share",
                    )
                    ExpressiveDropdownMenuItem(
                        text = stringResource(R.string.action_rename),
                        iconRes = R.drawable.solar_rename_outline,
                        onClick = {
                            menuExpanded = false
                            onRename()
                        },
                        testTag = "viewer_menu_rename",
                    )
                    ExpressiveDropdownDivider()
                    ExpressiveDropdownMenuItem(
                        text = stringResource(R.string.action_delete),
                        iconRes = R.drawable.solar_trash_outline,
                        destructive = true,
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                        testTag = "viewer_menu_delete",
                    )
                }
            }
        }

        // Toggle rendered/source for Markdown only (HTML controls live inside the top 3-dots menu)
        if (viewerMode == ViewerContentMode.MARKDOWN && textContent != null) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = { showRawSource = !showRawSource },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .neutralFloatingShadow(isCircle = true)
                            .testTag("viewer_toggle_source"),
                ) {
                    Icon(
                        imageVector = if (showRawSource) Icons.Rounded.Visibility else Icons.Rounded.Code,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showRawSource) "Prévia" else "Ver código",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                if (onEdit != null) {
                    FilledTonalButton(
                        onClick = onEdit,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .neutralFloatingShadow(isCircle = true)
                                .testTag("viewer_quick_edit"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Editar",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Main viewer viewport
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isLoading && imageBitmap == null && pdfPageBitmap == null && textContent == null -> {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                viewerMode == ViewerContentMode.IMAGE -> {
                    val bmp = imageBitmap
                    if (bmp != null) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = item.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(12.dp),
                            )
                        }
                    } else {
                        ViewerFallbackMessage("Não foi possível carregar esta imagem.", onShare)
                    }
                }

                viewerMode == ViewerContentMode.PDF -> {
                    val bmp = pdfPageBitmap
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Página ${pdfCurrentPage + 1} de $pdfPageCount",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                )
                            } else if (isLoading) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            } else {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = "Não foi possível renderizar esta página.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (pdfPageCount > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = { if (pdfCurrentPage > 0) pdfCurrentPage-- },
                                    enabled = pdfCurrentPage > 0,
                                    shape = CircleShape,
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("viewer_pdf_prev"),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Anterior")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Anterior")
                                }
                                Text(
                                    text = "Página ${pdfCurrentPage + 1} de $pdfPageCount",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FilledTonalButton(
                                    onClick = { if (pdfCurrentPage < pdfPageCount - 1) pdfCurrentPage++ },
                                    enabled = pdfCurrentPage < pdfPageCount - 1,
                                    shape = CircleShape,
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("viewer_pdf_next"),
                                ) {
                                    Text("Próxima")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Próxima")
                                }
                            }
                        } else if (pdfPageCount == 1) {
                            Text(
                                text = "Página 1 de 1",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                viewerMode == ViewerContentMode.MARKDOWN -> {
                    val content = textContent.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp),
                        ) {
                            if (showRawSource) {
                                SelectionContainer {
                                    Text(
                                        text = content.ifEmpty { "Arquivo vazio." },
                                        style =
                                            MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                lineHeight = 22.sp,
                                            ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            } else {
                                MarkdownPreviewContent(
                                    markdown = content.ifEmpty { "*Arquivo vazio.*" },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                viewerMode == ViewerContentMode.HTML -> {
                    val content = textContent.orEmpty()
                    if (showRawSource) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            SelectionContainer {
                                Text(
                                    text = content.ifEmpty { "Arquivo vazio." },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, lineHeight = 22.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .horizontalScroll(rememberScrollState())
                                            .padding(18.dp),
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            SandboxedHtmlPreview(
                                html = content,
                                jsEnabled = htmlJsEnabled,
                                onToggleJs = { htmlJsEnabled = it },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                viewerMode == ViewerContentMode.TEXT -> {
                    val content = textContent.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        SelectionContainer {
                            Text(
                                text = content.ifEmpty { "Arquivo vazio." },
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(20.dp),
                            )
                        }
                    }
                }

                else -> {
                    ViewerFallbackMessage(
                        message = "Pré-visualização não disponível para este tipo de arquivo.",
                        onShare = onShare,
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewerFallbackMessage(
    message: String,
    onShare: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.solar_file_outline),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onShare,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_share))
            }
        }
    }
}
