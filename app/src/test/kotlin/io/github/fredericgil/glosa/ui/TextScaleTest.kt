// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * docs/v0.2_spec.md FR-33: document text = base size × in-app size, in sp, so the system font
 * scale still applies on top; table columns grow with both.
 */
class TextScaleTest {
    @Test
    fun textSizeAndLineHeightAreMultipliedByTheInAppSize() {
        val body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
        val big = body.scaledBy(1.5f)
        assertEquals(24.sp, big.fontSize)
        assertEquals(36.sp, big.lineHeight)
        assertEquals(13.6f, body.scaledBy(0.85f).fontSize.value, 0.001f)
        assertEquals(body, body.scaledBy(1f))
    }

    @Test
    fun columnWidthsFollowTheSystemScaleTimesTheInAppSize() {
        assertEquals(114f, tableColumnWidth(10, 1f, 1f))
        assertEquals(114f * 1.5f * 1.3f, tableColumnWidth(10, 1.3f, 1.5f), 0.01f)
        // Clamped to 72–260 dp at 100 %, and the clamps scale too.
        assertEquals(72f * 2f, tableColumnWidth(1, 2f, 1f))
        assertEquals(260f * 1.5f, tableColumnWidth(500, 1f, 1.5f))
    }
}
