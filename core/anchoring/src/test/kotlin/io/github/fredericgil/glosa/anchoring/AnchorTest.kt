// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Anchor examples E1–E11 of docs/spec.md §3.2, from the source side (from rendered positions: SelectionAnchorTest). */
class AnchorTest {
    private val bytes = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readBytes()
    private val doc = (DocumentText.decode(bytes) as DocumentText.Result.Ok).document
    private val text = doc.text

    private fun anchorOf(quote: String, occurrence: Int = 0): Anchor {
        var start = -1
        repeat(occurrence + 1) { start = text.indexOf(quote, start + 1) }
        check(start >= 0) { "quote not in fixture: $quote" }
        return Anchor.fromSourceRange(text, start, start + quote.length)!!
    }

    private fun assertAnchor(quote: String, line: Int, endLine: Int, startCol: Int, endCol: Int) {
        val a = anchorOf(quote)
        assertEquals(quote, a.selectedText)
        assertEquals(listOf(line, endLine, startCol, endCol), listOf(a.line, a.endLine, a.startColumn, a.endColumn), quote)
    }

    @Test fun fixtureFingerprint() =
        assertEquals("45ce05947cfad2bf107f85023263e7b246a1073c22aeb7f34d7c7f0914bda884", doc.sha256)

    @Test fun e1() {
        assertAnchor("bold words** and", 3, 3, 18, 34)
        val a = anchorOf("bold words** and")
        assertEquals("db5f31be3b1f23b80c58e3401e483f21cc6a75d5285fd3c7a770a601fd0a6ed8", a.selectedTextHash)
        assertEquals("# Fixture\n\nPlain text with **", a.prefix)
        assertEquals(" a [link](https://example.com) h", a.suffix)
    }

    @Test fun e2() = assertAnchor("link", 3, 3, 38, 42)
    @Test fun e3() = assertAnchor("Data:* A3", 5, 5, 3, 12)
    @Test fun e4() = assertAnchor("UTF-8\n  and continue", 5, 6, 29, 14)
    @Test fun e5() = assertAnchor("wraps\n> onto", 8, 9, 15, 6)
    @Test fun e6() = assertAnchor("alpha", 13, 13, 2, 7)
    @Test fun e7() = assertAnchor("42", 16, 16, 13, 15)
    @Test fun e8() = assertAnchor("here.\n\n- *Data", 3, 5, 65, 7)
    @Test fun e9() = assertAnchor("alpha | 10", 13, 13, 2, 12)
    @Test fun e10() = assertAnchor("line.\n\n| Name", 9, 11, 16, 6)
    @Test fun e11() = assertAnchor("KB |\n\n```kotlin\nval", 13, 16, 13, 3)

    @Test fun tooLongSelectionIsRejected() {
        val long = "a".repeat(Anchor.MAX_SELECTED_LENGTH + 1)
        assertNull(Anchor.fromSourceRange(long, 0, long.length))
        assertEquals(4096, Anchor.fromSourceRange(long, 1, long.length)!!.selectedText.length)
    }

    @Test fun normalisesBomAndLineEndings() {
        val r = DocumentText.decode("﻿a\r\nb\rc".toByteArray())
        assertEquals("a\nb\nc", (r as DocumentText.Result.Ok).document.text)
    }

    @Test fun rejectsInvalidUtf8AndOversize() {
        assertIs<DocumentText.Result.Rejected>(DocumentText.decode(byteArrayOf(0xC3.toByte(), 0x28)))
        assertIs<DocumentText.Result.Ok>(DocumentText.decode(ByteArray(DocumentText.MAX_BYTES) { 'a'.code.toByte() }))
        assertIs<DocumentText.Result.Rejected>(DocumentText.decode(ByteArray(DocumentText.MAX_BYTES + 1) { 'a'.code.toByte() }))
    }

    /** A damaged comment file must not crash the lookup: a column near Int.MAX_VALUE gives no offset. */
    @Test fun aHugeColumnGivesNoOffset() {
        val index = SourceIndex("abc\ndef\nghi")
        assertNull(index.offset(3, Int.MAX_VALUE))
        assertNull(index.offset(1, Int.MAX_VALUE - 1))
        assertNull(index.offset(2, -1))
        assertEquals(11, index.offset(3, 3))
        assertNull(index.offset(3, 4))
    }
}
