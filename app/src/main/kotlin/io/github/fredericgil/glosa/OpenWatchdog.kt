// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

/** Where a file that is arriving from another app stands (docs/spec.md FR-72, FR-74). */
enum class OpenState {
    /** Less than 10 s since the open started, or the whole file has arrived: LD1 stays. */
    Waiting,

    /** FR-72: 10 s or more since the open started and the file has not arrived in full: LD2 in place of LD1. */
    Slow,

    /** FR-74: 30 s or more with no data, counted from the last data or, with none yet, from the start: the open stops. */
    Stalled,
}

/**
 * Watches a file arriving from another app (docs/spec.md §7, Opening (F8)). Pure: every time comes from
 * the caller, from one monotonic clock, in milliseconds. The reading thread calls [onData] and
 * [onComplete] while the watcher calls [state], so the fields are volatile.
 *
 * @param startMs when the open started. A provider that blocks before its first byte, in its open call
 * or in the name query, counts as sending no data, so the 30 s then run from here.
 */
class OpenWatchdog(private val startMs: Long) {
    @Volatile
    private var lastDataMs = startMs

    @Volatile
    private var complete = false

    /** Some bytes of the file arrived at [nowMs]: the 30 s without data count again from here (FR-74). */
    fun onData(nowMs: Long) {
        if (nowMs > lastDataMs) lastDataMs = nowMs
    }

    /** The whole file arrived (or as much as the size check reads, FR-03): from now on, never slow nor stalled. */
    fun onComplete() {
        complete = true
    }

    fun state(nowMs: Long): OpenState = when {
        complete -> OpenState.Waiting
        nowMs - lastDataMs >= STALL_MS -> OpenState.Stalled
        nowMs - startMs >= SLOW_MS -> OpenState.Slow
        else -> OpenState.Waiting
    }

    companion object {
        /** FR-72. */
        const val SLOW_MS = 10_000L

        /** FR-74. */
        const val STALL_MS = 30_000L
    }
}
