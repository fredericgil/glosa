// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/v0.2_spec.md NFR-32: "Open with" and share open only `content:` addresses. A `file:` address
 * opens nothing, even in an intent that names Glosa's screen directly (decisions.md 2026-11-21 —
 * Gap detected: Glosa opens a `file:` address that another app sends to it directly).
 */
@RunWith(AndroidJUnit4::class)
class ContentAddressOnlyTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun direct(action: String) = Intent(app, MainActivity::class.java).setAction(action)

    /** Starts the screen with [intent], waits for it to settle and returns where it ended. */
    private fun settledScreen(intent: Intent): Screen {
        ActivityScenario.launch<MainActivity>(intent).use { scenario ->
            lateinit var model: AppViewModel
            scenario.onActivity { model = ViewModelProvider(it)[AppViewModel::class.java] }
            val deadline = System.currentTimeMillis() + 10_000
            while (model.screen is Screen.Loading || System.currentTimeMillis() < deadline - 9_000) {
                check(System.currentTimeMillis() < deadline) { "timed out" }
                Thread.sleep(50)
            }
            val screen = model.screen
            if (screen is Screen.Document) scenario.onActivity { model.back() }
            Thread.sleep(300)
            scenario.onActivity { (model.screen as? Screen.Home)?.recents?.filter { it.name.startsWith("nfr32") }?.forEach(model::removeRecent) }
            Thread.sleep(300)
            return screen
        }
    }

    private fun file(name: String) = File(File(app.cacheDir, "exports").apply { mkdirs() }, name).apply { writeText("# NFR-32 $name\n") }

    @Test
    fun aFileAddressOpensNothing() {
        val uri = Uri.fromFile(file("nfr32_file.md"))
        val view = settledScreen(direct(Intent.ACTION_VIEW).setData(uri))
        assertTrue(view is Screen.Home, "ACTION_VIEW with file: gave $view")
        val send = settledScreen(direct(Intent.ACTION_SEND).setType("text/markdown").putExtra(Intent.EXTRA_STREAM, uri))
        assertTrue(send is Screen.Home, "ACTION_SEND with file: gave $send")
    }

    @Test
    fun aContentAddressOpens() {
        val uri = FileProvider.getUriForFile(app, app.packageName + ".files", file("nfr32_content.md"))
        val view = settledScreen(direct(Intent.ACTION_VIEW).setData(uri))
        assertEquals("nfr32_content.md", (view as? Screen.Document)?.name, "ACTION_VIEW with content: gave $view")
        val send = settledScreen(direct(Intent.ACTION_SEND).setType("text/markdown").putExtra(Intent.EXTRA_STREAM, uri))
        assertEquals("nfr32_content.md", (send as? Screen.Document)?.name, "ACTION_SEND with content: gave $send")
    }
}
