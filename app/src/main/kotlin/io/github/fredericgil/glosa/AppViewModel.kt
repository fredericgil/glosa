// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.fredericgil.glosa.anchoring.DocumentText
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data object Home : Screen
    data object Loading : Screen
    data class Error(@StringRes val message: Int) : Screen
    data class Document(
        val name: String,
        val text: DocumentText,
        val rendered: MarkdownDocument,
        /** NFR-08: when the intent arrived or the file was picked (elapsedRealtime). */
        val startedAtMs: Long,
    ) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    var screen by mutableStateOf<Screen>(Screen.Home)
        private set

    /** FR-01, FR-24. Returns true if the intent was a document intent. */
    fun handleIntent(intent: Intent?): Boolean {
        val started = SystemClock.elapsedRealtime()
        when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data?.let { open(it, started) } ?: return false
            Intent.ACTION_SEND -> {
                val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (stream != null) open(stream, started) else screen = Screen.Error(R.string.msg_m4)
            }
            else -> return false
        }
        return true
    }

    /** FR-02. */
    fun open(uri: Uri, startedAtMs: Long = SystemClock.elapsedRealtime()) {
        val resolver = getApplication<Application>().contentResolver
        load(startedAtMs) {
            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: uri.lastPathSegment ?: "document.md"
            name to resolver.openInputStream(uri)
        }
    }

    /** Spike only: the anchor fixture bundled as an asset. */
    fun openSample(file: String) {
        val assets = getApplication<Application>().assets
        load(SystemClock.elapsedRealtime()) { file to assets.open(file) }
    }

    fun back() {
        screen = Screen.Home
    }

    private fun load(startedAtMs: Long, source: () -> Pair<String, InputStream?>) {
        screen = Screen.Loading
        viewModelScope.launch {
            screen = withContext(Dispatchers.IO) {
                try {
                    val (name, input) = source()
                    val bytes = input?.use { readCapped(it) } ?: return@withContext Screen.Error(R.string.msg_m3)
                    when (val r = DocumentText.decode(bytes)) {
                        is DocumentText.Result.Ok ->
                            Screen.Document(name, r.document, MarkdownRenderer.render(r.document.text), startedAtMs)
                        DocumentText.Result.Rejected -> Screen.Error(R.string.msg_m3)
                    }
                } catch (_: Exception) {
                    Screen.Error(R.string.msg_m3)
                }
            }
        }
    }

    /** Reads at most one byte more than the limit, so oversize files are rejected without reading them whole. */
    private fun readCapped(input: InputStream): ByteArray {
        val limit = DocumentText.MAX_BYTES + 1
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (out.size() < limit) {
            val n = input.read(buf, 0, minOf(buf.size, limit - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }
}
