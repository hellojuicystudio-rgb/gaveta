// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Fixed Material 3 Expressive high-chroma palette (no dynamic colors)
// Primary: Blue (from Gaveta logo "G", hue ~222°)
val GavetaBlueSeed = Color(0xFF2E6BFF)
val GavetaBlueSolidFill = Color(0xFF2E6BFF)

val GavetaBluePrimaryDark = Color(0xFF75ADFF)
val GavetaBlueOnPrimaryDark = Color(0xFF001C52)
val GavetaBluePrimaryContainerDark = Color(0xFF153D8A)
val GavetaBlueOnPrimaryContainerDark = Color(0xFFDEE9FF)

val GavetaBluePrimaryLight = Color(0xFF1B56DB)
val GavetaBlueOnPrimaryLight = Color(0xFFF1F3F7)
val GavetaBluePrimaryContainerLight = Color(0xFFD5E1FA)
val GavetaBlueOnPrimaryContainerLight = Color(0xFF001B52)

// Secondary: Vibrant Teal (Verde-água, hue ~180°) — charts & secondary roles
val GavetaTealPrimaryDark = Color(0xFF36E2D0)
val GavetaTealOnPrimaryDark = Color(0xFF003732)
val GavetaTealContainerDark = Color(0xFF005049)
val GavetaOnTealContainerDark = Color(0xFFAEFFF5)

val GavetaTealPrimaryLight = Color(0xFF007C73)
val GavetaTealOnPrimaryLight = Color(0xFFF1F3F7)
val GavetaTealContainerLight = Color(0xFFB5EFE7)
val GavetaOnTealContainerLight = Color(0xFF00211D)

// Secondary (neutral tonal slate-blue derived from logo blue #2E6BFF — no cyan)
val GavetaSecondaryPrimaryDark = Color(0xFFA6BEE8)
val GavetaSecondaryOnPrimaryDark = Color(0xFF0F264A)
val GavetaSecondaryContainerDark = Color(0xFF28354D)
val GavetaOnSecondaryContainerDark = Color(0xFFD6E2F9)

val GavetaSecondaryPrimaryLight = Color(0xFF3E5B8E)
val GavetaSecondaryOnPrimaryLight = Color(0xFFF1F3F7)
val GavetaSecondaryContainerLight = Color(0xFFD8DFED)
val GavetaOnSecondaryContainerLight = Color(0xFF142138)

// Tertiary: Vivid Violet (hue ~290°) — cleanup suggestions & tertiary roles
val GavetaVioletPrimaryDark = Color(0xFFC7A2FF)
val GavetaVioletOnPrimaryDark = Color(0xFF34006E)
val GavetaVioletContainerDark = Color(0xFF46227A)
val GavetaOnVioletContainerDark = Color(0xFFEBDFFF)

val GavetaVioletPrimaryLight = Color(0xFF7A3FE0)
val GavetaVioletOnPrimaryLight = Color(0xFFF1F3F7)
val GavetaVioletContainerLight = Color(0xFFE7DBF9)
val GavetaOnVioletContainerLight = Color(0xFF240057)

// Soft off-white foreground used instead of pure #FFFFFF
val GavetaSoftWhite = Color(0xFFF1F3F7)

// Fixed pure-black dock (dark mode)
val GavetaDockBlack = Color(0xFF000000)
val GavetaDockSurface = Color(0xFF1A1A1C)
val GavetaDockBorder = Color(0xFF2C2C2E)
val GavetaDockIconInactive = Color(0xFF9E9E9E)
val GavetaDockPillWhite = Color(0xFFF1F3F7)

// Light-gray tonal dock (light mode)
val GavetaDockLightContainer = Color(0xFFDDE2EB)
val GavetaDockLightSurface = Color(0xFFCFD6E2)
val GavetaDockLightBorder = Color(0xFFBBC3D2)
val GavetaDockLightText = Color(0xFF151922)
val GavetaDockLightIconInactive = Color(0xFF4F5869)

// Charcoal / carbon content surfaces for dark mode
val GavetaDarkCanvas = Color(0xFF1C1C1E)
val GavetaDarkCard = Color(0xFF242426)
val GavetaDarkElevated = Color(0xFF2C2C2E)
val GavetaDarkSurfaceContainerLow = Color(0xFF1E1E20)
val GavetaDarkSurfaceContainer = Color(0xFF222224)
val GavetaDarkSurfaceContainerHigh = Color(0xFF262628)
val GavetaDarkSurfaceContainerHighest = Color(0xFF303033)
val GavetaDarkBorder = Color(0xFF3A3A3C)
val GavetaDarkTextPrimary = Color(0xFFF1F3F7)
val GavetaDarkTextSecondary = Color(0xFFAEAEB4)
val GavetaDarkMutedIcon = Color(0xFFC7C7CC)

// Light mode neutral surfaces (soft grayish off-white — no pure white)
val GavetaLightBg = Color(0xFFE7EBF1)
val GavetaLightSheet = Color(0xFFE9EDF3)
val GavetaLightSurface = Color(0xFFECEFF4)
val GavetaLightSurfaceContainerLow = Color(0xFFEFEFF4)
val GavetaLightSurfaceContainer = Color(0xFFE5E9F0)
val GavetaLightSurfaceContainerHigh = Color(0xFFDFE4EC)
val GavetaLightSurfaceContainerHighest = Color(0xFFD6DCE7)
val GavetaLightSurfaceVariant = Color(0xFFE1E5EC)
val GavetaLightOutline = Color(0xFFC5CDDC)
val GavetaLightText = Color(0xFF12161E)
val GavetaLightTextMuted = Color(0xFF525B6B)

val GavetaStatusOkBg = Color(0xFFD2F3DF)
val GavetaStatusOkDot = Color(0xFF16A34A)
val GavetaStatusOkText = Color(0xFF14532D)
val GavetaStatusInfoBg = Color(0xFFD4E4FC)
val GavetaStatusInfoDot = Color(0xFF2563EB)
val GavetaStatusInfoText = Color(0xFF1E3A8A)

val GavetaErrorLight = Color(0xFFB42318)
val GavetaOnErrorLight = Color(0xFFF1F3F7)
val GavetaErrorContainerLight = Color(0xFFF8DDD9)
val GavetaOnErrorContainerLight = Color(0xFF410002)
val GavetaErrorDark = Color(0xFFFFB4AB)
val GavetaOnErrorDark = Color(0xFF690005)
val GavetaErrorContainerDark = Color(0xFF93000A)
val GavetaOnErrorContainerDark = Color(0xFFFFDAD6)

val GavetaOutlineVariantLight = Color(0xFFC3CBD9)
val GavetaOutlineVariantDark = Color(0xFF3A3A3D)

/**
 * Material 3 high-chroma tonal family (tones 10–90) for a single file category.
 */
@Immutable
data class CategoryTonalFamily(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color,
)

// 6 distinct hue-rotated families derived from logo blue (#2E6BFF):
// Documentos (~290° violeta), Imagens (~180° teal), Vídeos (~250° azul-índigo mais claro que o primário),
// Músicas (~340° rosa), Compactados (~45° âmbar), APKs (~140° verde).

// Light mode (primary = tone ~40, onPrimary = tone 100, container = tone ~90, onContainer = tone ~10)
val GavetaCategoryRec = GavetaBluePrimaryLight
val GavetaCategoryDoc = Color(0xFF7A3FE0) // Violet ~290°
val GavetaCategoryImg = Color(0xFF007C73) // Teal ~180°
val GavetaCategoryVid = Color(0xFF4D66EE) // Lighter Indigo-Blue ~250°
val GavetaCategoryAud = Color(0xFFC42466) // Pink/Rose ~340°
val GavetaCategoryZip = Color(0xFF9E6300) // Amber ~45°
val GavetaCategoryApk = Color(0xFF16803B) // Green ~140°

val GavetaCategoryDocContainerLight = Color(0xFFEDE1FF)
val GavetaCategoryOnDocContainerLight = Color(0xFF240057)
val GavetaCategoryImgContainerLight = Color(0xFFB7F7EE)
val GavetaCategoryOnImgContainerLight = Color(0xFF00211D)
val GavetaCategoryVidContainerLight = Color(0xFFDFE5FF)
val GavetaCategoryOnVidContainerLight = Color(0xFF06165A)
val GavetaCategoryAudContainerLight = Color(0xFFFFD9E5)
val GavetaCategoryOnAudContainerLight = Color(0xFF3E001B)
val GavetaCategoryZipContainerLight = Color(0xFFFFE0B0)
val GavetaCategoryOnZipContainerLight = Color(0xFF2E1A00)
val GavetaCategoryApkContainerLight = Color(0xFFBFF5CA)
val GavetaCategoryOnApkContainerLight = Color(0xFF00220D)

// Dark mode (primary = tone ~80, onPrimary = tone ~20, container = tone ~30, onContainer = tone ~90)
val GavetaCategoryRecDark = GavetaBluePrimaryDark
val GavetaCategoryDocDark = Color(0xFFC7A2FF) // Violet ~290°
val GavetaCategoryImgDark = Color(0xFF36E2D0) // Teal ~180°
val GavetaCategoryVidDark = Color(0xFF9AB0FF) // Lighter Indigo-Blue ~250°
val GavetaCategoryAudDark = Color(0xFFFF96BE) // Pink/Rose ~340°
val GavetaCategoryZipDark = Color(0xFFFFB84D) // Amber ~45°
val GavetaCategoryApkDark = Color(0xFF64E388) // Green ~140°

val GavetaCategoryDocOnPrimaryDark = Color(0xFF34006E)
val GavetaCategoryDocContainerDark = Color(0xFF46227A)
val GavetaCategoryOnDocContainerDark = Color(0xFFEBDFFF)

val GavetaCategoryImgOnPrimaryDark = Color(0xFF003732)
val GavetaCategoryImgContainerDark = Color(0xFF005049)
val GavetaCategoryOnImgContainerDark = Color(0xFFAEFFF5)

val GavetaCategoryVidOnPrimaryDark = Color(0xFF0E2478)
val GavetaCategoryVidContainerDark = Color(0xFF233B94)
val GavetaCategoryOnVidContainerDark = Color(0xFFE0E7FF)

val GavetaCategoryAudOnPrimaryDark = Color(0xFF5E002E)
val GavetaCategoryAudContainerDark = Color(0xFF7A1946)
val GavetaCategoryOnAudContainerDark = Color(0xFFFFD9E6)

val GavetaCategoryZipOnPrimaryDark = Color(0xFF472A00)
val GavetaCategoryZipContainerDark = Color(0xFF663E00)
val GavetaCategoryOnZipContainerDark = Color(0xFFFFDFB3)

val GavetaCategoryApkOnPrimaryDark = Color(0xFF003919)
val GavetaCategoryApkContainerDark = Color(0xFF0B5228)
val GavetaCategoryOnApkContainerDark = Color(0xFFC3FFD1)

// Notas: Light Sky-Blue / Cyan-Blue (hue ~200°), distinct from primary blue, teal images, and green APKs
val GavetaCategoryNotesLight = Color(0xFF006D9E)
val GavetaCategoryNotesContainerLight = Color(0xFFCBEFFF)
val GavetaCategoryOnNotesContainerLight = Color(0xFF001E2E)

val GavetaCategoryNotesDark = Color(0xFF6CD2FF)
val GavetaCategoryNotesOnPrimaryDark = Color(0xFF00344C)
val GavetaCategoryNotesContainerDark = Color(0xFF004C6E)
val GavetaCategoryOnNotesContainerDark = Color(0xFFC8EFFF)

// Glow overlays
val GavetaSuggestionGlowDark = Color(0xFFA870FF)
val GavetaSuggestionGlowLight = Color(0xFF7A3FE0)

// Legacy aliases retained for source compatibility
val GavetaNavy = Color(0xFF152437)
val GavetaNavyDeep = Color(0xFF000000)
val GavetaTeal = GavetaTealPrimaryLight
val GavetaTealBright = GavetaTealPrimaryDark
val GavetaTealSoft = GavetaTealContainerLight
