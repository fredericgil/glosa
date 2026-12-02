// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.RenderedText
import io.github.fredericgil.glosa.markdown.TextRef

/**
 * Where each commented passage lies in the rendered document (docs/spec.md §2.6, §2.7): the rendered
 * ranges to highlight in every text a passage covers (FR-106), the comments under a tapped character
 * (FR-15) or anywhere in a text (FR-92, FR-93), and the comments in the order of the comment list,
 * each with the block its passage starts in (FR-17, FR-18).
 *
 * A passage *touches* a text when its source range overlaps the source span of at least one rendered
 * character of that text; its highlight in that text runs from the first such character to the last.
 * Bullets, list numbers, task checkboxes and the "Front matter" label are drawn by the app, not
 * characters of any text, and the blank lines, list markers, table pipes and code fences between two
 * texts belong to no rendered character, so none of them is ever inside a highlight (FR-106).
 *
 * Built once per document and list of comments. The texts are indexed by their
 * source spans, sorted, so the build costs one pass over the rendered characters plus, per comment,
 * a binary search for the texts it touches and two binary searches in each of them: about
 * O(characters + comments × texts touched × log(characters of a text)), never
 * O(characters × comments).
 */
class PassageIndex(document: MarkdownDocument, comments: List<Comment>) {
    /**
     * Placed comments in source order, then creation time (FR-17), as the comment list shows them.
     * A comment whose anchor no longer matches the text is left out, and so is one whose source range
     * covers no rendered character: it would have no block to start in (FR-18) and nothing to
     * highlight.
     */
    val placed: List<Placed>

    private val texts = Texts(document)

    /** The highlights of each text (by its index in [Texts]), in [placed] order; null for none. */
    private val byText = arrayOfNulls<ArrayList<Highlight>>(texts.count)

    init {
        val source = document.source
        val sourceIndex = SourceIndex(source)
        val found = ArrayList<Found>()
        val buffer = Touches()
        for (comment in comments) {
            val range = rangeOf(comment.anchor, sourceIndex, source.length) ?: continue
            texts.touches(range.first, range.last + 1, buffer)
            if (buffer.size == 0) continue
            found += Found(
                placed = Placed(comment, range, texts.blockOf(buffer.text[0])),
                text = buffer.text.copyOf(buffer.size),
                start = buffer.start.copyOf(buffer.size),
                end = buffer.end.copyOf(buffer.size),
            )
        }
        // Stable, so comments with the same start and creation time keep the order they came in.
        found.sortWith(compareBy({ it.placed.source.first }, { it.placed.comment.timestamp }))
        placed = found.map { it.placed }
        for (f in found) {
            val id = f.placed.comment.id
            for (k in f.text.indices) {
                val list = byText[f.text[k]] ?: ArrayList<Highlight>(2).also { byText[f.text[k]] = it }
                list += Highlight(f.start[k], f.end[k], id)
            }
        }
    }

    /**
     * Rendered ranges to highlight in one text (FR-106), one per comment that touches it, in [placed]
     * order. Empty if no passage touches [ref], or [ref] names no text of the document.
     */
    fun highlights(ref: TextRef): List<Highlight> {
        val i = texts.indexOf(ref)
        return if (i < 0) emptyList() else byText[i] ?: emptyList()
    }

    /**
     * Ids of the comments whose passage covers the rendered character at [offset] of [ref] (FR-15):
     * the comments whose highlight in that text holds [offset], so overlapping passages all count. In
     * [placed] order; empty for an offset outside every highlight.
     */
    fun commentsAt(ref: TextRef, offset: Int): List<String> =
        highlights(ref).filter { offset >= it.start && offset < it.endExclusive }.map { it.commentId }

    /**
     * Ids of the comments whose passage touches [ref] at all (FR-92, FR-93), in [placed] order. A
     * block holds a commented passage when any of its texts has one.
     */
    fun commentsIn(ref: TextRef): List<String> = highlights(ref).map { it.commentId }

    private class Found(val placed: Placed, val text: IntArray, val start: IntArray, val end: IntArray)

    private companion object {
        /**
         * The source range of [anchor], if it still matches the text. A column outside the text is
         * refused first, a cheap check before [SourceIndex.range]; [SourceIndex.offset] also refuses
         * a column that would pass the end of the text, so one near [Int.MAX_VALUE] cannot overflow.
         */
        fun rangeOf(anchor: Anchor, index: SourceIndex, length: Int): IntRange? {
            if (anchor.startColumn !in 0..length || anchor.endColumn !in 0..length) return null
            return index.range(anchor)
        }
    }
}

/**
 * A comment the [PassageIndex] could place: its passage's source range `[first, last]` (end inclusive,
 * as [SourceIndex.range] gives it) and the index in [MarkdownDocument.blocks] of the block where the
 * passage starts (FR-18): the block of the first text, in source order, that the passage touches.
 */
data class Placed(val comment: Comment, val source: IntRange, val startBlock: Int)

/**
 * The part of one text that a comment's passage covers: rendered offsets [start, endExclusive) in that
 * text (FR-106).
 */
data class Highlight(val start: Int, val endExclusive: Int, val commentId: String)

/** A reusable buffer of the texts one passage touches, each with its rendered range. */
private class Touches {
    var size = 0
    var text = IntArray(8)
    var start = IntArray(8)
    var end = IntArray(8)

    fun clear() {
        size = 0
    }

    fun add(t: Int, s: Int, e: Int) {
        if (size == text.size) {
            text = text.copyOf(size * 2)
            start = start.copyOf(size * 2)
            end = end.copyOf(size * 2)
        }
        text[size] = t
        start[size] = s
        end[size] = e
        size++
    }
}

/**
 * Every text of a document, in reading order, with its source span, and the non-empty ones sorted by
 * where their span starts. A [TextRef] finds its text through the index of its block's first text,
 * without hashing.
 */
private class Texts(document: MarkdownDocument) {
    /** Index of each block's first text; one more entry holds the total. */
    private val firstOfBlock = IntArray(document.blocks.size + 1)
    private val block: IntArray
    private val rendered: Array<RenderedText>

    /** Source span of each text: the smallest source start and the largest source end of its characters. */
    private val spanStart: IntArray
    private val spanEnd: IntArray

    /** Whether the text's source starts and source ends never decrease, so it can be binary searched. */
    private val ordered: BooleanArray

    /** The non-empty texts, sorted by [spanStart]. */
    private val order: IntArray

    /** Along [order], the largest [spanEnd] so far, which never decreases. */
    private val reach: IntArray

    val count: Int

    init {
        val all = ArrayList<RenderedText>()
        val blockOf = ArrayList<Int>()
        document.blocks.forEachIndexed { b, blk ->
            firstOfBlock[b] = all.size
            for (t in blk.texts) {
                all += t
                blockOf += b
            }
        }
        firstOfBlock[document.blocks.size] = all.size
        count = all.size
        rendered = all.toTypedArray()
        block = blockOf.toIntArray()
        spanStart = IntArray(count)
        spanEnd = IntArray(count)
        ordered = BooleanArray(count)
        var nonEmpty = 0
        for (i in 0 until count) {
            val t = rendered[i]
            val n = t.text.length
            if (n == 0) continue
            nonEmpty++
            var lo = t.sourceStart(0)
            var hi = t.sourceEnd(0)
            var sorted = true
            var prevStart = lo
            var prevEnd = hi
            for (c in 1 until n) {
                val s = t.sourceStart(c)
                val e = t.sourceEnd(c)
                if (s < prevStart || e < prevEnd) sorted = false
                if (s < lo) lo = s
                if (e > hi) hi = e
                prevStart = s
                prevEnd = e
            }
            spanStart[i] = lo
            spanEnd[i] = hi
            ordered[i] = sorted
        }
        var o = IntArray(nonEmpty)
        var k = 0
        var inOrder = true
        for (i in 0 until count) {
            if (rendered[i].text.isEmpty()) continue
            if (k > 0 && spanStart[i] < spanStart[o[k - 1]]) inOrder = false
            o[k++] = i
        }
        // Reading order is source order, so this sort is only a guard.
        if (!inOrder) o = o.sortedWith(compareBy { spanStart[it] }).toIntArray()
        order = o
        reach = IntArray(nonEmpty)
        var max = Int.MIN_VALUE
        for (j in 0 until nonEmpty) {
            max = maxOf(max, spanEnd[order[j]])
            reach[j] = max
        }
    }

    fun blockOf(text: Int): Int = block[text]

    /** The index of the text [ref] names, or -1 if it names none. */
    fun indexOf(ref: TextRef): Int {
        if (ref.block < 0 || ref.block >= firstOfBlock.size - 1 || ref.text < 0) return -1
        val i = firstOfBlock[ref.block] + ref.text
        return if (i < firstOfBlock[ref.block + 1]) i else -1
    }

    /**
     * Fills [out] with the texts the source range [from, to) touches, in source order, each with the
     * rendered range from its first touched character to its last.
     */
    fun touches(from: Int, to: Int, out: Touches) {
        out.clear()
        // Candidates: from the first text whose span, or an earlier one's, ends after [from], to the
        // last text whose span starts before [to].
        var j = firstAbove(reach, order.size, from)
        val last = firstAtLeast(order.size, to) - 1
        while (j <= last) {
            val i = order[j++]
            if (spanEnd[i] <= from) continue
            val t = rendered[i]
            val r = if (ordered[i]) renderedRange(t, from, to) else t.toRenderedRange(from, to)
            if (r != null) out.add(i, r.first, r.last + 1)
        }
    }

    /** The first index below [size] where the non-decreasing [a] is greater than [value], or [size]. */
    private fun firstAbove(a: IntArray, size: Int, value: Int): Int {
        var lo = 0
        var hi = size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (a[mid] > value) hi = mid else lo = mid + 1
        }
        return lo
    }

    /** The first position in [order] whose text's span starts at or after [value], or [size]. */
    private fun firstAtLeast(size: Int, value: Int): Int {
        var lo = 0
        var hi = size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (spanStart[order[mid]] >= value) hi = mid else lo = mid + 1
        }
        return lo
    }

    /**
     * [RenderedText.toRenderedRange] by binary search, for a text whose source starts and ends never
     * decrease: the first character whose source ends after [from], to the last one whose source starts
     * before [to]. Every character between them overlaps [from, to) too.
     */
    private fun renderedRange(t: RenderedText, from: Int, to: Int): IntRange? {
        val n = t.text.length
        var lo = 0
        var hi = n
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (t.sourceEnd(mid) > from) hi = mid else lo = mid + 1
        }
        val first = lo
        if (first == n || t.sourceStart(first) >= to) return null
        hi = n
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (t.sourceStart(mid) >= to) hi = mid else lo = mid + 1
        }
        return first until lo
    }
}
