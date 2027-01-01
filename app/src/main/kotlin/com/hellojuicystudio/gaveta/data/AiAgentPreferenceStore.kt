// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context

class AiAgentPreferenceStore(
    context: Context,
) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, false)

    fun saveEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    private companion object {
        const val PREFS_NAME = "gaveta_ai_agent_prefs"
        const val KEY_ENABLED = "ai_agent_enabled"
    }
}
