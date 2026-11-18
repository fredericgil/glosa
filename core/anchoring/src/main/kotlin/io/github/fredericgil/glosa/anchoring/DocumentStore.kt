// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/** A recently opened document version (FR-06). */
data class Recent(val sha256: String, val name: String, val openedAtMs: Long, val comments: Int)

/**
 * App-internal storage per document version (docs/v0.1_spec.md §3.1): the text copy
 * `<sha256>.md`, the MRSF file `<sha256>.review.json`, and the recents index. Every file is
 * written atomically (NFR-11). Not thread-safe: the app calls it from one coroutine at a time.
 */
class DocumentStore(private val dir: File) {
    private val recentsFile = File(dir, "recents.json")

    init {
        dir.mkdirs()
    }

    /** FR-05: keeps the text copy and moves the document to the top of the recents. */
    fun open(name: String, document: DocumentText, nowMs: Long) {
        val copy = textFile(document.sha256)
        if (!copy.exists()) writeAtomically(copy, document.text)
        val current = recents().filter { it.sha256 != document.sha256 }
        val count = recents().firstOrNull { it.sha256 == document.sha256 }?.comments ?: 0
        writeRecents(listOf(Recent(document.sha256, name, nowMs, count)) + current)
    }

    fun text(sha256: String): DocumentText? =
        textFile(sha256).takeIf { it.exists() }?.let { DocumentText.restore(it.readText(), sha256) }

    /**
     * The stored comments for [sha256], or null if there are none yet.
     * @throws ReviewFile.UnsupportedVersionException for an unknown MRSF major version.
     */
    fun review(sha256: String): ReviewFile? =
        reviewFile(sha256).takeIf { it.exists() }?.let { ReviewFile.parse(it.readText()) }

    fun saveReview(review: ReviewFile) {
        writeAtomically(reviewFile(review.documentSha256), review.toJson())
        writeRecents(recents().map { if (it.sha256 == review.documentSha256) it.copy(comments = review.comments.size) else it })
    }

    /** FR-06: newest first. */
    fun recents(): List<Recent> {
        if (!recentsFile.exists()) return emptyList()
        return try {
            Json.parseToJsonElement(recentsFile.readText()).jsonArray.map {
                val o = it.jsonObject
                Recent(
                    sha256 = o.getValue("sha256").jsonPrimitive.content,
                    name = o.getValue("name").jsonPrimitive.content,
                    openedAtMs = o.getValue("opened").jsonPrimitive.long,
                    comments = o.getValue("comments").jsonPrimitive.int,
                )
            }.sortedByDescending { it.openedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** FR-27: deletes the copy, the comments and the list entry. */
    fun remove(sha256: String) {
        textFile(sha256).delete()
        reviewFile(sha256).delete()
        writeRecents(recents().filter { it.sha256 != sha256 })
    }

    private fun textFile(sha: String) = File(dir, "$sha.md")
    private fun reviewFile(sha: String) = File(dir, "$sha.review.json")

    private fun writeRecents(list: List<Recent>) {
        val array = JsonArray(
            list.map {
                buildJsonObject {
                    put("sha256", JsonPrimitive(it.sha256))
                    put("name", JsonPrimitive(it.name))
                    put("opened", JsonPrimitive(it.openedAtMs))
                    put("comments", JsonPrimitive(it.comments))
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
}
