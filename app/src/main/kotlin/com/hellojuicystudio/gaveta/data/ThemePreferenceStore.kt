// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context
import com.hellojuicystudio.gaveta.ui.theme.ThemeMode

/**
 * Local SharedPreferences store for the user's chosen app theme mode.
 * Defaults to [ThemeMode.DARK] on first launch.
 */
class ThemePreferenceStore(
    context: Context,
) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, null) ?: return ThemeMode.DARK
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.DARK)
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "gaveta_preferences"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
