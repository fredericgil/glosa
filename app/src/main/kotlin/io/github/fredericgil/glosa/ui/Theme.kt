// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import io.github.fredericgil.glosa.ThemeChoice

/**
 * NFR-21: every colour role of Material 3's ColorScheme comes from Glosa's palette (green, cream,
 * warm dark, amber), in both schemes, so no Material default colour shows. ThemeContrastTest
 * checks the WCAG pairs and that no role is left at the default.
 */
val GlosaLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF2E5E4E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDE8DD),
    onPrimaryContainer = Color(0xFF0F2B21),
    inversePrimary = Color(0xFF8FCFB7),
    secondary = Color(0xFF4A635A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E7DF),
    onSecondaryContainer = Color(0xFF0C1F18),
    tertiary = Color(0xFF7A5A12),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA3),
    onTertiaryContainer = Color(0xFF271900),
    background = Color(0xFFFBF7F0),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFBF7F0),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFE8E2D6),
    onSurfaceVariant = Color(0xFF4A463F),
    surfaceTint = Color(0xFF2E5E4E),
    inverseSurface = Color(0xFF31302E),
    inverseOnSurface = Color(0xFFF4F0E8),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF7A756C),
    outlineVariant = Color(0xFFCFC8BB),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFBF7F0),
    surfaceDim = Color(0xFFDDD8CE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F1E8),
    surfaceContainer = Color(0xFFF1EBE1),
    surfaceContainerHigh = Color(0xFFECE6DB),
    surfaceContainerHighest = Color(0xFFE6E0D4),
    // Fixed roles keep the same colour in both schemes (Material 3 tones 90, 80, 10 and 30).
    primaryFixed = Color(0xFFCDE8DD),
    primaryFixedDim = Color(0xFF8FCFB7),
    onPrimaryFixed = Color(0xFF0F2B21),
    onPrimaryFixedVariant = Color(0xFF1F4D3D),
    secondaryFixed = Color(0xFFD6E7DF),
    secondaryFixedDim = Color(0xFFB3CCC1),
    onSecondaryFixed = Color(0xFF0C1F18),
    onSecondaryFixedVariant = Color(0xFF354B43),
    tertiaryFixed = Color(0xFFFFDEA3),
    tertiaryFixedDim = Color(0xFFF0C06A),
    onTertiaryFixed = Color(0xFF271900),
    onTertiaryFixedVariant = Color(0xFF5D4200),
)

val GlosaDark: ColorScheme = darkColorScheme(
    primary = Color(0xFF8FCFB7),
    onPrimary = Color(0xFF003828),
    primaryContainer = Color(0xFF1F4D3D),
    onPrimaryContainer = Color(0xFFABEBD2),
    inversePrimary = Color(0xFF2E5E4E),
    secondary = Color(0xFFB3CCC1),
    onSecondary = Color(0xFF1E352D),
    secondaryContainer = Color(0xFF354B43),
    onSecondaryContainer = Color(0xFFCFE8DC),
    tertiary = Color(0xFFF0C06A),
    onTertiary = Color(0xFF412D00),
    tertiaryContainer = Color(0xFF5D4200),
    onTertiaryContainer = Color(0xFFFFDEA3),
    background = Color(0xFF1C1B1A),
    onBackground = Color(0xFFE8E4DC),
    surface = Color(0xFF1C1B1A),
    onSurface = Color(0xFFE8E4DC),
    surfaceVariant = Color(0xFF47443E),
    onSurfaceVariant = Color(0xFFCCC6BA),
    surfaceTint = Color(0xFF8FCFB7),
    inverseSurface = Color(0xFFE8E4DC),
    inverseOnSurface = Color(0xFF31302E),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF959087),
    outlineVariant = Color(0xFF4A4640),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF42403C),
    surfaceDim = Color(0xFF1C1B1A),
    surfaceContainerLowest = Color(0xFF161514),
    surfaceContainerLow = Color(0xFF22211F),
    surfaceContainer = Color(0xFF262523),
    surfaceContainerHigh = Color(0xFF31302D),
    surfaceContainerHighest = Color(0xFF3C3A37),
    // Fixed roles keep the same colour in both schemes (Material 3 tones 90, 80, 10 and 30).
    primaryFixed = Color(0xFFCDE8DD),
    primaryFixedDim = Color(0xFF8FCFB7),
    onPrimaryFixed = Color(0xFF0F2B21),
    onPrimaryFixedVariant = Color(0xFF1F4D3D),
    secondaryFixed = Color(0xFFD6E7DF),
    secondaryFixedDim = Color(0xFFB3CCC1),
    onSecondaryFixed = Color(0xFF0C1F18),
    onSecondaryFixedVariant = Color(0xFF354B43),
    tertiaryFixed = Color(0xFFFFDEA3),
    tertiaryFixedDim = Color(0xFFF0C06A),
    onTertiaryFixed = Color(0xFF271900),
    onTertiaryFixedVariant = Color(0xFF5D4200),
)

/** Background of commented passages, drawn over the document background. */
val HighlightLight = Color(0x66E8B04B)
val HighlightDark = Color(0x40E8B04B)

/** A passage just jumped to from the comment list (FR-18). */
val HighlightEmphasisLight = Color(0xCCE8B04B)

/**
 * NFR-28, dark scheme: the light amber lifts the background towards the text, so with the selection
 * under or over it the jump emphasis, and any highlight on a code block's background, fall below
 * 4.5:1. They use a darker amber instead (docs/spec.md §7, Colours).
 */
val HighlightEmphasisDark = Color(0xE06B4208)
val HighlightCodeDark = Color(0xA05E3A06)
val HighlightEmphasisCodeDark = Color(0xF05E3A06)

/** The background of a commented passage: [strong] while emphasised (FR-107), [code] on a code block's background. */
fun highlightColor(strong: Boolean, dark: Boolean, code: Boolean): Color = when {
    !dark -> if (strong) HighlightEmphasisLight else HighlightLight
    code -> if (strong) HighlightEmphasisCodeDark else HighlightCodeDark
    else -> if (strong) HighlightEmphasisDark else HighlightDark
}

/**
 * NFR-28: the selection, drawn behind the text (and under a highlight's background, which the text
 * draws over it), in Glosa's primary colour; light enough that body and link text keep 4.5:1 on it,
 * also where it meets a commented passage. The handles are the primary colour itself (NFR-29).
 */
val SelectionLight = TextSelectionColors(handleColor = GlosaLight.primary, backgroundColor = GlosaLight.primary.copy(alpha = 0.25f))
val SelectionDark = TextSelectionColors(handleColor = GlosaDark.primary, backgroundColor = GlosaDark.primary.copy(alpha = 0.25f))

/** Whether the dark scheme is in use, whatever the phone's setting (FR-32). */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** FR-33: the in-app document text size, on top of the system font scale. */
val LocalTextScale = staticCompositionLocalOf { 1.0f }

@Composable
fun isDark(choice: ThemeChoice): Boolean = when (choice) {
    ThemeChoice.SYSTEM -> isSystemInDarkTheme()
    ThemeChoice.LIGHT -> false
    ThemeChoice.DARK -> true
}

/**
 * FR-10, FR-31, FR-32: the theme setting (by default the system's), and the document text size.
 * §7, "Colours": Glosa's selection colours, set inside MaterialTheme, which sets its own.
 */
@Composable
fun GlosaTheme(dark: Boolean, textScale: Float, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides dark, LocalTextScale provides textScale) {
        MaterialTheme(colorScheme = if (dark) GlosaDark else GlosaLight) {
            CompositionLocalProvider(LocalTextSelectionColors provides if (dark) SelectionDark else SelectionLight, content = content)
        }
    }
}
