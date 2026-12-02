// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.testing

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.OpenableColumns
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.system.StructPollfd
import java.io.FileNotFoundException
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * A test-only provider whose address scripts how its file arrives (docs/spec.md FR-71 to FR-76 and
 * FR-105; §7, Opening (F8)): `content://io.github.fredericgil.glosa.testing.scripted/<firstDelayMs>/<parts>/<pauseMs>/<name>`.
 *
 * The file, [content] of `<name>`, goes into a pipe from a background thread: nothing for
 * `firstDelayMs`, then `parts` equal parts with `pauseMs` between them, then the end of the file. For
 * example `/600000/1/0/never.md` never delivers in a test's time, `/0/4/20000/slow.md` delivers in four
 * parts 20 s apart, and `/3000/1/0/late.md` delivers after 3 s. The thread stops as soon as nobody
 * reads the pipe any more. `query` answers `DISPLAY_NAME` (`<name>`) and `SIZE`.
 *
 * With `?hang=<call>`, the call named blocks the caller's thread for `firstDelayMs`, ignoring the
 * cancellation signal, as a hostile provider may (security review of v0.3, findings 2 and 3):
 * `query` and `open` then go on as usual with no further delay; `write` accepts mode `wt` and then
 * fails. [hanging] counts the calls blocked at the moment.
 *
 * Apart from `?hang=write`, it accepts only mode `r`, so every test that opens a file here also checks
 * that Glosa opens files only for reading (NFR-03). Declared in the app's debug manifest
 * (`app/src/debug/AndroidManifest.xml`), not exported, never in the release build; everything it
 * needs is in the address.
 */
class ScriptedProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? = Script.of(uri)?.let { "text/markdown" }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?,
    ): Cursor? {
        val script = Script.of(uri) ?: return null
        if (script.hang == Hang.QUERY) hang(script.firstDelayMs)
        val columns = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val row = columns.map { column ->
            when (column) {
                OpenableColumns.DISPLAY_NAME -> script.name
                OpenableColumns.SIZE -> content(script.name).size.toLong()
                else -> null
            }
        }
        return MatrixCursor(columns, 1).apply { addRow(row) }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val script = Script.of(uri) ?: throw FileNotFoundException(uri.toString())
        if (script.hang == Hang.WRITE && mode.startsWith("w")) {
            hang(script.firstDelayMs)
            throw FileNotFoundException("write refused after the hang")
        }
        // NFR-03: Glosa opens a file only for reading.
        if (mode != "r") throw FileNotFoundException("mode \"$mode\" refused: only \"r\"")
        if (script.hang == Hang.OPEN) hang(script.firstDelayMs)
        val (read, write) = ParcelFileDescriptor.createPipe()
        thread(name = "ScriptedProvider ${script.name}", isDaemon = true) { deliver(script, write) }
        return read
    }

    /** Blocks this thread for [ms], whatever the caller cancels. */
    private fun hang(ms: Long) {
        hanging.incrementAndGet()
        try {
            SystemClock.sleep(ms)
        } finally {
            hanging.decrementAndGet()
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = 0

    private fun deliver(script: Script, write: ParcelFileDescriptor) {
        val bytes = content(script.name)
        val firstDelayMs = if (script.hang == null) script.firstDelayMs else 0L
        try {
            ParcelFileDescriptor.AutoCloseOutputStream(write).use { out ->
                if (!waitWhileRead(write, firstDelayMs)) return
                for (part in 0 until script.parts) {
                    if (part > 0 && !waitWhileRead(write, script.pauseMs)) return
                    val from = bytes.size * part / script.parts
                    val to = bytes.size * (part + 1) / script.parts
                    out.write(bytes, from, to - from)
                    out.flush()
                }
            }
        } catch (_: IOException) {
            // The reader closed its end: Glosa cancelled, stopped or replaced the open.
        }
    }

    /** Waits [ms]; returns false as soon as the pipe has no reader left. */
    private fun waitWhileRead(write: ParcelFileDescriptor, ms: Long): Boolean {
        val deadline = SystemClock.elapsedRealtime() + ms
        while (true) {
            val left = deadline - SystemClock.elapsedRealtime()
            if (left <= 0) return true
            // POLLERR on a pipe's write end: every read end is closed.
            val poll = StructPollfd().apply {
                fd = write.fileDescriptor
                events = 0
            }
            try {
                if (Os.poll(arrayOf(poll), minOf(left, 1_000L).toInt()) > 0 &&
                    (poll.revents.toInt() and (OsConstants.POLLERR or OsConstants.POLLHUP)) != 0
                ) return false
            } catch (_: ErrnoException) {
                // Interrupted: wait again.
            }
        }
    }

    /** The call that blocks (`?hang=`). */
    enum class Hang(val key: String) { QUERY("query"), OPEN("open"), WRITE("write") }

    private class Script(val firstDelayMs: Long, val parts: Int, val pauseMs: Long, val name: String, val hang: Hang?) {
        companion object {
            fun of(uri: Uri): Script? {
                if (uri.authority != AUTHORITY) return null
                val path = uri.pathSegments
                if (path.size != 4) return null
                val first = path[0].toLongOrNull()?.takeIf { it >= 0 } ?: return null
                val parts = path[1].toIntOrNull()?.takeIf { it in 1..MAX_PARTS } ?: return null
                val pause = path[2].toLongOrNull()?.takeIf { it >= 0 } ?: return null
                val hang = uri.getQueryParameter("hang")?.let { key -> Hang.entries.firstOrNull { it.key == key } ?: return null }
                return Script(first, parts, pause, path[3], hang)
            }
        }
    }

    companion object {
        const val AUTHORITY = "io.github.fredericgil.glosa.testing.scripted"

        /** The last paragraph of every file served here: on screen only once the whole file has arrived. */
        const val LAST_LINE = "Arrived in full."

        /** Fewer parts than the shortest file has bytes. */
        private const val MAX_PARTS = 16

        /** The calls blocked in [hang] at the moment, in this process. */
        val hanging = AtomicInteger()

        /** The address of a file named [name] that arrives as the other arguments say; [hang] blocks one call first. */
        fun uri(firstDelayMs: Long, parts: Int, pauseMs: Long, name: String, hang: Hang? = null): Uri = Uri.Builder()
            .scheme(ContentResolver.SCHEME_CONTENT)
            .authority(AUTHORITY)
            .appendPath(firstDelayMs.toString())
            .appendPath(parts.toString())
            .appendPath(pauseMs.toString())
            .appendPath(name)
            .apply { if (hang != null) appendQueryParameter("hang", hang.key) }
            .build()

        /** The bytes of the file named [name]: a small Markdown document, the same every time, different for each name. */
        fun content(name: String): ByteArray =
            "# Scripted file $name\n\nThis file arrives the way its address says.\n\n$LAST_LINE\n".toByteArray(Charsets.UTF_8)
    }
}
