// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GavetaExtendedColors(
    val headerCanvas: Color,
    val contentSheet: Color,
    val dockContainer: Color,
    val dockSurface: Color,
    val dockBorder: Color,
    val dockPillActive: Color,
    val dockTileAccent: Color,
    val brandBlue: Color,
    val brandBlueOnFill: Color,
    val brandBlueAccentText: Color,
    val suggestionGlow: Color,
    val isDark: Boolean,
    val statusOkBg: Color,
    val statusOkDot: Color,
    val statusOkText: Color,
    val statusInfoBg: Color,
    val statusInfoDot: Color,
    val statusInfoText: Color,
)

private val LightExtendedColors =
    GavetaExtendedColors(
        headerCanvas = GavetaLightBg,
        contentSheet = GavetaLightSheet,
        dockContainer = GavetaDockBlack,
        dockSurface = GavetaDockSurface,
        dockBorder = GavetaDockBorder,
        dockPillActive = GavetaBluePrimaryDark,
        dockTileAccent = GavetaBluePrimaryDark,
        brandBlue = GavetaBlueSolidFill,
        brandBlueOnFill = Color.White,
        brandBlueAccentText = GavetaBluePrimaryLight,
        suggestionGlow = GavetaSuggestionGlowLight,
        isDark = false,
        statusOkBg = GavetaStatusOkBg,
        statusOkDot = GavetaStatusOkDot,
        statusOkText = GavetaStatusOkText,
        statusInfoBg = GavetaStatusInfoBg,
        statusInfoDot = GavetaStatusInfoDot,
        statusInfoText = GavetaStatusInfoText,
    )

// Dark mode: pure black dock (#000000), charcoal canvas (#1C1C1E), Expressive blue/teal/violet tonal roles
private val DarkExtendedColors =
    GavetaExtendedColors(
        headerCanvas = GavetaDarkCanvas,
        contentSheet = GavetaDarkCard,
        dockContainer = GavetaDockBlack,
        dockSurface = GavetaDarkCanvas,
        dockBorder = GavetaDarkBorder,
        dockPillActive = GavetaBluePrimaryDark,
        dockTileAccent = GavetaBluePrimaryDark,
        brandBlue = GavetaBlueSolidFill,
        brandBlueOnFill = Color.White,
        brandBlueAccentText = GavetaBluePrimaryDark,
        suggestionGlow = GavetaSuggestionGlowDark,
        isDark = true,
        statusOkBg = GavetaTealContainerDark,
        statusOkDot = GavetaTealPrimaryDark,
        statusOkText = GavetaOnTealContainerDark,
        statusInfoBg = GavetaBluePrimaryContainerDark,
        statusInfoDot = GavetaBluePrimaryDark,
        statusInfoText = GavetaBlueOnPrimaryContainerDark,
    )

val LocalGavetaColors = staticCompositionLocalOf { DarkExtendedColors }

private val LightColors =
    lightColorScheme(
        primary = GavetaBluePrimaryLight,
        onPrimary = GavetaBlueOnPrimaryLight,
        primaryContainer = GavetaBluePrimaryContainerLight,
        onPrimaryContainer = GavetaBlueOnPrimaryContainerLight,
        secondary = GavetaTealPrimaryLight,
        onSecondary = GavetaTealOnPrimaryLight,
        secondaryContainer = GavetaTealContainerLight,
        onSecondaryContainer = GavetaOnTealContainerLight,
        tertiary = GavetaVioletPrimaryLight,
        onTertiary = GavetaVioletOnPrimaryLight,
        tertiaryContainer = GavetaVioletContainerLight,
        onTertiaryContainer = GavetaOnVioletContainerLight,
        background = GavetaLightSheet,
        onBackground = GavetaLightText,
        surface = GavetaLightSurface,
        onSurface = GavetaLightText,
        surfaceContainerLow = GavetaLightSurfaceContainerLow,
        surfaceContainer = GavetaLightSurfaceContainer,
        surfaceContainerHigh = GavetaLightSurfaceContainerHigh,
        surfaceContainerHighest = GavetaLightSurfaceContainerHighest,
        surfaceVariant = GavetaLightSurfaceVariant,
        onSurfaceVariant = GavetaLightTextMuted,
        outline = GavetaLightOutline,
        outlineVariant = GavetaOutlineVariantLight,
        error = GavetaErrorLight,
        onError = GavetaOnErrorLight,
        errorContainer = GavetaErrorContainerLight,
        onErrorContainer = GavetaOnErrorContainerLight,
    )

private val DarkColors =
    darkColorScheme(
        primary = GavetaBluePrimaryDark,
        onPrimary = GavetaBlueOnPrimaryDark,
        primaryContainer = GavetaBluePrimaryContainerDark,
        onPrimaryContainer = GavetaBlueOnPrimaryContainerDark,
        secondary = GavetaTealPrimaryDark,
        onSecondary = GavetaTealOnPrimaryDark,
        secondaryContainer = GavetaTealContainerDark,
        onSecondaryContainer = GavetaOnTealContainerDark,
        tertiary = GavetaVioletPrimaryDark,
        onTertiary = GavetaVioletOnPrimaryDark,
        tertiaryContainer = GavetaVioletContainerDark,
        onTertiaryContainer = GavetaOnVioletContainerDark,
        background = GavetaDarkCanvas,
        onBackground = GavetaDarkTextPrimary,
        surface = GavetaDarkCard,
        onSurface = GavetaDarkTextPrimary,
        surfaceContainerLow = GavetaDarkSurfaceContainerLow,
        surfaceContainer = GavetaDarkSurfaceContainer,
        surfaceContainerHigh = GavetaDarkSurfaceContainerHigh,
        surfaceContainerHighest = GavetaDarkSurfaceContainerHighest,
        surfaceVariant = GavetaDarkElevated,
        onSurfaceVariant = GavetaDarkTextSecondary,
        outline = GavetaDarkBorder,
        outlineVariant = GavetaOutlineVariantDark,
        error = GavetaErrorDark,
        onError = GavetaOnErrorDark,
        errorContainer = GavetaErrorContainerDark,
        onErrorContainer = GavetaOnErrorContainerDark,
    )

val GavetaShapes =
    Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun GavetaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    // Dynamic color intentionally disabled for fixed Material 3 Expressive palette
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalGavetaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GavetaTypography,
            shapes = GavetaShapes,
            content = content,
        )
    }
}
