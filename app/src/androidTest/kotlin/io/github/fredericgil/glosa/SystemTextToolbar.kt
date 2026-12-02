// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry

/**
 * The selection menu (docs/spec.md §5, "Selection menu") is the system's floating text toolbar, a
 * platform window outside Compose's semantics tree. Its items are read and tapped through
 * UiAutomation, which sees every window on the screen. The app's own window, the active one, is left
 * out: through accessibility it shows Glosa's controls too, such as the selection bar's Comment.
 */
object SystemTextToolbar {
    private val automation: UiAutomation by lazy { InstrumentationRegistry.getInstrumentation().uiAutomation.also(::trackWindows) }

    /**
     * Asks for every window's content and waits until the system reports windows. On Android 8.0 the
     * system sometimes does not start tracking windows when the flag is first set: the test then sees no
     * windows, or an old list without the menu, for the rest of the run. Setting the flag again starts it.
     */
    private fun trackWindows(a: UiAutomation) {
        val start = SystemClock.uptimeMillis()
        for (attempt in 1..ATTEMPTS) {
            val info = a.serviceInfo
            info.flags = info.flags and AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS.inv()
            a.serviceInfo = info
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            a.serviceInfo = info
            val end = SystemClock.uptimeMillis() + ATTEMPT_MILLIS
            while (SystemClock.uptimeMillis() < end) {
                if (a.windows.isNotEmpty()) {
                    Log.i("SystemTextToolbar", "windows tracked: attempt $attempt, ${SystemClock.uptimeMillis() - start} ms")
                    return
                }
                SystemClock.sleep(50)
            }
        }
        error("the system reports no windows after $ATTEMPTS attempts")
    }

    /** Connects before a test touches the document, so the menu's window is tracked from the moment it opens. */
    fun connect() {
        automation
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val found = mutableListOf<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            found += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        for (window in automation.windows) if (!window.isActive) walk(window.root)
        return found
    }

    /** The text of every view shown in the other windows: the toolbar's items among them. */
    fun labels(): List<String> = nodes().mapNotNull { it.text?.toString() }

    /** Whether an item labelled [label] is shown (compared ignoring case: some Android versions draw the items in capitals). */
    fun shows(label: String): Boolean = labels().any { it.equals(label, ignoreCase = true) }

    /** Taps the item labelled [label]; false if it is not shown. */
    fun tap(label: String): Boolean {
        val node = nodes().firstOrNull { it.text?.toString().equals(label, ignoreCase = true) } ?: return false
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        return (target ?: node).performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private const val ATTEMPTS = 3
    private const val ATTEMPT_MILLIS = 2_000L
}
