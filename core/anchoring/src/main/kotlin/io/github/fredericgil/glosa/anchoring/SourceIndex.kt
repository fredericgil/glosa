// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/** Converts between MRSF positions (1-based line, 0-based UTF-16 column) and offsets in a text. */
class SourceIndex(private val text: String) {
    /** Offset where each line starts; line n (1-based) starts at lineStarts[n - 1]. */
    private val lineStarts: IntArray = run {
        // Counted first, so the index is one IntArray and never a list of boxed offsets.
        var lines = 1
        for (c in text) if (c == '\n') lines++
        val starts = IntArray(lines)
        var n = 1
        text.forEachIndexed { i, c -> if (c == '\n') starts[n++] = i + 1 }
        starts
    }

    /** Offset of [column] on 1-based [line], or null if the position is outside the text. */
    fun offset(line: Int, column: Int): Int? {
        if (line < 1 || line > lineStarts.size) return null
        val start = lineStarts[line - 1]
        // Compared before adding, so a column near Int.MAX_VALUE from a damaged file cannot overflow.
        if (column < 0 || column > text.length - start) return null
        return start + column
    }

    /** The source range [start, end) an anchor covers, if it still matches this text. */
    fun range(anchor: Anchor): IntRange? {
        val s = offset(anchor.line, anchor.startColumn) ?: return null
        val e = offset(anchor.endLine, anchor.endColumn) ?: return null
        if (e <= s || text.substring(s, e) != anchor.selectedText) return null
        return s until e
    }

    /**
     * The 1-based line of source [offset], found by binary search. A line break belongs to the line
     * it ends; the offset just after one is on the next line, as `line` and `end_line` count it
     * (docs/spec.md §3.2 rule 4). An offset below 0 counts as 0, and one beyond the text as its end.
     */
    fun lineOf(offset: Int): Int {
        val o = offset.coerceIn(0, text.length)
        val i = lineStarts.binarySearch(o)
        return (if (i >= 0) i else -i - 2) + 1
    }

    /**
     * What the selection bar shows for the source [range] (FR-84, FR-85): its first line, its last
     * line and its length. [SelectionSummary.line] and [SelectionSummary.endLine] are the `line` and
     * `end_line` the anchor of [range] gets (docs/spec.md §3.2 rule 4: the end is exclusive, so a range
     * that ends just after a line break ends on the next line). The length is in UTF-16 code units
     * (§3.2 rule 6), 0 for an empty range.
     */
    fun summary(range: IntRange): SelectionSummary {
        val endExclusive = maxOf(range.first, range.last + 1)
        return SelectionSummary(
            line = lineOf(range.first),
            endLine = lineOf(endExclusive),
            length = endExclusive - range.first,
        )
    }
}

/**
 * The selection bar's data (FR-84, FR-85): the selection's source lines, 1-based with [endLine]
 * inclusive, and its source length in UTF-16 code units.
 */
data class SelectionSummary(val line: Int, val endLine: Int, val length: Int) {
    /** The selected source text is longer than §3.2 rule 6 allows: no Comment, message M2 (FR-85, FR-12, FR-26). */
    val tooLong: Boolean get() = length > Anchor.MAX_SELECTED_LENGTH
}
