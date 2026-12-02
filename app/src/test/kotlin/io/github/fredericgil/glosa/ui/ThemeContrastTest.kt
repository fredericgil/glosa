// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.text.selection.TextSelectionColors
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
 * NFR-28, NFR-29: WCAG 2.2 AA contrast of every listed pair, in both schemes; docs/spec.md NFR-28
 * (v0.3) adds the selection colour as drawn, also over the highlight colour, and message M2 on the
 * selection bar; every combination of highlight, jump emphasis, selection and code-block background
 * (decisions.md 2026-12-02 — v0.3 code freeze: the accessibility review).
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

    private fun pairs(scheme: String, c: ColorScheme, highlight: (strong: Boolean, code: Boolean) -> Color, selection: TextSelectionColors): List<String> {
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
        check(scheme, f, "text on code block", c.onBackground, c.surfaceVariant, 4.5)
        check(scheme, f, "secondary text on code block", c.onSurfaceVariant, c.surfaceVariant, 4.5)
        check(scheme, f, "text on primary (buttons)", c.onPrimary, c.primary, 4.5)
        check(scheme, f, "text on primary container", c.onPrimaryContainer, c.primaryContainer, 4.5)
        check(scheme, f, "text on secondary container", c.onSecondaryContainer, c.secondaryContainer, 4.5)
        check(scheme, f, "snackbar text", c.inverseOnSurface, c.inverseSurface, 4.5)
        check(scheme, f, "snackbar action", c.inversePrimary, c.inverseSurface, 4.5)
        check(scheme, f, "error text", c.error, c.background, 4.5)
        // FR-85: M2 in the error colour on the selection bar (surfaceContainer).
        check(scheme, f, "M2 on the selection bar", c.error, c.surfaceContainer, 4.5)
        check(scheme, f, "line range on the selection bar", c.onSurface, c.surfaceContainer, 4.5)
        // The selection is drawn behind the text and a highlight's background over it (the text draws its
        // span backgrounds after the selection); both orders are checked. Inside a highlight, links are
        // drawn in the body colour (DocumentScreen's styled()), so the body-text pairs cover them.
        val sel = selection.backgroundColor
        for ((baseName, base) in listOf("background" to c.background, "code block" to c.surfaceVariant)) {
            val code = base == c.surfaceVariant
            check(scheme, f, "text on the selection on $baseName", c.onBackground, sel.compositeOver(base), 4.5)
            for ((kind, strong) in listOf("highlight" to false, "emphasis" to true)) {
                val h = highlight(strong, code)
                check(scheme, f, "text on $kind on $baseName", c.onBackground, h.compositeOver(base), 4.5)
                check(scheme, f, "text on $kind over the selection on $baseName", c.onBackground, h.compositeOver(sel.compositeOver(base)), 4.5)
                check(scheme, f, "text on the selection over $kind on $baseName", c.onBackground, sel.compositeOver(h.compositeOver(base)), 4.5)
            }
        }
        check(scheme, f, "link on the selection", c.primary, sel.compositeOver(c.background), 4.5)
        check(scheme, f, "selection handle on the background", selection.handleColor, c.background, 3.0)
        return f
    }

    @Test
    fun everyPairMeetsWcagAa() {
        val failures = pairs("light", GlosaLight, { strong, code -> highlightColor(strong, dark = false, code = code) }, SelectionLight) +
            pairs("dark", GlosaDark, { strong, code -> highlightColor(strong, dark = true, code = code) }, SelectionDark)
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
