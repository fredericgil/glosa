// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.testing.ScriptedProvider
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Not a check: the material for the accessibility and UX review at code freeze (docs/spec.md §5,
 * NFR-09, NFR-26, NFR-27). For every view it writes the accessibility tree of every window on the
 * screen, as an accessibility service such as TalkBack receives it, and a screenshot. Runs only with
 * `-e capture a11y`. `-e pass <name>` names the output folder; `-e theme dark` and `-e scale 1.5` set
 * the in-app theme and text size for the run, put back at the end. The app's language and the system
 * font size are set from the shell before the run. Output: the app's private files, folder
 * `a11y_capture/<pass>/`, per view `<view>.xml` and `<view>.png`. The documents are made up here.
 * `scripts/a11y_table.py` turns the XML into TalkBack-like tables and has the commands.
 */
@RunWith(AndroidJUnit4::class)
class A11yCaptureTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val args = InstrumentationRegistry.getArguments()
    private lateinit var model: AppViewModel
    private lateinit var out: File

    private val automation: UiAutomation by lazy {
        InstrumentationRegistry.getInstrumentation().uiAutomation.also { a ->
            val info = a.serviceInfo
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            a.serviceInfo = info
            val end = SystemClock.uptimeMillis() + 5_000
            while (a.windows.isEmpty() && SystemClock.uptimeMillis() < end) SystemClock.sleep(50)
        }
    }

    private fun s(id: Int, vararg format: Any): String = rule.activity.getString(id, *format)

    private fun waitUntil(timeout: Long = 10_000, condition: () -> Boolean) = rule.waitUntil(timeout) { condition() }

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    private fun tapDescription(description: String) =
        rule.onAllNodes(hasContentDescription(description) and hasClickAction()).onFirst().performClick()

    /** A control outside the document whose text is [text]: a button, a menu item, a dialog action. */
    private fun tapText(text: String) =
        rule.onAllNodes(hasText(text) and hasClickAction() and !hasAnyAncestor(hasTestTag(DOCUMENT_TAG))).onFirst().performClick()

    private fun commentsIcon(n: Int) = rule.activity.resources.getQuantityString(R.plurals.comment_count, n, n)

    @Test
    fun captureEveryView() {
        assumeTrue(args.getString("capture") == "a11y")
        model = ViewModelProvider(rule.activity)[AppViewModel::class.java]
        out = File(rule.activity.filesDir, "a11y_capture/" + (args.getString("pass") ?: "default")).apply {
            deleteRecursively()
            mkdirs()
        }
        val theme = if (args.getString("theme") == "dark") ThemeChoice.DARK else ThemeChoice.LIGHT
        val scale = args.getString("scale")?.toFloatOrNull() ?: 1.0f
        rule.runOnUiThread {
            model.changeTheme(theme)
            model.changeTextScale(scale)
        }
        forceAccessibility()
        automation
        try {
            walk()
        } finally {
            rule.runOnUiThread {
                model.changeTheme(ThemeChoice.SYSTEM)
                model.changeTextScale(1.0f)
            }
        }
    }

    private fun walk() {
        val cache = rule.activity.cacheDir
        val demo = File(cache, DEMO).apply { writeText(DEMO_TEXT) }
        val long = File(cache, LONG).apply { writeText("Start [x](https://example.com/" + "a".repeat(4_500) + ") end.\n") }
        val bad = File(cache, BAD).apply { writeBytes(byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x41, 0x00, 0xC3.toByte())) }

        // Home, first run (ST1 to ST3), its menu, and the pages.
        if (model.screen !is Screen.Home) rule.runOnUiThread { model.back() }
        waitUntil { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.forEach(model::removeRecent) }
        waitUntil { (model.screen as? Screen.Home)?.recents?.isEmpty() == true }
        capture("01_home_empty")
        tapDescription(s(R.string.action_more))
        capture("02_home_menu")
        pressBack()

        rule.runOnUiThread { model.openPage(Page.Settings) }
        capturePages("03_settings")
        rule.runOnUiThread { model.closePage() }
        rule.runOnUiThread { model.openPage(Page.About) }
        capturePages("04_about")
        rule.runOnUiThread { model.openPage(Page.Licence(s(R.string.gpl_title), null, "licences/GPL-3.0.txt")) }
        capture("06_licence_gpl")
        rule.runOnUiThread { model.closePage() }
        rule.runOnUiThread { model.openPage(Page.ThirdParty) }
        capturePages("05_thirdparty")
        toTop()
        rule.onAllNodes(hasClickAction() and !hasContentDescription(s(R.string.action_back))).onFirst().performClick()
        capture("06b_licence_third_party")
        rule.runOnUiThread { while (model.pages.isNotEmpty()) model.closePage() }

        // The document, no comments yet.
        rule.runOnUiThread { model.open(Uri.fromFile(demo)) }
        waitUntil { model.screen is Screen.Document }
        capturePages("07_document", max = 8)
        toTop()

        rule.touchWord("map")
        capture("08_link_dialog")
        pressBack()
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("mirror")
        capture("08c_link_dialog_warnings")
        pressBack()

        rule.touchWord("bold", long = true)
        capture("09_selection_word")
        pressBack()
        rule.mainClock.advanceTimeBy(1_000)

        rule.longPressAndDrag(rule.pointOf("See"), rule.pointOf("valley"))
        capture("09b_selection_blocks")
        tapText(s(R.string.action_comment))
        capture("10_editor_empty")
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(if (spanish()) "Un comentario de prueba." else "A test comment.")
        capture("10b_editor_text")
        tapText(s(R.string.action_save))
        waitUntil { (model.screen as? Screen.Document)?.comments?.size == 1 }
        capture("11_document_commented")

        // A second comment, on the link, so that D4 offers Show comments (FR-43).
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val at = source.indexOf("[map]") + 1
            model.addComment(Anchor.fromSourceRange(source, at, at + 3)!!, if (spanish()) "Sobre el enlace." else "About the link.")
        }
        waitUntil { (model.screen as? Screen.Document)?.comments?.size == 2 }
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("map")
        capture("08b_link_dialog_comments")
        pressBack()

        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("valley")
        capture("12b_list_passage")
        pressBack()

        // Selections over commented passages, one across the commented link (NFR-28 pairs).
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("quiet", long = true)
        capture("11b_selection_on_comment")
        pressBack()
        rule.mainClock.advanceTimeBy(1_000)
        rule.longPressAndDrag(rule.pointOf("See"), rule.pointOf("bold"))
        capture("11c_selection_over_commented_link")
        pressBack()
        rule.mainClock.advanceTimeBy(1_000)

        tapDescription(commentsIcon(2))
        capture("12_list_full")
        rule.onAllNodes(hasContentDescription(s(R.string.action_more)) and hasClickAction()).let { menus ->
            menus[menus.fetchSemanticsNodes().size - 1].performClick()
        }
        capture("13_list_menu")
        tapText(s(R.string.action_delete_all))
        capture("14b_delete_all_confirm")
        tapText(s(R.string.action_cancel))
        tapText(s(R.string.action_delete))
        capture("14_delete_confirm")
        tapText(s(R.string.action_cancel))
        tapText(s(R.string.action_edit))
        capture("15_edit")
        tapText(s(R.string.action_cancel))
        if (rule.onAllNodes(hasText(s(R.string.comments_title, 2))).fetchSemanticsNodes().isNotEmpty()) pressBack()

        // The comment list of one block, from its TalkBack action (FR-52, FR-92).
        val block = rule.onAllNodes(documentText("valley")).onFirst().fetchSemanticsNode()
        val show = block.config[SemanticsActions.CustomActions].single { it.label == s(R.string.action_show_comments) }
        rule.runOnUiThread { show.action() }
        rule.waitForIdle()
        capture("16_list_block")
        pressBack()

        tapDescription(s(R.string.action_more))
        capture("17_document_menu")
        pressBack()
        tapDescription(s(R.string.action_export))
        capture("18_export")
        pressBack()

        // Too long to comment (M2).
        rule.runOnUiThread { model.back() }
        waitUntil { model.screen is Screen.Home }
        rule.runOnUiThread { model.open(Uri.fromFile(long)) }
        waitUntil { (model.screen as? Screen.Document)?.name == LONG }
        rule.longPressAndDrag(rule.pointOf("Start"), rule.pointOf("end"))
        capture("19_selection_too_long")
        pressBack()
        rule.mainClock.advanceTimeBy(1_000)
        tapDescription(commentsIcon(0))
        capture("19b_list_empty")
        pressBack()

        // Home with recent documents, a row's menu (FR-77) and D3.
        rule.runOnUiThread { model.back() }
        waitUntil { (model.screen as? Screen.Home)?.recents?.size == 2 }
        capture("20_home_recents")
        tapDescription(s(R.string.action_more_for, DEMO))
        capture("21_row_menu")
        tapText(s(R.string.action_remove))
        capture("22_remove_confirm")
        tapText(s(R.string.action_cancel))

        // An error view (M3).
        rule.runOnUiThread { model.open(Uri.fromFile(bad)) }
        waitUntil { model.screen is Screen.Error }
        capture("23_error")
        rule.runOnUiThread { model.back() }
        waitUntil { model.screen is Screen.Home }

        // The loading screen (FR-71): LD1, LD2 after 10 s (FR-72), M14 after 30 s with no data (F8).
        val never = ScriptedProvider.uri(600_000, 1, 0, "a11y_loading.md")
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, never)) }
        waitUntil { model.screen is Screen.Loading }
        capture("24_loading")
        waitUntil(15_000) { (model.screen as? Screen.Loading)?.slow == true }
        capture("25_loading_slow")
        waitUntil(30_000) { model.screen is Screen.Error }
        capture("26_loading_stalled")
        rule.runOnUiThread { model.back() }
        waitUntil { model.screen is Screen.Home }

        rule.runOnUiThread { (model.screen as Screen.Home).recents.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    /**
     * Compose counts only enabled accessibility services, not a UiAutomation client: without this it
     * sends no events and gives no reading order (traversal before/after), as it does with TalkBack on.
     * Every Compose root on the screen: the activity's, and each dialog's, sheet's and popup's.
     */
    private fun forceAccessibility() {
        val roots = rule.onAllNodes(isRoot()).fetchSemanticsNodes(atLeastOneRootRequired = false).mapNotNull { it.root as? ViewRootForTest }
        rule.runOnUiThread { roots.forEach { it.forceAccessibilityForTesting(true) } }
    }

    private fun spanish() = rule.activity.resources.configuration.locales[0].language == "es"

    private val vertical = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    /** Captures [name], then scrolls the view's vertical list by most of its height and captures again, until its end. */
    private fun capturePages(name: String, max: Int = 6) {
        capture(name)
        for (page in 2..max) {
            val nodes = rule.onAllNodes(vertical)
            val node = nodes.fetchSemanticsNodes().firstOrNull() ?: return
            val range = node.config[SemanticsProperties.VerticalScrollAxisRange]
            if (range.value() >= range.maxValue()) return
            val by = node.size.height * 0.85f
            nodes.onFirst().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, by) }
            capture("${name}_p$page")
        }
    }

    private fun toTop() {
        val nodes = rule.onAllNodes(vertical)
        if (nodes.fetchSemanticsNodes().isEmpty()) return
        nodes.onFirst().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -1_000_000f) }
        rule.waitForIdle()
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        forceAccessibility()
        rule.waitForIdle()
        SystemClock.sleep(SETTLE_MS)
        // Compose sends few accessibility events to a UiAutomation client, so its node cache can still
        // hold the previous view: setting the service info again clears it.
        automation.serviceInfo = automation.serviceInfo
        if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
        val density = rule.activity.resources.displayMetrics.density
        val xml = StringBuilder("<?xml version='1.0' encoding='UTF-8'?>\n")
        xml.append("<capture view=\"").append(name).append("\" density=\"").append(density).append("\" sdk=\"")
            .append(Build.VERSION.SDK_INT).append("\" locale=\"").append(rule.activity.resources.configuration.locales[0])
            .append("\" font-scale=\"").append(rule.activity.resources.configuration.fontScale).append("\">\n")
        for ((i, window) in automation.windows.withIndex()) {
            xml.append("<window index=\"").append(i).append("\" type=\"").append(windowType(window.type))
                .append("\" layer=\"").append(window.layer).append("\" active=\"").append(window.isActive)
                .append("\" title=\"").append(esc(window.title)).append("\">\n")
            window.root?.let { node(xml, it, 0, density) }
            xml.append("</window>\n")
        }
        xml.append("</capture>\n")
        File(out, "$name.xml").writeText(xml.toString())
        automation.takeScreenshot()?.let { bitmap ->
            File(out, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun node(xml: StringBuilder, n: AccessibilityNodeInfo, index: Int, density: Float) {
        val a = linkedMapOf<String, Any?>()
        a["index"] = index
        a["class"] = n.className
        a["package"] = n.packageName
        a["text"] = n.text
        a["content-desc"] = n.contentDescription
        if (Build.VERSION.SDK_INT >= 26) a["hint"] = n.hintText
        if (Build.VERSION.SDK_INT >= 30) a["state"] = n.stateDescription
        a["role"] = n.extras?.getCharSequence("AccessibilityNodeInfo.roleDescription")
        if (Build.VERSION.SDK_INT >= 28) {
            a["pane-title"] = n.paneTitle
            a["tooltip"] = n.tooltipText
            a["heading"] = n.isHeading.takeIf { it }
            a["screen-reader-focusable"] = n.isScreenReaderFocusable.takeIf { it }
        }
        a["error"] = n.error
        a["important"] = n.isImportantForAccessibility.takeIf { !it }
        a["visible"] = n.isVisibleToUser.takeIf { !it }
        a["enabled"] = n.isEnabled.takeIf { !it }
        a["clickable"] = n.isClickable.takeIf { it }
        a["long-clickable"] = n.isLongClickable.takeIf { it }
        a["focusable"] = n.isFocusable.takeIf { it }
        a["checkable"] = n.isCheckable.takeIf { it }
        a["checked"] = n.isChecked.takeIf { n.isCheckable }
        a["selected"] = n.isSelected.takeIf { it }
        a["scrollable"] = n.isScrollable.takeIf { it }
        a["editable"] = n.isEditable.takeIf { it }
        a["password"] = n.isPassword.takeIf { it }
        a["live"] = when (n.liveRegion) { 1 -> "polite"; 2 -> "assertive"; else -> null }
        n.collectionInfo?.let { a["collection"] = "${it.rowCount}x${it.columnCount}" }
        n.collectionItemInfo?.let { a["item"] = "r${it.rowIndex}c${it.columnIndex}" + if (it.isHeading) " heading" else "" }
        a["actions"] = n.actionList.joinToString("|") { action ->
            val standard = STANDARD[action.id]
            when {
                standard != null && action.label != null -> "$standard:${action.label}"
                standard != null -> standard
                action.label != null -> "custom:${action.label}"
                else -> resourceName(action.id)
            }
        }.ifEmpty { null }
        // TalkBack follows these links (Compose sets them from its own reading order), not the tree's order.
        a["key"] = key(n)
        a["before"] = n.traversalBefore?.let(::key)
        a["after"] = n.traversalAfter?.let(::key)
        val r = Rect().also(n::getBoundsInScreen)
        a["bounds"] = "[${r.left},${r.top}][${r.right},${r.bottom}]"
        a["dp"] = "${Math.round(r.width() / density)}x${Math.round(r.height() / density)}"
        xml.append("<node")
        for ((k, v) in a) if (v != null) xml.append(' ').append(k).append("=\"").append(esc(v.toString())).append('"')
        if (n.childCount == 0) {
            xml.append("/>\n")
            return
        }
        xml.append(">\n")
        for (i in 0 until n.childCount) n.getChild(i)?.let { node(xml, it, i, density) }
        xml.append("</node>\n")
    }

    /** A node's identity within one capture: class, bounds and the start of its label. */
    private fun key(n: AccessibilityNodeInfo): String {
        val r = Rect().also(n::getBoundsInScreen)
        val label = (n.contentDescription ?: n.text ?: "").toString().take(24)
        return "${n.className?.toString()?.substringAfterLast('.')}@${r.left},${r.top},${r.right},${r.bottom}:$label"
    }

    private fun resourceName(id: Int): String = try {
        rule.activity.resources.getResourceEntryName(id)
    } catch (_: Exception) {
        "id$id"
    }

    private fun windowType(type: Int) = when (type) {
        AccessibilityWindowInfo.TYPE_APPLICATION -> "application"
        AccessibilityWindowInfo.TYPE_INPUT_METHOD -> "input-method"
        AccessibilityWindowInfo.TYPE_SYSTEM -> "system"
        AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY -> "accessibility-overlay"
        else -> "type$type"
    }

    private fun esc(text: CharSequence?): String = buildString {
        for (c in text ?: "") when (c) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            '\n' -> append("&#10;")
            else -> if (c < ' ') append("&#").append(c.code).append(';') else append(c)
        }
    }

    private companion object {
        const val SETTLE_MS = 800L
        const val DEMO = "a11y_demo.md"
        const val LONG = "a11y_long_document_name_to_see_how_the_top_bar_and_the_home_row_shorten_it.md"
        const val BAD = "a11y_bad.md"
        val DEMO_TEXT = """
            |---
            |title: Field notes
            |---
            |# Field notes
            |
            |See the [map](https://example.com/map) and **bold** text near the river.
            |
            |The valley has quiet trails and a small bridge.
            |
            |An old [mirror](https://example.com@files.example.net/archive/2026/field-notes/a${"\u200B"}b/maps/rivers/valleys/bridges/trails/index.html) link.
            |
            |- First item
            |- Second item
            |
            || Name | Count |
            ||---|---|
            || Apples | 3 | extra |
            || Pears | 5 |
            |
            |```kotlin
            |val trees = 12
            |```
            |
            |[ref]: https://example.com/ref
            |""".trimMargin()
        val STANDARD = mapOf(
            AccessibilityNodeInfo.ACTION_FOCUS to "focus",
            AccessibilityNodeInfo.ACTION_CLEAR_FOCUS to "clear-focus",
            AccessibilityNodeInfo.ACTION_SELECT to "select",
            AccessibilityNodeInfo.ACTION_CLEAR_SELECTION to "clear-selection",
            AccessibilityNodeInfo.ACTION_CLICK to "click",
            AccessibilityNodeInfo.ACTION_LONG_CLICK to "long-click",
            AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS to "a11y-focus",
            AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS to "clear-a11y-focus",
            AccessibilityNodeInfo.ACTION_NEXT_AT_MOVEMENT_GRANULARITY to "next-granularity",
            AccessibilityNodeInfo.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY to "previous-granularity",
            AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT to "next-html",
            AccessibilityNodeInfo.ACTION_PREVIOUS_HTML_ELEMENT to "previous-html",
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD to "scroll-forward",
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD to "scroll-backward",
            AccessibilityNodeInfo.ACTION_COPY to "copy",
            AccessibilityNodeInfo.ACTION_PASTE to "paste",
            AccessibilityNodeInfo.ACTION_CUT to "cut",
            AccessibilityNodeInfo.ACTION_SET_SELECTION to "set-selection",
            AccessibilityNodeInfo.ACTION_EXPAND to "expand",
            AccessibilityNodeInfo.ACTION_COLLAPSE to "collapse",
            AccessibilityNodeInfo.ACTION_DISMISS to "dismiss",
            AccessibilityNodeInfo.ACTION_SET_TEXT to "set-text",
        )
    }
}
