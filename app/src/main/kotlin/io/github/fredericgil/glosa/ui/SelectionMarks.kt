// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import io.github.fredericgil.glosa.markdown.TextRef

/*
 * docs/spec.md §7, "Source positions": SelectionState keeps its offsets internal, so each text of the
 * document carries its key and one position per character as string annotations ([marked]). The
 * selection reports the selected pieces with those annotations clipped to the selection
 * (`SelectionState.selectedTexts`), and [decode] turns them back into rendered offsets, which the
 * position map of `:core:markdown` turns into source offsets (`MarkdownDocument.sourceRange`).
 */

/** A selection in rendered offsets: from [start] in [first] to [endExclusive] in [last] (FR-82). */
data class RenderedSelection(val first: TextRef, val start: Int, val last: TextRef, val endExclusive: Int)

/** The annotation over a whole text: its key and its length, as "block:text:length". */
internal const val TEXT_TAG = "glosa.text"

/** The annotation over one character: its offset in its text. */
internal const val POSITION_TAG = "glosa.position"

/**
 * [styled] with the text annotation of [ref] over the whole text and one position annotation per
 * character. An empty text gets none: nothing in it can be selected.
 */
fun marked(ref: TextRef, styled: AnnotatedString): AnnotatedString {
    val n = styled.length
    if (n == 0) return styled
    val offsets = OffsetStrings.upTo(n)
    return buildAnnotatedString {
        append(styled)
        addStringAnnotation(TEXT_TAG, "${ref.block}:${ref.text}:$n", 0, n)
        for (i in 0 until n) addStringAnnotation(POSITION_TAG, offsets[i], i, i + 1)
    }
}

/**
 * The selection the [pieces] describe, in layout order (empty pieces, such as an empty table cell, are
 * skipped), or null when there is none or the pieces disagree: a piece without annotations, a first
 * piece that does not end at its text's end or a last piece that does not start at 0 when the
 * selection spans several texts, or texts out of reading order. A null selection offers no Comment.
 */
fun decode(pieces: List<AnnotatedString>): RenderedSelection? {
    val texts = pieces.filter { it.isNotEmpty() }
    if (texts.isEmpty()) return null
    val head = texts.first()
    val tail = texts.last()
    val (first, firstLength) = keyOf(head) ?: return null
    val (last, lastLength) = keyOf(tail) ?: return null
    val start = startOf(head) ?: return null
    val tailStart = startOf(tail) ?: return null
    val endExclusive = tailStart + tail.length
    if (start < 0 || endExclusive > lastLength) return null
    if (texts.size == 1) return RenderedSelection(first, start, last, endExclusive)
    if (start + head.length != firstLength || tailStart != 0) return null
    if (compareValuesBy(first, last, TextRef::block, TextRef::text) >= 0) return null
    return RenderedSelection(first, start, last, endExclusive)
}

/** The key and length a piece's text annotation names. */
private fun keyOf(piece: AnnotatedString): Pair<TextRef, Int>? {
    val item = piece.getStringAnnotations(TEXT_TAG, 0, piece.length).firstOrNull()?.item ?: return null
    val parts = item.split(':').map { it.toIntOrNull() ?: return null }
    if (parts.size != 3) return null
    return TextRef(parts[0], parts[1]) to parts[2]
}

/** The text offset where a piece starts: its first position annotation's value minus its start in the piece. */
private fun startOf(piece: AnnotatedString): Int? {
    val a = piece.getStringAnnotations(POSITION_TAG, 0, 1).minByOrNull { it.start } ?: return null
    val offset = a.item.toIntOrNull() ?: return null
    return offset - a.start
}

/** §7: one shared array of offset strings for the position annotations, so a text adds no strings of its own. */
private object OffsetStrings {
    private var cache: Array<String> = emptyArray()

    @Synchronized
    fun upTo(n: Int): Array<String> {
        if (cache.size < n) {
            val old = cache
            cache = Array(maxOf(n, 1_024, old.size * 2)) { if (it < old.size) old[it] else it.toString() }
        }
        return cache
    }
}
