package com.siam.siamo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val SiamoLightColorScheme: ColorScheme = lightColorScheme(
    primary = SiamoPalette.RoyalPurple,
    onPrimary = SiamoPalette.CreamSurface,
    primaryContainer = SiamoPalette.RoyalPurple100,
    onPrimaryContainer = SiamoPalette.DarkPurple,
    secondary = SiamoPalette.RoyalGold700,
    onSecondary = SiamoPalette.CreamSurface,
    secondaryContainer = SiamoPalette.RoyalGold100,
    onSecondaryContainer = SiamoPalette.RoyalGold900,
    tertiary = SiamoPalette.RoyalGold,
    onTertiary = SiamoPalette.WarmTextPrimaryLight,
    tertiaryContainer = SiamoPalette.RoyalGold100,
    onTertiaryContainer = SiamoPalette.RoyalGold900,
    background = SiamoPalette.CreamWhite,
    onBackground = SiamoPalette.WarmTextPrimaryLight,
    surface = SiamoPalette.CreamSurface,
    onSurface = SiamoPalette.WarmTextPrimaryLight,
    surfaceVariant = SiamoPalette.CreamContainer,
    onSurfaceVariant = SiamoPalette.WarmTextSecondaryLight,
    surfaceContainerLowest = SiamoPalette.CreamSurface,
    surfaceContainerLow = SiamoPalette.CreamWhite,
    surfaceContainer = SiamoPalette.CreamContainer,
    surfaceContainerHigh = SiamoPalette.CreamContainerHigh,
    surfaceContainerHighest = SiamoPalette.CreamContainerHighest,
    outline = SiamoPalette.WarmOutlineLight,
    outlineVariant = SiamoPalette.CreamContainerHighest,
    error = SiamoPalette.ErrorLight,
    onError = SiamoPalette.CreamSurface,
    errorContainer = SiamoPalette.ErrorContainerLight,
    onErrorContainer = SiamoPalette.ErrorContainerDark
)

private val SiamoDarkColorScheme: ColorScheme = darkColorScheme(
    primary = SiamoPalette.RoyalPurple300,
    onPrimary = SiamoPalette.DarkPurple950,
    primaryContainer = SiamoPalette.RoyalPurple,
    onPrimaryContainer = SiamoPalette.RoyalPurple100,
    secondary = SiamoPalette.RoyalGold300,
    onSecondary = SiamoPalette.RoyalGold900,
    secondaryContainer = SiamoPalette.RoyalGold800,
    onSecondaryContainer = SiamoPalette.RoyalGold100,
    tertiary = SiamoPalette.RoyalGold,
    onTertiary = SiamoPalette.WarmTextPrimaryLight,
    tertiaryContainer = SiamoPalette.RoyalGold800,
    onTertiaryContainer = SiamoPalette.RoyalGold100,
    background = SiamoPalette.DarkPurple,
    onBackground = SiamoPalette.WarmTextPrimaryDark,
    surface = SiamoPalette.DarkPurple,
    onSurface = SiamoPalette.WarmTextPrimaryDark,
    surfaceVariant = SiamoPalette.RoyalPurple900,
    onSurfaceVariant = SiamoPalette.WarmTextSecondaryDark,
    surfaceContainerLowest = SiamoPalette.DarkPurple950,
    surfaceContainerLow = SiamoPalette.DarkPurple,
    surfaceContainer = SiamoPalette.RoyalPurple900,
    surfaceContainerHigh = SiamoPalette.RoyalPurple,
    surfaceContainerHighest = SiamoPalette.RoyalPurple700,
    outline = SiamoPalette.PurpleOutlineDark,
    outlineVariant = SiamoPalette.PurpleOutlineVariantDark,
    error = SiamoPalette.ErrorDark,
    onError = SiamoPalette.ErrorContainerDark,
    errorContainer = SiamoPalette.ErrorContainerDark,
    onErrorContainer = SiamoPalette.ErrorContainerLight
)

private val LocalSiamoExtendedColors = staticCompositionLocalOf { SiamoLightExtendedColors }
private val LocalSiamoSpacing = staticCompositionLocalOf { SiamoSpacing() }

/**
 * Convenience accessor for custom SIAMO theme tokens alongside [MaterialTheme].
 */
object SiamoTheme {
    val extendedColors: SiamoExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSiamoExtendedColors.current

    val spacing: SiamoSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSiamoSpacing.current
}

/**
 * Root theme for SIAMO built around the approved Royal Purple, Cream White,
 * Royal Gold, and Dark Purple brand identity.
 */
@Composable
fun SiamoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SiamoDarkColorScheme else SiamoLightColorScheme
    val extendedColors = if (darkTheme) SiamoDarkExtendedColors else SiamoLightExtendedColors

    CompositionLocalProvider(
        LocalSiamoExtendedColors provides extendedColors,
        LocalSiamoSpacing provides SiamoSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SiamoTypography,
            shapes = SiamoShapes,
            content = content
        )
    }
}
