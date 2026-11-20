// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.markdown.LinkTarget
import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/v0.2_spec.md FR-41, FR-43, FR-45: what a tap on a link does, by link kind and place. */
class LinkTapTest {
    private val web = "https://example.com/map"

    @Test
    fun anOpenableLinkAlwaysAsksFirstAndOffersCommentsOnlyInsideACommentedPassage() {
        assertEquals(LinkTap.Confirm(LinkTarget.Open(web, web), withComments = false), LinkTap.of(web, inCommentedPassage = false))
        assertEquals(LinkTap.Confirm(LinkTarget.Open(web, web), withComments = true), LinkTap.of(web, inCommentedPassage = true))
    }

    @Test
    fun aLinkGlosaDoesNotOpenGivesM6OutsideAndTheCommentsInside() {
        for (destination in listOf("notes.md", "#heading", "javascript:alert(1)", null)) {
            assertEquals(LinkTap.Refused, LinkTap.of(destination, inCommentedPassage = false), "$destination outside")
            assertEquals(LinkTap.ShowComments, LinkTap.of(destination, inCommentedPassage = true), "$destination inside")
        }
    }
}
