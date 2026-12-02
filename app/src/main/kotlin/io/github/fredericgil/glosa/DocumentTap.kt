// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.markdown.LinkTarget
import io.github.fredericgil.glosa.markdown.Links

/**
 * What a tap on the document does (docs/spec.md §2.5, §2.6, §2.9): FR-87 first, then a link under the
 * finger (FR-11, FR-41, FR-43, FR-45), then a commented passage (FR-15).
 */
sealed interface DocumentTap {
    /** FR-87: text was selected when the finger went down; the tap only clears the selection. */
    data object ClearOnly : DocumentTap

    /** FR-11: dialog D4 for this address; [withComments] adds "Show comments" (FR-43). */
    data class Confirm(val target: LinkTarget.Open, val withComments: Boolean) : DocumentTap

    /** FR-15, FR-45: the comment list with the comments [ids], titled "Comments on this passage (N)". */
    data class ShowComments(val ids: List<String>) : DocumentTap

    /** FR-41: a link Glosa does not open, outside every commented passage: message M6. */
    data object Refused : DocumentTap

    /** Text outside every link and every commented passage: nothing happens. */
    data object None : DocumentTap
}

/**
 * The [DocumentTap] for a tap on the document. [selectionAtDown]: text was selected when the finger
 * went down (§7, "Taps"). [link]: the destination of the link under the finger, or null when the
 * finger is on no link. [comments]: the ids of the comments whose passage covers the tapped character,
 * empty outside every commented passage.
 */
fun documentTap(selectionAtDown: Boolean, link: String?, comments: List<String>): DocumentTap = when {
    selectionAtDown -> DocumentTap.ClearOnly
    link != null -> when (val target = Links.classify(link)) {
        is LinkTarget.Open -> DocumentTap.Confirm(target, withComments = comments.isNotEmpty())
        LinkTarget.Refused -> if (comments.isEmpty()) DocumentTap.Refused else DocumentTap.ShowComments(comments)
    }
    comments.isNotEmpty() -> DocumentTap.ShowComments(comments)
    else -> DocumentTap.None
}
