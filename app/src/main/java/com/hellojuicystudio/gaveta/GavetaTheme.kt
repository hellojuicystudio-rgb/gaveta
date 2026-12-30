// SPDX-License-Identifier: GPL-3.0-only

package com.hellojuicystudio.gaveta

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val lightPalette =
    lightColorScheme(
        primary = Color(0xFF314D70),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE4ECF7),
        onPrimaryContainer = Color(0xFF172A42),
        secondary = Color(0xFF56677D),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8EEF5),
        onSecondaryContainer = Color(0xFF26384D),
        background = Color(0xFFF5F6F8),
        onBackground = Color(0xFF1A1D22),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1D22),
        onSurfaceVariant = Color(0xFF515965),
        outlineVariant = Color(0xFFDDE2E8),
    )

private val darkPalette =
    darkColorScheme(
        primary = Color(0xFFB9D0F2),
        onPrimary = Color(0xFF1C334F),
        primaryContainer = Color(0xFF293D56),
        onPrimaryContainer = Color(0xFFE0EBFA),
        secondary = Color(0xFFC1CAD7),
        onSecondary = Color(0xFF29323D),
        secondaryContainer = Color(0xFF343F4D),
        onSecondaryContainer = Color(0xFFDDE5F0),
        background = Color(0xFF11151A),
        onBackground = Color(0xFFE4E8ED),
        surface = Color(0xFF1A2027),
        onSurface = Color(0xFFE4E8ED),
        onSurfaceVariant = Color(0xFFB9C2CE),
        outlineVariant = Color(0xFF39434E),
    )

@Composable
fun GavetaTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val context = LocalContext.current
    val colorScheme =
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
            darkTheme -> darkPalette
            else -> lightPalette
        }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
