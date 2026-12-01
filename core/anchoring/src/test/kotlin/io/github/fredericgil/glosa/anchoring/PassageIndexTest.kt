// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.DisplayLimits
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import io.github.fredericgil.glosa.markdown.TextRef
import io.github.fredericgil.glosa.markdown.passageOf
import io.github.fredericgil.glosa.markdown.sourceRange
import io.github.fredericgil.glosa.markdown.textAt
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * PassageIndex on docs/fixtures/anchor_fixture.md (docs/spec.md §2.6, §2.7, §3.2): the highlights of
 * passages E8 to E11 in each text they touch (FR-106), the comments under a tap (FR-15) and in a text
 * (FR-92, FR-93), the block where a passage starts (FR-18) and the order of the list (FR-17). Then the
 * index against a full scan of every text, and its build time on 1 MiB documents within the display
 * limits (§2.10).
 */
class PassageIndexTest {
    private val bytes = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readBytes()
    private val text = (DocumentText.decode(bytes) as DocumentText.Result.Ok).document.text
    private val doc = MarkdownRenderer.render(text)

    // The fixture's texts: heading, paragraph, list item, quote, the table's four cells, code block.
    private val heading = TextRef(0, 0)
    private val paragraph = TextRef(1, 0)
    private val listItem = TextRef(2, 0)
    private val quote = TextRef(3, 0)
    private val nameCell = TextRef(4, 0)
    private val sizeCell = TextRef(4, 1)
    private val alphaCell = TextRef(4, 2)
    private val kbCell = TextRef(4, 3)
    private val code = TextRef(5, 0)
    private val allTexts = listOf(heading, paragraph, listItem, quote, nameCell, sizeCell, alphaCell, kbCell, code)

    // §3.2 `selected_text` of the worked examples used here.
    private val e1 = "bold words** and"
    private val e2 = "link"
    private val e8 = "here.\n\n- *Data"
    private val e9 = "alpha | 10"
    private val e10 = "line.\n\n| Name"
    private val e11 = "KB |\n\n```kotlin\nval"

    /** The anchor of the first occurrence of [selected] in the fixture's source. */
    private fun anchorOf(selected: String, source: String = text): Anchor {
        val s = source.indexOf(selected)
        require(s >= 0) { "not in the source: $selected" }
        return assertNotNull(Anchor.fromSourceRange(source, s, s + selected.length))
    }

    private fun comment(id: String, anchor: Anchor, timestamp: String = "2026-12-01T10:00:00Z") =
        Comment(id, "Reviewer (Glosa)", timestamp, "Comment $id", false, anchor)

    private fun comment(id: String, selected: String, timestamp: String = "2026-12-01T10:00:00Z") =
        comment(id, anchorOf(selected), timestamp)

    private fun rendered(ref: TextRef): String = assertNotNull(doc.textAt(ref)).text

    @Test fun fixtureTextsAreTheOnesNamed() {
        assertEquals(
            listOf(
                "Fixture",
                "Plain text with bold words and a link here.",
                "Data: A3 — documents are UTF-8 and continue on a second line.",
                "A quote that wraps onto a second line.",
                "Name", "Size", "alpha", "10 KB",
                "val answer = 42",
            ),
            allTexts.map(::rendered),
        )
        assertEquals(6, doc.blocks.size)
        // The bullet is the block's marker, drawn by the app, never a character of the text.
        assertEquals("•", doc.blocks[2].container.marker)
    }

    // --- FR-106: highlights of E8 to E11 ---

    @Test fun anchorsAreTheSpecsE8ToE11() {
        for ((selected, position) in listOf(
            e8 to listOf(3, 5, 65, 7),
            e9 to listOf(13, 13, 2, 12),
            e10 to listOf(9, 11, 16, 6),
            e11 to listOf(13, 16, 13, 3),
        )) {
            val a = anchorOf(selected)
            assertEquals(position, listOf(a.line, a.endLine, a.startColumn, a.endColumn), selected)
        }
    }

    @Test fun e8ToE11AreHighlightedInEachTextTheyTouchAndNowhereElse() {
        val index = PassageIndex(doc, listOf(comment("e8", e8), comment("e9", e9), comment("e10", e10), comment("e11", e11)))
        val expected = mapOf(
            "e8" to mapOf(paragraph to (38 until 43), listItem to (0 until 4)),
            "e9" to mapOf(alphaCell to (0 until 5), kbCell to (0 until 2)),
            "e10" to mapOf(quote to (33 until 38), nameCell to (0 until 4)),
            "e11" to mapOf(kbCell to (3 until 5), code to (0 until 3)),
        )
        for (id in expected.keys) {
            val actual = allTexts.mapNotNull { ref ->
                index.highlights(ref).singleOrNull { it.commentId == id }?.let { ref to (it.start until it.endExclusive) }
            }.toMap()
            assertEquals(expected.getValue(id), actual, id)
        }
        // The highlighted characters are the passages' rendered words, nothing more.
        fun shown(ref: TextRef, id: String) =
            index.highlights(ref).single { it.commentId == id }.let { rendered(ref).substring(it.start, it.endExclusive) }
        assertEquals(listOf("here.", "Data"), listOf(shown(paragraph, "e8"), shown(listItem, "e8")))
        assertEquals(listOf("alpha", "10"), listOf(shown(alphaCell, "e9"), shown(kbCell, "e9")))
        assertEquals(listOf("line.", "Name"), listOf(shown(quote, "e10"), shown(nameCell, "e10")))
        assertEquals(listOf("KB", "val"), listOf(shown(kbCell, "e11"), shown(code, "e11")))
        // Untouched texts have no highlight at all.
        for (ref in listOf(heading, sizeCell)) assertEquals(emptyList(), index.highlights(ref))
        // Two passages in one cell: in placed order (E9 starts before E11).
        assertEquals(listOf("e9", "e11"), index.highlights(kbCell).map { it.commentId })
    }

    @Test fun bulletsAndBlankLinesBetweenBlocksAreNeverHighlighted() {
        val index = PassageIndex(doc, listOf(comment("e8", e8), comment("e9", e9), comment("e10", e10), comment("e11", e11)))
        val idx = SourceIndex(text)
        val lines = text.split('\n')
        // The newline of every blank line, and the list item's marker "- " (line 5, columns 0 and 1).
        val outside = buildSet {
            lines.forEachIndexed { n, line -> if (line.isEmpty()) add(assertNotNull(idx.offset(n + 1, 0))) }
            add(assertNotNull(idx.offset(5, 0)))
            add(assertNotNull(idx.offset(5, 1)))
        }
        assertEquals("- ", text.substring(idx.offset(5, 0)!!, idx.offset(5, 2)!!))
        var checked = 0
        for (ref in allTexts) {
            val t = assertNotNull(doc.textAt(ref))
            for (h in index.highlights(ref)) {
                for (i in h.start until h.endExclusive) {
                    assertTrue(t.text[i] != '•' && t.text[i] != '\n', "$ref $i")
                    val span = t.sourceStart(i) until t.sourceEnd(i)
                    assertTrue(outside.none { it in span }, "$ref $i covers source ${t.sourceStart(i)}")
                    checked++
                }
            }
        }
        assertEquals(5 + 4 + 5 + 2 + 5 + 4 + 2 + 3, checked)
    }

    // --- FR-15: a tap on any part of a passage, overlapping passages all count ---

    @Test fun overlappingPassagesBothCountOnTheOverlapAndOneEachOutside() {
        // "bold words and" is rendered [16, 30) and "words and a link" [21, 37): they overlap on [21, 30).
        val index = PassageIndex(doc, listOf(comment("b", "words** and a [link"), comment("a", e1)))
        assertEquals(listOf(16 until 30, 21 until 37), index.highlights(paragraph).map { it.start until it.endExclusive })
        for (o in 21 until 30) assertEquals(listOf("a", "b"), index.commentsAt(paragraph, o), "offset $o")
        for (o in 16 until 21) assertEquals(listOf("a"), index.commentsAt(paragraph, o), "offset $o")
        for (o in 30 until 37) assertEquals(listOf("b"), index.commentsAt(paragraph, o), "offset $o")
        for (o in listOf(-1, 0, 15, 37, 42, 43, 1000)) assertEquals(emptyList(), index.commentsAt(paragraph, o), "offset $o")
        assertEquals(emptyList(), index.commentsAt(heading, 0))
    }

    @Test fun aTapOnTheSecondBlockOfAPassageFindsIt() {
        val index = PassageIndex(doc, listOf(comment("e8", e8)))
        assertEquals(listOf("e8"), index.commentsAt(paragraph, 40))
        assertEquals(listOf("e8"), index.commentsAt(listItem, 0))
        assertEquals(listOf("e8"), index.commentsAt(listItem, 3))
        assertEquals(emptyList(), index.commentsAt(listItem, 4))
    }

    // --- FR-92, FR-93: the comments in a text ---

    @Test fun commentsInATextTouchedByTwoSeparatePassagesAndInAnUntouchedOne() {
        val index = PassageIndex(doc, listOf(comment("e2", e2), comment("e1", e1), comment("e8", e8)))
        assertEquals(listOf("e1", "e2", "e8"), index.commentsIn(paragraph))
        assertEquals(listOf("e8"), index.commentsIn(listItem))
        for (ref in listOf(heading, quote, nameCell, sizeCell, alphaCell, kbCell, code)) {
            assertEquals(emptyList(), index.commentsIn(ref), "$ref")
        }
    }

    @Test fun referencesOutsideTheDocumentHoldNothing() {
        val index = PassageIndex(doc, listOf(comment("e9", e9)))
        for (ref in listOf(TextRef(-1, 0), TextRef(6, 0), TextRef(99, 0), TextRef(1, 1), TextRef(1, -1), TextRef(4, 4), TextRef(3, 1))) {
            assertEquals(emptyList(), index.highlights(ref), "$ref")
            assertEquals(emptyList(), index.commentsIn(ref), "$ref")
            assertEquals(emptyList(), index.commentsAt(ref, 0), "$ref")
        }
    }

    // --- FR-18: the block where a passage starts ---

    @Test fun startBlockIsWhereThePassageStarts() {
        val index = PassageIndex(doc, listOf(comment("e8", e8), comment("e9", e9), comment("e10", e10), comment("e11", e11)))
        val start = index.placed.associate { it.comment.id to it.startBlock }
        assertEquals(1, start["e8"]) // the paragraph
        assertEquals(4, start["e11"]) // the table
        assertEquals(4, start["e9"])
        assertEquals(3, start["e10"]) // the quote
        assertTrue(doc.blocks[1] is Block.Paragraph)
        assertTrue(doc.blocks[4] is Block.Table)
    }

    // --- FR-17: source order, then creation time; anchors that no longer match are left out ---

    @Test fun placedInSourceOrderThenCreationTime() {
        val stale = anchorOf(e1).copy(selectedText = "bold wordz** and")
        val pastTheLine = anchorOf(e2).copy(startColumn = 200, endColumn = 204)
        val comments = listOf(
            comment("e11", e11),
            comment("e8-late", e8, "2026-12-01T10:05:00Z"),
            comment("stale", stale),
            comment("e1", e1, "2026-12-01T11:00:00Z"),
            comment("e8-early", e8, "2026-12-01T10:00:00Z"),
            comment("e9", e9),
            comment("past-the-line", pastTheLine),
            comment("e2", e2, "2026-12-01T09:00:00Z"),
            comment("e10", e10),
        )
        val index = PassageIndex(doc, comments)
        assertEquals(listOf("e1", "e2", "e8-early", "e8-late", "e10", "e9", "e11"), index.placed.map { it.comment.id })
        // Each placed comment carries its source range, the one its anchor quotes.
        for (p in index.placed) assertEquals(p.comment.anchor.selectedText, text.substring(p.source.first, p.source.last + 1))
        // The stale comment is nowhere.
        for (ref in allTexts) assertTrue("stale" !in index.commentsIn(ref))
    }

    @Test fun aPassageThatCoversNoRenderedCharacterIsLeftOut() {
        // The blank line and the list marker between the paragraph and the list item: no rendered character.
        val gap = comment("gap", "\n\n- ")
        val index = PassageIndex(doc, listOf(gap, comment("e9", e9)))
        assertEquals(listOf("e9"), index.placed.map { it.comment.id })
        for (ref in allTexts) assertTrue("gap" !in index.commentsIn(ref))
    }

    @Test fun anchorsWithColumnsOutsideTheTextAreLeftOutWithoutAnError() {
        val base = anchorOf(e9)
        val bad = listOf(
            base.copy(startColumn = Int.MAX_VALUE),
            base.copy(endColumn = Int.MAX_VALUE),
            base.copy(startColumn = -1),
            base.copy(line = 0),
            base.copy(endLine = 999),
            base.copy(line = Int.MAX_VALUE, endLine = Int.MAX_VALUE),
        )
        val index = PassageIndex(doc, bad.mapIndexed { i, a -> comment("bad$i", a) } + comment("e9", e9))
        assertEquals(listOf("e9"), index.placed.map { it.comment.id })
    }

    @Test fun noCommentsAndAnEmptyDocument() {
        val none = PassageIndex(doc, emptyList())
        assertEquals(emptyList(), none.placed)
        for (ref in allTexts) assertEquals(emptyList(), none.highlights(ref))

        val empty = MarkdownRenderer.render("")
        val onEmpty = PassageIndex(empty, listOf(comment("e9", e9)))
        assertEquals(emptyList(), onEmpty.placed)
        assertEquals(emptyList(), onEmpty.highlights(TextRef(0, 0)))
    }

    @Test fun emptyTableCellsAreNeverHighlighted() {
        val source = "| A |  | C |\n|---|---|---|\n| x |  | z |\n"
        val d = MarkdownRenderer.render(source)
        val index = PassageIndex(d, listOf(comment("all", anchorOf("A |  | C |\n|---|---|---|\n| x |  | z", source))))
        val table = d.blocks.single() as Block.Table
        assertEquals(listOf("A", "", "C", "x", "", "z"), table.texts.map { it.text })
        assertEquals(listOf(true, false, true, true, false, true), table.texts.indices.map { index.commentsIn(TextRef(0, it)).isNotEmpty() })
    }

    // --- Agreement with a full scan of every text ---

    /** A small document with the constructs whose position maps are least regular. */
    private val varied = buildString {
        append("---\ntitle: Varied\n---\n\n")
        append("Setext heading\n==============\n\n")
        append("Entities &amp; &copy; &#x1F600; and an emoji 😀 in text.  \nAfter a hard break\\\nand a backslash break.\n\n")
        append("Autolinks www.example.com and https://example.org/path, inline <b>html</b>, `` code `with` ticks ``.\n\n")
        append("![alt with *emphasis*](image.png) and ~~struck~~ text with \\*escapes\\*.\n\n")
        append("> Quote level one\n> > Quote level two\n> > continues here\n>\n> - list in a quote\n>   continued\n\n")
        append("1. First\n   - nested bullet\n     1. deeper\n2. Second\n- [x] done task\n- [ ] open task\n\n")
        append("| Left | Center | Right |\n|:-----|:------:|------:|\n| a \\| b | `c` | **d** |\n| | empty | |\n\n")
        append("    indented code\n    second line\n\n")
        append("<div>\nraw html block\n</div>\n\n")
        append("```\nfenced\n\ttab\n```\n\n")
        append("***\n\nLast paragraph.")
    }

    @Test fun indexAgreesWithAFullScanOfEveryText() {
        for (source in listOf(text, varied, varied.repeat(3))) {
            val d = MarkdownRenderer.render(source)
            val refs = d.blocks.flatMapIndexed { b, block -> block.texts.indices.map { TextRef(b, it) } }
            // Ranges that start and end at every few source offsets, not only at rendered characters.
            val comments = buildList {
                var n = 0
                for (s in 0 until source.length step 3) {
                    for (len in listOf(1, 2, 5, 17, 60, 200)) {
                        val a = Anchor.fromSourceRange(source, s, minOf(source.length, s + len)) ?: continue
                        add(comment("c${n++}", a, "2026-12-01T10:00:${(n % 60).toString().padStart(2, '0')}Z"))
                    }
                }
            }
            val index = PassageIndex(d, comments)
            val idx = SourceIndex(source)
            // What a scan of every character of every text gives, for every comment.
            val scanned = comments.mapNotNull { c ->
                val r = idx.range(c.anchor) ?: return@mapNotNull null
                val touched = refs.mapNotNull { ref ->
                    d.textAt(ref)!!.toRenderedRange(r.first, r.last + 1)?.let { ref to it }
                }
                if (touched.isEmpty()) null else Triple(c, r, touched)
            }.sortedWith(compareBy({ it.second.first }, { it.first.timestamp }))
            assertEquals(scanned.map { it.first.id }, index.placed.map { it.comment.id })
            assertEquals(scanned.map { it.third.first().first.block }, index.placed.map { it.startBlock })
            for (ref in refs) {
                val expected = scanned.mapNotNull { (c, _, touched) ->
                    touched.firstOrNull { it.first == ref }?.let { Highlight(it.second.first, it.second.last + 1, c.id) }
                }
                assertEquals(expected, index.highlights(ref), "$ref of a ${source.length}-character document")
            }
        }
    }

    // --- Build time on 1 MiB documents within the display limits ---

    /** A document of mixed blocks, each kind the renderer draws, repeated up to 1 MiB. */
    private fun mixedMiB(): String {
        val sb = StringBuilder()
        var n = 0
        while (true) {
            val unit = buildString {
                append("## Section $n\n\n")
                append("Paragraph $n with **bold words**, *italics*, `inline code` and a [link](https://example.com/$n)\n")
                append("that wraps onto a second line of plain text, as reviews often do.\n\n")
                append("- First item of list $n\n  continued on a second line.\n")
                append("- Second item with ~~struck~~ text\n  1. A nested ordered item\n- [ ] A task item\n\n")
                append("> A quoted line in section $n\n> that continues on the next line.\n\n")
                append("| Name | Size | Note |\n|------|------|------|\n| alpha $n | 10 KB | first |\n| beta $n | 20 KB | second |\n\n")
                append("```kotlin\nval answer = $n\nprintln(answer)\n```\n\n")
            }
            if (sb.length + unit.length > MIB) break
            sb.append(unit)
            n++
        }
        return sb.toString()
    }

    /**
     * The most texts a passage can touch within the limits: tables of 990 one-letter cells up to L1
     * (100,000 texts), then long paragraphs up to 1 MiB.
     */
    private fun tinyCellsMiB(): String {
        val sb = StringBuilder()
        val header = "|a|b|c|d|e|f|g|h|i|j|\n|-|-|-|-|-|-|-|-|-|-|\n"
        val row = "|k|l|m|n|o|p|q|r|s|t|\n"
        repeat(101) {
            sb.append(header)
            repeat(98) { sb.append(row) }
            sb.append('\n')
        }
        val line = "plain words that fill the rest of the document with ordinary prose and\n"
        repeat(10) {
            val start = sb.length
            while (sb.length - start + line.length < 90_000 && sb.length + line.length + 12 <= MIB) sb.append(line)
            sb.append('\n')
        }
        return sb.toString()
    }

    /**
     * 500 comments spread evenly over the texts (only the tables' with [onlyTables]), each from the start of one text
     * to the end of the last text that keeps the quote within 4,096 code units (every fourth one
     * shorter), as a drag across blocks gives it.
     */
    private fun spread(d: MarkdownDocument, source: String, onlyTables: Boolean = false): List<Comment> {
        val refs = d.blocks.flatMapIndexed { b, block ->
            if (onlyTables && block !is Block.Table) emptyList() else block.texts.indices.map { TextRef(b, it) }
        }.filter { d.passageOf(it) != null }
        val ranges = refs.map { d.passageOf(it)!! }
        return (0 until 500).map { k ->
            val i = k * refs.size / 500
            val s = ranges[i].first
            val limit = if (k % 4 == 3) 300 else Anchor.MAX_SELECTED_LENGTH
            var j = i
            while (j + 1 < refs.size && ranges[j + 1].last + 1 - s <= limit) j++
            val last = refs[j]
            val r = assertNotNull(d.sourceRange(refs[i], 0, last, d.textAt(last)!!.text.length))
            comment("p$k", assertNotNull(Anchor.fromSourceRange(source, r.first, r.last + 1)), "2026-12-01T10:00:00Z")
        }
    }

    private fun assertBuildsInUnderASecond(name: String, source: String, comments: (MarkdownDocument) -> List<Comment>) {
        assertTrue(source.toByteArray(Charsets.UTF_8).size <= MIB, "$name: ${source.length} bytes")
        val d = MarkdownRenderer.render(source)
        assertNull(DisplayLimits.check(d), name)
        val list = comments(d)
        val texts = d.blocks.sumOf { it.texts.size }
        val t0 = System.nanoTime()
        val index = PassageIndex(d, list)
        val ms = (System.nanoTime() - t0) / 1_000_000.0
        val t1 = System.nanoTime()
        PassageIndex(d, list)
        val warmMs = (System.nanoTime() - t1) / 1_000_000.0
        val highlights = d.blocks.indices.sumOf { b -> d.blocks[b].texts.indices.sumOf { index.highlights(TextRef(b, it)).size } }
        println(
            "PassageIndex build, $name: ${source.length} characters, $texts texts, ${list.size} comments, " +
                "$highlights highlights: first build %.1f ms, second build %.1f ms".format(ms, warmMs),
        )
        assertEquals(list.size, index.placed.size, name)
        assertTrue(ms < 1000.0, "$name: built in $ms ms")
    }

    @Test fun buildsInUnderASecondOnAMixedMiBDocumentWith500Comments() {
        val source = mixedMiB()
        assertBuildsInUnderASecond("mixed blocks", source) { spread(it, source) }
    }

    @Test fun buildsInUnderASecondOn100000TinyCellsWith500Comments() {
        val source = tinyCellsMiB()
        assertBuildsInUnderASecond("tiny table cells", source) { spread(it, source, onlyTables = true) }
    }

    private companion object {
        const val MIB = 1_048_576
    }
}
