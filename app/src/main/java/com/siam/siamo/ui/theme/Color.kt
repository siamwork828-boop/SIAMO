package com.siam.siamo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Approved SIAMO brand palette primitives.
 * All application colors are centralized here and exposed strictly through
 * [SiamoLightColorScheme], [SiamoDarkColorScheme], and [SiamoExtendedColors].
 */
internal object SiamoPalette {
    // Primary: Royal Purple (#30164D) & Dark Surfaces: Dark Purple (#1C0D2E)
    val DarkPurple950 = Color(0xFF140922)
    val DarkPurple = Color(0xFF1C0D2E)
    val RoyalPurple900 = Color(0xFF25113C)
    val RoyalPurple = Color(0xFF30164D)
    val RoyalPurple700 = Color(0xFF422168)
    val RoyalPurple600 = Color(0xFF563083)
    val RoyalPurple300 = Color(0xFFCBB4EA)
    val RoyalPurple100 = Color(0xFFECE2F8)

    // Accent: Royal Gold (#D6AD59) — used with restraint
    val RoyalGold900 = Color(0xFF3E2D08)
    val RoyalGold800 = Color(0xFF5A420E)
    val RoyalGold700 = Color(0xFF8A671D)
    val RoyalGold = Color(0xFFD6AD59)
    val RoyalGold300 = Color(0xFFE5C886)
    val RoyalGold100 = Color(0xFFF6EBD0)

    // Background & Surfaces: Cream White (#F8F2E6) and warm neutrals
    val CreamSurface = Color(0xFFFFFDF9)
    val CreamWhite = Color(0xFFF8F2E6)
    val CreamContainer = Color(0xFFF1E9D8)
    val CreamContainerHigh = Color(0xFFE8DEC9)
    val CreamContainerHighest = Color(0xFFDCD0B8)
    val WarmOutlineLight = Color(0xFFB5AC98)
    val WarmTextSecondaryLight = Color(0xFF524A5C)
    val WarmTextPrimaryLight = Color(0xFF1A1421)

    // Dark-mode neutrals & dividers
    val WarmTextPrimaryDark = Color(0xFFF5EFE3)
    val WarmTextSecondaryDark = Color(0xFFCBBFD8)
    val PurpleOutlineDark = Color(0xFF4F3470)
    val PurpleOutlineVariantDark = Color(0xFF382154)
    val PurpleDividerDark = Color(0xFF321C4B)

    // Semantic feedback
    val ErrorLight = Color(0xFFB3261E)
    val ErrorContainerLight = Color(0xFFF9DEDC)
    val ErrorDark = Color(0xFFF2B8B5)
    val ErrorContainerDark = Color(0xFF8C1D18)

    val SuccessLight = Color(0xFF2E6B4F)
    val OnSuccessContainerLight = Color(0xFF123626)
    val SuccessContainerLight = Color(0xFFD6ECE1)
    val SuccessDark = Color(0xFF86C7A9)
    val OnSuccessDark = Color(0xFF0A2A1B)
    val SuccessContainerDark = Color(0xFF1B4A34)

    val WarningLight = Color(0xFF8A671D)
    val OnWarningContainerLight = Color(0xFF3E2D08)
    val WarningContainerLight = Color(0xFFF6EBD0)
    val WarningDark = Color(0xFFD6AD59)
    val OnWarningDark = Color(0xFF2B1E04)
    val WarningContainerDark = Color(0xFF5A420E)
}

/**
 * Extended semantic colors outside the standard Material 3 color roles.
 */
@Immutable
data class SiamoExtendedColors(
    val royalGold: Color,
    val onRoyalGold: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val subtleDivider: Color
)

internal val SiamoLightExtendedColors = SiamoExtendedColors(
    royalGold = SiamoPalette.RoyalGold,
    onRoyalGold = SiamoPalette.WarmTextPrimaryLight,
    success = SiamoPalette.SuccessLight,
    onSuccess = SiamoPalette.CreamSurface,
    successContainer = SiamoPalette.SuccessContainerLight,
    onSuccessContainer = SiamoPalette.OnSuccessContainerLight,
    warning = SiamoPalette.WarningLight,
    onWarning = SiamoPalette.CreamSurface,
    warningContainer = SiamoPalette.WarningContainerLight,
    onWarningContainer = SiamoPalette.OnWarningContainerLight,
    subtleDivider = SiamoPalette.CreamContainerHigh
)

internal val SiamoDarkExtendedColors = SiamoExtendedColors(
    royalGold = SiamoPalette.RoyalGold,
    onRoyalGold = SiamoPalette.WarmTextPrimaryLight,
    success = SiamoPalette.SuccessDark,
    onSuccess = SiamoPalette.OnSuccessDark,
    successContainer = SiamoPalette.SuccessContainerDark,
    onSuccessContainer = SiamoPalette.SuccessContainerLight,
    warning = SiamoPalette.WarningDark,
    onWarning = SiamoPalette.OnWarningDark,
    warningContainer = SiamoPalette.WarningContainerDark,
    onWarningContainer = SiamoPalette.WarningContainerLight,
    subtleDivider = SiamoPalette.PurpleDividerDark
)
