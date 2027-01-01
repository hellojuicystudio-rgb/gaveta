// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R

/**
 * Bundled Inter v21 static font family with native Normal (400), Medium (500),
 * SemiBold (600), and Bold (700) weights.
 */
val InterFontFamily: FontFamily =
    FontFamily(
        Font(resId = R.font.inter, weight = FontWeight.Normal),
        Font(resId = R.font.inter_medium, weight = FontWeight.Medium),
        Font(resId = R.font.inter_semibold, weight = FontWeight.SemiBold),
        Font(resId = R.font.inter_bold, weight = FontWeight.Bold),
    )

/**
 * Applies Inter Bold (700) and tabular figures ("tnum") so counts and file sizes never jump.
 */
fun TextStyle.tabularBold(): TextStyle =
    copy(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    )

/**
 * Animates a card title's Inter weight between SemiBold (600) and Bold (700) while pressed.
 * Snaps without interpolation when reduced motion is active.
 */
@Composable
fun rememberAnimatedCardTitleStyle(
    interactionSource: InteractionSource,
    animationsEnabled: Boolean,
    baseStyle: TextStyle = MaterialTheme.typography.titleLarge,
): TextStyle {
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedWeight by animateFloatAsState(
        targetValue = if (isPressed) 700f else 600f,
        animationSpec = if (animationsEnabled) tween(durationMillis = 200) else snap(),
        label = "card_title_weight",
    )
    val resolvedWeight =
        if (animatedWeight >= 650f) {
            FontWeight.Bold
        } else {
            FontWeight.SemiBold
        }
    return remember(baseStyle, resolvedWeight) {
        baseStyle.copy(
            fontFamily = InterFontFamily,
            fontWeight = resolvedWeight,
        )
    }
}

val GavetaTypography =
    Typography(
        displaySmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.8).sp,
            ),
        // Saudação e títulos de tela: Inter Bold (700)
        headlineLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.5).sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.4).sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 27.sp,
                letterSpacing = (-0.2).sp,
            ),
        // Títulos de card e seção: Inter Bold (700)
        titleLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.2).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.1).sp,
            ),
        // Texto principal e descrições: Inter Normal (400)
        bodyLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
            ),
    )
