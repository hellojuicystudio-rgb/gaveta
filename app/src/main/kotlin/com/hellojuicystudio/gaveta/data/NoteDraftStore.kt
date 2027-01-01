// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context

data class NoteDraft(
    val fileName: String,
    val title: String,
    val body: String,
    val savedAtMillis: Long,
)

/**
 * Local SharedPreferences store for auto-saving and recovering unsaved plain-text note drafts.
 */
class NoteDraftStore(
    context: Context,
) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadDraft(): NoteDraft? {
        val fileName = prefs.getString(KEY_FILE_NAME, null) ?: return null
        val title = prefs.getString(KEY_TITLE, "").orEmpty()
        val body = prefs.getString(KEY_BODY, "").orEmpty()
        val savedAt = prefs.getLong(KEY_SAVED_AT, 0L)
        if (fileName.isBlank() && title.isBlank() && body.isBlank()) return null
        return NoteDraft(fileName = fileName, title = title, body = body, savedAtMillis = savedAt)
    }

    fun saveDraft(
        fileName: String,
        title: String,
        body: String,
    ) {
        if (fileName.isBlank() && title.isBlank() && body.isBlank()) {
            clearDraft()
            return
        }
        prefs
            .edit()
            .putString(KEY_FILE_NAME, fileName)
            .putString(KEY_TITLE, title)
            .putString(KEY_BODY, body)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun clearDraft() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "gaveta_note_draft"
        const val KEY_FILE_NAME = "draft_file_name"
        const val KEY_TITLE = "draft_title"
        const val KEY_BODY = "draft_body"
        const val KEY_SAVED_AT = "draft_saved_at"
    }
}
