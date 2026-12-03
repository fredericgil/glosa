// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

/**
 * docs/spec.md FR-66 and §2.10, display limits L1 to L5: sizes beyond which drawing a document would
 * freeze the phone or pass the largest size Android's layout allows (decisions.md 2026-11-21 — Gap
 * detected: hostile documents freeze or close the app (NFR-25); Gap detected: the independent
 * security review finds ways to mislead the reviewer or stop the app). Lines are numbered from 1.
 */
object DisplayLimits {
    const val MAX_TEXTS = 100_000
    const val MAX_TABLE_CELLS = 1_000
    const val MAX_RUN = 10_000
    const val MAX_STYLES = 1_000
    const val MAX_TEXT_LENGTH = 100_000

    sealed interface Broken {
        /** L1, message M11. */
        data object TooManyTexts : Broken

        /** L2, message M10: the line where the table starts. */
        data class LargeTable(val line: Int) : Broken

        /** L3, message M8: the line where the run without spaces starts. */
        data class LongWord(val line: Int) : Broken

        /** L4, message M9: the line where the text starts. */
        data class ManyStyles(val line: Int) : Broken

        /** L5, message M13: the line where the text or the code block's label starts. */
        data class LongText(val line: Int) : Broken
    }

    /** The first limit [document] breaks: L1, then each block in reading order (L2, a code block's label for L3 and L5, then L3, L4 and L5 per text). */
    fun check(document: MarkdownDocument): Broken? {
        if (document.blocks.sumOf { it.texts.size } > MAX_TEXTS) return Broken.TooManyTexts
        val lines = LineNumbers(document.source)
        for (block in document.blocks) {
            val texts = block.texts
            if (block is Block.Table && texts.size > MAX_TABLE_CELLS) return Broken.LargeTable(block.sourceLine + 1)
            // FR-109: a code block's label is drawn too, before its text: L3 and L5 apply to it.
            (block as? Block.Code)?.label?.let { label ->
                longRunStart(label.text)?.let { return Broken.LongWord(lines.of(label.sourceStart(it))) }
                if (label.text.length > MAX_TEXT_LENGTH) return Broken.LongText(lines.of(label.sourceStart(0)))
            }
            for (text in texts) {
                longRunStart(text.text)?.let { return Broken.LongWord(lines.of(text.sourceStart(it))) }
                if (text.styles.size > MAX_STYLES) return Broken.ManyStyles(lines.of(text.sourceStart(0)))
                if (text.text.length > MAX_TEXT_LENGTH) return Broken.LongText(lines.of(text.sourceStart(0)))
            }
        }
        return null
    }

    /** Where the first run of more than [MAX_RUN] characters without a space, tab or line break starts. */
    private fun longRunStart(s: String): Int? {
        var start = 0
        for (i in s.indices) {
            val c = s[i]
            if (c == ' ' || c == '\t' || c == '\n') {
                start = i + 1
            } else if (i - start + 1 > MAX_RUN) {
                return start
            }
        }
        return null
    }

    private class LineNumbers(source: String) {
        private val starts = buildList {
            add(0)
            source.forEachIndexed { i, c -> if (c == '\n') add(i + 1) }
        }.toIntArray()

        fun of(offset: Int): Int {
            val i = starts.binarySearch(offset)
            return (if (i >= 0) i else -i - 2) + 1
        }
    }
}
