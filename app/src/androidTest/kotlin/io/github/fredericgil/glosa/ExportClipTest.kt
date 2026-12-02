// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.ClipDescription
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** docs/spec.md FR-96: the export copied to the clipboard is marked as sensitive. */
@RunWith(AndroidJUnit4::class)
class ExportClipTest {
    @Test
    fun theClipIsMarkedSensitive() {
        val clip = exportClip("# Review comments\n")
        assertEquals("# Review comments\n", clip.getItemAt(0).text.toString())
        assertTrue(clip.description.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN))
        val key = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ClipDescription.EXTRA_IS_SENSITIVE
        else "android.content.extra.IS_SENSITIVE"
        assertTrue(clip.description.extras?.getBoolean(key) == true)
    }
}
