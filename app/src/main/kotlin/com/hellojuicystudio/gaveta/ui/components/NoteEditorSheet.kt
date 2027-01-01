// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.NoteDraft
import com.hellojuicystudio.gaveta.data.NoteSummary
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val NoteSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val NoteFileNameShape = RoundedCornerShape(20.dp)
private val ReservedFileNameChars = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

private data class NoteUndoSnapshot(
    val noteType: NoteFileType,
    val fileName: String,
    val title: String,
    val lines: List<NoteLine>,
    val richBody: String,
)

private data class NoteLine(
    val id: Long,
    val text: String,
    val isChecklist: Boolean = false,
    val checked: Boolean = false,
)

private fun parseNoteLines(
    rawBody: String,
    nextId: () -> Long,
): List<NoteLine> {
    if (rawBody.isEmpty()) {
        return listOf(NoteLine(id = nextId(), text = ""))
    }
    return rawBody.split('\n').map { raw ->
        when {
            raw.startsWith("- [x] ") || raw.startsWith("- [X] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 6), isChecklist = true, checked = true)
            raw.startsWith("- [ ] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 6), isChecklist = true, checked = false)
            raw.startsWith("[x] ") || raw.startsWith("[X] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 4), isChecklist = true, checked = true)
            raw.startsWith("[ ] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 4), isChecklist = true, checked = false)
            else ->
                NoteLine(id = nextId(), text = raw)
        }
    }
}

private fun serializeTxtLines(lines: List<NoteLine>): String =
    lines.joinToString("\n") { line ->
        if (line.isChecklist) {
            if (line.checked) "- [x] ${line.text}" else "- [ ] ${line.text}"
        } else {
            line.text
        }
    }

private fun combineTitleAndBody(
    title: String,
    bodyText: String,
): String =
    when {
        title.isBlank() -> bodyText
        bodyText.isBlank() -> title
        else -> "$title\n$bodyText"
    }

private fun validateFileName(name: String): String? {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "Digite um nome para o arquivo."
    if (trimmed.any { it in ReservedFileNameChars }) {
        return "Não use os caracteres / \\ : * ? \" < > |"
    }
    if (trimmed == "." || trimmed == "..") {
        return "Nome de arquivo inválido."
    }
    return null
}

private fun resolveAutoRenamedBase(
    baseName: String,
    extension: String,
    existingNamesLower: Set<String>,
): String {
    var index = 2
    while ("$baseName ($index)$extension".lowercase() in existingNamesLower) {
        index++
    }
    return "$baseName ($index)"
}

/**
 * Full-height Material 3 Expressive Note Editor strictly following the active theme
 * (`surfaceContainer` / `surfaceContainerHigh` / `onSurface` — zero fixed navy or white),
 * with `.txt`, `.md`, and `.html` selector pill, format-specific toolbars, Markdown preview,
 * syntax-highlighted HTML code editor, and strictly sandboxed HTML WebView preview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorSheet(
    editingNote: NoteSummary?,
    initialDraft: NoteDraft?,
    existingFileNames: Set<String>,
    blurEnabled: Boolean,
    onSaveDraft: (fileName: String, title: String, body: String) -> Unit,
    onClearDraft: () -> Unit,
    onSaveNote: (finalFileName: String, content: String, overwrite: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current
    val blurState = rememberBackdropBlurState()
    val editorSessionKey = editingNote?.key ?: "new_note"

    var nextLineId by remember(editorSessionKey) { mutableStateOf(1L) }
    fun allocId(): Long = nextLineId++

    val initialFullName = editingNote?.indexedItem?.item?.name ?: initialDraft?.fileName.orEmpty()
    val initialType = remember(editorSessionKey) { NoteFileType.fromFileName(initialFullName) }
    val initialBaseName = remember(editorSessionKey) { NoteFileType.stripKnownExtension(initialFullName) }
    val initialRawContent =
        editingNote?.rawContent
            ?: combineTitleAndBody(initialDraft?.title.orEmpty(), initialDraft?.body.orEmpty())
    val initialTxtTitle = if (initialType == NoteFileType.TXT) editingNote?.editorTitle ?: initialDraft?.title.orEmpty() else ""
    val initialTxtBody = if (initialType == NoteFileType.TXT) editingNote?.editorBody ?: initialDraft?.body.orEmpty() else initialRawContent

    var noteType by remember(editorSessionKey) { mutableStateOf(initialType) }
    var fileName by remember(editorSessionKey) { mutableStateOf(initialBaseName) }
    var noteTitle by remember(editorSessionKey) { mutableStateOf(initialTxtTitle) }
    val lines =
        remember(editorSessionKey) {
            mutableStateListOf<NoteLine>().apply {
                addAll(parseNoteLines(initialTxtBody) { allocId() })
            }
        }
    var richBody by remember(editorSessionKey) {
        mutableStateOf(
            TextFieldValue(
                text = initialRawContent,
                selection = TextRange(initialRawContent.length),
            ),
        )
    }

    var isPreviewMode by remember(editorSessionKey) { mutableStateOf(false) }
    var htmlJsEnabled by remember(editorSessionKey) { mutableStateOf(false) }
    var showTxtFormatWarning by remember(editorSessionKey) { mutableStateOf(false) }

    val undoStack = remember(editorSessionKey) { mutableStateListOf<NoteUndoSnapshot>() }
    var savedSnapshot by remember(editorSessionKey) {
        mutableStateOf(
            NoteUndoSnapshot(
                noteType = noteType,
                fileName = fileName,
                title = noteTitle,
                lines = lines.toList(),
                richBody = richBody.text,
            ),
        )
    }

    var showSavedBadge by remember { mutableStateOf(false) }
    var showDiscardSheet by remember { mutableStateOf(false) }
    var duplicateTargetName by remember { mutableStateOf<String?>(null) }
    var overflowExpanded by remember { mutableStateOf(false) }
    var contentEntered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contentEntered = true
    }

    val entryAlpha by animateFloatAsState(
        targetValue = if (contentEntered) 1f else 0f,
        animationSpec =
            if (animationsEnabled) {
                tween(250, easing = EmphasizedEasing)
            } else {
                tween(REDUCED_MOTION_FADE_MS)
            },
        label = "note_editor_entry_alpha",
    )
    val entryOffsetPx by animateFloatAsState(
        targetValue = if (contentEntered || !animationsEnabled) 0f else with(density) { 16.dp.toPx() },
        animationSpec =
            if (animationsEnabled) {
                tween(250, easing = EmphasizedEasing)
            } else {
                snap()
            },
        label = "note_editor_entry_offset",
    )

    val formattedDate =
        remember {
            val fmt = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy, HH:mm", Locale.forLanguageTag("pt-BR"))
            LocalDateTime.now().format(fmt)
        }

    val existingLower by remember(existingFileNames) {
        derivedStateOf { existingFileNames.map { it.lowercase() }.toSet() }
    }
    val fileNameError by remember(fileName) {
        derivedStateOf {
            if (fileName.isEmpty()) null else validateFileName(fileName)
        }
    }
    val isFileNameValid by remember(fileName) {
        derivedStateOf { validateFileName(fileName) == null }
    }
    val fullSerializedContent by remember(noteType) {
        derivedStateOf {
            if (noteType == NoteFileType.TXT) {
                combineTitleAndBody(noteTitle, serializeTxtLines(lines))
            } else {
                richBody.text
            }
        }
    }
    val charCount by remember {
        derivedStateOf { fullSerializedContent.length }
    }
    val byteCount by remember {
        derivedStateOf { fullSerializedContent.toByteArray(Charsets.UTF_8).size }
    }
    val hasUnsavedChanges by remember(noteType) {
        derivedStateOf {
            noteType != savedSnapshot.noteType ||
                fileName != savedSnapshot.fileName ||
                if (noteType == NoteFileType.TXT) {
                    noteTitle != savedSnapshot.title ||
                        serializeTxtLines(lines) != serializeTxtLines(savedSnapshot.lines)
                } else {
                    richBody.text != savedSnapshot.richBody
                }
        }
    }

    fun pushUndo() {
        val snapshot =
            NoteUndoSnapshot(
                noteType = noteType,
                fileName = fileName,
                title = noteTitle,
                lines = lines.toList(),
                richBody = richBody.text,
            )
        if (undoStack.lastOrNull() != snapshot) {
            undoStack.add(snapshot)
            if (undoStack.size > 25) undoStack.removeAt(0)
        }
    }

    fun applyUndo() {
        val previous = undoStack.removeLastOrNull() ?: return
        noteType = previous.noteType
        fileName = previous.fileName
        noteTitle = previous.title
        lines.clear()
        lines.addAll(previous.lines)
        richBody = TextFieldValue(previous.richBody, TextRange(previous.richBody.length))
        if (noteType == NoteFileType.TXT) isPreviewMode = false
    }

    fun switchNoteType(nextType: NoteFileType) {
        if (nextType == noteType) return
        pushUndo()
        val currentFull = fullSerializedContent
        val comingFromFormatted = noteType == NoteFileType.MD || noteType == NoteFileType.HTML
        showTxtFormatWarning = comingFromFormatted && nextType == NoteFileType.TXT

        if (nextType == NoteFileType.TXT) {
            // Preserve every character inside body lines so zero content is lost
            noteTitle = ""
            lines.clear()
            lines.addAll(parseNoteLines(currentFull) { allocId() })
            isPreviewMode = false
        } else {
            // Moving from .txt or between .md/.html preserves full text verbatim
            richBody = TextFieldValue(currentFull, TextRange(currentFull.length))
            if (nextType != NoteFileType.HTML) {
                htmlJsEnabled = false
            }
            isPreviewMode = false
        }
        noteType = nextType
    }

    fun triggerSavedNowBadge() {
        showSavedBadge = true
    }

    LaunchedEffect(showSavedBadge) {
        if (showSavedBadge) {
            delay(2000L)
            showSavedBadge = false
        }
    }

    // Auto-draft save every 2 seconds while editing a new note
    LaunchedEffect(editorSessionKey, noteType, fileName, noteTitle, lines.toList(), richBody.text) {
        if (editingNote != null || !hasUnsavedChanges) return@LaunchedEffect
        delay(2000L)
        val draftName =
            if (fileName.isNotBlank()) "${NoteFileType.stripKnownExtension(fileName)}${noteType.extension}" else ""
        if (noteType == NoteFileType.TXT) {
            onSaveDraft(draftName, noteTitle, serializeTxtLines(lines))
        } else {
            onSaveDraft(draftName, "", richBody.text)
        }
        triggerSavedNowBadge()
    }

    fun requestClose() {
        if (hasUnsavedChanges && (fileName.isNotBlank() || fullSerializedContent.isNotBlank())) {
            showDiscardSheet = true
        } else {
            onDismiss()
        }
    }

    fun attemptSave() {
        val cleanBase = NoteFileType.stripKnownExtension(fileName.trim())
        if (validateFileName(cleanBase) != null) return
        val fullName = "$cleanBase${noteType.extension}"
        val isSameAsEditing =
            editingNote != null &&
                fullName.equals(editingNote.indexedItem.item.name, ignoreCase = true)
        if (!isSameAsEditing && fullName.lowercase() in existingLower) {
            duplicateTargetName = cleanBase
            return
        }
        if (editingNote == null) onClearDraft()
        savedSnapshot =
            NoteUndoSnapshot(
                noteType = noteType,
                fileName = cleanBase,
                title = noteTitle,
                lines = lines.toList(),
                richBody = richBody.text,
            )
        triggerSavedNowBadge()
        onSaveNote(fullName, fullSerializedContent, isSameAsEditing)
    }

    fun shareNote() {
        val send =
            Intent(Intent.ACTION_SEND).apply {
                type = noteType.mimeType
                putExtra(Intent.EXTRA_SUBJECT, noteTitle.ifBlank { fileName.ifBlank { "Nota Gaveta" } })
                putExtra(Intent.EXTRA_TEXT, fullSerializedContent)
            }
        runCatching {
            context.startActivity(Intent.createChooser(send, "Compartilhar nota"))
        }
    }

    BackHandler {
        requestClose()
    }

    // Active theme colors only — zero fixed navy or white
    val editorCanvas = MaterialTheme.colorScheme.surfaceContainer
    val pillSolidSurface = MaterialTheme.colorScheme.surfaceContainerHigh
    val pillBlurTint = editorCanvas.copy(alpha = 0.85f)
    val onPill = MaterialTheme.colorScheme.onSurface
    val onPillMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerClearance = statusBarTop + FloatingHeaderTopMargin + FloatingHeaderHeight + 16.dp
    val hasOverlayHost = LocalOverlayBlurController.current != null

    CompositionLocalProvider(
        LocalMenuBackdropState provides blurState,
        LocalMenuBlurEnabled provides blurEnabled,
    ) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(editorCanvas)
                .graphicsLayer {
                    alpha = entryAlpha
                    translationY = entryOffsetPx
                },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
        ) {
            // Identical vertical order for all 3 types:
            // (floating header) -> date -> type selector & file name with extension -> body
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .backdropBlurSource(blurState, blurEnabled),
                contentPadding =
                    PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = headerClearance,
                        bottom = 16.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "note_meta_date") {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = onPillMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item(key = "note_file_name") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = NoteFileNameShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border =
                                if (fileNameError != null) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                } else {
                                    null
                                },
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextField(
                                    value = fileName,
                                    onValueChange = { next ->
                                        pushUndo()
                                        fileName = NoteFileType.stripKnownExtension(next)
                                    },
                                    placeholder = {
                                        Text(
                                            text = "Nome do arquivo",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = onPillMuted,
                                        )
                                    },
                                    singleLine = true,
                                    isError = fileNameError != null,
                                    colors =
                                        TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            errorContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            errorIndicatorColor = Color.Transparent,
                                            disabledIndicatorColor = Color.Transparent,
                                            focusedTextColor = onPill,
                                            unfocusedTextColor = onPill,
                                            errorTextColor = onPill,
                                            cursorColor = MaterialTheme.colorScheme.primary,
                                        ),
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .testTag("note_name_field"),
                                )
                                NoteTypeSelectorPill(
                                    selectedType = noteType,
                                    onSelectType = ::switchNoteType,
                                    modifier = Modifier.padding(start = 4.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                )
                            }
                        }
                        if (fileNameError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = fileNameError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                        AnimatedVisibility(
                            visible = noteType == NoteFileType.MD || noteType == NoteFileType.HTML,
                            enter = fadeIn(tween(if (animationsEnabled) 180 else REDUCED_MOTION_FADE_MS)),
                            exit = fadeOut(tween(if (animationsEnabled) 140 else REDUCED_MOTION_FADE_MS)),
                        ) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                FilledTonalButton(
                                    onClick = { isPreviewMode = !isPreviewMode },
                                    shape = CircleShape,
                                    colors =
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor =
                                                if (isPreviewMode) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                },
                                            contentColor =
                                                if (isPreviewMode) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                        ),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier =
                                        Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("note_preview_toggle"),
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPreviewMode) "Editar" else "Visualizar",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(
                            visible = showTxtFormatWarning && noteType == NoteFileType.TXT,
                            enter = fadeIn(tween(if (animationsEnabled) 180 else REDUCED_MOTION_FADE_MS)),
                            exit = fadeOut(tween(if (animationsEnabled) 140 else REDUCED_MOTION_FADE_MS)),
                        ) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, start = 6.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Ao mudar para .txt, a formatação deixa de ser exibida, mas o conteúdo não é perdido.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onPillMuted,
                                    modifier = Modifier.testTag("note_txt_format_warning"),
                                )
                            }
                        }
                    }
                }

                // Body content switches cleanly with fade-only transition under reduced motion
                item(key = "note_body_area") {
                    AnimatedContent(
                        targetState = noteType to isPreviewMode,
                        transitionSpec = {
                            fadeIn(tween(if (animationsEnabled) 200 else REDUCED_MOTION_FADE_MS)) togetherWith
                                fadeOut(tween(if (animationsEnabled) 160 else REDUCED_MOTION_FADE_MS))
                        },
                        label = "note_mode_body_transition",
                    ) { (activeType, previewing) ->
                        when {
                            activeType == NoteFileType.TXT -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp, bottom = 4.dp),
                                    ) {
                                        if (noteTitle.isEmpty()) {
                                            Text(
                                                text = "Título",
                                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                                color = onPillMuted.copy(alpha = 0.55f),
                                            )
                                        }
                                        BasicTextField(
                                            value = noteTitle,
                                            onValueChange = {
                                                pushUndo()
                                                noteTitle = it.replace("\n", "")
                                            },
                                            singleLine = true,
                                            textStyle =
                                                MaterialTheme.typography.headlineLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = onPill,
                                                ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .testTag("note_title_field"),
                                        )
                                    }

                                    lines.forEachIndexed { index, line ->
                                        NoteEditorLineRow(
                                            line = line,
                                            showPlaceholder = lines.size == 1 && line.text.isEmpty() && !line.isChecklist,
                                            animationsEnabled = animationsEnabled,
                                            onToggleCheck = {
                                                pushUndo()
                                                lines[index] = line.copy(checked = !line.checked)
                                            },
                                            onTextChange = { updated ->
                                                if (updated.contains('\n')) {
                                                    val parts = updated.split('\n', limit = 2)
                                                    pushUndo()
                                                    if (line.isChecklist && parts[0].isBlank()) {
                                                        lines[index] = line.copy(text = parts[1], isChecklist = false, checked = false)
                                                    } else {
                                                        lines[index] = line.copy(text = parts[0])
                                                        lines.add(
                                                            index + 1,
                                                            NoteLine(
                                                                id = allocId(),
                                                                text = parts[1],
                                                                isChecklist = line.isChecklist,
                                                                checked = false,
                                                            ),
                                                        )
                                                    }
                                                } else {
                                                    lines[index] = line.copy(text = updated)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            activeType == NoteFileType.MD && previewing -> {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    MarkdownPreviewContent(
                                        markdown = richBody.text,
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                                .testTag("note_markdown_preview"),
                                    )
                                }
                            }
                            activeType == NoteFileType.MD -> {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp)
                                            .heightIn(min = 240.dp),
                                ) {
                                    if (richBody.text.isEmpty()) {
                                        Text(
                                            text = "# Título em Markdown\n\nEscreva com **negrito**, *itálico*, listas ou checklists (- [ ]).",
                                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                            color = onPillMuted.copy(alpha = 0.6f),
                                        )
                                    }
                                    BasicTextField(
                                        value = richBody,
                                        onValueChange = { next ->
                                            if (next.text != richBody.text) pushUndo()
                                            richBody = next
                                        },
                                        textStyle =
                                            MaterialTheme.typography.bodyLarge.copy(
                                                lineHeight = 24.sp,
                                                color = onPill,
                                            ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 240.dp)
                                                .testTag("note_markdown_editor_field"),
                                    )
                                }
                            }
                            activeType == NoteFileType.HTML && previewing -> {
                                SandboxedHtmlPreview(
                                    html = richBody.text,
                                    jsEnabled = htmlJsEnabled,
                                    onToggleJs = { htmlJsEnabled = it },
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            else -> {
                                HtmlCodeEditorField(
                                    value = richBody,
                                    onValueChange = { next ->
                                        if (next.text != richBody.text) pushUndo()
                                        richBody = next
                                    },
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Character counter strictly anchored at the base of the body above the action bar
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(editorCanvas)
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$charCount caracteres • $byteCount bytes",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = onPillMuted,
                )
                AnimatedVisibility(
                    visible = showSavedBadge,
                    enter = fadeIn(tween(if (animationsEnabled) 180 else REDUCED_MOTION_FADE_MS)),
                    exit = fadeOut(tween(if (animationsEnabled) 240 else REDUCED_MOTION_FADE_MS)),
                ) {
                    Text(
                        text = "Salvo agora",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Bottom action bar adapts strictly to the active note type + rides above keyboard
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(FloatingHeaderHeight),
                ) {
                    FloatingPillBackdrop(
                        blurState = blurState,
                        blurEnabled = blurEnabled,
                        fallbackCanvasColor = editorCanvas,
                        shape = CircleShape,
                        overlayColor = pillBlurTint,
                        solidFallbackColor = pillSolidSurface,
                    )
                    Row(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        when (noteType) {
                            NoteFileType.TXT -> {
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        val lastIdx = lines.lastIndex
                                        if (lastIdx >= 0 && lines[lastIdx].text.isBlank()) {
                                            lines[lastIdx] =
                                                lines[lastIdx].copy(
                                                    isChecklist = !lines[lastIdx].isChecklist,
                                                    checked = false,
                                                )
                                        } else {
                                            lines.add(NoteLine(id = allocId(), text = "", isChecklist = true, checked = false))
                                        }
                                    },
                                    modifier = Modifier.testTag("note_tool_checklist"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_check_square_outline),
                                        contentDescription = "Checklist",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        val lastIdx = lines.lastIndex
                                        if (lastIdx >= 0) {
                                            lines[lastIdx] = lines[lastIdx].copy(text = "  ${lines[lastIdx].text}")
                                        }
                                    },
                                    modifier = Modifier.testTag("note_tool_indent"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.FormatIndentIncrease,
                                        contentDescription = "Indentar",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        val marker =
                                            LocalDateTime
                                                .now()
                                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                                        lines.add(NoteLine(id = allocId(), text = "[$marker] "))
                                    },
                                    modifier = Modifier.testTag("note_tool_timestamp"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_calendar_outline),
                                        contentDescription = "Inserir marcação de data",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            NoteFileType.MD -> {
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = wrapSelectionWith(richBody, "**", "**", "texto")
                                    },
                                    modifier = Modifier.testTag("note_md_bold"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatBold,
                                        contentDescription = "Negrito",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = wrapSelectionWith(richBody, "*", "*", "texto")
                                    },
                                    modifier = Modifier.testTag("note_md_italic"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatItalic,
                                        contentDescription = "Itálico",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertLinePrefix(richBody, "# ")
                                    },
                                    modifier = Modifier.testTag("note_md_heading"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Title,
                                        contentDescription = "Título",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertLinePrefix(richBody, "- ")
                                    },
                                    modifier = Modifier.testTag("note_md_list"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                        contentDescription = "Lista",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertLinePrefix(richBody, "- [ ] ")
                                    },
                                    modifier = Modifier.testTag("note_md_checklist"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_check_square_outline),
                                        contentDescription = "Checklist",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            NoteFileType.HTML -> {
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertAtCursor(richBody, "<div>", cursorOffsetFromEnd = 0)
                                    },
                                    modifier = Modifier.testTag("note_html_open_tag"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Code,
                                        contentDescription = "Abrir tag HTML",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertAtCursor(richBody, "</div>", cursorOffsetFromEnd = 0)
                                    },
                                    modifier = Modifier.testTag("note_html_close_tag"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DataObject,
                                        contentDescription = "Fechar tag HTML",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        richBody = insertAtCursor(richBody, "  ")
                                    },
                                    modifier = Modifier.testTag("note_html_indent"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.FormatIndentIncrease,
                                        contentDescription = "Indentar",
                                        tint = onPill,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pushUndo()
                                        isPreviewMode = false
                                        val formatted = formatHtmlCode(richBody.text)
                                        richBody = TextFieldValue(formatted, TextRange(formatted.length))
                                    },
                                    modifier = Modifier.testTag("note_html_format"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoFixHigh,
                                        contentDescription = "Formatar HTML",
                                        tint = onPill,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { overflowExpanded = true },
                                modifier = Modifier.testTag("note_editor_more"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_more_vertical_outline),
                                    contentDescription = "Mais opções",
                                    tint = onPill,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            ExpressiveDropdownMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false },
                            ) {
                                ExpressiveDropdownMenuItem(
                                    text = "Nova nota vazia",
                                    iconRes = R.drawable.solar_file_add_outline,
                                    onClick = {
                                        overflowExpanded = false
                                        pushUndo()
                                        fileName = ""
                                        noteTitle = ""
                                        lines.clear()
                                        lines.add(NoteLine(id = allocId(), text = ""))
                                        richBody = TextFieldValue("")
                                        isPreviewMode = false
                                        htmlJsEnabled = false
                                        showTxtFormatWarning = false
                                    },
                                    testTag = "note_menu_clear",
                                )
                                ExpressiveDropdownMenuItem(
                                    text = "Descartar rascunho",
                                    iconRes = R.drawable.solar_trash_outline,
                                    destructive = true,
                                    onClick = {
                                        overflowExpanded = false
                                        onClearDraft()
                                        onDismiss()
                                    },
                                    testTag = "note_menu_discard_draft",
                                )
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = {
                        pushUndo()
                        if (noteType == NoteFileType.TXT) {
                            val inheritChecklist = lines.lastOrNull()?.isChecklist == true
                            lines.add(NoteLine(id = allocId(), text = "", isChecklist = inheritChecklist, checked = false))
                        } else {
                            isPreviewMode = false
                            richBody = insertAtCursor(richBody, "\n")
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                    modifier = Modifier.size(FloatingHeaderHeight).testTag("note_add_line_fab"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_add_outline),
                        contentDescription = "Novo item",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        // Single floating 56dp header pill following the active theme
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        top = FloatingHeaderTopMargin,
                        start = FloatingHeaderHorizontalMargin,
                        end = FloatingHeaderHorizontalMargin,
                    )
                    .height(FloatingHeaderHeight),
        ) {
            FloatingPillBackdrop(
                blurState = blurState,
                blurEnabled = blurEnabled,
                fallbackCanvasColor = editorCanvas,
                shape = CircleShape,
                overlayColor = pillBlurTint,
                solidFallbackColor = pillSolidSurface,
            )
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { requestClose() },
                    modifier = Modifier.testTag("note_editor_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.files_back),
                        tint = onPill,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { applyUndo() },
                    enabled = undoStack.isNotEmpty(),
                    modifier = Modifier.testTag("note_editor_undo"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Desfazer",
                        tint = if (undoStack.isNotEmpty()) onPill else onPillMuted.copy(alpha = 0.45f),
                        modifier = Modifier.size(21.dp),
                    )
                }

                IconButton(
                    onClick = { shareNote() },
                    modifier = Modifier.testTag("note_editor_share"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = onPill,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Button(
                    onClick = { attemptSave() },
                    enabled = isFileNameValid,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = onPillMuted.copy(alpha = 0.18f),
                            disabledContentColor = onPillMuted,
                        ),
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .padding(end = 2.dp)
                            .testTag("note_save_button"),
                ) {
                    Text(
                        text = "Salvar",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
    }

    // Confirmation sheet for unsaved changes
    if (showDiscardSheet) {
        RegisterOverlayBlur(active = true)
        ModalBottomSheet(
            onDismissRequest = { showDiscardSheet = false },
            shape = NoteSheetShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            scrimColor = if (hasOverlayHost) Color.Transparent else Color.Black.copy(alpha = 0.32f),
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Descartar alterações?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Seu rascunho ainda não foi salvo como arquivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            showDiscardSheet = false
                            if (editingNote == null) onClearDraft()
                            onDismiss()
                        },
                        shape = CircleShape,
                        colors =
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("note_discard_confirm"),
                    ) {
                        Text("Descartar", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { showDiscardSheet = false },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("note_discard_continue"),
                    ) {
                        Text("Continuar editando", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    // Duplicate filename resolution sheet: Replace or Auto-rename
    duplicateTargetName?.let { baseName ->
        val ext = noteType.extension
        val renamedBase = resolveAutoRenamedBase(baseName, ext, existingLower)
        RegisterOverlayBlur(active = true)
        ModalBottomSheet(
            onDismissRequest = { duplicateTargetName = null },
            shape = NoteSheetShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            scrimColor = if (hasOverlayHost) Color.Transparent else Color.Black.copy(alpha = 0.32f),
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Arquivo já existe",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "\"$baseName$ext\" já existe nesta origem. Deseja substituir ou salvar como \"$renamedBase$ext\"?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            duplicateTargetName = null
                            fileName = renamedBase
                            if (editingNote == null) onClearDraft()
                            savedSnapshot =
                                NoteUndoSnapshot(
                                    noteType = noteType,
                                    fileName = renamedBase,
                                    title = noteTitle,
                                    lines = lines.toList(),
                                    richBody = richBody.text,
                                )
                            triggerSavedNowBadge()
                            onSaveNote("$renamedBase$ext", fullSerializedContent, false)
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("note_duplicate_rename"),
                    ) {
                        Text("Renomear", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            duplicateTargetName = null
                            if (editingNote == null) onClearDraft()
                            savedSnapshot =
                                NoteUndoSnapshot(
                                    noteType = noteType,
                                    fileName = baseName,
                                    title = noteTitle,
                                    lines = lines.toList(),
                                    richBody = richBody.text,
                                )
                            triggerSavedNowBadge()
                            onSaveNote("$baseName$ext", fullSerializedContent, true)
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("note_duplicate_replace"),
                    ) {
                        Text("Substituir", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteEditorLineRow(
    line: NoteLine,
    showPlaceholder: Boolean,
    animationsEnabled: Boolean,
    onToggleCheck: () -> Unit,
    onTextChange: (String) -> Unit,
) {
    val checkScale by animateFloatAsState(
        targetValue = if (line.checked) 1f else 0.92f,
        animationSpec = if (animationsEnabled) expressiveSpring() else snap(),
        label = "note_check_scale",
    )
    val checkBg by animateColorAsState(
        targetValue = if (line.checked) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = if (animationsEnabled) expressiveSpring() else tween(REDUCED_MOTION_FADE_MS),
        label = "note_check_bg",
    )
    val checkBorder by animateColorAsState(
        targetValue = if (line.checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (animationsEnabled) expressiveSpring() else tween(REDUCED_MOTION_FADE_MS),
        label = "note_check_border",
    )

    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (line.isChecklist) {
            Box(
                modifier =
                    Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleCheck,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = checkBg,
                    border = BorderStroke(2.dp, checkBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = checkScale
                                scaleY = checkScale
                            },
                ) {
                    if (line.checked) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Concluído",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            if (showPlaceholder) {
                Text(
                    text = "Escreva sua nota...",
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )
            }
            BasicTextField(
                value = line.text,
                onValueChange = onTextChange,
                textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 24.sp,
                        color =
                            if (line.checked) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        textDecoration = if (line.checked) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                keyboardActions = KeyboardActions.Default,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
