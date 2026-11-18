// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** FR-10: follows the system light/dark setting. */
@Composable
fun GlosaTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(primary = Color(0xFF8FCFB7), background = Color(0xFF1C1B1A), surface = Color(0xFF1C1B1A))
        } else {
            lightColorScheme(primary = Color(0xFF2E5E4E), background = Color(0xFFFBF7F0), surface = Color(0xFFFBF7F0))
        },
        content = content,
    )
}

/** Background of commented passages. */
val HighlightLight = Color(0x66E8B04B)
val HighlightDark = Color(0x55E8B04B)

/** A passage just jumped to from the comment list (FR-18). */
val HighlightEmphasis = Color(0xCCE8B04B)
