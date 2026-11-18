// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.Comment
import io.github.fredericgil.glosa.anchoring.DocumentStore
import io.github.fredericgil.glosa.anchoring.DocumentText
import io.github.fredericgil.glosa.anchoring.Export
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.anchoring.ReviewFile
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data class Home(val recents: List<Recent>) : Screen
    data object Loading : Screen
    data class Error(@StringRes val message: Int) : Screen
    data class Document(
        val name: String,
        val text: DocumentText,
        val rendered: MarkdownDocument,
        val comments: List<Comment>,
        /** The comment file as loaded, so a rewrite keeps fields other tools added. */
        val stored: ReviewFile?,
    ) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = DocumentStore(File(app.filesDir, "documents"))

    /** All storage access runs here, one operation at a time, off the main thread (NFR-12). */
    private val storage = Dispatchers.IO.limitedParallelism(1)

    private val appVersion: String = "Glosa " + (
        app.packageManager.getPackageInfo(app.packageName, 0).versionName ?: "?"
    )

    var screen by mutableStateOf<Screen>(Screen.Home(emptyList()))
        private set

    init {
        showHome()
    }

    /** FR-01, FR-24. Returns true if the intent carried a document. */
    fun handleIntent(intent: Intent?): Boolean {
        when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data?.let(::open) ?: return false
            Intent.ACTION_SEND -> {
                val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (stream != null) open(stream) else screen = Screen.Error(R.string.msg_m4)
            }
            else -> return false
        }
        return true
    }

    /** FR-01, FR-02: read the whole file once, keep a private copy (FR-05), show its comments (FR-04). */
    fun open(uri: Uri) {
        val resolver = getApplication<Application>().contentResolver
        load {
            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { '.' in it } ?: "document.md"
            val bytes = resolver.openInputStream(uri)?.use(::readCapped) ?: return@load Screen.Error(R.string.msg_m3)
            when (val r = DocumentText.decode(bytes)) {
                DocumentText.Result.Rejected -> Screen.Error(R.string.msg_m3)
                is DocumentText.Result.Ok -> {
                    store.open(name, r.document, System.currentTimeMillis())
                    document(name, r.document)
                }
            }
        }
    }

    /** FR-06: show a stored copy with its comments. */
    fun openRecent(recent: Recent) = load {
        val text = store.text(recent.sha256) ?: return@load Screen.Error(R.string.msg_m3)
        store.open(recent.name, text, System.currentTimeMillis())
        document(recent.name, text)
    }

    private fun document(name: String, text: DocumentText): Screen = try {
        val stored = store.review(text.sha256)
        Screen.Document(name, text, MarkdownRenderer.render(text.text), stored?.comments.orEmpty(), stored)
    } catch (_: ReviewFile.UnsupportedVersionException) {
        // §3.3: refuse to load a file from an unknown major version and never rewrite it.
        Screen.Error(R.string.msg_m5)
    }

    fun back() = showHome()

    /** FR-27. */
    fun removeRecent(recent: Recent) {
        viewModelScope.launch {
            val recents = withContext(storage) { store.remove(recent.sha256); store.recents() }
            screen = Screen.Home(recents)
        }
    }

    /** FR-13. */
    fun addComment(anchor: Anchor, text: String) = updateComments { doc ->
        doc.comments + Comment(
            id = UUID.randomUUID().toString(),
            author = AUTHOR,
            timestamp = now(),
            text = text,
            resolved = false,
            anchor = anchor,
        )
    }

    /** FR-19. */
    fun editComment(id: String, text: String) = updateComments { doc ->
        doc.comments.map { if (it.id == id) it.copy(text = text, updated = now()) else it }
    }

    /** FR-20. */
    fun deleteComment(id: String) = updateComments { doc -> doc.comments.filter { it.id != id } }

    /** FR-21. */
    fun deleteAllComments() = updateComments { emptyList() }

    /** FR-22: the §3.4 text for the current document. */
    fun exportText(): String? = (screen as? Screen.Document)?.let { Export.build(review(it, it.comments)) }

    private fun updateComments(change: (Screen.Document) -> List<Comment>) {
        val doc = screen as? Screen.Document ?: return
        val comments = change(doc)
        screen = doc.copy(comments = comments)
        val review = review(doc, comments)
        viewModelScope.launch(storage) { store.saveReview(review) }
    }

    /** Keeps top-level fields other tools added to an existing file (MRSF requires it). */
    private fun review(doc: Screen.Document, comments: List<Comment>): ReviewFile =
        doc.stored?.copy(document = doc.name, app = appVersion, comments = comments)
            ?: ReviewFile(doc.name, doc.text.sha256, appVersion, comments)

    private fun showHome() {
        viewModelScope.launch {
            screen = Screen.Home(withContext(storage) { store.recents() })
        }
    }

    private fun load(work: () -> Screen) {
        screen = Screen.Loading
        viewModelScope.launch {
            screen = withContext(storage) {
                try {
                    work()
                } catch (_: Exception) {
                    Screen.Error(R.string.msg_m3)
                }
            }
        }
    }

    /** Reads at most one byte more than the limit, so oversize files are rejected without reading them whole. */
    private fun readCapped(input: InputStream): ByteArray {
        val limit = DocumentText.MAX_BYTES + 1
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (out.size() < limit) {
            val n = input.read(buf, 0, minOf(buf.size, limit - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    private companion object {
        /** §3.3: fixed in v0.1. */
        const val AUTHOR = "Reviewer (Glosa)"

        fun now(): String =
            OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    }
}
