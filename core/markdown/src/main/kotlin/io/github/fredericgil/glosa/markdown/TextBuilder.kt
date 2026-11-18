// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

/** Builds a [RenderedText] while recording, for each rendered character, the source range it came from. */
internal class TextBuilder(private val src: String) {
    private val sb = StringBuilder()
    private var starts = IntArray(64)
    private var ends = IntArray(64)
    private val styles = mutableListOf<StyleRange>()

    /** Source end of the last appended character, or -1. */
    var lastSourceEnd = -1
        private set

    val length: Int get() = sb.length

    fun append(c: Char, start: Int, end: Int) {
        if (sb.length == starts.size) {
            starts = starts.copyOf(starts.size * 2)
            ends = ends.copyOf(ends.size * 2)
        }
        val s = start.coerceIn(0, src.length)
        val e = end.coerceIn(s, src.length)
        starts[sb.length] = s
        ends[sb.length] = e
        sb.append(c)
        lastSourceEnd = maxOf(lastSourceEnd, e)
    }

    fun style(start: Int, end: Int, style: InlineStyle, destination: String? = null) {
        if (end > start) styles += StyleRange(start, end, style, destination)
    }

    /**
     * Appends [literal], aligning it with the source [segments] (each [start, end)). Handles
     * backslash escapes and entity references; a gap between segments is a line break plus any
     * container prefix. Characters that cannot be aligned map to the current source position.
     */
    fun appendAligned(literal: String, segments: List<IntRange>) {
        if (segments.isEmpty()) {
            val p = maxOf(lastSourceEnd, 0)
            literal.forEach { append(it, p, p + 1) }
            return
        }
        var seg = 0
        var i = segments[0].first
        var entity: IntRange? = null
        for (k in literal.indices) {
            val c = literal[k]
            if (entity != null && c.isLowSurrogate()) {
                append(c, entity.first, entity.last + 1)
                entity = null
                continue
            }
            entity = null
            var segEnd = segments[seg].last + 1
            if (i >= segEnd && seg + 1 < segments.size) {
                val gapStart = segEnd
                seg++
                i = segments[seg].first
                segEnd = segments[seg].last + 1
                if (c == ' ' || c == '\n') {
                    append(c, gapStart, i)
                    continue
                }
            }
            val entityEnd = if (i < segEnd && src[i] == '&') entityEnd(i, segEnd) else -1
            val literalAmpersand = c == '&' && (k + 1 >= literal.length || i + 1 >= segEnd || literal[k + 1] == src[i + 1])
            when {
                entityEnd > 0 && !literalAmpersand -> {
                    append(c, i, entityEnd)
                    if (c.isHighSurrogate()) entity = i until entityEnd
                    i = entityEnd
                }
                i < segEnd && src[i] == c -> { append(c, i, i + 1); i++ }
                i + 1 < segEnd && src[i] == '\\' && src[i + 1] == c -> { append(c, i, i + 2); i += 2 }
                else -> {
                    val p = minOf(i, segEnd - 1)
                    append(c, p, p + 1)
                    if (i < segEnd) i++
                }
            }
        }
    }

    /** End (exclusive) of an entity reference starting at [i], or -1. */
    private fun entityEnd(i: Int, limit: Int): Int {
        val semi = src.indexOf(';', i + 1)
        if (semi < 0 || semi >= limit || semi - i > 33) return -1
        val body = src.substring(i + 1, semi)
        val ok = body.matches(Regex("#[0-9]{1,7}|#[xX][0-9a-fA-F]{1,6}|[A-Za-z][A-Za-z0-9]{1,31}"))
        return if (ok) semi + 1 else -1
    }

    fun build(): RenderedText =
        RenderedText(sb.toString(), styles.toList(), starts.copyOf(sb.length), ends.copyOf(sb.length))
}
