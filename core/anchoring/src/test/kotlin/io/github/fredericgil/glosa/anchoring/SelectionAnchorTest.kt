// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import io.github.fredericgil.glosa.markdown.TextRef
import io.github.fredericgil.glosa.markdown.passageOf
import io.github.fredericgil.glosa.markdown.sourceRange
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * docs/spec.md §3.2, E1 to E11 decoded from rendered positions (FR-82, FR-13, NFR-10): the rendered
 * start and end of each example, found in the render model of the fixture, go through
 * MarkdownDocument.sourceRange and Anchor.fromSourceRange. Then the selection bar's data (FR-84,
 * FR-85) and the length limit (FR-12, FR-26).
 */
class SelectionAnchorTest {
    private val bytes = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readBytes()
    private val text = (DocumentText.decode(bytes) as DocumentText.Result.Ok).document.text
    private val doc = MarkdownRenderer.render(text)
    private val index = SourceIndex(text)

    /** The first text, in reading order, that holds [rendered] and whose block passes [where]. */
    private fun MarkdownDocument.find(rendered: String, where: (Block) -> Boolean = { true }): Pair<TextRef, Int> {
        for ((b, block) in blocks.withIndex()) {
            if (!where(block)) continue
            for ((t, rt) in block.texts.withIndex()) {
                val i = rt.text.indexOf(rendered)
                if (i >= 0) return TextRef(b, t) to i
            }
        }
        error("not rendered: $rendered")
    }

    /** The source range of a drag from the start of [from] to the end of [to]. */
    private fun rangeOf(from: String, to: String = from, fromWhere: (Block) -> Boolean = { true }): IntRange {
        val (first, start) = doc.find(from, fromWhere)
        val (last, endStart) = doc.find(to)
        return assertNotNull(doc.sourceRange(first, start, last, endStart + to.length), "$from → $to")
    }

    private fun anchorOf(range: IntRange): Anchor =
        assertNotNull(Anchor.fromSourceRange(text, range.first, range.last + 1))

    private fun assertExample(
        range: IntRange,
        selected: String,
        line: Int,
        endLine: Int,
        startColumn: Int,
        endColumn: Int,
    ) {
        val a = anchorOf(range)
        assertEquals(selected, a.selectedText)
        assertEquals(
            listOf(line, endLine, startColumn, endColumn),
            listOf(a.line, a.endLine, a.startColumn, a.endColumn),
            selected,
        )
        // The bar shows the anchor's lines (FR-84) and the source length.
        assertEquals(SelectionSummary(line, endLine, selected.length), index.summary(range))
    }

    // --- §3.2 worked examples ---

    @Test fun e1() {
        val range = rangeOf("bold words and")
        assertExample(range, "bold words** and", 3, 3, 18, 34)
        val a = anchorOf(range)
        assertEquals("db5f31be3b1f23b80c58e3401e483f21cc6a75d5285fd3c7a770a601fd0a6ed8", a.selectedTextHash)
        assertEquals("# Fixture\n\nPlain text with **", a.prefix)
        assertEquals(" a [link](https://example.com) h", a.suffix)
    }

    @Test fun e2() = assertExample(rangeOf("link"), "link", 3, 3, 38, 42)
    @Test fun e3() = assertExample(rangeOf("Data: A3"), "Data:* A3", 5, 5, 3, 12)
    @Test fun e4() = assertExample(rangeOf("UTF-8 and continue"), "UTF-8\n  and continue", 5, 6, 29, 14)
    @Test fun e5() = assertExample(rangeOf("wraps onto"), "wraps\n> onto", 8, 9, 15, 6)
    @Test fun e6() = assertExample(rangeOf("alpha"), "alpha", 13, 13, 2, 7)
    @Test fun e7() = assertExample(rangeOf("42"), "42", 16, 16, 13, 15)
    @Test fun e8() = assertExample(rangeOf("here.", "Data"), "here.\n\n- *Data", 3, 5, 65, 7)
    @Test fun e9() = assertExample(rangeOf("alpha", "10"), "alpha | 10", 13, 13, 2, 12)

    @Test fun e10() {
        // "line." also ends the list item; E10 starts in the quote.
        val range = rangeOf("line.", "Name", fromWhere = { it.container.quoteDepth == 1 })
        assertExample(range, "line.\n\n| Name", 9, 11, 16, 6)
    }

    @Test fun e11() = assertExample(rangeOf("KB", "val"), "KB |\n\n```kotlin\nval", 13, 16, 13, 3)

    @Test fun anchorsAcrossBlocksStillMatchTheText() {
        // The stored anchor finds its passage again (FR-13), across blocks too.
        for ((from, to) in listOf("here." to "Data", "alpha" to "10", "KB" to "val")) {
            val range = rangeOf(from, to)
            assertEquals(range, index.range(anchorOf(range)))
        }
    }

    @Test fun blockPassageAnchorsTheWholeBlock() {
        // §3.2 rule 7 (FR-91): the list item's paragraph, from its first rendered character to its last.
        val range = assertNotNull(doc.passageOf(TextRef(2, 0)))
        val a = anchorOf(range)
        assertEquals("Data:* A3 — documents are UTF-8\n  and continue on a second line.", a.selectedText)
        assertEquals(listOf(5, 6, 3, 32), listOf(a.line, a.endLine, a.startColumn, a.endColumn))
    }

    // --- lineOf ---

    @Test fun lineOfFirstAndLastCharacterOfALineAndItsNewline() {
        // Line 3: "Plain text with **bold words** and a [link](https://example.com) here."
        val start = index.offset(3, 0)!!
        val newline = text.indexOf('\n', start)
        assertEquals(3, index.lineOf(start))
        assertEquals(3, index.lineOf(newline - 1))
        assertEquals(3, index.lineOf(newline))
        assertEquals(4, index.lineOf(newline + 1))
        // The first and last offsets of the text, and out of range.
        assertEquals(1, index.lineOf(0))
        val lastLine = text.count { it == '\n' } + 1
        assertEquals(lastLine, index.lineOf(text.length))
        assertEquals(1, index.lineOf(-5))
        assertEquals(lastLine, index.lineOf(text.length + 5))
    }

    @Test fun lineOfAgreesWithTheAnchorForEveryOffset() {
        for (o in 0 until text.length) {
            val a = Anchor.fromSourceRange(text, o, o + 1)!!
            assertEquals(a.line, index.lineOf(o), "offset $o")
            assertEquals(a.endLine, index.lineOf(o + 1), "offset ${o + 1}")
        }
    }

    @Test fun lineOfOnTextWithoutNewlines() {
        val one = SourceIndex("abc")
        assertEquals(1, one.lineOf(0))
        assertEquals(1, one.lineOf(3))
        val empty = SourceIndex("")
        assertEquals(1, empty.lineOf(0))
    }

    // --- summary ---

    @Test fun summaryOfE8() {
        val s = index.summary(rangeOf("here.", "Data"))
        assertEquals(3, s.line)
        assertEquals(5, s.endLine)
        assertEquals("here.\n\n- *Data".length, s.length)
        assertEquals(14, s.length)
        assertFalse(s.tooLong)
    }

    @Test fun summaryOfARangeEndingOnALineBreakEndsOnTheNextLine() {
        // As the anchor's end_line (end exclusive, §3.2 rule 4).
        val start = index.offset(3, 0)!!
        val newline = text.indexOf('\n', start)
        val range = start..newline
        val a = anchorOf(range)
        assertEquals(SelectionSummary(a.line, a.endLine, newline + 1 - start), index.summary(range))
        assertEquals(4, a.endLine)
    }

    @Test fun summaryOfAnEmptyRange() =
        assertEquals(SelectionSummary(1, 1, 0), index.summary(IntRange.EMPTY))

    // --- Length limit: UTF-16 code units (§3.2 rule 6; FR-12, FR-26, FR-85) ---

    private val emoji = "😀" // U+1F600: one code point, two UTF-16 code units

    @Test fun tooLongAtTheLimit() {
        assertFalse(SelectionSummary(1, 1, 4096).tooLong)
        assertTrue(SelectionSummary(1, 1, 4097).tooLong)
    }

    @Test fun lengthCountsCodeUnitsNotCodePoints() {
        // 4,094 letters and one emoji: 4,095 code points, 4,096 code units.
        val atLimit = "a".repeat(4094) + emoji
        assertEquals(4095, atLimit.codePointCount(0, atLimit.length))
        val s1 = SourceIndex(atLimit).summary(atLimit.indices)
        assertEquals(4096, s1.length)
        assertFalse(s1.tooLong)
        assertNotNull(Anchor.fromSourceRange(atLimit, 0, atLimit.length))

        // 4,095 letters and one emoji: 4,096 code points, 4,097 code units.
        val over = "a".repeat(4095) + emoji
        assertEquals(4096, over.codePointCount(0, over.length))
        val s2 = SourceIndex(over).summary(over.indices)
        assertEquals(4097, s2.length)
        assertTrue(s2.tooLong)
        // FR-26: no anchor, so no comment, for more than 4,096 code units.
        assertNull(Anchor.fromSourceRange(over, 0, over.length))
    }

    @Test fun lengthOfABlockPassageFromTheRenderModel() {
        // A paragraph of one word whose source is 4,096 code units, then 4,097 (FR-85, FR-26 via FR-91).
        for ((source, expectTooLong) in listOf(("a".repeat(4094) + emoji) to false, ("a".repeat(4095) + emoji) to true)) {
            val d = MarkdownRenderer.render(source)
            val range = assertNotNull(d.passageOf(TextRef(0, 0)))
            val s = SourceIndex(source).summary(range)
            assertEquals(source.length, s.length)
            assertEquals(expectTooLong, s.tooLong)
            assertEquals(expectTooLong, Anchor.fromSourceRange(source, range.first, range.last + 1) == null)
        }
    }
}
