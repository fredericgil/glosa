// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import io.github.fredericgil.glosa.markdown.DisplayLimits.Broken
import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/v0.2_spec.md FR-66: each display limit at its value passes, one above is broken, with its line. */
class DisplayLimitsTest {
    private fun check(source: String) = DisplayLimits.check(MarkdownRenderer.render(source))

    private fun table(cells: Int): String = "| h |\n|---|\n" + "| x |\n".repeat(cells - 1)

    @Test
    fun l1TooManyTexts() {
        assertEquals(null, check("a\n\n".repeat(100_000)))
        assertEquals(Broken.TooManyTexts, check("a\n\n".repeat(100_001)))
    }

    @Test
    fun l2TableCells() {
        assertEquals(null, check("Intro\n\n" + table(1_000)))
        assertEquals(Broken.LargeTable(3), check("Intro\n\n" + table(1_001)))
        assertEquals(Broken.LargeTable(5), check("Intro\n\n- item\n\n  " + table(1_001).replace("\n|", "\n  |")))
    }

    /** FR-110: a row's cells beyond the header's count are drawn, so they count for L2. */
    @Test
    fun l2CountsExtraCells() {
        val header = "| h |\n|---|\n"
        assertEquals(null, check(header + "|" + " x |".repeat(999) + "\n"))
        assertEquals(Broken.LargeTable(1), check(header + "|" + " x |".repeat(1_000) + "\n"))
    }

    @Test
    fun l3RunWithoutSpaces() {
        assertEquals(null, check("Intro\n\nx " + "a".repeat(10_000) + " y"))
        assertEquals(Broken.LongWord(3), check("Intro\n\nx " + "a".repeat(10_001) + " y"))
        assertEquals(Broken.LongWord(5), check("Intro\n\n```\nfirst line\n" + "b".repeat(10_001) + "\n```\n"))
        // A soft line break inside the paragraph ends the run.
        assertEquals(null, check("Intro\n\n" + "a".repeat(6_000) + "\n" + "a".repeat(6_000)))
    }

    @Test
    fun l4InlineStyles() {
        val styles = { n: Int -> (1..n).joinToString(" ") { "*a*" } }
        assertEquals(null, check("Intro\n\n" + styles(1_000)))
        assertEquals(Broken.ManyStyles(3), check("Intro\n\n" + styles(1_001)))
        assertEquals(Broken.ManyStyles(1), check((1..1_001).joinToString(" ") { "[l](https://example.com/$it)" }))
    }

    @Test
    fun l5TextLength() {
        // Words of at most 9,998 characters, so L3 never applies, ending with a letter: 100,000 characters, then one more.
        val text = { n: Int -> ("a".repeat(9_998) + " ").repeat(11).take(n) }
        assertEquals(null, check("Intro\n\n" + text(100_000)))
        assertEquals(Broken.LongText(3), check("Intro\n\n" + text(100_001)))
        // A code block is one text: its line breaks do not split it.
        assertEquals(Broken.LongText(4), check("Intro\n\n```\n" + "a\n".repeat(50_001) + "```\n"))
    }

    @Test
    fun aCodeBlocksLabelCountsForL3AndL5() {
        // FR-109: the info string is drawn as a label, so its runs and its length are limited too.
        assertEquals(null, check("Intro\n\n```x " + "a".repeat(10_000) + "\ncode\n```\n"))
        assertEquals(Broken.LongWord(3), check("Intro\n\n```x " + "a".repeat(10_001) + "\ncode\n```\n"))
        val words = { n: Int -> ("a".repeat(9_998) + " ").repeat(11).take(n) }
        assertEquals(null, check("Intro\n\n```" + words(100_000) + "\ncode\n```\n"))
        assertEquals(Broken.LongText(3), check("Intro\n\n```" + words(100_001) + "\ncode\n```\n"))
        // The label is checked before the block's own text.
        assertEquals(Broken.LongWord(3), check("Intro\n\n```" + "a".repeat(10_001) + "\n" + "b".repeat(10_001) + "\n```\n"))
    }

    @Test
    fun theFirstLimitInReadingOrderWins() {
        val longWord = "x " + "a".repeat(10_001)
        assertEquals(Broken.LongWord(1), check(longWord + "\n\n" + table(1_001)))
        assertEquals(Broken.LargeTable(1), check(table(1_001) + "\n" + longWord))
        // Within one text, a long run is reported before many styles, and many styles before its length.
        assertEquals(Broken.LongWord(1), check("[*".repeat(60_000)))
        assertEquals(Broken.ManyStyles(1), check((1..20_000).joinToString(" ") { "*abcdef*" }))
    }
}
