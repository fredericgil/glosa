// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/**
 * Where the reviewer left a document version (docs/spec.md §3.1, FR-78 to FR-80): the item of
 * the document's scrolling list at the top of the document area, how far it was scrolled past
 * the top, and how many items the list had when the position was saved.
 *
 * @property topBlock index of the item at the top, one item per block of `MarkdownDocument.blocks`.
 * @property topOffset how far that item is scrolled past the top, in pixels.
 * @property blockCount number of items in the list when the position was saved.
 */
data class ReadingPosition(val topBlock: Int, val topOffset: Int, val blockCount: Int) {
    /**
     * This position if it fits a document of [blockCount] items (§3.1: same block count,
     * topBlock < blockCount, no negative value); otherwise null, and the document opens at the
     * top (FR-80). The restore rule (the offset kept only while it is smaller than the item's
     * height) is the app's, after the first layout.
     */
    fun validFor(blockCount: Int): ReadingPosition? =
        takeIf { topBlock >= 0 && topOffset >= 0 && this.blockCount == blockCount && topBlock < blockCount }
}

/**
 * A recently opened document version (FR-06).
 *
 * @property position the saved reading position, or null when the version has none (§3.1, "No
 * position"): never saved, written by v0.2.0, a stored value that is not a whole number of 0 or
 * more, or a `top_block` not below its own `block_count`. The app still checks it against the
 * rendered document with [ReadingPosition.validFor].
 */
data class Recent(
    val sha256: String,
    val name: String,
    val openedAtMs: Long,
    val comments: Int,
    val position: ReadingPosition? = null,
)

/**
 * App-internal storage per document version (docs/spec.md §3.1): the text copy `<sha256>.md`,
 * the MRSF file `<sha256>.review.json`, and the recents index `recents.json`, which also holds
 * each version's reading position. Every file is written atomically (NFR-11). Not thread-safe:
 * the app calls it from one coroutine at a time.
 */
class DocumentStore(private val dir: File) {
    private val recentsFile = File(dir, "recents.json")

    init {
        dir.mkdirs()
    }

    /**
     * FR-05: keeps the text copy and moves the document to the top of the recents. The version's
     * comment count and reading position are kept, whatever name it is opened under.
     */
    fun open(name: String, document: DocumentText, nowMs: Long) {
        val copy = requireNotNull(textFile(document.sha256)) { "not a SHA-256" }
        if (!copy.exists()) writeAtomically(copy, document.text)
        val all = recents()
        val existing = all.firstOrNull { it.sha256 == document.sha256 }
        val others = all.filter { it.sha256 != document.sha256 }
        val entry = Recent(document.sha256, name, nowMs, existing?.comments ?: 0, existing?.position)
        writeRecents(listOf(entry) + others)
    }

    fun text(sha256: String): DocumentText? =
        textFile(sha256)?.takeIf { it.exists() }?.let { DocumentText.restore(it.readText(), sha256) }

    /**
     * The stored comments for [sha256], or null if there are none yet.
     * @throws ReviewFile.UnsupportedVersionException for an unknown MRSF major version.
     */
    fun review(sha256: String): ReviewFile? =
        reviewFile(sha256)?.takeIf { it.exists() }?.let { ReviewFile.parse(it.readText()) }

    /** Writes the comments and updates the version's comment count; its reading position is kept. */
    fun saveReview(review: ReviewFile) {
        writeAtomically(requireNotNull(reviewFile(review.documentSha256)) { "not a SHA-256" }, review.toJson())
        writeRecents(recents().map { if (it.sha256 == review.documentSha256) it.copy(comments = review.comments.size) else it })
    }

    /**
     * FR-78: stores [position] in the recents entry of the version [sha256]; nothing happens if
     * the version has no entry. A position that no document can use (a negative value, or
     * `topBlock` not below `blockCount`) is not stored, and the version is left with no
     * position (§3.1).
     */
    fun savePosition(sha256: String, position: ReadingPosition) {
        val all = recents()
        val entry = all.firstOrNull { it.sha256 == sha256 } ?: return
        val stored = position.validFor(position.blockCount)
        if (entry.position == stored) return
        writeRecents(all.map { if (it.sha256 == sha256) it.copy(position = stored) else it })
    }

    /**
     * FR-06: newest first. An unreadable index gives an empty list, and the copies and comment
     * files stay (§3.1). A bad reading position gives an entry with no position, never a lost
     * entry; an entry whose fingerprint is not a SHA-256 is left out.
     */
    fun recents(): List<Recent> {
        if (!recentsFile.exists()) return emptyList()
        return try {
            Json.parseToJsonElement(recentsFile.readText()).jsonArray.mapNotNull {
                val o = it.jsonObject
                if (!isSha256(o.getValue(SHA256).jsonPrimitive.content)) return@mapNotNull null
                Recent(
                    sha256 = o.getValue(SHA256).jsonPrimitive.content,
                    name = o.getValue(NAME).jsonPrimitive.content,
                    openedAtMs = o.getValue(OPENED).jsonPrimitive.long,
                    comments = o.getValue(COMMENTS).jsonPrimitive.int,
                    position = o.position(),
                )
            }.sortedByDescending { it.openedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** FR-27: deletes the copy, the comments and the list entry, with its reading position. */
    fun remove(sha256: String) {
        textFile(sha256)?.delete()
        reviewFile(sha256)?.delete()
        writeRecents(recents().filter { it.sha256 != sha256 })
    }

    /**
     * §3.1: a version's files are named by its fingerprint, 64 lowercase hexadecimal characters;
     * anything else names no file, so a changed index cannot reach outside [dir] (security review
     * of v0.3, finding 5).
     */
    private fun isSha256(s: String) = s.length == 64 && s.all { it in '0'..'9' || it in 'a'..'f' }
    private fun textFile(sha: String) = if (isSha256(sha)) File(dir, "$sha.md") else null
    private fun reviewFile(sha: String) = if (isSha256(sha)) File(dir, "$sha.review.json") else null

    private fun writeRecents(list: List<Recent>) {
        val array = JsonArray(
            list.map {
                buildJsonObject {
                    put(SHA256, JsonPrimitive(it.sha256))
                    put(NAME, JsonPrimitive(it.name))
                    put(OPENED, JsonPrimitive(it.openedAtMs))
                    put(COMMENTS, JsonPrimitive(it.comments))
                    it.position?.let { p ->
                        put(TOP_BLOCK, JsonPrimitive(p.topBlock))
                        put(TOP_OFFSET, JsonPrimitive(p.topOffset))
                        put(BLOCK_COUNT, JsonPrimitive(p.blockCount))
                    }
                }
            },
        )
        writeAtomically(recentsFile, array.toString())
    }

    /** NFR-11: write a temporary file, flush it to disk, then rename it over the target. */
    private fun writeAtomically(target: File, content: String) {
        val tmp = File(dir, target.name + ".tmp")
        FileOutputStream(tmp).use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    private companion object {
        const val SHA256 = "sha256"
        const val NAME = "name"
        const val OPENED = "opened"
        const val COMMENTS = "comments"
        const val TOP_BLOCK = "top_block"
        const val TOP_OFFSET = "top_offset"
        const val BLOCK_COUNT = "block_count"

        /** Int.MAX_VALUE has 10 digits; a longer value is refused before it is converted. */
        const val MAX_DIGITS = 10

        /**
         * §3.1: the three numbers, each parsed on its own; any one missing or bad, or a
         * `top_block` not below `block_count`, means no position. Never throws, so a bad value
         * cannot empty the list.
         */
        fun JsonObject.position(): ReadingPosition? {
            val position = ReadingPosition(
                topBlock = wholeNumber(TOP_BLOCK) ?: return null,
                topOffset = wholeNumber(TOP_OFFSET) ?: return null,
                blockCount = wholeNumber(BLOCK_COUNT) ?: return null,
            )
            return position.validFor(position.blockCount)
        }

        /**
         * A JSON number written as digits only (no sign, fraction or exponent) that fits an Int;
         * otherwise null. A string, `true`, `null`, an object or an array is not a whole number.
         */
        fun JsonObject.wholeNumber(key: String): Int? {
            val value = this[key] as? JsonPrimitive ?: return null
            if (value.isString) return null
            val digits = value.content
            if (digits.isEmpty() || digits.length > MAX_DIGITS || !digits.all { it in '0'..'9' }) return null
            return digits.toIntOrNull()
        }
    }
}
