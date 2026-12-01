// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Annotated copy, docs/spec.md §3.5, with the escaping of FR-94 and the count of FR-95. */
class AnnotatedCopyTest {
    private val fixture = File(System.getProperty("glosa.fixtures"), "anchor_fixture.md").readText()
    private val sha = "45ce05947cfad2bf107f85023263e7b246a1073c22aeb7f34d7c7f0914bda884"

    private fun comment(quote: String, text: String, time: String): Comment {
        val s = fixture.indexOf(quote)
        return Comment("id-$time", "Reviewer (Glosa)", time, text, false, Anchor.fromSourceRange(fixture, s, s + quote.length)!!)
    }

    private fun review(vararg c: Comment) = ReviewFile("anchor_fixture.md", sha, "Glosa 0.1.0", c.toList())

    /** A comment on `doc[start, end)` of any document. */
    private fun commentOn(doc: String, start: Int, end: Int, text: String, time: String) =
        Comment("id-$time", "Reviewer (Glosa)", time, text, false, Anchor.fromSourceRange(doc, start, end)!!)

    private fun docReview(vararg c: Comment) = ReviewFile("doc.md", sha, "Glosa 0.3.0", c.toList())

    /** The copy's last line for [comments] (`"0 comments"`, `"1 comment"`…) and what follows the version. */
    private fun trailer(comments: String, after: String = "") =
        "<!-- Glosa review · $comments · sha256 45ce05947cfa · Glosa 0.3.0$after -->"

    private fun escapedCount(k: Int) =
        " · $k CriticMarkup ${if (k == 1) "mark" else "marks"} from the document escaped with \\"

    /** The spec's example line (§3.5); offsets: `{` 4, `=` 5 and 6, `this` 7–10, `=` 11 and 12, `}` 13. */
    private val example = "Use {==this==} to highlight.\n"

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

    @Test fun aCommentThatNoLongerMatchesIsListedInTheLastLine() {
        val elsewhere = "Gone text.\n"
        val gone = Comment("id-gone", "Reviewer (Glosa)", "2026-11-18T10:02:00Z", "Was\nhere -- once.", false, Anchor.fromSourceRange(elsewhere, 0, 4)!!)
        val copy = AnnotatedCopy.build(fixture, review(gone))
        assertEquals(
            "<!-- Glosa review · 1 comment · sha256 45ce05947cfa · Glosa 0.1.0 · not placed: line 1: Was here - - once. -->",
            copy.lines()[fixture.lines().size],
        )
        assertTrue("{==" !in copy, copy)
    }

    @Test fun fileNames() {
        assertEquals("guion.review.md", AnnotatedCopy.fileName("guion.md"))
        assertEquals("notes.review.md", AnnotatedCopy.fileName("notes"))
        assertEquals("a.b.review.markdown", AnnotatedCopy.fileName("a.b.markdown"))
        assertEquals(".hidden.review.md", AnnotatedCopy.fileName(".hidden"))
    }

    // FR-94, FR-95: CriticMarkup from the document.

    private val marks = listOf("{++", "{--", "{~~", "{==", "{>>", "++}", "--}", "~~}", "==}", "<<}")
    private val escapedMarks = listOf("""{\++""", """{\--""", """{\~~""", """{\==""", """{\>>""", """++\}""", """--\}""", """~~\}""", """==\}""", """<<\}""")

    @Test fun eachOfTheTenMarksAloneInALineIsEscaped() {
        for ((mark, escaped) in marks.zip(escapedMarks)) {
            val doc = "Before\n$mark\nAfter\n"
            val lines = AnnotatedCopy.build(doc, docReview()).lines()
            assertEquals(listOf("Before", escaped, "After", "", trailer("0 comments", escapedCount(1)), ""), lines, mark)
        }
    }

    @Test fun allTenMarksInOneDocumentKeepEveryLineNumber() {
        val doc = "# Marks\n\n" + marks.joinToString("\n\n") + "\n"
        val original = doc.lines()
        val lines = AnnotatedCopy.build(doc, docReview()).lines()
        assertEquals(original.size + 2, lines.size)
        assertEquals("# Marks", lines[0])
        for ((k, escaped) in escapedMarks.withIndex()) {
            assertEquals(escaped, lines[2 + 2 * k], "line ${3 + 2 * k}")
            assertEquals("", lines[3 + 2 * k], "line ${4 + 2 * k}")
        }
        assertEquals(trailer("0 comments", escapedCount(10)), lines[original.size])
    }

    @Test fun overlappingMarksAreEachEscaped() {
        for ((doc, escaped, k) in listOf(
            Triple("{==}", """{\==\}""", 2),
            Triple("{===}", """{\===\}""", 2),
            Triple("{=={==", """{\=={\==""", 2),
            Triple("{==}==}", """{\==\}==\}""", 3),
            Triple("{>><<}", """{\>><<\}""", 2),
        )) {
            val lines = AnnotatedCopy.build("$doc\n", docReview()).lines()
            assertEquals(listOf(escaped, "", trailer("0 comments", escapedCount(k)), ""), lines, doc)
        }
    }

    @Test fun theSpecExample() {
        val copy = AnnotatedCopy.build(example, docReview())
        assertEquals("""Use {\==this==\} to highlight.""", copy.lines()[0])
        assertTrue(copy.trimEnd('\n').endsWith(" · 2 CriticMarkup marks from the document escaped with \\ -->"), copy)
    }

    @Test fun oneEscapedMarkIsSingularAndNoneAddsNothing() {
        val one = AnnotatedCopy.build("A {>> stray opener.\n", docReview()).lines()
        assertEquals("""A {\>> stray opener.""", one[0])
        assertEquals(trailer("0 comments", " · 1 CriticMarkup mark from the document escaped with \\"), one[2])

        // Near misses are not marks; text already escaped is left as it is.
        val none = "{= {+- =} { == +-} {<< >>} {\\==this==\\} {{ }}\n"
        assertEquals(none + "\n" + trailer("0 comments") + "\n", AnnotatedCopy.build(none, docReview()))
    }

    @Test fun aPassageStartingInsideAMarkKeepsTheBackslashOutsideTheHighlight() {
        // The passage `==this` starts at the first `=` of `{==`, where the escape falls.
        val c = commentOn(example, 5, 11, "Starts inside a mark.", "2026-12-01T10:00:00Z")
        val lines = AnnotatedCopy.build(example, docReview(c)).lines()
        assertEquals("""Use {\{====this==}{>>Starts inside a mark.<<}==\} to highlight.""", lines[0])
        assertEquals(trailer("1 comment", escapedCount(2)), lines[2])
    }

    @Test fun aPassageEndingInsideAMarkKeepsTheBackslashAfterTheComments() {
        // The passage `this==` ends right before the `}` of `==}`, where the escape falls.
        val c = commentOn(example, 7, 13, "Ends inside a mark.", "2026-12-01T10:00:00Z")
        val lines = AnnotatedCopy.build(example, docReview(c)).lines()
        assertEquals("""Use {\=={==this====}{>>Ends inside a mark.<<}\} to highlight.""", lines[0])
        assertEquals(trailer("1 comment", escapedCount(2)), lines[2])
    }

    @Test fun twoPassagesMeetingAtAnEscapePutClosingThenBackslashThenOpening() {
        // `{` and `==` of `{==` commented apart: closer and comment, backslash, then the next opener.
        val a = commentOn(example, 4, 5, "A", "2026-12-01T10:00:00Z")
        val b = commentOn(example, 5, 7, "B", "2026-12-01T10:01:00Z")
        val lines = AnnotatedCopy.build(example, docReview(a, b)).lines()
        assertEquals("""Use {=={==}{>>A<<}\{======}{>>B<<}this==\} to highlight.""", lines[0])
        assertEquals(trailer("2 comments", escapedCount(2)), lines[2])
    }

    @Test fun aPassageContainingAMarkIsEscapedInsideTheHighlight() {
        val c = commentOn(example, 0, 17, "Contains a mark.", "2026-12-01T10:00:00Z")
        val lines = AnnotatedCopy.build(example, docReview(c)).lines()
        assertEquals("""{==Use {\==this==\} to==}{>>Contains a mark.<<} highlight.""", lines[0])
        assertEquals(trailer("1 comment", escapedCount(2)), lines[2])
    }

    @Test fun escapingKeepsTheLineCountAcrossBlocksAndComments() {
        val doc = "# Title {++\n\nFirst {==line\nsecond==} line.\n\n- item <<}\n\n```\n{~~code~~}\n```\n"
        val s = doc.indexOf("line\nsecond")
        val c = commentOn(doc, s, s + "line\nsecond".length, "Across\ntwo lines.", "2026-12-01T10:00:00Z")
        val original = doc.lines()
        val lines = AnnotatedCopy.build(doc, docReview(c)).lines()
        assertEquals(original.size + 2, lines.size)
        assertEquals("""# Title {\++""", lines[0])
        assertEquals("""First {\=={==line""", lines[2])
        assertEquals("""second==}{>>Across two lines.<<}==\} line.""", lines[3])
        assertEquals("""- item <<\}""", lines[5])
        assertEquals("""{\~~code~~\}""", lines[8])
        for (i in listOf(1, 4, 6, 7, 9, 10)) assertEquals(original[i], lines[i], "line ${i + 1}")
        assertEquals("", lines[original.size - 1])
        assertEquals(trailer("1 comment", escapedCount(6)), lines[original.size])
    }

    @Test fun theCountComesBeforeTheCommentsNotPlacedAndCommentTextIsNotEscaped() {
        val gone = Comment(
            "id-gone", "Reviewer (Glosa)", "2026-12-01T10:00:00Z", "Was {==here==}.", false,
            Anchor.fromSourceRange("Gone text.\n", 0, 4)!!,
        )
        val c = commentOn(example, 18, 27, "Keep {==this==}.", "2026-12-01T10:01:00Z")
        val lines = AnnotatedCopy.build(example, docReview(gone, c)).lines()
        assertEquals("""Use {\==this==\} to {==highlight==}{>>Keep {==this==}.<<}.""", lines[0])
        assertEquals(trailer("2 comments", escapedCount(2) + " · not placed: line 1: Was {==here==}."), lines[2])
    }

    @Test fun aDocumentAtTheSizeLimitMadeOfMarksIsEscapedInOnePass() {
        val doc = "{==}".repeat(1_048_576 / 4)
        val copy = AnnotatedCopy.build(doc, docReview())
        val k = 1_048_576 / 2
        val last = trailer("0 comments", escapedCount(k))
        assertEquals(doc.length + k + "\n\n".length + last.length + "\n".length, copy.length)
        assertTrue(copy.endsWith("\n\n$last\n"))
        assertTrue(copy.startsWith("""{\==\}{\==\}"""))
    }
}
