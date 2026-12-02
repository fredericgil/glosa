// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.LocaleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.DocumentStore
import io.github.fredericgil.glosa.anchoring.ReadingPosition
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG
import java.io.File
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md §2.4 and §3.1, "Reading position": each way of leaving a document saves the block at the
 * top (FR-78); reopening it from the list, through "Open with" under another name, and coming back from
 * Settings with a new text size and theme shows that block at the top (FR-79); a new file, an entry
 * written by v0.2.0 and a position with another block count open at the top (FR-80); a recreated screen
 * and a language change keep the block at the top (FR-81).
 *
 * Every document is new (a number in its first paragraph), so a position saved by another test or an
 * earlier run never applies, and each version this test opens is removed after it.
 */
@RunWith(AndroidJUnit4::class)
class ReadingPositionTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }
    private val app by lazy { InstrumentationRegistry.getInstrumentation().targetContext }
    private val documents by lazy { File(app.filesDir, "documents") }

    /** The versions this test opened, removed after it. */
    private val opened = mutableSetOf<String>()

    private lateinit var theme: ThemeChoice
    private var textScale = Settings.DEFAULT_TEXT_SCALE

    /** The app's language before a test changed it, or null if it did not. */
    private var language: String? = null

    @Before
    fun keepSettings() {
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        theme = model.theme
        textScale = model.textScale
    }

    @After
    fun putBack() {
        language?.let { tags ->
            val before = rule.activity
            setLanguage(tags)
            rule.waitUntil(TIMEOUT) { currentActivity()?.let { it !== before } == true }
            rule.waitForIdle()
        }
        rule.runOnUiThread {
            model.back()
            model.changeTheme(theme)
            model.changeTextScale(textScale)
        }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { opened.forEach { model.removeRecent(Recent(it, "", 0, 0)) } }
        waitFor { recents().none { it.sha256 in opened } }
    }

    /** [BLOCKS] paragraphs, one item each, the one at index N starting with `Paragraph N `; a new version every call. */
    private fun document(): String = (0 until BLOCKS).joinToString("\n\n", postfix = "\n") { n ->
        val first = if (n == 0) " ${System.nanoTime()}" else ""
        "Paragraph $n$first " + List(30) { "words" }.joinToString(" ") + "."
    }

    /** Opens [content] as the file [name], as the picker does, and returns the version's SHA-256. */
    private fun open(name: String, content: String = document()): String {
        val file = File(app.cacheDir, name).apply { writeText(content) }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        return shown(name)
    }

    /** "Open with": ACTION_VIEW with the file's content address, to Glosa's screen. */
    private fun openWith(name: String, content: String): String {
        val file = File(File(app.cacheDir, "exports").apply { mkdirs() }, name).apply { writeText(content) }
        val uri = FileProvider.getUriForFile(app, app.packageName + ".files", file)
        rule.runOnUiThread { rule.activity.startActivity(Intent(Intent.ACTION_VIEW, uri, rule.activity, MainActivity::class.java)) }
        return shown(name)
    }

    /** FR-06: opens the version [sha] from the list on the home screen. */
    private fun openFromList(sha: String) {
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Home)?.recents?.any { it.sha256 == sha } == true }
        val recent = (model.screen as Screen.Home).recents.first { it.sha256 == sha }
        rule.runOnUiThread { model.openRecent(recent) }
        shown(recent.name)
    }

    private fun shown(name: String): String {
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.name == name }
        rule.waitForIdle()
        return (model.screen as Screen.Document).text.sha256.also { opened += it }
    }

    private fun list(): SemanticsNodeInteraction = rule.onNode(hasScrollToIndexAction() and hasAnyAncestor(hasTestTag(DOCUMENT_TAG)))

    /** Puts item [block] at the top, then scrolls [past] pixels further. */
    private fun scrollTo(block: Int, past: Float = 0f) {
        list().performScrollToIndex(block)
        rule.waitForIdle()
        if (past != 0f) {
            list().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, past) }
            rule.waitForIdle()
        }
    }

    private fun paragraphs(): List<SemanticsNode> =
        rule.onAllNodes(documentText("Paragraph ")).fetchSemanticsNodes().filter { it.layoutInfo.isPlaced }

    private fun number(node: SemanticsNode): Int {
        val text = node.config[SemanticsProperties.Text].joinToString("") { it.text }
        return assertNotNull(Regex("^Paragraph (\\d+)").find(text)).groupValues[1].toInt()
    }

    /** The item at the top of the document area: the highest paragraph still showing below the list's top edge. */
    private fun topBlock(): Int {
        val top = list().fetchSemanticsNode().boundsInRoot.top
        return number(paragraphs().filter { it.boundsInRoot.bottom > top }.minBy { it.boundsInRoot.top })
    }

    private fun node(block: Int): SemanticsNode = paragraphs().first { number(it) == block }

    /** Where paragraph [block] starts, in pixels from the top of the window, unclipped. */
    private fun topOf(block: Int): Float = node(block).positionInRoot.y

    private fun recents(): List<Recent> = DocumentStore(documents).recents()

    /** The reading position stored in the recents entry of [sha]; read only, the index is written atomically. */
    private fun saved(sha: String): ReadingPosition? = recents().firstOrNull { it.sha256 == sha }?.position

    /** Waits until the entry of [sha] names [block] as the item at the top, without the compose clock (the screen may be stopped). */
    private fun assertSaved(sha: String, block: Int) {
        waitFor { saved(sha)?.topBlock == block }
        val position = assertNotNull(saved(sha))
        assertEquals(block, position.topBlock)
        assertEquals(BLOCKS, position.blockCount)
    }

    private fun waitFor(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "timed out" }
            Thread.sleep(50)
        }
    }

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    /**
     * Rewrites the recents entry of [sha] on the home screen, once its list is read, so Glosa is not using
     * the index; atomically, as Glosa writes it.
     */
    private fun editEntry(sha: String, change: JSONObject.() -> Unit) {
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Home)?.recents?.any { it.sha256 == sha } == true }
        val file = File(documents, "recents.json")
        val entries = JSONArray(file.readText())
        for (i in 0 until entries.length()) entries.getJSONObject(i).takeIf { it.getString("sha256") == sha }?.change()
        val tmp = File(documents, "recents.json.test").apply { writeText(entries.toString()) }
        assertTrue(tmp.renameTo(file), "the index was not replaced")
    }

    private fun currentActivity(): MainActivity? = try {
        rule.activity
    } catch (_: Throwable) {
        null
    }

    private fun setLanguage(tags: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            app.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tags)
        }
    }

    private fun languageTags(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            app.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags()
        } else {
            ""
        }

    /** FR-78, Back. */
    @Test
    fun backSavesTheBlockAtTheTop() {
        val sha = open("reading_back.md")
        scrollTo(120)
        assertEquals(120, topBlock())
        assertNull(saved(sha), "a position was stored before leaving")
        pressBack()
        assertTrue(model.screen is Screen.Home)
        assertSaved(sha, 120)
    }

    /** FR-78, another document opened; FR-80, a new file opens at the top. */
    @Test
    fun openingAnotherDocumentSavesTheBlockAtTheTop() {
        val first = open("reading_first.md")
        scrollTo(150)
        assertNull(saved(first), "a position was stored before leaving")
        val second = open("reading_second.md")
        assertSaved(first, 150)
        assertEquals(0, topBlock(), "the other document did not open at its top")
        assertNull(saved(second))
    }

    /** FR-78, Settings and About opened over the document; FR-79, the block is still at the top on the way back. */
    @Test
    fun openingSettingsOrAboutSavesTheBlockAtTheTop() {
        val sha = open("reading_pages.md")
        for ((page, block) in listOf(Page.Settings to 60, Page.About to 140)) {
            scrollTo(block)
            rule.runOnUiThread { model.openPage(page) }
            rule.waitForIdle()
            assertSaved(sha, block)
            rule.runOnUiThread { model.closePage() }
            rule.waitForIdle()
            assertEquals(block, topBlock())
        }
    }

    /** FR-78, another app or the screen locked: the activity stops. */
    @Test
    fun anotherAppOrTheScreenLockedSavesTheBlockAtTheTop() {
        val sha = open("reading_stop.md")
        scrollTo(90)
        assertNull(saved(sha), "a position was stored before leaving")
        val scenario = rule.activityRule.scenario
        scenario.moveToState(Lifecycle.State.CREATED)
        assertSaved(sha, 90)
        scenario.moveToState(Lifecycle.State.RESUMED)
        rule.waitForIdle()
        assertEquals(90, topBlock())
    }

    /** FR-79: reopened from the list, the saved block is at the top, scrolled past the top as before. */
    @Test
    fun reopenedFromTheListTheSavedBlockIsAtTheTop() {
        val sha = open("reading_list.md")
        scrollTo(120, past = 40f)
        assertEquals(120, topBlock())
        val top = topOf(120)
        pressBack()
        assertSaved(sha, 120)
        openFromList(sha)
        assertEquals(120, topBlock())
        assertTrue(abs(top - topOf(120)) <= 1f, "paragraph 120 starts at ${topOf(120)}, not $top")
    }

    /**
     * FR-79: the same bytes opened with "Open with" under another name show the saved block, also while
     * that version is shown (a new open starts from the position saved when the shown one was left).
     */
    @Test
    fun theSameBytesUnderAnotherNameShowTheSavedBlock() {
        val content = document()
        val sha = open("reading_name_a.md", content)
        scrollTo(170)
        pressBack()
        assertSaved(sha, 170)
        assertEquals(sha, openWith("reading_name_b.md", content))
        assertEquals(170, topBlock())

        scrollTo(30)
        openWith("reading_name_c.md", content)
        assertEquals(30, topBlock())
        assertSaved(sha, 30)
    }

    /**
     * FR-79: back from Settings with a smaller text size and another theme, the saved block is at the top
     * again. It was scrolled most of its height past the top, more than its height at the new size, so
     * the restore rule puts it at the top with no offset.
     */
    @Test
    fun backFromSettingsWithANewTextSizeAndThemeTheSavedBlockIsAtTheTop() {
        rule.runOnUiThread {
            model.changeTextScale(Settings.TEXT_SCALES.last())
            model.changeTheme(if (theme == ThemeChoice.DARK) ThemeChoice.LIGHT else ThemeChoice.DARK)
        }
        val sha = open("reading_settings.md")
        scrollTo(100)
        val height = node(100).boundsInRoot.height
        scrollTo(100, past = height * 0.8f)
        assertEquals(100, topBlock())

        rule.runOnUiThread { model.openPage(Page.Settings) }
        rule.waitForIdle()
        assertSaved(sha, 100)
        rule.runOnUiThread {
            model.changeTextScale(Settings.TEXT_SCALES.first())
            model.changeTheme(if (model.theme == ThemeChoice.DARK) ThemeChoice.LIGHT else ThemeChoice.DARK)
        }
        rule.waitForIdle()
        rule.runOnUiThread { model.closePage() }
        rule.waitForIdle()
        assertEquals(100, topBlock())
    }

    /** FR-80: a version opened for the first time starts at the top. */
    @Test
    fun aNewFileOpensAtTheTop() {
        val sha = open("reading_new.md")
        assertEquals(0, topBlock())
        assertNull(saved(sha))
    }

    /** FR-80: an entry in v0.2.0's form, without the three numbers, opens at the top and stays in the list. */
    @Test
    fun anEntryWrittenByV020OpensAtTheTop() {
        val sha = open("reading_v020.md")
        scrollTo(80)
        pressBack()
        assertSaved(sha, 80)
        editEntry(sha) {
            remove("top_block")
            remove("top_offset")
            remove("block_count")
        }
        assertNull(saved(sha))
        assertTrue(recents().any { it.sha256 == sha }, "the entry is gone")
        openFromList(sha)
        assertEquals(0, topBlock())
    }

    /** FR-80: a position saved for another number of items opens at the top, and the entry stays. */
    @Test
    fun aPositionWithAnotherBlockCountOpensAtTheTop() {
        val sha = open("reading_count.md")
        scrollTo(80)
        pressBack()
        assertSaved(sha, 80)
        editEntry(sha) { put("block_count", BLOCKS + 50) }
        assertEquals(BLOCKS + 50, saved(sha)?.blockCount)
        openFromList(sha)
        assertEquals(0, topBlock())
        assertTrue(recents().any { it.sha256 == sha }, "the entry is gone")
    }

    /** FR-81: a recreated screen (as after a rotation) keeps the block at the top, scrolled as before. */
    @Test
    fun aRecreatedScreenKeepsTheBlockAtTheTop() {
        open("reading_recreate.md")
        scrollTo(110, past = 30f)
        val top = topOf(110)
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        assertTrue(model.screen is Screen.Document)
        assertEquals(110, topBlock())
        assertTrue(abs(top - topOf(110)) <= 1f, "paragraph 110 starts at ${topOf(110)}, not $top")
    }

    /** FR-81: a change of the app's language (Android 13 and later) keeps the block at the top. */
    @Test
    fun aLanguageChangeKeepsTheBlockAtTheTop() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        open("reading_language.md")
        scrollTo(130)
        val before = rule.activity
        val current = before.resources.configuration.locales[0].language
        val target = if (current == "es") "en" else "es"
        language = languageTags()
        setLanguage(target)
        rule.waitUntil(TIMEOUT) {
            currentActivity()?.takeIf { it !== before }?.resources?.configuration?.locales?.get(0)?.language == target
        }
        rule.waitForIdle()
        assertTrue(model.screen is Screen.Document)
        assertEquals(130, topBlock())
    }

    private companion object {
        const val TIMEOUT = 10_000L

        /** Items in the list of [document]. */
        const val BLOCKS = 201
    }
}
