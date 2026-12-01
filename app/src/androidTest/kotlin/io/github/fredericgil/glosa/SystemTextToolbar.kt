// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry

/**
 * The selection menu (docs/spec.md §5, "Selection menu") is the system's floating text toolbar, a
 * platform window outside Compose's semantics tree. Its items are read and tapped through
 * UiAutomation, which sees every window on the screen. The app's own window, the active one, is left
 * out: through accessibility it shows Glosa's controls too, such as the selection bar's Comment.
 */
object SystemTextToolbar {
    private val automation: UiAutomation by lazy {
        InstrumentationRegistry.getInstrumentation().uiAutomation.also { a ->
            val info = a.serviceInfo
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            a.serviceInfo = info
        }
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
}
