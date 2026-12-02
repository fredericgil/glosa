// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * docs/spec.md FR-72 and FR-74 (§7, Opening (F8)): LD2 once 10 s have passed without the whole file,
 * and the stop once 30 s have passed with no data, counted from the last data or from the start.
 */
class OpenWatchdogTest {
    private val start = 1_000_000L

    @Test
    fun anOpenWaitsForItsFirstTenSeconds() {
        val watchdog = OpenWatchdog(start)
        assertEquals(OpenState.Waiting, watchdog.state(start))
        assertEquals(OpenState.Waiting, watchdog.state(start + 9_999))
    }

    @Test
    fun anOpenIsSlowFromTenSecondsWithoutTheWholeFile() {
        val watchdog = OpenWatchdog(start)
        assertEquals(OpenState.Slow, watchdog.state(start + 10_000))
        assertEquals(OpenState.Slow, watchdog.state(start + 29_999))
    }

    @Test
    fun dataDoesNotDelayTheSlowText() {
        // FR-72 counts from the start of the open, not from the last data.
        val watchdog = OpenWatchdog(start)
        watchdog.onData(start + 9_000)
        assertEquals(OpenState.Slow, watchdog.state(start + 10_000))
    }

    @Test
    fun anOpenWithNoDataStallsThirtySecondsAfterItsStart() {
        val watchdog = OpenWatchdog(start)
        assertEquals(OpenState.Slow, watchdog.state(start + 29_999))
        assertEquals(OpenState.Stalled, watchdog.state(start + 30_000))
        assertEquals(OpenState.Stalled, watchdog.state(start + 600_000))
    }

    @Test
    fun dataAtTwentyFiveSecondsStartsTheStallClockAgain() {
        val watchdog = OpenWatchdog(start)
        watchdog.onData(start + 25_000)
        assertEquals(OpenState.Slow, watchdog.state(start + 30_000))
        assertEquals(OpenState.Slow, watchdog.state(start + 54_999))
        assertEquals(OpenState.Stalled, watchdog.state(start + 55_000))
    }

    @Test
    fun aFileInFourPartsTwentySecondsApartNeverStalls() {
        val watchdog = OpenWatchdog(start)
        for (part in 0 until 4) {
            val at = start + part * 20_000L
            watchdog.onData(at)
            assertEquals(if (part == 0) OpenState.Waiting else OpenState.Slow, watchdog.state(at))
            assertEquals(OpenState.Slow, watchdog.state(at + 19_999))
        }
        watchdog.onComplete()
        assertEquals(OpenState.Waiting, watchdog.state(start + 60_000))
    }

    @Test
    fun anEarlierTimeDoesNotMoveTheLastDataBack() {
        val watchdog = OpenWatchdog(start)
        watchdog.onData(start + 25_000)
        watchdog.onData(start + 5_000)
        assertEquals(OpenState.Slow, watchdog.state(start + 54_999))
    }

    @Test
    fun theWholeFileStopsEverything() {
        val watchdog = OpenWatchdog(start)
        watchdog.onData(start + 1_000)
        watchdog.onComplete()
        assertEquals(OpenState.Waiting, watchdog.state(start + 10_000))
        assertEquals(OpenState.Waiting, watchdog.state(start + 31_000))
        assertEquals(OpenState.Waiting, watchdog.state(start + 600_000))
    }

    @Test
    fun theWholeFileAfterTheSlowTextStopsTheStall() {
        val watchdog = OpenWatchdog(start)
        assertEquals(OpenState.Slow, watchdog.state(start + 12_000))
        watchdog.onComplete()
        assertEquals(OpenState.Waiting, watchdog.state(start + 45_000))
    }
}
