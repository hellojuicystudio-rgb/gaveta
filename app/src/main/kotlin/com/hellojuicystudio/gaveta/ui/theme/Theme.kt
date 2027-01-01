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
    val dockContent: Color,
    val dockContentMuted: Color,
    val dockIndicator: Color,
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
        dockContainer = GavetaDockLightContainer,
        dockSurface = GavetaDockLightSurface,
        dockBorder = GavetaDockLightBorder,
        dockContent = GavetaDockLightText,
        dockContentMuted = GavetaDockLightIconInactive,
        dockIndicator = GavetaBluePrimaryLight.copy(alpha = 0.14f),
        dockPillActive = GavetaBluePrimaryLight,
        dockTileAccent = GavetaBluePrimaryLight,
        brandBlue = GavetaBlueSolidFill,
        brandBlueOnFill = GavetaSoftWhite,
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

// Dark mode (default): dark surfaceContainer canvas, tonal family cards, pure black dock
private val DarkExtendedColors =
    GavetaExtendedColors(
        headerCanvas = GavetaDarkSurfaceContainer,
        contentSheet = GavetaDarkCard,
        dockContainer = GavetaDockBlack,
        dockSurface = GavetaDarkCanvas,
        dockBorder = GavetaDarkBorder,
        dockContent = GavetaSoftWhite,
        dockContentMuted = GavetaDockIconInactive,
        dockIndicator = GavetaSoftWhite.copy(alpha = 0.14f),
        dockPillActive = GavetaBluePrimaryDark,
        dockTileAccent = GavetaBluePrimaryDark,
        brandBlue = GavetaBlueSolidFill,
        brandBlueOnFill = GavetaSoftWhite,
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
        secondary = GavetaSecondaryPrimaryLight,
        onSecondary = GavetaSecondaryOnPrimaryLight,
        secondaryContainer = GavetaSecondaryContainerLight,
        onSecondaryContainer = GavetaOnSecondaryContainerLight,
        tertiary = GavetaVioletPrimaryLight,
        onTertiary = GavetaVioletOnPrimaryLight,
        tertiaryContainer = GavetaVioletContainerLight,
        onTertiaryContainer = GavetaOnVioletContainerLight,
        background = GavetaLightSheet,
        onBackground = GavetaLightText,
        surface = GavetaLightSurface,
        onSurface = GavetaLightText,
        surfaceDim = GavetaLightSurfaceContainerHigh,
        surfaceBright = GavetaLightSurface,
        surfaceContainerLowest = GavetaLightSurface,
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
        secondary = GavetaSecondaryPrimaryDark,
        onSecondary = GavetaSecondaryOnPrimaryDark,
        secondaryContainer = GavetaSecondaryContainerDark,
        onSecondaryContainer = GavetaOnSecondaryContainerDark,
        tertiary = GavetaVioletPrimaryDark,
        onTertiary = GavetaVioletOnPrimaryDark,
        tertiaryContainer = GavetaVioletContainerDark,
        onTertiaryContainer = GavetaOnVioletContainerDark,
        background = GavetaDarkSurfaceContainer,
        onBackground = GavetaDarkTextPrimary,
        surface = GavetaDarkCard,
        onSurface = GavetaDarkTextPrimary,
        surfaceDim = GavetaDarkCanvas,
        surfaceBright = GavetaDarkElevated,
        surfaceContainerLowest = GavetaDarkCanvas,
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

    // Dynamic color intentionally disabled so system colors never override the chosen theme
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
