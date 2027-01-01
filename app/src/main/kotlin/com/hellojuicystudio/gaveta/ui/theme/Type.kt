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
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hellojuicystudio.gaveta.R
import kotlin.math.roundToInt

@OptIn(ExperimentalTextApi::class)
private fun robotoFlexFont(
    weight: Int,
    width: Float = 100f,
): Font =
    Font(
        resId = R.font.roboto_flex,
        weight = FontWeight(weight),
        variationSettings =
            FontVariation.Settings(
                FontVariation.weight(weight),
                FontVariation.width(width),
            ),
    )

/**
 * Variable Roboto Flex font family with weight (wght) and width (wdth) axes.
 */
val RobotoFlexFontFamily: FontFamily =
    FontFamily(
        robotoFlexFont(weight = 400, width = 100f),
        robotoFlexFont(weight = 500, width = 100f),
        robotoFlexFont(weight = 600, width = 100f),
        robotoFlexFont(weight = 700, width = 100f),
    )

/**
 * Condensed-width Roboto Flex family (width 90) for supporting copy.
 */
val RobotoFlexNarrowFontFamily: FontFamily =
    FontFamily(
        robotoFlexFont(weight = 400, width = 90f),
        robotoFlexFont(weight = 500, width = 90f),
        robotoFlexFont(weight = 600, width = 90f),
        robotoFlexFont(weight = 700, width = 90f),
    )

/**
 * Applies bold weight (700) and tabular figures ("tnum") so counts and file sizes never jump.
 */
fun TextStyle.tabularBold(): TextStyle =
    copy(
        fontFamily = RobotoFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    )

/**
 * Animates a card title's variable Roboto Flex weight from 600 to 700 over 200ms while pressed.
 * Snaps without interpolation when reduced motion is active.
 */
@OptIn(ExperimentalTextApi::class)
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
    val quantizedWeight = (animatedWeight / 5f).roundToInt().coerceIn(120, 140) * 5
    return remember(baseStyle, quantizedWeight) {
        if (quantizedWeight == 600) {
            baseStyle.copy(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.SemiBold,
            )
        } else if (quantizedWeight == 700) {
            baseStyle.copy(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Bold,
            )
        } else {
            val variableFamily = FontFamily(robotoFlexFont(weight = quantizedWeight, width = 100f))
            baseStyle.copy(
                fontFamily = variableFamily,
                fontWeight = FontWeight(quantizedWeight),
            )
        }
    }
}

val GavetaTypography =
    Typography(
        displaySmall =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.8).sp,
            ),
        // Saudação e títulos de tela: peso 700, largura 100
        headlineLarge =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.5).sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.4).sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 27.sp,
                letterSpacing = (-0.2).sp,
            ),
        // Títulos de card: peso 600, largura 100
        titleLarge =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.15).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            ),
        // Textos de apoio: peso 400, largura 90
        bodyMedium =
            TextStyle(
                fontFamily = RobotoFlexNarrowFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = RobotoFlexNarrowFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = RobotoFlexFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
            ),
    )
