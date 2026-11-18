// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Annotated copy, docs/v0.1_spec.md §3.5. */
class AnnotatedCopyTest {
    private val fixture = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readText()
    private val sha = "45ce05947cfad2bf107f85023263e7b246a1073c22aeb7f34d7c7f0914bda884"

    private fun comment(quote: String, text: String, time: String): Comment {
        val s = fixture.indexOf(quote)
        return Comment("id-$time", "Reviewer (Glosa)", time, text, false, Anchor.fromSourceRange(fixture, s, s + quote.length)!!)
    }

    private fun review(vararg c: Comment) = ReviewFile("anchor_fixture.md", sha, "Glosa 0.1.0", c.toList())

    @Test fun marksEachPassageAndKeepsEveryLineNumber() {
        val copy = AnnotatedCopy.build(
            fixture,
            review(
                comment("UTF-8\n  and continue", "Split this item\nin two.", "2026-11-18T10:00:00Z"),
                comment("bold words** and", "Is bold the right emphasis here?", "2026-11-18T10:01:00Z"),
            ),
        )
        val original = fixture.lines()
        val lines = copy.lines()
        assertEquals("Plain text with **{==bold words** and==}{>>Is bold the right emphasis here?<<} a [link](https://example.com) here.", lines[2])
        assertEquals("- *Data:* A3 — documents are {==UTF-8", lines[4])
        assertEquals("  and continue==}{>>Split this item in two.<<} on a second line.", lines[5])
        // Unchanged lines stay identical and in place; only the trailer is added.
        for (i in original.indices) if (i != 2 && i != 4 && i != 5) assertEquals(original[i], lines[i], "line ${i + 1}")
        assertEquals("<!-- Glosa review · 2 comments · sha256 45ce05947cfa · Glosa 0.1.0 -->", lines[original.size])
        assertEquals(original.size + 2, lines.size) // trailer line + final empty string after the last newline
    }

    @Test fun overlappingCommentsShareOneHighlight() {
        val copy = AnnotatedCopy.build(
            fixture,
            review(
                comment("bold words** and", "First.", "2026-11-18T10:00:00Z"),
                comment("words** and a [link", "Second.", "2026-11-18T10:01:00Z"),
            ),
        )
        assertTrue("{==bold words** and a [link==}{>>First.<<}{>>Second.<<}](https://example.com)" in copy, copy)
    }

    @Test fun fileNames() {
        assertEquals("guion.review.md", AnnotatedCopy.fileName("guion.md"))
        assertEquals("notes.review.md", AnnotatedCopy.fileName("notes"))
        assertEquals("a.b.review.markdown", AnnotatedCopy.fileName("a.b.markdown"))
        assertEquals(".hidden.review.md", AnnotatedCopy.fileName(".hidden"))
    }
}
