// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.DocumentStore
import io.github.fredericgil.glosa.anchoring.DocumentText
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.testing.ScriptedProvider
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md FR-71 to FR-76 and FR-105 (US-21; security finding F8 of the v0.2 audit): the loading
 * screen with LD1 and Cancel, LD2 after 10 s, message M14 after 30 s without data, Cancel and Back,
 * and an open that is cancelled, stopped or replaced leaving nothing stored and holding nothing up.
 * The files come from [ScriptedProvider] (declared in the instrumented tests' manifest), opened as
 * "Open with" does: ACTION_VIEW with the file's address, to Glosa's screen. Every file is opened
 * there in mode `r` only, or the provider refuses it (NFR-03).
 */
@RunWith(AndroidJUnit4::class)
class OpeningTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }
    private val documents by lazy { File(rule.activity.filesDir, "documents") }

    private fun text(id: Int): String = rule.activity.getString(id)

    private val ld1 by lazy { text(R.string.loading) }
    private val ld2 by lazy { text(R.string.loading_ld2) }
    private val m14 by lazy { text(R.string.msg_m14) }
    private val cancel by lazy { hasText(text(R.string.action_cancel)) and hasClickAction() }
    private val back by lazy { hasText(text(R.string.action_back)) and hasClickAction() }
    private val politeLiveRegion = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    /** The names of the files this test opened, so that the ones stored are removed after it. */
    private val opened = mutableListOf<String>()

    /** "Open with": ACTION_VIEW with the file's address, to Glosa's screen, as the system's chooser sends it. */
    private fun openWith(uri: Uri) {
        opened += uri.lastPathSegment!!
        rule.runOnUiThread { rule.activity.startActivity(Intent(Intent.ACTION_VIEW, uri, rule.activity, MainActivity::class.java)) }
    }

    private fun scripted(firstDelayMs: Long, parts: Int, pauseMs: Long, name: String) =
        ScriptedProvider.uri(firstDelayMs, parts, pauseMs, PREFIX + name)

    private fun shows(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun shows(text: String) = shows(hasText(text))

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    private fun sha(name: String) = DocumentText.sha256Hex(ScriptedProvider.content(name))

    /** Read only; the recents index is written atomically, so this never sees half a file. */
    private fun recents(): List<Recent> = DocumentStore(documents).recents()

    /** Every file Glosa keeps (copies, comment files, the recents index) with a hash of its bytes. */
    private fun stored(): Map<String, String> = documents.listFiles().orEmpty()
        .filter { it.isFile && !it.name.endsWith(".tmp") }
        .associate { it.name to DocumentText.sha256Hex(it.readBytes()) }

    private fun isStored(name: String): Boolean {
        val sha = sha(name)
        return File(documents, "$sha.md").exists() || File(documents, "$sha.review.json").exists() ||
            recents().any { it.sha256 == sha || it.name == name }
    }

    private fun assertNothingOf(name: String) = assertFalse(isStored(name), "something of $name was stored")

    @Before
    fun settle() {
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        // Writes left over from an earlier test land before the "nothing stored" snapshots.
        var last = stored()
        rule.waitUntil(TIMEOUT) {
            Thread.sleep(300)
            val now = stored()
            (now == last).also { last = now }
        }
    }

    @After
    fun removeDocuments() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        val kept = opened.filter(::isStored)
        rule.runOnUiThread { kept.forEach { model.removeRecent(Recent(sha(it), it, 0, 0)) } }
        rule.waitUntil(TIMEOUT) { kept.none(::isStored) }
    }

    /** FR-71, FR-72, FR-74: LD1 and Cancel at once, LD2 after 10 s, M14 with Back after 30 s, and nothing stored. */
    @Test
    fun aFileThatNeverArrivesShowsLd1ThenLd2ThenM14() {
        val before = stored()
        val started = SystemClock.elapsedRealtime()
        openWith(scripted(NEVER_MS, 1, 0, "never.md"))

        rule.waitUntil(TIMEOUT) { shows(ld1) && shows(cancel) }
        assertFalse(shows(ld2), "LD2 before 10 s")
        // Until v0.3 LD1 was the indicator's TalkBack label; now the indicator has none, and LD1 is text.
        assertTrue(rule.onAllNodes(hasContentDescription(ld1)).fetchSemanticsNodes().isEmpty(), "the progress indicator has a label")
        assertTrue(shows(hasText(ld1) and politeLiveRegion), "LD1 is not a polite live region")

        rule.waitUntil(OpenWatchdog.SLOW_MS + 3_000) { shows(ld2) }
        val slowAfter = SystemClock.elapsedRealtime() - started
        assertTrue(slowAfter >= OpenWatchdog.SLOW_MS, "LD2 after $slowAfter ms")
        assertFalse(shows(ld1), "LD1 still shown with LD2")
        assertTrue(shows(hasText(ld2) and politeLiveRegion), "LD2 is not a polite live region")
        assertTrue(shows(cancel), "no Cancel with LD2")

        rule.waitUntil(OpenWatchdog.STALL_MS - OpenWatchdog.SLOW_MS + 3_000) { shows(m14) }
        val stoppedAfter = SystemClock.elapsedRealtime() - started
        assertTrue(stoppedAfter >= OpenWatchdog.STALL_MS, "M14 after $stoppedAfter ms")
        assertTrue(shows(back), "M14 without Back")
        assertFalse(shows(cancel), "Cancel still shown with M14")
        assertEquals(before, stored(), "the stopped open stored something")

        rule.onNode(back).performClick()
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        assertEquals(before, stored(), "Back from M14 stored something")
    }

    /** FR-73: Cancel shows Home and stores nothing. NFR-27: its touch target is at least 48 × 48 dp. */
    @Test
    fun cancelShowsHomeAndStoresNothing() {
        val before = stored()
        openWith(scripted(NEVER_MS, 1, 0, "cancel.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }
        val target = rule.onNode(cancel).fetchSemanticsNode().touchBoundsInRoot
        val min = with(rule.density) { 48.dp.toPx() } - 1f
        assertTrue(target.width >= min && target.height >= min, "Cancel's target is ${target.width}×${target.height} px")

        rule.onNode(cancel).performClick()
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        Thread.sleep(1_000)
        assertTrue(model.screen is Screen.Home, "after Cancel: ${model.screen}")
        assertEquals(before, stored(), "Cancel stored something")
    }

    /** FR-73: the system Back on the loading screen shows Home and stores nothing. */
    @Test
    fun backShowsHomeAndStoresNothing() {
        val before = stored()
        openWith(scripted(NEVER_MS, 1, 0, "back.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }

        pressBack()
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        Thread.sleep(1_000)
        assertTrue(model.screen is Screen.Home, "after Back: ${model.screen}")
        assertFalse(rule.activity.isFinishing, "Back closed the app instead of cancelling the open")
        assertEquals(before, stored(), "Back stored something")
    }

    /** FR-74: a file in four parts 20 s apart keeps arriving, so Glosa waits and opens it; meanwhile LD2 shows (FR-72). */
    @Test
    fun aFileInFourPartsTwentySecondsApartOpens() {
        val name = PREFIX + "slow.md"
        val started = SystemClock.elapsedRealtime()
        openWith(scripted(0, 4, 20_000, "slow.md"))
        var slow = false
        var stopped = false
        rule.waitUntil(80_000) {
            val s = model.screen
            if (s is Screen.Loading && s.slow) slow = true
            if (s is Screen.Error) stopped = true
            stopped || s is Screen.Document
        }
        assertFalse(stopped, "the open stopped: ${model.screen}")
        val after = SystemClock.elapsedRealtime() - started
        assertTrue(after >= 60_000, "the document showed after $after ms, before its last part")
        assertTrue(slow, "no LD2 while the parts arrived")
        assertEquals(name, (model.screen as Screen.Document).name)
        rule.waitUntil(TIMEOUT) { shows(documentText(ScriptedProvider.LAST_LINE)) }
    }

    /** FR-75: a file that arrives after Cancel leaves Home as it was and stores nothing. */
    @Test
    fun aFileThatArrivesAfterCancelIsDiscarded() {
        val before = stored()
        val name = PREFIX + "late.md"
        val started = SystemClock.elapsedRealtime()
        openWith(scripted(3_000, 1, 0, "late.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }
        rule.onNode(cancel).performClick()
        val cancelledAfter = SystemClock.elapsedRealtime() - started
        assertTrue(cancelledAfter < 3_000, "Cancel came $cancelledAfter ms after the open, not before the file")
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }

        Thread.sleep(6_000 - cancelledAfter)
        assertTrue(model.screen is Screen.Home, "after the late file: ${model.screen}")
        assertFalse(shows(documentText(ScriptedProvider.LAST_LINE)), "the late file is shown")
        assertEquals(before, stored(), "the late file was stored")
        assertNothingOf(name)
    }

    /** FR-75: a file that arrives after the stop (FR-74) leaves M14 as it was and stores nothing. */
    @Test
    fun aFileThatArrivesAfterTheStopIsDiscarded() {
        val before = stored()
        val name = PREFIX + "after_stop.md"
        openWith(scripted(35_000, 1, 0, "after_stop.md"))
        rule.waitUntil(OpenWatchdog.STALL_MS + 5_000) { shows(m14) }

        Thread.sleep(10_000)
        assertTrue(shows(m14), "after the late file: ${model.screen}")
        assertEquals(before, stored(), "the late file was stored")
        assertNothingOf(name)
    }

    /**
     * FR-76: with a read held by the provider that never delivers, after Cancel the list shows, a
     * comment on another document is saved and another file opens. FR-71: opening from the list shows
     * the loading screen too.
     */
    @Test
    fun afterCancelTheListSavingAndOpeningWork() {
        val other = PREFIX + "other.md"
        val next = PREFIX + "next.md"
        openWith(scripted(0, 1, 0, "other.md"))
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == other }
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }

        openWith(scripted(NEVER_MS, 1, 0, "held.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }
        rule.onNode(cancel).performClick()

        // The list shows, and its row opens the other document.
        val row = hasText(other, substring = true) and hasClickAction()
        rule.waitUntil(TIMEOUT) { shows(row) }
        rule.onNode(row).performClick()
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == other }

        // A comment on it is saved.
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val start = source.indexOf("arrives")
            model.addComment(Anchor.fromSourceRange(source, start, start + 7)!!, "FR-76 comment")
        }
        val review = File(documents, "${sha(other)}.review.json")
        rule.waitUntil(TIMEOUT) { review.exists() && review.readText().contains("FR-76 comment") }

        // Another file opens.
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        openWith(scripted(0, 1, 0, "next.md"))
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == next }

        // FR-71: a stored copy is drawn behind the loading screen.
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { recents().any { it.name == other } }
        val recent = recents().first { it.name == other }
        var loading = false
        rule.runOnUiThread {
            model.openRecent(recent)
            loading = model.screen is Screen.Loading
        }
        assertTrue(loading, "opening from the list did not show the loading screen")
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == other }
        assertEquals(1, (model.screen as Screen.Document).comments.size)
    }

    /** FR-105: a second "Open with" while the provider that never delivers holds the first shows the second document; nothing of the first is stored. */
    @Test
    fun aSecondOpenReplacesOneThatIsLoading() {
        val first = PREFIX + "first.md"
        val second = PREFIX + "second.md"
        openWith(scripted(NEVER_MS, 1, 0, "first.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }

        openWith(scripted(0, 1, 0, "second.md"))
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == second }
        rule.waitUntil(TIMEOUT) { shows(documentText(ScriptedProvider.LAST_LINE)) }
        Thread.sleep(1_000)
        assertEquals(second, (model.screen as? Screen.Document)?.name, "the second document did not stay")
        assertNothingOf(first)
    }

    /** FR-105 with FR-75: the replaced open's file, arriving later, is discarded too. */
    @Test
    fun aReplacedOpenThatArrivesLaterIsDiscarded() {
        val first = PREFIX + "replaced_late.md"
        val second = PREFIX + "replacing.md"
        val started = SystemClock.elapsedRealtime()
        openWith(scripted(3_000, 1, 0, "replaced_late.md"))
        rule.waitUntil(TIMEOUT) { shows(cancel) }

        openWith(scripted(0, 1, 0, "replacing.md"))
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == second }
        val replacedAfter = SystemClock.elapsedRealtime() - started
        assertTrue(replacedAfter < 3_000, "the second open came $replacedAfter ms after the first, not before its file")

        Thread.sleep(6_000 - replacedAfter)
        assertEquals(second, (model.screen as? Screen.Document)?.name, "the late file replaced the second document")
        assertNothingOf(first)
    }

    /**
     * Security review of v0.3, finding 2: 70 opens, each replaced by the next while its provider blocks
     * in `query` or in its open call ignoring the signal, leave the next open working within 5 s. On
     * Dispatchers.IO, 64 such reads used up its threads and later opens never read.
     */
    @Test
    fun readsLeftBehindDoNotStopLaterOpens() {
        val before = ScriptedProvider.hanging.get()
        for (i in 0 until LEFT_BEHIND) {
            val hang = if (i % 2 == 0) ScriptedProvider.Hang.QUERY else ScriptedProvider.Hang.OPEN
            openWith(ScriptedProvider.uri(HANG_MS, 1, 0, PREFIX + "held_$i.md", hang))
            rule.waitUntil(TIMEOUT) { ScriptedProvider.hanging.get() >= before + i + 1 }
        }
        val after = PREFIX + "after_held.md"
        openWith(scripted(0, 1, 0, "after_held.md"))
        rule.waitUntil(5_000) { (model.screen as? Screen.Document)?.name == after }
        rule.waitUntil(TIMEOUT) { shows(documentText(ScriptedProvider.LAST_LINE)) }
    }

    /**
     * Security review of v0.3, finding 3: while the provider chosen for the annotated copy blocks in
     * its open call, a new comment is still saved within 2 s and a recent document still opens.
     */
    @Test
    fun aCopySaveThatHangsHoldsBackNoCommentSave() {
        val name = PREFIX + "copy_hang.md"
        openWith(scripted(0, 1, 0, "copy_hang.md"))
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == name }
        val before = ScriptedProvider.hanging.get()
        val sink = ScriptedProvider.uri(HANG_MS, 1, 0, PREFIX + "sink.md", ScriptedProvider.Hang.WRITE)
        rule.runOnUiThread { model.viewModelScope.launch { model.saveAnnotatedCopy(sink) } }
        rule.waitUntil(TIMEOUT) { ScriptedProvider.hanging.get() > before }

        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val start = source.indexOf("arrives")
            model.addComment(Anchor.fromSourceRange(source, start, start + 7)!!, "finding 3 comment")
        }
        val review = File(documents, "${sha(name)}.review.json")
        rule.waitUntil(2_000) { review.exists() && review.readText().contains("finding 3 comment") }

        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home && recents().any { it.name == name } }
        rule.runOnUiThread { model.openRecent(recents().first { it.name == name }) }
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == name }
    }

    private companion object {
        /** Opens left behind in [readsLeftBehindDoNotStopLaterOpens]: more than Dispatchers.IO's 64 threads. */
        const val LEFT_BEHIND = 70

        /** How long a provider call blocks in the tests of findings 2 and 3; the threads end on their own afterwards. */
        const val HANG_MS = 60_000L

        /** Every file name this test opens starts with this, so it never meets another test's documents. */
        const val PREFIX = "opening_"

        /** Ten minutes: a file that never arrives in a test's time. */
        const val NEVER_MS = 600_000L

        const val TIMEOUT = 10_000L
    }
}
