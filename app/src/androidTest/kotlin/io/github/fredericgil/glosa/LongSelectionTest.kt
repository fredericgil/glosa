// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.os.Debug
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG
import java.io.File
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A measurement, not a check of the normal runs (security review of v0.3, finding 4; docs/spec.md
 * NFR-25, FR-89): a long press on a document's first line and, without lifting the finger, a drag
 * held in the band where dragging scrolls, until the selection reaches the last line or [CAP_MS]
 * pass. Every half second of the drag it logs (tag `LongSelection`) the selection's last line, the
 * Java heap in use, the process's memory and how long the last half second of the drag took in real
 * time. Runs only with `-e measure long_selection`.
 */
@RunWith(AndroidJUnit4::class)
class LongSelectionTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    @Before
    fun onlyWhenAsked() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("measure") == "long_selection")
    }

    @After
    fun removeDocuments() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name.startsWith("long_") }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    /** About 1 MiB in about 10,000 paragraphs of about 100 characters, one line each in the source. */
    @Test
    fun tenThousandParagraphs() {
        val s = StringBuilder("Long selection document A\n\n")
        var i = 0
        while (s.length < 1_040_000) {
            s.append("Paragraph ").append(i++).append(" lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor.\n\n")
        }
        measure("long_a.md", s.toString())
    }

    /** 100,000 texts, L1's limit: the title and 99,999 one-letter paragraphs. */
    @Test
    fun oneHundredThousandOneLetterParagraphs() {
        val s = StringBuilder("Long selection document B\n\n")
        repeat(99_999) { s.append("a\n\n") }
        measure("long_b.md", s.toString())
    }

    private fun measure(name: String, content: String) {
        val lastLine = content.trimEnd('\n').count { it == '\n' } + 1
        val title = content.substringBefore('\n')
        val file = File(File(rule.activity.cacheDir, "exports").apply { mkdirs() }, name).apply { writeText(content) }
        val uri = FileProvider.getUriForFile(rule.activity, rule.activity.packageName + ".files", file)
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, uri)) }
        rule.waitUntil(TIMEOUT) { rule.onAllNodes(documentText(title)).fetchSemanticsNodes().isNotEmpty() }
        file.delete()

        val container = rule.onAllNodes(hasTestTag(DOCUMENT_TAG)).onFirst()
        val area = container.fetchSemanticsNode().boundsInRoot
        val origin = area.topLeft
        val from = rule.pointOf(title.substringBefore(' ')) - origin
        val band = Offset(area.width / 2, area.height - with(rule.density) { 24.dp.toPx() })
        val runtime = Runtime.getRuntime()
        log(name, "bytes=${content.length} lastLine=$lastLine maxHeapMB=${runtime.maxMemory() shr 20}")

        // The long press, then the finger moves into the band and stays down.
        container.performTouchInput {
            down(from)
            var t = 0L
            while (t < viewConfiguration.longPressTimeoutMillis + 100) {
                moveBy(Offset.Zero, eventPeriodMillis)
                t += eventPeriodMillis
            }
            for (k in 1..20) moveTo(from + (band - from) * (k / 20f), eventPeriodMillis)
        }
        val started = SystemClock.elapsedRealtime()
        var reached = 0
        var maxHeap = 0L
        var maxStep = 0L
        while (true) {
            // Half a second of drag time: the finger trembles by a pixel, as a held finger does.
            val stepStart = SystemClock.elapsedRealtime()
            container.performTouchInput {
                repeat(STEP_MOVES) { k -> moveTo(band + Offset(0f, if (k % 2 == 0) 1f else 0f), MOVE_MS) }
            }
            val step = SystemClock.elapsedRealtime() - stepStart
            val heap = runtime.totalMemory() - runtime.freeMemory()
            maxHeap = maxOf(maxHeap, heap)
            maxStep = maxOf(maxStep, step)
            reached = selectionEndLine() ?: reached
            val elapsed = SystemClock.elapsedRealtime() - started
            log(name, "t=${elapsed}ms end=$reached heapMB=${heap shr 20} pssMB=${Debug.getPss() shr 10} stepMs=$step")
            assertTrue(!rule.activity.isFinishing, "$name: the selection closed the app")
            if (reached >= lastLine - 1 || elapsed > CAP_MS) break
        }
        container.performTouchInput { up() }
        rule.waitForIdle()
        log(
            name,
            "RESULT end=$reached of $lastLine in ${SystemClock.elapsedRealtime() - started}ms; " +
                "maxHeapMB=${maxHeap shr 20} maxStepMs=$maxStep",
        )
    }

    /** The selection's last line, from the selection bar's SB1 or SB2. */
    private fun selectionEndLine(): Int? = rule.onAllNodes(lineRange, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() } }
        .firstNotNullOfOrNull { LINES.find(it.text) }
        ?.groupValues?.last { it.isNotEmpty() }?.toInt()

    private val lineRange = SemanticsMatcher("the selection bar's line range") { node ->
        node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.any { LINES.containsMatchIn(it.text) }
    }

    private fun log(name: String, line: String) = Log.i("LongSelection", "$name $line")

    private companion object {
        const val TIMEOUT = 30_000L

        /** How long one document is dragged at most, in real time. */
        const val CAP_MS = 8 * 60_000L

        const val MOVE_MS = 16L
        const val STEP_MOVES = 31

        /** SB1 "Line N" or SB2 "Lines N–M", in English or Spanish. */
        val LINES = Regex("""L[ií]nea?s? (\d+)(?:–(\d+))?""")
    }
}
