// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.os.SystemClock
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
import io.github.fredericgil.glosa.anchoring.ReadingPosition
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
import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface Screen {
    data class Home(val recents: List<Recent>) : Screen

    /**
     * FR-71: the loading screen of the open numbered [requestId]. [slow]: the file has not arrived in
     * full 10 s after the open started, so LD2 shows in place of LD1 (FR-72).
     */
    data class Loading(val requestId: Long, val slow: Boolean = false) : Screen
    /** [line], when set, fills the message's line number (FR-66). */
    data class Error(@StringRes val message: Int, val line: Int? = null) : Screen
    data class Document(
        val name: String,
        val text: DocumentText,
        val rendered: MarkdownDocument,
        val comments: List<Comment>,
        /** The comment file as loaded, so a rewrite keeps fields other tools added. */
        val stored: ReviewFile?,
        /** FR-79, FR-80: the version's saved reading position when it was opened, if it fits; null for the top. */
        val position: ReadingPosition?,
        /** The number of the open that showed it, so that every open starts from the saved position (FR-79). */
        val openId: Long,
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

    /**
     * Access to the app's own storage runs here, one operation at a time, off the main thread, as
     * [DocumentStore] needs (NFR-12). A file from another app is never read here (docs/spec.md §7,
     * Opening (F8)): a read that never returns would hold up the list, saving and the next open (FR-76).
     */
    private val storage = Dispatchers.IO.limitedParallelism(1)

    /**
     * FR-66, FR-67: documents are decoded and rendered here, one at a time. A render cannot be
     * interrupted, so one that an open left behind (a new open, Cancel, Back) runs to its end; without
     * this limit, opens sent in a loop would render side by side until memory ran out (architect's
     * review of v0.3 at code freeze, finding 2).
     */
    private val rendering = Dispatchers.Default.limitedParallelism(1)

    /**
     * FR-73 to FR-75, FR-105: the number of the open in progress. Every new open, Cancel, Back and any
     * other screen that replaces an open takes a new number, so whatever an older open reads later is
     * discarded: the number is checked on [storage] right before the copy is stored, and again before
     * the screen changes.
     */
    private val requests = AtomicLong()

    /** The open in progress, if any; touched only on the main thread. */
    private var inProgress: Opening? = null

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

    /**
     * FR-78, FR-81: the latest reading position of the shown document, kept here so that a recreated
     * screen and the return from a page start from it before the stored copy is written. It does not
     * change while a page covers the document, so the return re-applies the position saved when the
     * page opened (FR-79). Touched only on the main thread.
     */
    private var latest: LatestPosition? = null

    /** FR-78: opening Settings or About over a document saves its reading position. */
    fun openPage(page: Page) {
        if (pages.isEmpty()) saveReadingPosition()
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
                    stream == null -> {
                        // The message replaces an open in progress, which stops (FR-105), or a document (FR-78).
                        saveReadingPosition()
                        stopOpening()
                        screen = Screen.Error(R.string.msg_m4)
                    }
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
     * NFR-35: only the cleaned name is shown, stored and exported. FR-71 to FR-76: the file is read on
     * a thread of its own ([receive]) while the loading screen watches it: LD2 after 10 s without the whole file, and
     * message M14 after 30 s without data.
     */
    fun open(uri: Uri) {
        val resolver = getApplication<Application>().contentResolver
        start { opening ->
            when (val arrival = receive(resolver, uri, opening)) {
                Arrival.Stalled -> Screen.Error(R.string.msg_m14)
                Arrival.Unreadable -> Screen.Error(R.string.msg_m3)
                is Arrival.File -> when (val r = withContext(rendering) { DocumentText.decode(arrival.bytes) }) {
                    DocumentText.Result.Rejected -> Screen.Error(R.string.msg_m3)
                    is DocumentText.Result.Ok -> shown(opening.id, arrival.name, r.document)
                }
            }
        }
    }

    /** FR-06: show a stored copy with its comments, behind the loading screen too (FR-71). */
    fun openRecent(recent: Recent) = start { opening ->
        val text = withContext(storage) { store.text(recent.sha256) } ?: return@start Screen.Error(R.string.msg_m3)
        shown(opening.id, recent.name, text)
    }

    /**
     * FR-66, FR-67: renders the document and checks the display limits on [rendering]; a
     * document that can't be shown gets its message and is not stored. Then, on [storage] and only
     * while open [id] is still the current one (FR-73, FR-75, FR-105), reads its comment file and
     * stores the copy (FR-04, FR-05). Returns null for an open that is no longer the current one.
     * FR-79, FR-80: the screen carries the version's saved reading position, if it fits the document.
     */
    private suspend fun shown(id: Long, name: String, text: DocumentText): Screen? {
        val rendered = when (val drawn = withContext(rendering) { draw(text) }) {
            is Drawn.Refused -> return drawn.message
            is Drawn.Shown -> drawn.document
        }
        return withContext(storage) {
            if (!isCurrent(id)) return@withContext null
            try {
                // Flow 2: a comment file from a newer version stops the open before the copy is stored.
                val stored = store.review(text.sha256)
                store.open(name, text, System.currentTimeMillis())
                // The position of the document left before this open is already written: it was queued on
                // [storage] before the open started (saveReadingPosition in [start]).
                val position = store.recents().firstOrNull { it.sha256 == text.sha256 }?.position?.validFor(rendered.blocks.size)
                Screen.Document(name, text, rendered, stored?.comments.orEmpty(), stored, position, id)
            } catch (_: ReviewFile.UnsupportedVersionException) {
                // §3.3: refuse to load a file from an unknown major version and never rewrite it.
                Screen.Error(R.string.msg_m5)
            }
        }
    }

    private fun draw(text: DocumentText): Drawn {
        val rendered: MarkdownDocument
        val broken: DisplayLimits.Broken?
        try {
            rendered = MarkdownRenderer.render(text.text)
            broken = DisplayLimits.check(rendered)
        } catch (_: Throwable) {
            // FR-67: out of memory, nesting too deep, or any other failure while rendering.
            return Drawn.Refused(Screen.Error(R.string.msg_m12))
        }
        return if (broken != null) Drawn.Refused(limitMessage(broken)) else Drawn.Shown(rendered)
    }

    private fun limitMessage(broken: DisplayLimits.Broken): Screen.Error = when (broken) {
        DisplayLimits.Broken.TooManyTexts -> Screen.Error(R.string.msg_m11)
        is DisplayLimits.Broken.LargeTable -> Screen.Error(R.string.msg_m10, broken.line)
        is DisplayLimits.Broken.LongWord -> Screen.Error(R.string.msg_m8, broken.line)
        is DisplayLimits.Broken.ManyStyles -> Screen.Error(R.string.msg_m9, broken.line)
        is DisplayLimits.Broken.LongText -> Screen.Error(R.string.msg_m13, broken.line)
    }

    /** FR-73: Cancel on the loading screen. */
    fun cancelOpen() = back()

    /**
     * Back from a document, which saves its reading position (FR-78), or a message, and from the loading
     * screen, where it cancels the open (FR-73).
     */
    fun back() {
        saveReadingPosition()
        stopOpening()
        showHome()
    }

    /**
     * FR-79, FR-81: where the shown document [doc] starts, or is put back after a page: its latest
     * position in this open, else the position it was opened with; null for the top (FR-80).
     */
    fun readingPosition(doc: Screen.Document): ReadingPosition? =
        startPosition(latest?.takeIf { it.openId == doc.openId }?.position, doc.position, doc.rendered.blocks.size)

    /**
     * Keeps in memory the item at the top of the shown document [doc] and how far it is scrolled past the
     * top (§3.1), while no page covers it. A call for a document no longer shown is ignored.
     */
    fun trackPosition(doc: Screen.Document, topBlock: Int, topOffset: Int) {
        if (pages.isNotEmpty() || (screen as? Screen.Document)?.openId != doc.openId) return
        latest = LatestPosition(doc.openId, doc.text.sha256, ReadingPosition(topBlock, topOffset, doc.rendered.blocks.size))
    }

    /**
     * FR-78: stores the shown document's latest reading position in its version's recents entry, on
     * [storage] (NFR-12). Called before the screen leaves the document, so the write is queued before
     * anything a next open does there; and when Glosa stops being shown (another app, the screen locked).
     */
    fun saveReadingPosition() {
        val doc = screen as? Screen.Document ?: return
        val kept = latest?.takeIf { it.openId == doc.openId } ?: return
        viewModelScope.launch(storage) {
            try {
                store.savePosition(kept.sha256, kept.position)
            } catch (_: IOException) {
                // §3.1: a position that cannot be written, for example with the storage full, is dropped.
            }
        }
    }

    /** FR-27. */
    fun removeRecent(recent: Recent) {
        viewModelScope.launch {
            val recents = withContext(storage) { store.remove(recent.sha256); store.recents() }
            // Only while home is still showing, so it never replaces an open started in the meantime.
            if (screen is Screen.Home) screen = Screen.Home(recents)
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

    /**
     * FR-30: writes the annotated copy to a new file the PO created in the system dialog. On
     * Dispatchers.IO, never on [storage]: the provider chosen may block for as long as it wants, and
     * comment saves must not wait for it (security review of v0.3, finding 3).
     */
    suspend fun saveAnnotatedCopy(target: Uri): Boolean {
        val (_, content) = annotatedCopy() ?: return false
        val resolver = getApplication<Application>().contentResolver
        return withContext(Dispatchers.IO) {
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
        doc.stored?.copy(document = doc.name, documentSha256 = doc.text.sha256, app = appVersion, comments = comments)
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

    /**
     * FR-71, FR-105: stops any open in progress, shows the loading screen of a new one and runs [work]
     * for it. The screen [work] returns is shown only while this open is still the current one. A
     * document shown until now has its reading position saved first (FR-78).
     */
    private fun start(work: suspend (Opening) -> Screen?) {
        saveReadingPosition()
        stopOpening()
        val next = Opening(requests.incrementAndGet())
        inProgress = next
        screen = Screen.Loading(next.id)
        next.job = viewModelScope.launch {
            val shown = try {
                work(next)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Screen.Error(R.string.msg_m3)
            }
            if (shown != null && isCurrent(next.id)) {
                screen = shown
                if (inProgress === next) inProgress = null
            }
        }
    }

    private fun isCurrent(id: Long) = requests.get() == id

    /** FR-73 to FR-75, FR-105: the open in progress, if any, stops, and whatever it reads later is discarded. */
    private fun stopOpening() {
        requests.incrementAndGet()
        inProgress?.let {
            it.stop()
            it.job?.cancel()
        }
        inProgress = null
    }

    override fun onCleared() {
        stopOpening()
    }

    /**
     * FR-72, FR-74, FR-76: reads the file on a thread of its own while this coroutine looks at the time
     * of the last data every [WATCH_MS]. The read is not part of this coroutine: a read that the other
     * app never answers is left behind, never waited for. Not on Dispatchers.IO, whose threads are
     * shared and limited: reads left behind there would end by stopping every later open (security
     * review of v0.3, finding 2).
     */
    private suspend fun receive(resolver: ContentResolver, uri: Uri, opening: Opening): Arrival {
        val watchdog = OpenWatchdog(SystemClock.elapsedRealtime())
        val arrival = CompletableDeferred<Arrival>()
        try {
            thread(name = "Glosa open ${opening.id}", isDaemon = true) {
                try {
                    arrival.complete(read(resolver, uri, opening, watchdog))
                } catch (_: Exception) {
                    arrival.complete(Arrival.Unreadable)
                }
            }
        } catch (_: Throwable) {
            // No thread could be started (out of memory or threads): the open fails like an unreadable file.
            opening.stop()
            return Arrival.Unreadable
        }
        while (true) {
            withTimeoutOrNull(WATCH_MS) { arrival.await() }?.let { return it }
            when (watchdog.state(SystemClock.elapsedRealtime())) {
                OpenState.Waiting -> Unit
                OpenState.Slow -> showSlow(opening.id)
                OpenState.Stalled -> {
                    opening.stop()
                    return Arrival.Stalled
                }
            }
        }
    }

    /**
     * Runs on the open's own thread and may block for as long as the other app wants: the name query, then the
     * file itself, opened only for reading (NFR-03), both with the open's cancellation signal.
     */
    private fun read(resolver: ContentResolver, uri: Uri, opening: Opening, watchdog: OpenWatchdog): Arrival {
        val received = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null, opening.signal)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { '.' in it } ?: ReceivedName.FALLBACK
        val name = ReceivedName.clean(received)
        // An asset descriptor, so a provider that serves part of a file (an offset and a length) still
        // works, as it did with openInputStream; closing its ParcelFileDescriptor stops the read.
        val asset = resolver.openAssetFileDescriptor(uri, "r", opening.signal) ?: return Arrival.Unreadable
        if (!opening.adopt(asset.parcelFileDescriptor)) return Arrival.Unreadable
        val bytes = asset.createInputStream().use { input ->
            readCapped(input) { watchdog.onData(SystemClock.elapsedRealtime()) }
        }
        watchdog.onComplete()
        return Arrival.File(name, bytes)
    }

    /** FR-72: LD2 in place of LD1, while the loading screen of open [id] is showing. */
    private fun showSlow(id: Long) {
        val s = screen
        if (s is Screen.Loading && s.requestId == id && !s.slow) screen = s.copy(slow = true)
    }

    /**
     * Reads at most one byte more than the limit, so oversize files are rejected without reading them
     * whole (FR-03). [onData] runs each time some bytes arrive.
     */
    private fun readCapped(input: InputStream, onData: () -> Unit): ByteArray {
        val limit = DocumentText.MAX_BYTES + 1
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (out.size() < limit) {
            val n = input.read(buf, 0, minOf(buf.size, limit - out.size()))
            if (n < 0) break
            if (n > 0) onData()
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    private companion object {
        /** §3.3: fixed in v0.1. */
        const val AUTHOR = "Reviewer (Glosa)"

        /** How often the loading screen looks at the watchdog (FR-72, FR-74). */
        const val WATCH_MS = 250L

        fun now(): String =
            OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    }
}

/** FR-78: the latest reading [position] of the version [sha256], shown by the open numbered [openId]. */
private class LatestPosition(val openId: Long, val sha256: String, val position: ReadingPosition)

/** What came of reading a file from another app. */
private sealed interface Arrival {
    class File(val name: String, val bytes: ByteArray) : Arrival

    /** The file could not be opened or read: message M3. */
    data object Unreadable : Arrival

    /** FR-74: 30 s without data: message M14. */
    data object Stalled : Arrival
}

/** A rendered document, or the message of one that can't be shown (FR-66, FR-67). */
private sealed interface Drawn {
    class Shown(val document: MarkdownDocument) : Drawn
    class Refused(val message: Screen.Error) : Drawn
}

/**
 * One open in progress (docs/spec.md §7, Opening (F8)). [stop] cancels the signal the provider gets and
 * closes the file; a thread held in the provider's code, which neither of them frees, is left behind.
 */
private class Opening(val id: Long) {
    val signal = CancellationSignal()

    /** The coroutine that runs the open; set and cancelled on the main thread. */
    var job: Job? = null

    private var file: ParcelFileDescriptor? = null
    private var stopped = false

    /** Keeps [descriptor] so that [stop] can close it; if the open already stopped, closes it and returns false. */
    fun adopt(descriptor: ParcelFileDescriptor): Boolean {
        val kept = synchronized(this) {
            if (!stopped) file = descriptor
            !stopped
        }
        if (!kept) close(descriptor)
        return kept
    }

    fun stop() {
        val descriptor = synchronized(this) {
            if (stopped) return
            stopped = true
            file
        }
        signal.cancel()
        descriptor?.let { close(it) }
    }

    private fun close(descriptor: ParcelFileDescriptor) {
        try {
            descriptor.close()
        } catch (_: IOException) {
            // Already closed, or closed with an error by the provider: nothing to keep.
        }
    }
}
