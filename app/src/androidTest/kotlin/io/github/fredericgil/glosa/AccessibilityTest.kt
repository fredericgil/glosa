// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.net.Uri
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.testing.ScriptedProvider
import java.io.File
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md NFR-09, NFR-27: every control (button, icon, menu item, list row) in every view has a
 * TalkBack label and a touch target of at least 48 × 48 dp, the selection bar's Comment included.
 * Document text and the links inside it are exempt (WCAG 2.5.8 inline exception), and so are text
 * fields.
 */
@RunWith(AndroidJUnit4::class)
class AccessibilityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val problems = mutableListOf<String>()

    private fun label(node: SemanticsNode): String? {
        val description = node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
        val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
        return listOfNotNull(description, text).joinToString(" ").takeIf { it.isNotBlank() }
    }

    private fun checkControls(view: String) {
        rule.waitForIdle()
        val min = with(rule.density) { 48.dp.toPx() } - 1f
        val nodes = rule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue(nodes.isNotEmpty(), "$view: no controls found")
        for (node in nodes) {
            if (node.config.contains(SemanticsProperties.EditableText)) continue
            val name = label(node)
            if (name == null) problems += "$view: control without a label at ${node.boundsInRoot}"
            // Material controls draw at 40 dp and extend their touch area to 48 dp around it.
            val touch = node.touchBoundsInRoot
            if (touch.width < min || touch.height < min) {
                problems += "$view: '$name' touch area is ${touch.width}×${touch.height} px (< 48 dp)"
            }
        }
    }

    private fun waitUntil(condition: () -> Boolean) = rule.waitUntil(10_000) { condition() }

    /** Back goes to the focused window, so it closes a sheet, a dialog or a menu first. */
    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    @Test
    fun everyControlHasALabelAndA48dpTarget() {
        val model = ViewModelProvider(rule.activity)[AppViewModel::class.java]
        val app = rule.activity.application
        val file = File(app.cacheDir, "nfr09.md").apply {
            writeText("---\ntitle: x\n---\n# Title\n\nSee the [map](https://example.com/map) and **bold** text.\n")
        }

        // Document, with a comment so that every top bar action is enabled.
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        waitUntil { model.screen is Screen.Document }
        rule.runOnUiThread {
            val text = (model.screen as Screen.Document).text.text
            // On the link, so that dialog D4 shows all three actions (FR-43).
            val start = text.indexOf("map")
            model.addComment(Anchor.fromSourceRange(text, start, start + 3)!!, "A comment")
        }
        waitUntil { (model.screen as? Screen.Document)?.comments?.size == 1 }
        checkControls("Document")

        rule.onAllNodes(hasContentDescription("comment", substring = true, ignoreCase = true) and hasClickAction()).onFirst().performClick()
        checkControls("Comment list")
        pressBack()

        rule.onAllNodes(hasContentDescription(rule.activity.getString(R.string.action_export)) and hasClickAction()).onFirst().performClick()
        checkControls("Export dialog")
        pressBack()

        rule.onAllNodes(hasContentDescription(rule.activity.getString(R.string.action_more)) and hasClickAction()).onFirst().performClick()
        checkControls("Document menu")
        pressBack()

        // The selection bar (FR-84, FR-90). The first Back clears the selection (FR-88).
        rule.touchWord("bold", long = true)
        checkControls("Selection bar")
        pressBack()

        rule.touchWord("map")
        checkControls("Link dialog")
        pressBack()

        // Pages on top of the document.
        for (page in listOf(Page.Settings, Page.About, Page.ThirdParty)) {
            rule.runOnUiThread { model.openPage(page) }
            checkControls(page.toString())
            rule.runOnUiThread { model.closePage() }
        }
        rule.runOnUiThread { model.openPage(Page.Licence("GPL", null, "licences/GPL-3.0.txt")) }
        checkControls("Licence text")
        rule.runOnUiThread { model.closePage() }

        // Home with recent documents, then empty.
        rule.runOnUiThread { model.back() }
        waitUntil { (model.screen as? Screen.Home)?.recents?.isNotEmpty() == true }
        checkControls("Home")
        rule.runOnUiThread { (model.screen as Screen.Home).recents.forEach(model::removeRecent) }
        waitUntil { (model.screen as? Screen.Home)?.recents?.isEmpty() == true }
        checkControls("Home, empty")

        // The loading screen (FR-71), held by a file that never arrives; then Cancel (FR-73).
        val never = ScriptedProvider.uri(600_000, 1, 0, "nfr09_loading.md")
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, never)) }
        waitUntil { model.screen is Screen.Loading }
        checkControls("Loading screen")
        rule.runOnUiThread { model.cancelOpen() }
        waitUntil { model.screen is Screen.Home }

        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }
}
