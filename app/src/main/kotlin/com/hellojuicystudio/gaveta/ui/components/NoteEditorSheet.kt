// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.content.Intent
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
private const val NOTE_KEYBOARD_ANIM_MS = 200

private data class NoteUndoSnapshot(
    val fileName: String,
    val title: String,
    val lines: List<NoteLine>,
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
            raw.startsWith("[x] ") || raw.startsWith("[X] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 4), isChecklist = true, checked = true)
            raw.startsWith("[ ] ") ->
                NoteLine(id = nextId(), text = raw.removeRange(0, 4), isChecklist = true, checked = false)
            else ->
                NoteLine(id = nextId(), text = raw)
        }
    }
}

private fun serializeBody(lines: List<NoteLine>): String =
    lines.joinToString("\n") { line ->
        if (line.isChecklist) {
            if (line.checked) "[x] ${line.text}" else "[ ] ${line.text}"
        } else {
            line.text
        }
    }

private fun buildPlainTxtContent(
    title: String,
    lines: List<NoteLine>,
): String {
    val bodyText = serializeBody(lines)
    return if (title.isBlank()) {
        bodyText
    } else if (bodyText.isBlank()) {
        title
    } else {
        "$title\n$bodyText"
    }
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
    existingNamesLower: Set<String>,
): String {
    var index = 2
    while ("$baseName ($index).txt".lowercase() in existingNamesLower) {
        index++
    }
    return "$baseName ($index)"
}

/**
 * Full-height dark charcoal Material 3 Expressive Note Editor inside a ModalBottomSheet.
 *
 * - Entire sheet, discard prompt, and duplicate prompt enforce dark `surfaceContainerHigh`
 *   so no white or near-white surface can leak regardless of app theme.
 * - Single floating 56dp pill header (16dp side margins): Back on left; Undo, Share,
 *   More options, and primary pill Save button on right. No close X, no borders/gradients.
 * - Content flows directly inside the 28dp top-rounded clipped sheet with no rectangular inset
 *   and 16dp soft scroll fades at top and bottom of the scrollable text area.
 * - Floating 56dp bottom pill (12dp side margin, 12dp above navigation bar/keyboard) with
 *   external tonal FAB vertically centered beside it; rises smoothly over 200ms with the IME.
 * - Optional API 31+ backdrop blur is applied strictly to the header pill and bottom pill.
 * - Formatting menu intentionally omitted pending plain .txt vs .md decision.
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editorSessionKey = editingNote?.key ?: "new_note"

    var nextLineId by remember(editorSessionKey) { mutableStateOf(1L) }
    fun allocId(): Long = nextLineId++

    val initialFileName =
        editingNote?.indexedItem?.item?.name?.removeSuffix(".txt")?.removeSuffix(".TXT")
            ?: initialDraft?.fileName.orEmpty().removeSuffix(".txt")
    val initialTitle = editingNote?.editorTitle ?: initialDraft?.title.orEmpty()
    val initialBody = editingNote?.editorBody ?: initialDraft?.body.orEmpty()

    var fileName by remember(editorSessionKey) { mutableStateOf(initialFileName) }
    var noteTitle by remember(editorSessionKey) { mutableStateOf(initialTitle) }
    val lines =
        remember(editorSessionKey) {
            mutableStateListOf<NoteLine>().apply {
                addAll(parseNoteLines(initialBody) { allocId() })
            }
        }
    val undoStack = remember(editorSessionKey) { mutableStateListOf<NoteUndoSnapshot>() }

    var savedSnapshot by remember(editorSessionKey) {
        mutableStateOf(
            NoteUndoSnapshot(
                fileName = fileName,
                title = noteTitle,
                lines = lines.toList(),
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
    val fullSerializedContent by remember {
        derivedStateOf { buildPlainTxtContent(noteTitle, lines) }
    }
    val charCount by remember {
        derivedStateOf { fullSerializedContent.length }
    }
    val byteCount by remember {
        derivedStateOf { fullSerializedContent.toByteArray(Charsets.UTF_8).size }
    }
    val hasUnsavedChanges by remember {
        derivedStateOf {
            fileName != savedSnapshot.fileName ||
                noteTitle != savedSnapshot.title ||
                serializeBody(lines) != serializeBody(savedSnapshot.lines)
        }
    }

    fun pushUndo() {
        val snapshot = NoteUndoSnapshot(fileName = fileName, title = noteTitle, lines = lines.toList())
        if (undoStack.lastOrNull() != snapshot) {
            undoStack.add(snapshot)
            if (undoStack.size > 25) undoStack.removeAt(0)
        }
    }

    fun applyUndo() {
        val previous = undoStack.removeLastOrNull() ?: return
        fileName = previous.fileName
        noteTitle = previous.title
        lines.clear()
        lines.addAll(previous.lines)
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
    LaunchedEffect(editorSessionKey, fileName, noteTitle, lines.toList()) {
        if (editingNote != null || !hasUnsavedChanges) return@LaunchedEffect
        delay(2000L)
        onSaveDraft(fileName, noteTitle, serializeBody(lines))
        triggerSavedNowBadge()
    }

    val attachmentPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val displayName =
                    runCatching {
                        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                            if (c.moveToFirst()) c.getString(0) else null
                        }
                    }.getOrNull() ?: "anexo"
                pushUndo()
                lines.add(NoteLine(id = allocId(), text = "Anexo: $displayName"))
            }
        }

    fun requestClose() {
        if (hasUnsavedChanges && (fileName.isNotBlank() || noteTitle.isNotBlank() || lines.any { it.text.isNotBlank() })) {
            showDiscardSheet = true
        } else {
            onDismiss()
        }
    }

    fun attemptSave() {
        val cleanBase = fileName.trim().removeSuffix(".txt").removeSuffix(".TXT")
        if (validateFileName(cleanBase) != null) return
        val fullName = "$cleanBase.txt"
        val isSameAsEditing =
            editingNote != null &&
                fullName.equals(editingNote.indexedItem.item.name, ignoreCase = true)
        if (!isSameAsEditing && fullName.lowercase() in existingLower) {
            duplicateTargetName = cleanBase
            return
        }
        if (editingNote == null) onClearDraft()
        savedSnapshot = NoteUndoSnapshot(fileName = cleanBase, title = noteTitle, lines = lines.toList())
        triggerSavedNowBadge()
        onSaveNote(fullName, fullSerializedContent, isSameAsEditing)
    }

    fun shareNote() {
        val send =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, noteTitle.ifBlank { fileName.ifBlank { "Nota Gaveta" } })
                putExtra(Intent.EXTRA_TEXT, fullSerializedContent)
            }
        runCatching {
            context.startActivity(Intent.createChooser(send, "Compartilhar nota"))
        }
    }

    val supportsRuntimeBlur = blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val editorSheetSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    ModalBottomSheet(
        onDismissRequest = { requestClose() },
        sheetState = sheetState,
        shape = NoteSheetShape,
        containerColor = editorSheetSurface,
        scrimColor = Color.Black.copy(alpha = 0.50f),
        tonalElevation = 0.dp,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0.dp) },
    ) {
        val navBottom = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
        val imeBottom = with(density) { WindowInsets.ime.getBottom(density).toDp() }
        val bottomAnchorOffset by animateDpAsState(
            targetValue = maxOf(navBottom, imeBottom) + 12.dp,
            animationSpec =
                if (animationsEnabled) {
                    tween(NOTE_KEYBOARD_ANIM_MS, easing = EmphasizedEasing)
                } else {
                    snap()
                },
            label = "note_bottom_bar_offset",
        )

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.97f)
                    .clip(NoteSheetShape)
                    .background(editorSheetSurface)
                    .graphicsLayer {
                        alpha = entryAlpha
                        translationY = entryOffsetPx
                    },
        ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .clip(NoteSheetShape),
                    ) {
                        // Top breathing room for the single floating 56dp pill header
                        Spacer(modifier = Modifier.height(76.dp))

                        // Scrollable note body directly inside the clipped 28dp sheet (no rectangular inset)
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding =
                                    PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 12.dp,
                                        bottom = 24.dp,
                                    ),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                item(key = "note_meta_date") {
                                    Text(
                                        text = formattedDate,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                item(key = "note_file_name") {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        TextField(
                                            value = fileName,
                                            onValueChange = { next ->
                                                pushUndo()
                                                fileName = next.removeSuffix(".txt")
                                            },
                                            placeholder = {
                                                Text(
                                                    text = "Nome do arquivo",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            },
                                            suffix = {
                                                Text(
                                                    text = ".txt",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            },
                                            singleLine = true,
                                            isError = fileNameError != null,
                                            shape = NoteFileNameShape,
                                            colors =
                                                TextFieldDefaults.colors(
                                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent,
                                                    errorIndicatorColor = Color.Transparent,
                                                    disabledIndicatorColor = Color.Transparent,
                                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    errorTextColor = MaterialTheme.colorScheme.onSurface,
                                                    cursorColor = MaterialTheme.colorScheme.primary,
                                                ),
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .testTag("note_name_field"),
                                        )
                                        if (fileNameError != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = fileNameError.orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(start = 12.dp),
                                            )
                                        }
                                    }
                                }

                                item(key = "note_title_header") {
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
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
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
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .testTag("note_title_field"),
                                        )
                                    }
                                }

                                itemsIndexed(
                                    items = lines,
                                    key = { _, item -> item.id },
                                ) { index, line ->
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

                            // 16dp soft fade at top and bottom of scrollable text area
                            TopScrollFadeEdge(
                                canvasColor = editorSheetSurface,
                                modifier = Modifier.align(Alignment.TopCenter),
                            )
                            BottomScrollFadeEdge(
                                canvasColor = editorSheetSurface,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }

                        // Reserve exact space for the footer + floating 56dp bottom pill + bottom offset
                        Spacer(modifier = Modifier.height(bottomAnchorOffset + 92.dp))
                    }

                    // Single floating header pill (56dp height, 16dp horizontal margins, no X, no border)
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(CircleShape),
                    ) {
                        EditorFloatingPillBackdrop(
                            blurEnabled = supportsRuntimeBlur,
                            solidColor = editorSheetSurface,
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
                                    tint = MaterialTheme.colorScheme.onSurface,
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
                                    tint =
                                        if (undoStack.isNotEmpty()) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        },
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
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { overflowExpanded = true },
                                    modifier = Modifier.testTag("note_editor_more"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.solar_more_vertical_outline),
                                        contentDescription = "Mais opções",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(21.dp),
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

                            Button(
                                onClick = { attemptSave() },
                                enabled = isFileNameValid,
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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

                    // Bottom area: footer info + floating 56dp pill (12dp side margin, 12dp above nav bar/IME) + external tonal FAB
                    Column(
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = bottomAnchorOffset),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .background(editorSheetSurface.copy(alpha = 0.92f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "$charCount caracteres • $byteCount bytes",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .clip(CircleShape),
                            ) {
                                EditorFloatingPillBackdrop(
                                    blurEnabled = supportsRuntimeBlur,
                                    solidColor = editorSheetSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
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
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { attachmentPicker.launch(arrayOf("*/*")) },
                                        modifier = Modifier.testTag("note_tool_attach"),
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.solar_file_add_outline),
                                            contentDescription = "Anexar referência de arquivo",
                                            tint = MaterialTheme.colorScheme.onSurface,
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
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }

                            FloatingActionButton(
                                onClick = {
                                    pushUndo()
                                    val inheritChecklist = lines.lastOrNull()?.isChecklist == true
                                    lines.add(NoteLine(id = allocId(), text = "", isChecklist = inheritChecklist, checked = false))
                                },
                                shape = RoundedCornerShape(18.dp),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                modifier = Modifier.size(56.dp).testTag("note_add_line_fab"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_add_outline),
                                    contentDescription = "Novo item",
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
        }

        // Confirmation sheet for unsaved changes
        if (showDiscardSheet) {
            ModalBottomSheet(
                onDismissRequest = { showDiscardSheet = false },
                shape = NoteSheetShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                scrimColor = Color.Black.copy(alpha = 0.50f),
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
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
            val renamedBase = resolveAutoRenamedBase(baseName, existingLower)
            ModalBottomSheet(
                onDismissRequest = { duplicateTargetName = null },
                shape = NoteSheetShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                scrimColor = Color.Black.copy(alpha = 0.50f),
                tonalElevation = 0.dp,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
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
                        text = "\"$baseName.txt\" já existe nesta origem. Deseja substituir ou salvar como \"$renamedBase.txt\"?",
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
                                savedSnapshot = NoteUndoSnapshot(fileName = renamedBase, title = noteTitle, lines = lines.toList())
                                triggerSavedNowBadge()
                                onSaveNote("$renamedBase.txt", fullSerializedContent, false)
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
                                savedSnapshot = NoteUndoSnapshot(fileName = baseName, title = noteTitle, lines = lines.toList())
                                triggerSavedNowBadge()
                                onSaveNote("$baseName.txt", fullSerializedContent, true)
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

/**
 * Dedicated background layer for the floating header pill and bottom action pill.
 * Keeps icons and text completely crisp while applying API 31+ blur only when enabled.
 */
@Composable
private fun EditorFloatingPillBackdrop(
    blurEnabled: Boolean,
    solidColor: Color,
) {
    if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .blur(24.dp)
                    .background(Color.Black.copy(alpha = 0.85f)),
        )
    } else {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(solidColor),
        )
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
