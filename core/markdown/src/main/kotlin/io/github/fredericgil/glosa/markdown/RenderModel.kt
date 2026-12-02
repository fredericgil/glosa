// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

/** Inline styles the app turns into Compose span styles. */
enum class InlineStyle { STRONG, EMPHASIS, CODE, STRIKETHROUGH, LINK, IMAGE_ALT }

data class StyleRange(val start: Int, val end: Int, val style: InlineStyle, val destination: String? = null)

/**
 * The rendered text of one selectable unit (a paragraph, heading, code block or table cell),
 * with the position map back to the source (docs/v0.1_spec.md §3.2): rendered character i
 * comes from source characters [sourceStart(i), sourceEnd(i)).
 */
class RenderedText internal constructor(
    val text: String,
    val styles: List<StyleRange>,
    private val srcStart: IntArray,
    private val srcEnd: IntArray,
) {
    fun sourceStart(i: Int): Int = srcStart[i]
    fun sourceEnd(i: Int): Int = srcEnd[i]

    /**
     * Rule 1: the rendered range [start, end) becomes the source range from the source start of
     * its first character to the source end of its last one. Null if the range is empty.
     */
    fun toSourceRange(start: Int, end: Int): IntRange? {
        if (start < 0 || end > text.length || start >= end) return null
        val s = srcStart[start]
        val e = maxOf(srcEnd[end - 1], s + 1)
        return s until e
    }

    /** The rendered range whose characters overlap the source range [start, endExclusive). */
    fun toRenderedRange(start: Int, endExclusive: Int): IntRange? {
        var first = -1
        var last = -1
        for (i in text.indices) {
            if (srcStart[i] < endExclusive && srcEnd[i] > start) {
                if (first < 0) first = i
                last = i
            }
        }
        return if (first < 0) null else first..last
    }
}

/** Where a block sits: inside how many quotes and lists, and the list marker it shows, if any. */
data class Container(val quoteDepth: Int = 0, val listDepth: Int = 0, val marker: String? = null)

sealed interface Block {
    val container: Container

    /** The selectable texts of the block, in reading order. */
    val texts: List<RenderedText>

    data class Paragraph(override val container: Container, val text: RenderedText) : Block {
        override val texts get() = listOf(text)
    }

    data class Heading(override val container: Container, val level: Int, val text: RenderedText) : Block {
        override val texts get() = listOf(text)
    }

    /** Fenced, indented, raw HTML, link reference definitions or front matter: shown monospaced, as is. */
    data class Code(
        override val container: Container,
        val info: String,
        val text: RenderedText,
        /** A YAML front matter block at the start of the file (FR-28). */
        val frontMatter: Boolean = false,
        /**
         * FR-109: the info string of a fenced block's opening fence as written, with its source
         * positions; drawn above the code, not selectable, so not one of [texts].
         */
        val label: RenderedText? = null,
    ) : Block {
        override val texts get() = listOf(text)
    }

    data class ThematicBreak(override val container: Container) : Block {
        override val texts get() = emptyList<RenderedText>()
    }

    enum class Alignment { NONE, LEFT, CENTER, RIGHT }

    data class Table(
        override val container: Container,
        val header: List<RenderedText>,
        val rows: List<List<RenderedText>>,
        val alignments: List<Alignment>,
        /** The source line where the table starts, from 0 (FR-66, display limit L2). */
        val sourceLine: Int = 0,
    ) : Block {
        override val texts get() = header + rows.flatten()
    }
}

class MarkdownDocument(val source: String, val blocks: List<Block>)
