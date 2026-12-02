// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.ClipboardManager
import android.net.Uri
import android.view.KeyEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG
import java.io.File
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md §2.5 and §2.6 on the reading surface of v0.3: a long press selects a word and shows the
 * selection bar with its line (FR-84); one drag runs across blocks (FR-82, E8); the 4,096-character
 * limit disables the bar's Comment, shows M2 and takes Comment out of the menu (FR-12, FR-85); the menu
 * has no Select all (FR-86); a tap and Back only clear the selection (FR-87, FR-88); Comment in the
 * menu and in the bar opens the editor with the selection's source text and clears the selection
 * (FR-103, FR-90, FR-104); the selection stays while scrolled away (FR-102); Copy leaves out bullets,
 * numbers, checkboxes and the "Front matter" label (FR-83).
 */
@RunWith(AndroidJUnit4::class)
class SelectionSurfaceTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    private fun text(id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private val comment by lazy { text(R.string.action_comment) }

    /** `docs/fixtures/anchor_fixture.md`, with a last paragraph that makes each run a new document version. */
    private val fixture = listOf(
        "# Fixture",
        "",
        "Plain text with **bold words** and a [link](https://example.com) here.",
        "",
        "- *Data:* A3 — documents are UTF-8",
        "  and continue on a second line.",
        "",
        "> A quote that wraps",
        "> onto a second line.",
        "",
        "| Name | Size |",
        "|------|------|",
        "| alpha | 10 KB |",
        "",
        "```kotlin",
        "val answer = 42",
        "```",
        "",
        "Run ${System.nanoTime()}",
    ).joinToString("\n", postfix = "\n")

    private fun open(content: String) {
        val file = File(rule.activity.cacheDir, "selection_surface.md").apply { writeText(content) }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Document }
        rule.waitForIdle()
    }

    @Before
    fun connectToTheMenu() = SystemTextToolbar.connect()

    @After
    fun removeDocument() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name == "selection_surface.md" }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    /** Time between two gestures, so the second is not read as part of the first. */
    private fun pause() = rule.mainClock.advanceTimeBy(1_000)

    private fun barComment() = rule.onNode(hasText(comment) and hasClickAction())

    private fun barShown(): Boolean = rule.onAllNodes(hasText(comment) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()

    private fun assertNothingSelected() {
        assertFalse(barShown(), "the selection bar is gone")
        assertFalse(rule.hasSelectionHandles(), "the selection handles are gone")
    }

    /** E8 of §3.2: one drag from `here.` to `Data` (the word under the end is selected whole). */
    private fun dragE8() = rule.longPressAndDrag(rule.pointOf("here."), rule.pointOf("Data", 2))

    /** The editor shows the quote on one line: E8's `selected_text` with its line breaks as spaces. */
    private val e8Quote = "here.  - *Data"

    @Test
    fun aLongPressOnAWordOfLine3ShowsLine3() {
        open(fixture)
        rule.touchWord("bold", long = true)
        rule.onNodeWithText(text(R.string.anchor_line, 3)).assertExists()
        rule.onNodeWithContentDescription(text(R.string.selection_line, 3)).assertExists()
        barComment().assertIsEnabled()
        assertTrue(rule.hasSelectionHandles(), "a long press shows the handles")
    }

    @Test
    fun oneDragFromHereToDataGivesE8() {
        open(fixture)
        dragE8()
        rule.onNodeWithText(text(R.string.anchor_lines, 3, 5)).assertExists()
        rule.onNodeWithContentDescription(text(R.string.selection_lines, 3, 5)).assertExists()
    }

    @Test
    fun commentInTheBarOpensTheEditorAndClearsTheSelection() {
        open(fixture)
        dragE8()
        barComment().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(e8Quote).assertExists()
        assertNothingSelected()
        rule.onNodeWithText(text(R.string.action_cancel)).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(e8Quote).assertDoesNotExist()
        assertNothingSelected()
    }

    @Test
    fun commentInTheMenuOpensTheEditorAndTheMenuHasNoSelectAll() {
        open(fixture)
        dragE8()
        val copy = rule.activity.getString(android.R.string.copy)
        rule.waitUntil(TIMEOUT) { SystemTextToolbar.shows(copy) }
        assertTrue(SystemTextToolbar.shows(comment), "the menu holds Comment: ${SystemTextToolbar.labels()}")
        assertFalse(SystemTextToolbar.shows(rule.activity.getString(android.R.string.selectAll)), "no Select all: ${SystemTextToolbar.labels()}")
        assertTrue(SystemTextToolbar.tap(comment))
        rule.waitUntil(TIMEOUT) { rule.onAllNodes(hasText(e8Quote)).fetchSemanticsNodes().isNotEmpty() }
        assertNothingSelected()
        rule.onNodeWithText(text(R.string.action_cancel)).performClick()
        rule.waitForIdle()
        assertNothingSelected()
    }

    /** A paragraph that is one word of [length] characters, on line 3. */
    private fun longWord(length: Int) = "# Long word ${System.nanoTime()}\n\n" + "w".repeat(length) + "\n"

    @Test
    fun aWordOf4096CharactersCanBeCommented() {
        open(longWord(4_096))
        rule.touchWord("wwww", long = true)
        rule.onNodeWithText(text(R.string.anchor_line, 3)).assertExists()
        barComment().assertIsEnabled()
        rule.onNodeWithText(text(R.string.msg_m2)).assertDoesNotExist()
        rule.waitUntil(TIMEOUT) { SystemTextToolbar.shows(rule.activity.getString(android.R.string.copy)) }
        assertTrue(SystemTextToolbar.shows(comment), "the menu holds Comment: ${SystemTextToolbar.labels()}")
    }

    @Test
    fun aWordOf4097CharactersIsTooLongToComment() {
        open(longWord(4_097))
        rule.touchWord("wwww", long = true)
        rule.onNodeWithText(text(R.string.anchor_line, 3)).assertExists()
        barComment().assertIsNotEnabled()
        rule.onNodeWithText(text(R.string.msg_m2)).assertExists()
        rule.waitUntil(TIMEOUT) { SystemTextToolbar.shows(rule.activity.getString(android.R.string.copy)) }
        assertFalse(SystemTextToolbar.shows(comment), "no Comment in the menu: ${SystemTextToolbar.labels()}")
    }

    @Test
    fun aTapClearsTheSelection() {
        open(fixture)
        rule.touchWord("bold", long = true)
        assertTrue(barShown())
        pause()
        rule.touchWord("Plain")
        assertNothingSelected()
    }

    @Test
    fun backClearsTheSelectionFirstThenLeavesTheDocument() {
        open(fixture)
        rule.touchWord("bold", long = true)
        assertTrue(barShown())
        pressBack()
        assertNothingSelected()
        assertTrue(model.screen is Screen.Document, "the first Back keeps the document")
        pressBack()
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
    }

    /** Ordinary paragraphs, each one source line starting with `ParaN`, until about 40 KB. */
    private fun longDocument(): String {
        val s = StringBuilder("# Long document ${System.nanoTime()}\n\n")
        var p = 1
        while (s.length < 40 * 1_024) {
            s.append("Para").append(p)
            repeat(20) { s.append(" review comment text") }
            s.append(".\n\n")
            p++
        }
        return s.toString()
    }

    @Test
    fun theSelectionStaysWhileScrolledAwayAndTheFarHandleExtendsIt() {
        open(longDocument())
        // Para1 is on line 3, Para2 on line 5; the space keeps "Para1" from matching Para10.
        rule.longPressAndDrag(rule.pointOf("Para1 "), rule.pointOf("Para2 "))
        val lines = text(R.string.anchor_lines, 3, 5)
        rule.onNodeWithText(lines).assertExists()

        val list = rule.onNode(hasScrollToIndexAction() and hasAnyAncestor(hasTestTag(DOCUMENT_TAG)))
        val screens = 3 * list.fetchSemanticsNode().size.height.toFloat()
        list.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, screens) }
        rule.waitForIdle()
        rule.onNodeWithText(lines).assertExists()
        list.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -screens) }
        rule.waitForIdle()
        rule.onNodeWithText(lines).assertExists()

        // The end handle, past Para2's last line: the selection grows into a later paragraph.
        val para2 = rule.onAllNodes(documentText("Para2 ")).fetchSemanticsNodes().first()
        rule.onNode(selectionHandle("SelectionEnd"), useUnmergedTree = true).performTouchInput {
            down(center)
            val dy = para2.size.height + 40f
            repeat(20) { moveBy(Offset(0f, dy / 20), eventPeriodMillis) }
            up()
        }
        rule.waitForIdle()
        assertTrue(barShown(), "still selected")
        rule.onNodeWithText(lines).assertDoesNotExist()
    }

    @Test
    fun copyAcrossListsHoldsNoBulletNumberCheckboxOrLabel() {
        open(
            "---\ntitle: Copied text\n---\nIntro paragraph.\n\n- bullet item\n- [ ] task item\n\n1. numbered item\n\n" +
                "Closing paragraph ${System.nanoTime()}.\n",
        )
        rule.longPressAndDrag(rule.pointOf("title"), rule.pointOf("Closing", 3))
        val copy = rule.activity.getString(android.R.string.copy)
        rule.waitUntil(TIMEOUT) { SystemTextToolbar.shows(copy) }
        assertTrue(SystemTextToolbar.tap(copy))
        val clipboard = rule.activity.getSystemService(ClipboardManager::class.java)
        var copied = ""
        rule.waitUntil(TIMEOUT) {
            rule.runOnUiThread { copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty() }
            "Closing" in copied
        }
        for (part in listOf("title", "Intro paragraph.", "bullet item", "task item", "numbered item")) {
            assertTrue(part in copied, "Copy holds \"$part\": $copied")
        }
        for (glyph in listOf("•", "☐", "☑", "1.", text(R.string.front_matter))) {
            assertFalse(glyph in copied, "Copy holds no \"$glyph\": $copied")
        }
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
