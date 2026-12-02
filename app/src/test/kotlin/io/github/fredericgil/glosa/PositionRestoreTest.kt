// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.anchoring.ReadingPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * docs/spec.md §3.1, "Reading position": where a shown document starts (FR-79 to FR-81, the top for
 * FR-80) and the restore rule for the offset of the item at the top.
 */
class PositionRestoreTest {
    private val saved = ReadingPosition(topBlock = 120, topOffset = 40, blockCount = 201)
    private val latest = ReadingPosition(topBlock = 30, topOffset = 0, blockCount = 201)

    @Test
    fun theSavedPositionIsUsedWhenItFitsTheDocument() {
        assertEquals(saved, startPosition(latest = null, saved = saved, blockCount = 201))
    }

    @Test
    fun theLatestPositionOfTheSameOpenComesFirst() {
        assertEquals(latest, startPosition(latest = latest, saved = saved, blockCount = 201))
        assertEquals(latest, startPosition(latest = latest, saved = null, blockCount = 201))
    }

    @Test
    fun withNoPositionTheDocumentOpensAtTheTop() {
        assertNull(startPosition(latest = null, saved = null, blockCount = 201))
    }

    @Test
    fun aPositionThatDoesNotFitOpensAtTheTop() {
        // A block count that differs from the document's, either way.
        assertNull(startPosition(latest = null, saved = saved, blockCount = 200))
        assertNull(startPosition(latest = null, saved = saved, blockCount = 202))
        // top_block beyond the last item, and negative values.
        assertNull(startPosition(null, ReadingPosition(201, 0, 201), 201))
        assertNull(startPosition(null, ReadingPosition(-1, 0, 201), 201))
        assertNull(startPosition(null, ReadingPosition(3, -5, 201), 201))
    }

    @Test
    fun theOffsetIsKeptWhileSmallerThanTheItemsHeight() {
        assertEquals(40, restoredOffset(savedOffset = 40, itemHeight = 41))
        assertEquals(0, restoredOffset(savedOffset = 0, itemHeight = 1))
        assertEquals(239, restoredOffset(savedOffset = 239, itemHeight = 240))
    }

    @Test
    fun anOffsetNotSmallerThanTheItemsHeightBecomesZero() {
        assertEquals(0, restoredOffset(savedOffset = 40, itemHeight = 40))
        assertEquals(0, restoredOffset(savedOffset = 400, itemHeight = 120))
        assertEquals(0, restoredOffset(savedOffset = 0, itemHeight = 0))
    }

    @Test
    fun anItemNotLaidOutGivesZero() {
        assertEquals(0, restoredOffset(savedOffset = 40, itemHeight = null))
        assertEquals(0, restoredOffset(savedOffset = 0, itemHeight = null))
    }
}
