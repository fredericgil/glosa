// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.anchoring.ReadingPosition

/**
 * docs/spec.md §3.1, "Reading position", FR-79 to FR-81: where a shown document starts. The latest
 * position of the same open (kept in memory through a recreated screen or a page on top) comes before
 * the version's saved one; a position that does not fit the document's [blockCount] items gives null,
 * and the document opens at the top (FR-80).
 */
fun startPosition(latest: ReadingPosition?, saved: ReadingPosition?, blockCount: Int): ReadingPosition? =
    (latest ?: saved)?.validFor(blockCount)

/**
 * docs/spec.md §3.1, restore rule: the saved offset of the item at the top is kept when it is smaller
 * than the item's height as laid out now, otherwise it becomes 0. [itemHeight] is null when the item
 * is not laid out at all, because the saved offset took the list past it.
 */
fun restoredOffset(savedOffset: Int, itemHeight: Int?): Int =
    if (itemHeight != null && savedOffset < itemHeight) savedOffset else 0
