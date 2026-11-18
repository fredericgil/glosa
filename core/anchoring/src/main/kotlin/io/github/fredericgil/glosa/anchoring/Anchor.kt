// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/**
 * Where a comment points in the source text, in MRSF v1.0 terms (docs/v0.1_spec.md §3.2):
 * lines 1-based with [endLine] inclusive; columns 0-based UTF-16 code units, [endColumn] excluded.
 */
data class Anchor(
    val selectedText: String,
    val selectedTextHash: String,
    val line: Int,
    val endLine: Int,
    val startColumn: Int,
    val endColumn: Int,
    val prefix: String,
    val suffix: String,
) {
    companion object {
        /** Rule 6 / FR-26. */
        const val MAX_SELECTED_LENGTH = 4096

        /** Rule 5. */
        const val CONTEXT_LENGTH = 32

        /**
         * Builds the anchor for the source range [start, end) of [text].
         * Returns null if the range is empty, out of bounds, or longer than [MAX_SELECTED_LENGTH].
         */
        fun fromSourceRange(text: String, start: Int, end: Int): Anchor? {
            if (start < 0 || end > text.length || start >= end) return null
            if (end - start > MAX_SELECTED_LENGTH) return null
            val selected = text.substring(start, end)
            val (line, startColumn) = position(text, start)
            val (endLine, endColumn) = position(text, end)
            return Anchor(
                selectedText = selected,
                selectedTextHash = DocumentText.sha256Hex(selected.toByteArray(Charsets.UTF_8)),
                line = line,
                endLine = endLine,
                startColumn = startColumn,
                endColumn = endColumn,
                prefix = text.substring(maxOf(0, start - CONTEXT_LENGTH), start),
                suffix = text.substring(end, minOf(text.length, end + CONTEXT_LENGTH)),
            )
        }

        /** 1-based line and 0-based column of [index] in [text]. */
        private fun position(text: String, index: Int): Pair<Int, Int> {
            var line = 1
            var lineStart = 0
            for (i in 0 until index) {
                if (text[i] == '\n') {
                    line++
                    lineStart = i + 1
                }
            }
            return line to (index - lineStart)
        }
    }
}
