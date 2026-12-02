// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.markdown.LinkTarget
import io.github.fredericgil.glosa.markdown.Links
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * docs/spec.md FR-87, FR-11, FR-41, FR-43, FR-45, FR-15: what a tap on the document does, by whether
 * text was selected when the finger went down, the kind of link under the finger, and whether the
 * tapped character is inside a commented passage.
 */
class DocumentTapTest {
    private val web = "https://example.com/map"
    private val email = "mailto:someone@example.com?subject=Hi"
    private val openable = listOf(web, email, "HTTP://Example.COM/Path")

    /** Not openable (Definitions, FR-41): relative, fragment, other schemes, malformed, empty, too long. */
    private val notOpenable = listOf(
        "notes.md",
        "#heading",
        "javascript:alert(1)",
        "file:///etc/hosts",
        "https://exa\\mple.com/",
        "mailto:a@example.com,b@example.com",
        "",
        "https://example.com/" + "a".repeat(8_192),
    )

    /** Every link kind, and no link at all (null). */
    private val links: List<String?> = listOf(null) + openable + notOpenable

    private val inside = listOf("c1", "c2")
    private val outside = emptyList<String>()

    @Test
    fun whileTextIsSelectedATapOnlyClearsItWhateverItLandsOn() {
        for (link in links) {
            for (comments in listOf(inside, outside)) {
                assertEquals(DocumentTap.ClearOnly, documentTap(selectionAtDown = true, link, comments), "$link, $comments")
            }
        }
    }

    @Test
    fun anOpenableLinkAlwaysAsksFirstAndOffersCommentsOnlyInsideACommentedPassage() {
        assertEquals(DocumentTap.Confirm(LinkTarget.Open(web, web), withComments = false), documentTap(false, web, outside))
        assertEquals(DocumentTap.Confirm(LinkTarget.Open(web, web), withComments = true), documentTap(false, web, inside))
        for (link in openable) {
            val target = Links.classify(link) as LinkTarget.Open
            assertEquals(DocumentTap.Confirm(target, withComments = false), documentTap(false, link, outside), "$link outside")
            assertEquals(DocumentTap.Confirm(target, withComments = true), documentTap(false, link, inside), "$link inside")
        }
    }

    @Test
    fun aLinkGlosaDoesNotOpenGivesM6OutsideAndThePassagesCommentsInside() {
        for (link in notOpenable) {
            assertEquals(DocumentTap.Refused, documentTap(false, link, outside), "$link outside")
            assertEquals(DocumentTap.ShowComments(inside), documentTap(false, link, inside), "$link inside")
        }
    }

    @Test
    fun textOffEveryLinkShowsThePassagesCommentsOrNothing() {
        assertEquals(DocumentTap.ShowComments(inside), documentTap(false, null, inside))
        assertEquals(DocumentTap.ShowComments(listOf("c1")), documentTap(false, null, listOf("c1")))
        assertEquals(DocumentTap.None, documentTap(false, null, outside))
    }
}
