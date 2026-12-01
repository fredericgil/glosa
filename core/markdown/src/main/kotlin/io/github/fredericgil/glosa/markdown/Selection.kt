// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

/**
 * Names one selectable text of a rendered document: `MarkdownDocument.blocks[block].texts[text]`.
 * A table's texts are its header cells, then its body cells row by row (Block.Table.texts).
 * Texts are in reading order, which is also source order, so a [TextRef] that comes later in that
 * order (a higher [block], or the same block and a higher [text]) names text later in the source.
 */
data class TextRef(val block: Int, val text: Int)

/** The text [ref] names, or null if its block or text index is outside the document. */
fun MarkdownDocument.textAt(ref: TextRef): RenderedText? {
    val block = blocks.getOrNull(ref.block) ?: return null
    if (ref.text < 0) return null
    return when (block) {
        // Index the cells directly instead of building Block.Table.texts on every call.
        is Block.Table -> {
            if (ref.text < block.header.size) return block.header[ref.text]
            var i = ref.text - block.header.size
            for (row in block.rows) {
                if (i < row.size) return row[i]
                i -= row.size
            }
            null
        }
        else -> block.texts.getOrNull(ref.text)
    }
}

/**
 * docs/spec.md §3.2 rule 1 across texts (FR-82): the source range from the source position of the
 * rendered character at [start] in [first] to the source end of the rendered character before
 * [endExclusive] in [last]. Everything in the source between the two ends stays in the range:
 * markup, blank lines, list markers, table pipes and code fences (§3.2, E8 to E11).
 *
 * When [first] and [last] are the same text, this is [RenderedText.toSourceRange].
 *
 * Returns null if:
 * - either reference names no text of the document ([textAt]);
 * - the range is empty: [start] not before [endExclusive] in one text;
 * - the range is reversed: [last] comes before [first] in reading order, or, across texts, the end
 *   maps to a source position not after the start (the two ends disagree, so nothing is offered);
 * - an offset is out of range: [start] is not a character of [first] (`0 until length`), or
 *   [endExclusive] does not follow a character of [last] (`1..length`).
 *
 * The range is not checked against the length limit (§3.2 rule 6): the selection bar shows the
 * lines of a selection that is too long, with message M2 (FR-85).
 */
fun MarkdownDocument.sourceRange(first: TextRef, start: Int, last: TextRef, endExclusive: Int): IntRange? {
    val from = textAt(first) ?: return null
    val to = textAt(last) ?: return null
    val order = compareValuesBy(first, last, TextRef::block, TextRef::text)
    if (order > 0) return null
    if (order == 0) return from.toSourceRange(start, endExclusive)
    if (start < 0 || start >= from.text.length) return null
    if (endExclusive < 1 || endExclusive > to.text.length) return null
    val s = from.sourceStart(start)
    val e = to.sourceEnd(endExclusive - 1)
    return if (e > s) s until e else null
}

/**
 * docs/spec.md §3.2 rule 7: the passage of a block action (FR-91), from the text's first rendered
 * character to its last, by rule 1. Null if [ref] names no text, or the text is empty (such as an
 * empty table cell).
 */
fun MarkdownDocument.passageOf(ref: TextRef): IntRange? {
    val text = textAt(ref) ?: return null
    return text.toSourceRange(0, text.text.length)
}
