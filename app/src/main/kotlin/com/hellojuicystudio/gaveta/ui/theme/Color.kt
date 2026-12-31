// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.theme

import androidx.compose.ui.graphics.Color

// Fixed Material 3 Expressive high-chroma palette (no dynamic colors)
// Primary: Blue (from Gaveta logo "G")
val GavetaBlueSeed = Color(0xFF2E6BFF)
val GavetaBlueSolidFill = Color(0xFF2E6BFF)

val GavetaBluePrimaryDark = Color(0xFF75ADFF)
val GavetaBlueOnPrimaryDark = Color(0xFF001C52)
val GavetaBluePrimaryContainerDark = Color(0xFF153D8A)
val GavetaBlueOnPrimaryContainerDark = Color(0xFFDEE9FF)

val GavetaBluePrimaryLight = Color(0xFF1B56DB)
val GavetaBlueOnPrimaryLight = Color(0xFFFFFFFF)
val GavetaBluePrimaryContainerLight = Color(0xFFD8E4FF)
val GavetaBlueOnPrimaryContainerLight = Color(0xFF001B52)

// Secondary: Vibrant Teal (Verde-água) — charts ("Visão dos arquivos") & media categories
val GavetaTealPrimaryDark = Color(0xFF3FE3CA)
val GavetaTealOnPrimaryDark = Color(0xFF002B25)
val GavetaTealContainerDark = Color(0xFF0D443E)
val GavetaOnTealContainerDark = Color(0xFFC2FAF0)

val GavetaTealPrimaryLight = Color(0xFF007F73)
val GavetaTealOnPrimaryLight = Color(0xFFFFFFFF)
val GavetaTealContainerLight = Color(0xFFBFF5EC)
val GavetaOnTealContainerLight = Color(0xFF002B26)

// Tertiary: Vivid Violet / Lilac — cleanup suggestions & document/archive/apk categories
val GavetaVioletPrimaryDark = Color(0xFFC9A0FF)
val GavetaVioletOnPrimaryDark = Color(0xFF2D0A63)
val GavetaVioletContainerDark = Color(0xFF3F236B)
val GavetaOnVioletContainerDark = Color(0xFFF0E4FF)

val GavetaVioletPrimaryLight = Color(0xFF733CD1)
val GavetaVioletOnPrimaryLight = Color(0xFFFFFFFF)
val GavetaVioletContainerLight = Color(0xFFECDCFF)
val GavetaOnVioletContainerLight = Color(0xFF27005C)

// Fixed pure-black dock
val GavetaDockBlack = Color(0xFF000000)
val GavetaDockSurface = Color(0xFF1A1A1C)
val GavetaDockBorder = Color(0xFF2C2C2E)
val GavetaDockIconInactive = Color(0xFF9E9E9E)
val GavetaDockPillWhite = Color(0xFFFFFFFF)

// Charcoal / carbon content surfaces for dark mode
val GavetaDarkCanvas = Color(0xFF1C1C1E)
val GavetaDarkCard = Color(0xFF242426)
val GavetaDarkElevated = Color(0xFF2C2C2E)
val GavetaDarkSurfaceContainerLow = Color(0xFF1F2126)
val GavetaDarkSurfaceContainer = Color(0xFF23262E)
val GavetaDarkSurfaceContainerHigh = Color(0xFF282D38)
val GavetaDarkSurfaceContainerHighest = Color(0xFF313745)
val GavetaDarkBorder = Color(0xFF3A3A3C)
val GavetaDarkTextPrimary = Color(0xFFF5F5F7)
val GavetaDarkTextSecondary = Color(0xFFAEAEB4)
val GavetaDarkMutedIcon = Color(0xFFC7C7CC)

// Light mode neutral surfaces
val GavetaLightBg = Color(0xFFFFFFFF)
val GavetaLightSheet = Color(0xFFF4F6F9)
val GavetaLightSurface = Color(0xFFFFFFFF)
val GavetaLightSurfaceContainerLow = Color(0xFFF5F7FC)
val GavetaLightSurfaceContainer = Color(0xFFEFF3FA)
val GavetaLightSurfaceContainerHigh = Color(0xFFE7EDF7)
val GavetaLightSurfaceContainerHighest = Color(0xFFDFE6F3)
val GavetaLightSurfaceVariant = Color(0xFFECEFF4)
val GavetaLightOutline = Color(0xFFD5DCE6)
val GavetaLightText = Color(0xFF0E1116)
val GavetaLightTextMuted = Color(0xFF5D6574)

val GavetaStatusOkBg = Color(0xFFDCFCE7)
val GavetaStatusOkDot = Color(0xFF16A34A)
val GavetaStatusOkText = Color(0xFF14532D)
val GavetaStatusInfoBg = Color(0xFFDBEAFE)
val GavetaStatusInfoDot = Color(0xFF2563EB)
val GavetaStatusInfoText = Color(0xFF1E3A8A)

val GavetaErrorLight = Color(0xFFB42318)
val GavetaErrorContainerLight = Color(0xFFFEE4E2)
val GavetaErrorDark = Color(0xFFE5E5EA)
val GavetaErrorContainerDark = Color(0xFF323236)

// Expressive category & chart hues mapped to Primary (blue), Secondary (teal), Tertiary (violet)
// Light mode
val GavetaCategoryRec = Color(0xFF1B56DB)
val GavetaCategoryImg = Color(0xFF00897B) // Media -> Teal family
val GavetaCategoryVid = Color(0xFF028489) // Media -> Deep Aqua
val GavetaCategoryAud = Color(0xFF0D9488) // Media -> Bright Teal
val GavetaCategoryDoc = Color(0xFF733CD1) // Docs -> Violet family
val GavetaCategoryZip = Color(0xFF8B47E6) // Archives -> Bright Violet
val GavetaCategoryApk = Color(0xFF9F56F2) // APKs -> Lilac

// Dark mode (high chroma, legible on charcoal & teal/violet containers)
val GavetaCategoryRecDark = Color(0xFF75ADFF)
val GavetaCategoryImgDark = Color(0xFF3FE3CA) // Media -> Teal
val GavetaCategoryVidDark = Color(0xFF57D4F5) // Media -> Aqua-Cyan
val GavetaCategoryAudDark = Color(0xFF6EF2BF) // Media -> Mint-Teal
val GavetaCategoryDocDark = Color(0xFFC9A0FF) // Docs -> Violet
val GavetaCategoryZipDark = Color(0xFFD99CFF) // Archives -> Bright Lilac
val GavetaCategoryApkDark = Color(0xFFF09BFF) // APKs -> Orchid-Lilac

// Glow overlays
val GavetaSuggestionGlowDark = Color(0xFFA870FF)
val GavetaSuggestionGlowLight = Color(0xFF733CD1)

// Legacy aliases retained for source compatibility
val GavetaNavy = Color(0xFF152437)
val GavetaNavyDeep = Color(0xFF000000)
val GavetaTeal = GavetaTealPrimaryLight
val GavetaTealBright = GavetaTealPrimaryDark
val GavetaTealSoft = GavetaTealContainerLight
