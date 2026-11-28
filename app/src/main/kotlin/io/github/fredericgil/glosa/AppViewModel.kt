// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.fredericgil.glosa.anchoring.AnnotatedCopy
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.Comment
import io.github.fredericgil.glosa.anchoring.DocumentStore
import io.github.fredericgil.glosa.anchoring.DocumentText
import io.github.fredericgil.glosa.anchoring.Export
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.anchoring.ReviewFile
import io.github.fredericgil.glosa.markdown.DisplayLimits
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.MarkdownRenderer
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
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
    /** [line], when set, fills the message's line number (FR-66). */
    data class Error(@StringRes val message: Int, val line: Int? = null) : Screen
    data class Document(
        val name: String,
        val text: DocumentText,
        val rendered: MarkdownDocument,
        val comments: List<Comment>,
        /** The comment file as loaded, so a rewrite keeps fields other tools added. */
        val stored: ReviewFile?,
    ) : Screen
}

/** Views shown on top of the current screen, so a document keeps its state underneath (docs/v0.2_spec.md §5). */
sealed interface Page {
    data object Settings : Page
    data object About : Page
    data object ThirdParty : Page
    /** FR-36, FR-54: a bundled licence text, with an optional copyright notice. */
    data class Licence(val title: String, val notice: String?, val asset: String) : Page
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = DocumentStore(File(app.filesDir, "documents"))

    /** All storage access runs here, one operation at a time, off the main thread (NFR-12). */
    private val storage = Dispatchers.IO.limitedParallelism(1)

    private val packageInfo = app.packageManager.getPackageInfo(app.packageName, 0)
    val versionName: String = packageInfo.versionName ?: "?"
    val versionCode: Long = PackageInfoCompat.getLongVersionCode(packageInfo)
    private val appVersion: String = "Glosa $versionName"

    private val settings = Settings(PreferencesStore(app.getSharedPreferences("settings", Context.MODE_PRIVATE)))

    /** FR-31: read once at start, then kept here as state. */
    var theme by mutableStateOf(settings.theme)
        private set
    var textScale by mutableFloatStateOf(settings.textScale)
        private set

    var screen by mutableStateOf<Screen>(Screen.Home(emptyList()))
        private set

    /** The pages open on top of [screen], last on top. */
    var pages by mutableStateOf<List<Page>>(emptyList())
        private set

    fun openPage(page: Page) {
        pages = pages + page
    }

    fun closePage() {
        pages = pages.dropLast(1)
    }

    /** FR-31, FR-32: applied at once and kept. */
    fun changeTheme(choice: ThemeChoice) {
        settings.theme = choice
        theme = choice
    }

    /** FR-31, FR-33. */
    fun changeTextScale(scale: Float) {
        settings.textScale = scale
        textScale = settings.textScale
    }

    init {
        showHome()
    }

    /**
     * FR-01, FR-24. Returns true if the intent carried a document. NFR-32: only `content:` addresses
     * are opened; any other kind, such as `file:`, opens nothing, even when another app names this
     * screen directly and so bypasses the manifest's intent filters. NFR-36: a request whose contents
     * cannot be read, such as extras another app made unreadable, opens nothing.
     */
    fun handleIntent(intent: Intent?): Boolean = try {
        readIntent(intent)
    } catch (_: Exception) {
        false
    }

    private fun readIntent(intent: Intent?): Boolean {
        when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data?.takeIf(::isContent)?.let(::open) ?: return false
            Intent.ACTION_SEND -> {
                val stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                when {
                    stream == null -> screen = Screen.Error(R.string.msg_m4)
                    isContent(stream) -> open(stream)
                    else -> return false
                }
            }
            else -> return false
        }
        // v0.1 FR-01: the document, or its message, is shown at once, also when a page such as Settings is open.
        pages = emptyList()
        return true
    }

    private fun isContent(uri: Uri) = uri.scheme.equals(ContentResolver.SCHEME_CONTENT, ignoreCase = true)

    /**
     * FR-01, FR-02: read the whole file once, keep a private copy (FR-05), show its comments (FR-04).
     * NFR-35: only the cleaned name is shown, stored and exported.
     */
    fun open(uri: Uri) {
        val resolver = getApplication<Application>().contentResolver
        load {
            val received = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { '.' in it } ?: ReceivedName.FALLBACK
            val name = ReceivedName.clean(received)
            val bytes = resolver.openInputStream(uri)?.use(::readCapped) ?: return@load Screen.Error(R.string.msg_m3)
            when (val r = DocumentText.decode(bytes)) {
                DocumentText.Result.Rejected -> Screen.Error(R.string.msg_m3)
                is DocumentText.Result.Ok -> shown(name, r.document) { store.open(name, r.document, System.currentTimeMillis()) }
            }
        }
    }

    /** FR-06: show a stored copy with its comments. */
    fun openRecent(recent: Recent) = load {
        val text = store.text(recent.sha256) ?: return@load Screen.Error(R.string.msg_m3)
        shown(recent.name, text) { store.open(recent.name, text, System.currentTimeMillis()) }
    }

    /**
     * FR-66, FR-67: renders the document and checks the display limits before [keep] stores it;
     * a document that can't be shown gets its message and is not stored.
     */
    private fun shown(name: String, text: DocumentText, keep: () -> Unit): Screen {
        val rendered: MarkdownDocument
        val broken: DisplayLimits.Broken?
        try {
            rendered = MarkdownRenderer.render(text.text)
            broken = DisplayLimits.check(rendered)
        } catch (_: Throwable) {
            // FR-67: out of memory, nesting too deep, or any other failure while rendering.
            return Screen.Error(R.string.msg_m12)
        }
        if (broken != null) return limitMessage(broken)
        keep()
        return document(name, text, rendered)
    }

    private fun limitMessage(broken: DisplayLimits.Broken): Screen.Error = when (broken) {
        DisplayLimits.Broken.TooManyTexts -> Screen.Error(R.string.msg_m11)
        is DisplayLimits.Broken.LargeTable -> Screen.Error(R.string.msg_m10, broken.line)
        is DisplayLimits.Broken.LongWord -> Screen.Error(R.string.msg_m8, broken.line)
        is DisplayLimits.Broken.ManyStyles -> Screen.Error(R.string.msg_m9, broken.line)
        is DisplayLimits.Broken.LongText -> Screen.Error(R.string.msg_m13, broken.line)
    }

    private fun document(name: String, text: DocumentText, rendered: MarkdownDocument): Screen = try {
        val stored = store.review(text.sha256)
        Screen.Document(name, text, rendered, stored?.comments.orEmpty(), stored)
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

    /** §3.5: file name and content of the annotated copy of the current document (NFR-33: a safe name). */
    fun annotatedCopy(): Pair<String, String>? = (screen as? Screen.Document)?.let {
        ExportName.annotatedCopy(it.name) to AnnotatedCopy.build(it.text.text, review(it, it.comments))
    }

    /**
     * FR-29: writes the annotated copy to the app cache and returns a content URI for the share sheet.
     * Each share gets a new folder and the folders of earlier shares are deleted, so an app that kept
     * access to an earlier copy cannot read a later one (v0.2.0 change).
     */
    suspend fun annotatedCopyUri(): Uri? {
        val (name, content) = annotatedCopy() ?: return null
        val app = getApplication<Application>()
        return withContext(storage) {
            try {
                val exports = File(app.cacheDir, "exports").apply { deleteRecursively() }
                val dir = File(exports, UUID.randomUUID().toString()).apply { mkdirs() }
                val file = ExportName.fileIn(dir, name)?.apply { writeText(content) } ?: return@withContext null
                FileProvider.getUriForFile(app, app.packageName + ".files", file)
            } catch (_: IOException) {
                null
            }
        }
    }

    /** FR-30: writes the annotated copy to a new file the PO created in the system dialog. */
    suspend fun saveAnnotatedCopy(target: Uri): Boolean {
        val (_, content) = annotatedCopy() ?: return false
        val resolver = getApplication<Application>().contentResolver
        return withContext(storage) {
            try {
                resolver.openOutputStream(target, "wt")?.use { it.write(content.toByteArray(Charsets.UTF_8)) } != null
            } catch (_: Exception) {
                false
            }
        }
    }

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

    /**
     * Shows home at once, then fills in the recents. The refresh only applies while home is still
     * showing, so it never replaces a document or a message opened in the meantime (FR-24).
     */
    private fun showHome() {
        screen = Screen.Home((screen as? Screen.Home)?.recents.orEmpty())
        viewModelScope.launch {
            val recents = withContext(storage) { store.recents() }
            if (screen is Screen.Home) screen = Screen.Home(recents)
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
