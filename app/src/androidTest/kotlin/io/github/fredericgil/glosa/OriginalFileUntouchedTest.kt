// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.DocumentText
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * NFR-03 / SC3: a whole review session (open, comment, edit, delete, export) leaves the opened
 * file byte-for-byte unchanged and untouched.
 */
@RunWith(AndroidJUnit4::class)
class OriginalFileUntouchedTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun waitFor(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "timed out" }
            Thread.sleep(50)
        }
    }

    @Test
    fun reviewSessionDoesNotWriteTheOpenedFile() {
        val content = "# Title\n\nSome **bold** text to review.\n"
        val file = File(app.cacheDir, "nfr03.md").apply { writeText(content) }
        file.setLastModified(1_700_000_000_000)
        val hashBefore = DocumentText.sha256Hex(file.readBytes())
        val modifiedBefore = file.lastModified()

        lateinit var model: AppViewModel
        instrumentation.runOnMainSync {
            model = AppViewModel(app)
            model.open(Uri.fromFile(file))
        }
        waitFor { model.screen is Screen.Document }
        val doc = model.screen as Screen.Document
        val start = doc.text.text.indexOf("bold")
        val anchor = Anchor.fromSourceRange(doc.text.text, start, start + 4)!!

        instrumentation.runOnMainSync { model.addComment(anchor, "first") }
        waitFor { (model.screen as Screen.Document).comments.size == 1 }
        val id = (model.screen as Screen.Document).comments.single().id
        instrumentation.runOnMainSync {
            model.editComment(id, "edited")
            model.exportText()
            model.deleteComment(id)
            model.addComment(anchor, "second")
        }
        waitFor { (model.screen as Screen.Document).comments.size == 1 }
        Thread.sleep(500) // let the storage writes finish

        assertEquals(hashBefore, DocumentText.sha256Hex(file.readBytes()))
        assertEquals(modifiedBefore, file.lastModified())
        assertEquals(content, file.readText())
        // The app's copy and comments live in its own storage, not next to the file.
        assertTrue(file.parentFile!!.listFiles()!!.none { it.name.startsWith("nfr03") && it != file })
    }
}
