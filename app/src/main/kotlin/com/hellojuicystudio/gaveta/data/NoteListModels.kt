// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import java.time.Instant

enum class NotesSortOption(
    val label: String,
) {
    RECENT("Mais recentes"),
    NAME_ASC("Nome (A–Z)"),
    NAME_DESC("Nome (Z–A)"),
}

data class NoteSummary(
    val indexedItem: IndexedFileItem,
    val title: String,
    val preview: String,
    val rawContent: String,
    val editorTitle: String,
    val editorBody: String,
    val checklistChecked: Int,
    val checklistTotal: Int,
    val modifiedAt: Instant,
) {
    val key: String
        get() = "${indexedItem.item.sourceId.value}|${indexedItem.item.fileId.value}"

    val hasChecklist: Boolean
        get() = checklistTotal > 0

    val checklistLabel: String
        get() = "$checklistChecked de $checklistTotal"
}

private fun isChecklistPrefix(line: String): Boolean = line.startsWith("[ ] ") || line.startsWith("[x] ") || line.startsWith("[X] ")

private fun stripChecklistPrefix(line: String): String = if (isChecklistPrefix(line)) line.removeRange(0, 4) else line

fun buildNoteSummary(
    indexed: IndexedFileItem,
    rawContent: String,
): NoteSummary {
    val normalizedLines = rawContent.replace("\r\n", "\n").replace('\r', '\n').split('\n')
    var checkedCount = 0
    var totalChecklist = 0
    for (line in normalizedLines) {
        if (line.startsWith("[x] ") || line.startsWith("[X] ")) {
            totalChecklist++
            checkedCount++
        } else if (line.startsWith("[ ] ")) {
            totalChecklist++
        }
    }

    val firstLine = normalizedLines.firstOrNull().orEmpty()
    val hasExplicitTitle = firstLine.isNotBlank() && !isChecklistPrefix(firstLine)
    val fallbackName =
        indexed.item.name
            .replace(Regex("\\.(txt|md|html)$", RegexOption.IGNORE_CASE), "")

    val editorTitle = if (hasExplicitTitle) firstLine else ""
    val editorBody =
        if (hasExplicitTitle) {
            normalizedLines.drop(1).joinToString("\n")
        } else {
            normalizedLines.joinToString("\n")
        }

    val title = if (hasExplicitTitle) firstLine.trim() else fallbackName
    val previewSourceLines =
        if (hasExplicitTitle) normalizedLines.drop(1) else normalizedLines
    val preview =
        previewSourceLines
            .firstOrNull { it.isNotBlank() }
            ?.let(::stripChecklistPrefix)
            ?.trim()
            .orEmpty()

    return NoteSummary(
        indexedItem = indexed,
        title = title.ifBlank { fallbackName },
        preview = preview,
        rawContent = rawContent,
        editorTitle = editorTitle,
        editorBody = editorBody,
        checklistChecked = checkedCount,
        checklistTotal = totalChecklist,
        modifiedAt = indexed.item.modifiedAt ?: Instant.EPOCH,
    )
}

fun List<NoteSummary>.sortedByOption(option: NotesSortOption): List<NoteSummary> =
    when (option) {
        NotesSortOption.RECENT -> {
            sortedWith(compareByDescending<NoteSummary> { it.modifiedAt }.thenBy { it.title.lowercase() })
        }

        NotesSortOption.NAME_ASC -> {
            sortedBy { it.title.lowercase() }
        }

        NotesSortOption.NAME_DESC -> {
            sortedByDescending { it.title.lowercase() }
        }
    }
