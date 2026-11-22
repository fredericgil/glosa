// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.markdown.HiddenCharacters

/**
 * docs/v0.2_spec.md NFR-35: the name another app gives a document is cleaned when it is opened, so
 * it cannot add lines to the export or make the stored data grow without limit (decisions.md
 * 2026-11-21 — Gap detected: the independent security review finds ways to mislead the reviewer
 * or stop the app).
 */
object ReceivedName {
    const val MAX_LENGTH = 255
    const val FALLBACK = "document.md"

    /** Every hidden character removed, line breaks included; the first [MAX_LENGTH] characters kept. */
    fun clean(name: String): String {
        val visible = HiddenCharacters.remove(name)
        val kept = visible.codePointCount(0, visible.length).coerceAtMost(MAX_LENGTH)
        return visible.substring(0, visible.offsetByCodePoints(0, kept)).ifEmpty { FALLBACK }
    }
}
