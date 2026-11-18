// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/** Converts between MRSF positions (1-based line, 0-based UTF-16 column) and offsets in a text. */
class SourceIndex(private val text: String) {
    private val lineStarts: IntArray = buildList {
        add(0)
        text.forEachIndexed { i, c -> if (c == '\n') add(i + 1) }
    }.toIntArray()

    /** Offset of [column] on 1-based [line], or null if the position is outside the text. */
    fun offset(line: Int, column: Int): Int? {
        if (line < 1 || line > lineStarts.size) return null
        val o = lineStarts[line - 1] + column
        return o.takeIf { column >= 0 && it <= text.length }
    }

    /** The source range [start, end) an anchor covers, if it still matches this text. */
    fun range(anchor: Anchor): IntRange? {
        val s = offset(anchor.line, anchor.startColumn) ?: return null
        val e = offset(anchor.endLine, anchor.endColumn) ?: return null
        if (e <= s || text.substring(s, e) != anchor.selectedText) return null
        return s until e
    }
}
