// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.markdown.LinkTarget
import io.github.fredericgil.glosa.markdown.Links

/** What a tap on a link does (docs/v0.2_spec.md FR-11, FR-41, FR-43, FR-45). */
sealed interface LinkTap {
    /** Dialog D4 for this address; [withComments] adds "Show comments" (FR-43). */
    data class Confirm(val target: LinkTarget.Open, val withComments: Boolean) : LinkTap

    /** FR-45: a link Glosa does not open, inside a commented passage, shows the passage's comments. */
    data object ShowComments : LinkTap

    /** FR-41: a link Glosa does not open, outside a commented passage, gives message M6. */
    data object Refused : LinkTap

    companion object {
        fun of(destination: String?, inCommentedPassage: Boolean): LinkTap = when (val target = Links.classify(destination)) {
            is LinkTarget.Open -> Confirm(target, inCommentedPassage)
            LinkTarget.Refused -> if (inCommentedPassage) ShowComments else Refused
        }
    }
}
