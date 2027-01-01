// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.BatteryManager
import android.os.Build

/**
 * Immutable snapshot of the device's RenderEffect blur capability and user preference.
 */
data class BlurSettingsState(
    val isSupported: Boolean = false,
    val isEnabled: Boolean = false,
    val autoDisabledNotice: String? = null,
)

/**
 * Probes real API 31+ RenderEffect support once on first launch, persists the capability and
 * user preference locally in SharedPreferences, and disables blur automatically under low
 * memory or low battery conditions.
 */
class BlurCompatibilityManager(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadInitialState(): BlurSettingsState {
        val supported =
            if (prefs.contains(KEY_SUPPORTED)) {
                prefs.getBoolean(KEY_SUPPORTED, false)
            } else {
                val detected = probeRenderEffectSupport()
                prefs
                    .edit()
                    .putBoolean(KEY_SUPPORTED, detected)
                    .putBoolean(KEY_USER_ENABLED, detected)
                    .apply()
                detected
            }

        if (!supported) {
            return BlurSettingsState(
                isSupported = false,
                isEnabled = false,
                autoDisabledNotice = null,
            )
        }

        val userEnabled = prefs.getBoolean(KEY_USER_ENABLED, true)
        if (!userEnabled) {
            val savedNotice = prefs.getString(KEY_AUTO_DISABLED_NOTICE, null)
            return BlurSettingsState(
                isSupported = true,
                isEnabled = false,
                autoDisabledNotice = savedNotice,
            )
        }

        val constraintNotice = detectResourceConstraintNotice()
        if (constraintNotice != null) {
            prefs
                .edit()
                .putBoolean(KEY_USER_ENABLED, false)
                .putString(KEY_AUTO_DISABLED_NOTICE, constraintNotice)
                .apply()
            return BlurSettingsState(
                isSupported = true,
                isEnabled = false,
                autoDisabledNotice = constraintNotice,
            )
        }

        return BlurSettingsState(
            isSupported = true,
            isEnabled = true,
            autoDisabledNotice = null,
        )
    }

    fun setUserEnabled(enabled: Boolean): BlurSettingsState {
        val supported = prefs.getBoolean(KEY_SUPPORTED, probeRenderEffectSupport())
        if (!supported) {
            return BlurSettingsState(isSupported = false, isEnabled = false)
        }
        if (enabled) {
            val constraintNotice = detectResourceConstraintNotice()
            if (constraintNotice != null) {
                prefs
                    .edit()
                    .putBoolean(KEY_USER_ENABLED, false)
                    .putString(KEY_AUTO_DISABLED_NOTICE, constraintNotice)
                    .apply()
                return BlurSettingsState(
                    isSupported = true,
                    isEnabled = false,
                    autoDisabledNotice = constraintNotice,
                )
            }
        }
        prefs
            .edit()
            .putBoolean(KEY_USER_ENABLED, enabled)
            .remove(KEY_AUTO_DISABLED_NOTICE)
            .apply()
        return BlurSettingsState(
            isSupported = true,
            isEnabled = enabled,
            autoDisabledNotice = null,
        )
    }

    fun onLowMemoryTrim(): BlurSettingsState {
        val supported = prefs.getBoolean(KEY_SUPPORTED, false)
        if (!supported) return BlurSettingsState(isSupported = false, isEnabled = false)
        val wasEnabled = prefs.getBoolean(KEY_USER_ENABLED, false)
        if (!wasEnabled) {
            return BlurSettingsState(
                isSupported = true,
                isEnabled = false,
                autoDisabledNotice = prefs.getString(KEY_AUTO_DISABLED_NOTICE, null),
            )
        }
        val notice = LOW_MEMORY_NOTICE
        prefs
            .edit()
            .putBoolean(KEY_USER_ENABLED, false)
            .putString(KEY_AUTO_DISABLED_NOTICE, notice)
            .apply()
        return BlurSettingsState(
            isSupported = true,
            isEnabled = false,
            autoDisabledNotice = notice,
        )
    }

    private fun probeRenderEffectSupport(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        if (am?.isLowRamDevice == true) return false
        return runCatching {
            val effect = RenderEffect.createBlurEffect(18f, 18f, Shader.TileMode.CLAMP)
            effect != null
        }.getOrDefault(false)
    }

    private fun detectResourceConstraintNotice(): String? {
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        if (am != null) {
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            if (info.lowMemory) {
                return LOW_MEMORY_NOTICE
            }
        }
        val batteryIntent =
            runCatching {
                appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            }.getOrNull()
        if (batteryIntent != null) {
            val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            if (level >= 0 && scale > 0 && !isCharging) {
                val percent = (level * 100f) / scale.toFloat()
                if (percent <= 15f) {
                    return LOW_BATTERY_NOTICE
                }
            }
        }
        return null
    }

    private companion object {
        const val PREFS_NAME = "gaveta_preferences"
        const val KEY_SUPPORTED = "blur_supported"
        const val KEY_USER_ENABLED = "blur_user_enabled"
        const val KEY_AUTO_DISABLED_NOTICE = "blur_auto_disabled_notice"
        const val LOW_MEMORY_NOTICE =
            "Desfoque desativado automaticamente por pouca memória disponível."
        const val LOW_BATTERY_NOTICE =
            "Desfoque desativado automaticamente por bateria baixa."
    }
}
