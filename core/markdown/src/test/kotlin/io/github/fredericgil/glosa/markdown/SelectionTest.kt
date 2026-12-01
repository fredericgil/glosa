// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * A selection across texts mapped to one source range (docs/spec.md FR-82, §3.2 rule 1, E1 to E11),
 * and a block's whole passage (FR-91, §3.2 rule 7). The anchors themselves are checked in
 * :core:anchoring (SelectionAnchorTest).
 */
class SelectionTest {
    private val source = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readText()
    private val doc = MarkdownRenderer.render(source)

    /** The first text, in reading order, that holds [rendered] and whose block passes [where]. */
    private fun MarkdownDocument.find(rendered: String, where: (Block) -> Boolean = { true }): Pair<TextRef, Int> {
        for ((b, block) in blocks.withIndex()) {
            if (!where(block)) continue
            for ((t, text) in block.texts.withIndex()) {
                val i = text.text.indexOf(rendered)
                if (i >= 0) return TextRef(b, t) to i
            }
        }
        error("not rendered: $rendered")
    }

    /** The source substring a drag from the start of [from] to the end of [to] selects. */
    private fun MarkdownDocument.quote(
        from: String,
        to: String = from,
        fromWhere: (Block) -> Boolean = { true },
        toWhere: (Block) -> Boolean = { true },
    ): String {
        val (first, start) = find(from, fromWhere)
        val (last, endStart) = find(to, toWhere)
        val r = assertNotNull(sourceRange(first, start, last, endStart + to.length), "$from → $to")
        return source.substring(r.first, r.last + 1)
    }

    /** The source substring of [ref]'s passage; `source` here is this document's own. */
    private fun MarkdownDocument.passage(ref: TextRef): String? =
        passageOf(ref)?.let { source.substring(it.first, it.last + 1) }

    // --- E1 to E7: one text ---

    @Test fun e1InsideEmphasisEndingAfterIt() = assertEquals("bold words** and", doc.quote("bold words and"))
    @Test fun e2LinkText() = assertEquals("link", doc.quote("link"))
    @Test fun e3StartingInsideEmphasis() = assertEquals("Data:* A3", doc.quote("Data: A3"))
    @Test fun e4ListItemAcrossSoftBreak() = assertEquals("UTF-8\n  and continue", doc.quote("UTF-8 and continue"))
    @Test fun e5QuoteAcrossSoftBreak() = assertEquals("wraps\n> onto", doc.quote("wraps onto"))
    @Test fun e6TableCell() = assertEquals("alpha", doc.quote("alpha"))
    @Test fun e7CodeBlock() = assertEquals("42", doc.quote("42"))

    // --- E8 to E11: across blocks ---

    @Test fun e8ParagraphIntoListItem() = assertEquals("here.\n\n- *Data", doc.quote("here.", "Data"))
    @Test fun e9TwoCellsOfOneRow() = assertEquals("alpha | 10", doc.quote("alpha", "10"))

    @Test fun e10QuoteIntoTableHeader() {
        // "line." also ends the list item; E10 starts in the quote.
        val q = doc.quote("line.", "Name", fromWhere = { it.container.quoteDepth == 1 })
        assertEquals("line.\n\n| Name", q)
    }

    @Test fun e11TableCellIntoCodeBlock() = assertEquals("KB |\n\n```kotlin\nval", doc.quote("KB", "val"))

    @Test fun e8IsOneRangeFromTheFirstToTheLastText() {
        val (first, start) = doc.find("here.")
        val (last, end) = doc.find("Data")
        assertEquals(TextRef(1, 0), first)
        assertEquals(TextRef(2, 0), last)
        val r = doc.sourceRange(first, start, last, end + 4)!!
        assertEquals(doc.textAt(first)!!.sourceStart(start), r.first)
        assertEquals(doc.textAt(last)!!.sourceEnd(end + 3), r.last + 1)
    }

    // --- Null cases ---

    @Test fun emptyRangeIsNull() {
        val (ref, i) = doc.find("alpha")
        assertNull(doc.sourceRange(ref, i, ref, i))
    }

    @Test fun reversedRangeIsNull() {
        val (here, h) = doc.find("here.")
        val (data, d) = doc.find("Data")
        // Last text before the first one.
        assertNull(doc.sourceRange(data, d, here, h + 5))
        // Same text, end before start.
        assertNull(doc.sourceRange(here, h + 5, here, h))
        // Two cells of one table, the later cell first.
        val (alpha, a) = doc.find("alpha")
        val (ten, t) = doc.find("10")
        assertNull(doc.sourceRange(ten, t, alpha, a + 5))
    }

    @Test fun offsetsOutOfRangeAreNull() {
        val (here, _) = doc.find("here.")
        val (data, _) = doc.find("Data")
        val hereLength = doc.textAt(here)!!.text.length
        val dataLength = doc.textAt(data)!!.text.length
        // Start before the text, or at or past its end.
        assertNull(doc.sourceRange(here, -1, data, 4))
        assertNull(doc.sourceRange(here, hereLength, data, 4))
        // End with no character before it, or past the text's end.
        assertNull(doc.sourceRange(here, 0, data, 0))
        assertNull(doc.sourceRange(here, 0, data, dataLength + 1))
        // The same in one text.
        assertNull(doc.sourceRange(here, -1, here, 3))
        assertNull(doc.sourceRange(here, 0, here, hereLength + 1))
        // References that name no text.
        assertNull(doc.sourceRange(TextRef(-1, 0), 0, data, 4))
        assertNull(doc.sourceRange(here, 0, TextRef(doc.blocks.size, 0), 1))
        assertNull(doc.sourceRange(here, 0, TextRef(2, 1), 1))
        assertNull(doc.sourceRange(TextRef(1, -1), 0, data, 4))
        // The whole range of both texts is fine.
        assertNotNull(doc.sourceRange(here, 0, data, dataLength))
    }

    // --- textAt ---

    @Test fun textAtIndexesEveryTextInReadingOrder() {
        for ((b, block) in doc.blocks.withIndex()) {
            for ((t, text) in block.texts.withIndex()) assertEquals(text, doc.textAt(TextRef(b, t)))
            assertNull(doc.textAt(TextRef(b, block.texts.size)))
        }
        val table = doc.blocks.indexOfFirst { it is Block.Table }
        assertEquals(listOf("Name", "Size", "alpha", "10 KB"), (0..3).map { doc.textAt(TextRef(table, it))!!.text })
        assertNull(doc.textAt(TextRef(table, 4)))
        assertNull(doc.textAt(TextRef(table, -1)))
        assertNull(doc.textAt(TextRef(doc.blocks.size, 0)))
    }

    // --- passageOf (§3.2 rule 7) ---

    private val kinds = """
        |---
        |title: x
        |---
        |
        |## A *styled* heading
        |
        |Some **bold** text
        |over two lines.
        |
        || head | **cell** |
        ||------|----------|
        || body |          |
        |
        |```kotlin
        |val x = 1
        |```
        |""".trimMargin()

    @Test fun passageOfEachKindOfBlock() {
        val k = MarkdownRenderer.render(kinds)
        fun p(ref: TextRef) = k.passage(ref)
        val kindsOrder = k.blocks.map { it::class.simpleName }
        assertEquals(listOf("Code", "Heading", "Paragraph", "Table", "Code"), kindsOrder)
        assertEquals("---\ntitle: x\n---", p(TextRef(0, 0)))
        assertEquals("A *styled* heading", p(TextRef(1, 0)))
        assertEquals("Some **bold** text\nover two lines.", p(TextRef(2, 0)))
        assertEquals("head", p(TextRef(3, 0)))
        assertEquals("cell", p(TextRef(3, 1)))
        assertEquals("body", p(TextRef(3, 2)))
        assertEquals("val x = 1", p(TextRef(4, 0)))
    }

    @Test fun passageOfAnEmptyTableCellIsNull() {
        val k = MarkdownRenderer.render(kinds)
        assertEquals("", k.textAt(TextRef(3, 3))!!.text)
        assertNull(k.passageOf(TextRef(3, 3)))
        assertNull(k.passageOf(TextRef(3, 4)))
    }

    @Test fun passageOfFixtureBlocksStartsAtTheFirstRenderedCharacter() {
        // Markup before the first rendered character is outside the passage (rule 1).
        assertEquals("Fixture", doc.passage(TextRef(0, 0)))
        assertEquals("Data:* A3 — documents are UTF-8\n  and continue on a second line.", doc.passage(TextRef(2, 0)))
        assertEquals("A quote that wraps\n> onto a second line.", doc.passage(TextRef(3, 0)))
        assertEquals("10 KB", doc.passage(TextRef(4, 3)))
        assertEquals("val answer = 42", doc.passage(TextRef(5, 0)))
    }
}
