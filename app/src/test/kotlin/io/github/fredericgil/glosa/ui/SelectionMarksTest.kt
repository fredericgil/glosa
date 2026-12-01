// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.DocumentText
import io.github.fredericgil.glosa.anchoring.SelectionSummary
import io.github.fredericgil.glosa.anchoring.SourceIndex
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import io.github.fredericgil.glosa.markdown.TextRef
import io.github.fredericgil.glosa.markdown.sourceRange
import io.github.fredericgil.glosa.markdown.textAt
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * docs/spec.md §7, "Source positions": each text is marked with its key and one position per character,
 * and the pieces SelectionState reports, those annotations clipped to the selection, decode back into
 * rendered offsets. A selection is simulated here as Compose builds `selectedTexts`: each selected
 * text's marked string cut with `subSequence`, in layout order. Then FR-82: E1, E8 to E11 of §3.2
 * decoded from those pieces into their anchors, with the selection bar's lines (FR-84).
 */
class SelectionMarksTest {
    private val a = TextRef(1, 0)
    private val b = TextRef(2, 0)
    private val c = TextRef(3, 0)
    private val markedA = marked(a, AnnotatedString("Plain text here."))
    private val markedB = marked(b, AnnotatedString("Second block"))
    private val markedC = marked(c, AnnotatedString("Third block"))

    // --- marked ---

    @Test
    fun aTextGetsItsKeyAndLengthAndOnePositionPerCharacter() {
        val styled = buildAnnotatedString {
            append("abc")
            addStyle(SpanStyle(fontWeight = FontWeight.Bold), 1, 2)
        }
        val m = marked(TextRef(4, 2), styled)
        assertEquals("abc", m.text)
        val key = m.getStringAnnotations(TEXT_TAG, 0, m.length).single()
        assertEquals(listOf("4:2:3", 0, 3), listOf(key.item, key.start, key.end))
        val positions = m.getStringAnnotations(POSITION_TAG, 0, m.length).sortedBy { it.start }
        assertEquals(listOf("0", "1", "2"), positions.map { it.item })
        assertEquals(listOf(0 to 1, 1 to 2, 2 to 3), positions.map { it.start to it.end })
        assertEquals(styled.spanStyles, m.spanStyles, "the styles are kept")
    }

    @Test
    fun anEmptyTextIsNotMarked() {
        val empty = AnnotatedString("")
        assertEquals(empty, marked(a, empty))
    }

    // --- decode ---

    @Test
    fun aSelectionInOneTextGivesItsRange() {
        assertEquals(RenderedSelection(a, 6, a, 10), decode(listOf(markedA.subSequence(6, 10))))
        assertEquals(RenderedSelection(a, 0, a, 16), decode(listOf(markedA)))
    }

    @Test
    fun acrossTextsTheFirstPieceEndsAtItsTextsEndAndTheLastStartsAtZero() {
        val pieces = listOf(markedA.subSequence(11, markedA.length), markedB, markedC.subSequence(0, 5))
        assertEquals(RenderedSelection(a, 11, c, 5), decode(pieces))
    }

    @Test
    fun aFirstPieceThatEndsBeforeItsTextsEndDisagrees() {
        assertNull(decode(listOf(markedA.subSequence(11, markedA.length - 1), markedB.subSequence(0, 6))))
    }

    @Test
    fun aLastPieceThatDoesNotStartAtZeroDisagrees() {
        assertNull(decode(listOf(markedA.subSequence(11, markedA.length), markedB.subSequence(1, 6))))
    }

    @Test
    fun textsOutOfReadingOrderDisagree() {
        assertNull(decode(listOf(markedB.subSequence(7, markedB.length), markedA.subSequence(0, 5))))
    }

    @Test
    fun emptyPiecesAreSkipped() {
        val emptyCell = marked(TextRef(2, 1), AnnotatedString(""))
        val pieces = listOf(AnnotatedString(""), markedA.subSequence(11, markedA.length), emptyCell, markedB.subSequence(0, 6), AnnotatedString(""))
        assertEquals(RenderedSelection(a, 11, b, 6), decode(pieces))
    }

    @Test
    fun nothingSelectedOrPiecesWithoutMarksGiveNothing() {
        assertNull(decode(emptyList()))
        assertNull(decode(listOf(AnnotatedString(""))))
        assertNull(decode(listOf(AnnotatedString("unmarked"))))
        assertNull(decode(listOf(markedA.subSequence(11, markedA.length), AnnotatedString("unmarked"))))
    }

    // --- §3.2 worked examples, from rendered pieces to anchors (FR-82) ---

    private val text = (DocumentText.decode(File("../docs/fixtures/anchor_fixture.md").readBytes()) as DocumentText.Result.Ok).document.text
    private val doc = MarkdownRenderer.render(text)
    private val refs = doc.blocks.flatMapIndexed { bi, block -> block.texts.indices.map { TextRef(bi, it) } }

    private fun markedText(ref: TextRef) = marked(ref, AnnotatedString(assertNotNull(doc.textAt(ref)).text))

    /** The first text, in reading order, that holds [rendered] and [within], and where [rendered] starts. */
    private fun find(rendered: String, within: String = rendered): Pair<TextRef, Int> = refs.firstNotNullOf { ref ->
        val t = doc.textAt(ref)!!.text
        t.indexOf(rendered).takeIf { it >= 0 && within in t }?.let { ref to it }
    }

    /** The pieces of a drag from the start of [from] to the end of [to], every text between them whole. */
    private fun drag(from: String, to: String, fromWithin: String = from): List<AnnotatedString> {
        val (first, start) = find(from, fromWithin)
        val (last, toStart) = find(to)
        val end = toStart + to.length
        if (first == last) return listOf(markedText(first).subSequence(start, end))
        val span = refs.subList(refs.indexOf(first), refs.indexOf(last) + 1)
        return span.mapIndexed { i, ref ->
            val m = markedText(ref)
            when (i) {
                0 -> m.subSequence(start, m.length)
                span.lastIndex -> m.subSequence(0, end)
                else -> m
            }
        }
    }

    private fun assertExample(
        from: String,
        to: String,
        selected: String,
        line: Int,
        endLine: Int,
        startColumn: Int,
        endColumn: Int,
        fromWithin: String = from,
    ) {
        val rendered = assertNotNull(decode(drag(from, to, fromWithin)), "$from → $to")
        val range = assertNotNull(doc.sourceRange(rendered.first, rendered.start, rendered.last, rendered.endExclusive))
        val anchor = assertNotNull(Anchor.fromSourceRange(text, range.first, range.last + 1))
        assertEquals(selected, anchor.selectedText)
        assertEquals(listOf(line, endLine, startColumn, endColumn), listOf(anchor.line, anchor.endLine, anchor.startColumn, anchor.endColumn), selected)
        assertEquals(SelectionSummary(line, endLine, selected.length), SourceIndex(text).summary(range))
    }

    @Test fun e1() = assertExample("bold words and", "bold words and", "bold words** and", 3, 3, 18, 34)

    @Test fun e8() = assertExample("here.", "Data", "here.\n\n- *Data", 3, 5, 65, 7)

    @Test fun e9() = assertExample("alpha", "10", "alpha | 10", 13, 13, 2, 12)

    // The list item before the quote also ends with "line.".
    @Test fun e10() = assertExample("line.", "Name", "line.\n\n| Name", 9, 11, 16, 6, fromWithin = "A quote")

    @Test fun e11() = assertExample("KB", "val", "KB |\n\n```kotlin\nval", 13, 16, 13, 3)

    @Test
    fun e8WithAFirstPieceCutShortOffersNoComment() {
        val pieces = drag("here.", "Data")
        assertNull(decode(listOf(pieces.first().subSequence(0, pieces.first().length - 1)) + pieces.drop(1)))
    }
}
