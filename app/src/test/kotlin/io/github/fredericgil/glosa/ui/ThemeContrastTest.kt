// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * docs/v0.2_spec.md NFR-21: both schemes set every colour role, none left at the default.
 * NFR-28, NFR-29: WCAG 2.2 AA contrast of every listed pair, in both schemes.
 */
class ThemeContrastTest {
    private fun ratio(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return maxOf(la, lb).toDouble() / minOf(la, lb).toDouble()
    }

    private fun check(scheme: String, failures: MutableList<String>, name: String, fg: Color, bg: Color, min: Double) {
        val r = ratio(fg, bg)
        if (r < min) failures += "$scheme $name: %.2f < %.1f".format(r, min)
    }

    private fun pairs(scheme: String, c: ColorScheme, highlight: Color, emphasis: Color): List<String> {
        val f = mutableListOf<String>()
        val surfaces = mapOf(
            "background" to c.background,
            "surface" to c.surface,
            "sheet (surfaceContainerLow)" to c.surfaceContainerLow,
            "menu (surfaceContainer)" to c.surfaceContainer,
            "dialog (surfaceContainerHigh)" to c.surfaceContainerHigh,
        )
        for ((bgName, bg) in surfaces) {
            check(scheme, f, "body text on $bgName", c.onSurface, bg, 4.5)
            check(scheme, f, "secondary text on $bgName", c.onSurfaceVariant, bg, 4.5)
            check(scheme, f, "link text on $bgName", c.primary, bg, 4.5)
            check(scheme, f, "icons on $bgName", c.onSurfaceVariant, bg, 3.0)
            check(scheme, f, "control outline on $bgName", c.outline, bg, 3.0)
        }
        check(scheme, f, "text on highlight", c.onBackground, highlight.compositeOver(c.background), 4.5)
        check(scheme, f, "text on emphasised highlight", c.onBackground, emphasis.compositeOver(c.background), 4.5)
        check(scheme, f, "link on highlight", c.primary, highlight.compositeOver(c.background), 4.5)
        check(scheme, f, "text on code block", c.onBackground, c.surfaceVariant, 4.5)
        check(scheme, f, "secondary text on code block", c.onSurfaceVariant, c.surfaceVariant, 4.5)
        check(scheme, f, "text on primary (buttons)", c.onPrimary, c.primary, 4.5)
        check(scheme, f, "text on primary container", c.onPrimaryContainer, c.primaryContainer, 4.5)
        check(scheme, f, "text on secondary container", c.onSecondaryContainer, c.secondaryContainer, 4.5)
        check(scheme, f, "snackbar text", c.inverseOnSurface, c.inverseSurface, 4.5)
        check(scheme, f, "snackbar action", c.inversePrimary, c.inverseSurface, 4.5)
        check(scheme, f, "error text", c.error, c.background, 4.5)
        return f
    }

    @Test
    fun everyPairMeetsWcagAa() {
        val failures = pairs("light", GlosaLight, HighlightLight, HighlightEmphasisLight) +
            pairs("dark", GlosaDark, HighlightDark, HighlightEmphasisDark)
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun bothSchemesSetEveryColourRole() {
        // The roles are the Color getters of Material 3's ColorScheme (`getPrimary-0d7_KjU` and so on).
        val roles = ColorScheme::class.java.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 && it.returnType == Long::class.javaPrimitiveType }
            .map { it.name.removePrefix("get").substringBefore('-').replaceFirstChar(Char::lowercaseChar) }
            .toSet()
        assertEquals(48, roles.size, "Material 3 roles: $roles")
        val source = File("src/main/kotlin/io/github/fredericgil/glosa/ui/Theme.kt").readText()
        for (scheme in listOf("GlosaLight", "GlosaDark")) {
            val body = source.substringAfter("val $scheme: ColorScheme = ").substringBefore("\n)\n")
            val set = Regex("""^\s+(\w+) = Color\(""", RegexOption.MULTILINE).findAll(body).map { it.groupValues[1] }.toSet()
            assertTrue((roles - set).isEmpty(), "$scheme leaves at the default: ${roles - set}")
        }
    }
}
