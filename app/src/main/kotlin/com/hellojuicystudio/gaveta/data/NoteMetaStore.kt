// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context

/**
 * Priority chip level for pinned notes shown in the Notes screen carousel.
 */
enum class NotePriority(
    val label: String,
) {
    HIGH("Alta"),
    MEDIUM("Média"),
    LOW("Baixa"),
    ;

    fun next(): NotePriority =
        when (this) {
            HIGH -> MEDIUM
            MEDIUM -> LOW
            LOW -> HIGH
        }

    companion object {
        fun fromStored(value: String?): NotePriority =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

/**
 * Local SharedPreferences store persisting pinned note keys and per-note priority labels
 * without altering the underlying `.txt`, `.md`, or `.html` files.
 */
class NoteMetaStore(
    context: Context,
) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPinnedKeys(): Set<String> =
        prefs.getStringSet(KEY_PINNED, emptySet())?.toSet().orEmpty()

    fun setPinned(
        noteKey: String,
        pinned: Boolean,
    ): Set<String> {
        val updated = loadPinnedKeys().toMutableSet()
        if (pinned) {
            updated.add(noteKey)
        } else {
            updated.remove(noteKey)
        }
        prefs.edit().putStringSet(KEY_PINNED, updated).apply()
        return updated
    }

    fun loadPriorities(): Map<String, NotePriority> {
        val raw = prefs.all
        val prefix = KEY_PRIORITY_PREFIX
        val result = mutableMapOf<String, NotePriority>()
        for ((k, v) in raw) {
            if (k.startsWith(prefix) && v is String) {
                result[k.removePrefix(prefix)] = NotePriority.fromStored(v)
            }
        }
        return result
    }

    fun setPriority(
        noteKey: String,
        priority: NotePriority,
    ) {
        prefs.edit().putString("$KEY_PRIORITY_PREFIX$noteKey", priority.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "gaveta_note_meta"
        const val KEY_PINNED = "pinned_note_keys"
        const val KEY_PRIORITY_PREFIX = "priority_"
    }
}
