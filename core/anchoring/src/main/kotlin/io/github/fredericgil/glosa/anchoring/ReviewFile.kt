// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** One comment, with the MRSF v1.0 fields Glosa uses (docs/v0.1_spec.md §3.3). */
data class Comment(
    val id: String,
    val author: String,
    val timestamp: String,
    val text: String,
    val resolved: Boolean,
    val anchor: Anchor,
    val updated: String? = null,
    /** Fields Glosa does not know (other tools' `x_*`), kept as they are (MRSF "Status of This Memo"). */
    val extra: Map<String, JsonElement> = emptyMap(),
)

/** A document version's comment file: MRSF v1.0 in its JSON form. */
data class ReviewFile(
    val document: String,
    val documentSha256: String,
    val app: String,
    val comments: List<Comment>,
    val extra: Map<String, JsonElement> = emptyMap(),
) {
    /** Comments in source order, then by creation time (FR-17, §3.4). */
    fun sorted(): List<Comment> =
        comments.sortedWith(compareBy({ it.anchor.line }, { it.anchor.startColumn }, { it.timestamp }))

    fun toJson(): String = json.encodeToString(JsonElement.serializer(), toJsonObject())

    private fun toJsonObject(): JsonObject = buildJsonObject {
        extra.forEach { (k, v) -> put(k, v) }
        put("mrsf_version", JsonPrimitive(MRSF_VERSION))
        put("document", JsonPrimitive(document))
        put("x_document_sha256", JsonPrimitive(documentSha256))
        put("x_line_endings", JsonPrimitive("lf"))
        put("x_app", JsonPrimitive(app))
        put("comments", JsonArray(comments.map { it.toJsonObject() }))
    }

    /** The file's major version is not one Glosa knows: refuse to load it and never rewrite it (MRSF §5). */
    class UnsupportedVersionException(val version: String) : Exception("Unsupported MRSF version $version")

    companion object {
        const val MRSF_VERSION = "1.0"
        private val json = Json { prettyPrint = true }

        private val TOP_LEVEL = setOf("mrsf_version", "document", "x_document_sha256", "x_line_endings", "x_app", "comments")
        private val COMMENT_FIELDS = setOf(
            "id", "author", "timestamp", "text", "resolved", "selected_text", "selected_text_hash",
            "line", "end_line", "start_column", "end_column", "x_prefix", "x_suffix", "x_updated",
        )

        /** @throws UnsupportedVersionException if the major version is not 1. */
        fun parse(text: String): ReviewFile {
            val root = Json.parseToJsonElement(text).jsonObject
            val version = root["mrsf_version"]?.jsonPrimitive?.content ?: throw UnsupportedVersionException("missing")
            if (version.substringBefore('.') != "1") throw UnsupportedVersionException(version)
            return ReviewFile(
                document = root.string("document"),
                documentSha256 = root.string("x_document_sha256"),
                app = root["x_app"]?.jsonPrimitive?.content.orEmpty(),
                comments = root["comments"]?.jsonArray.orEmpty().map { parseComment(it.jsonObject) },
                extra = root.filterKeys { it !in TOP_LEVEL },
            )
        }

        private fun parseComment(o: JsonObject) = Comment(
            id = o.string("id"),
            author = o.string("author"),
            timestamp = o.string("timestamp"),
            text = o.string("text"),
            resolved = o["resolved"]?.jsonPrimitive?.boolean ?: false,
            anchor = Anchor(
                selectedText = o.string("selected_text"),
                selectedTextHash = o.string("selected_text_hash"),
                line = o.getValue("line").jsonPrimitive.int,
                endLine = o.getValue("end_line").jsonPrimitive.int,
                startColumn = o.getValue("start_column").jsonPrimitive.int,
                endColumn = o.getValue("end_column").jsonPrimitive.int,
                prefix = o["x_prefix"]?.jsonPrimitive?.content.orEmpty(),
                suffix = o["x_suffix"]?.jsonPrimitive?.content.orEmpty(),
            ),
            updated = o["x_updated"]?.jsonPrimitive?.content,
            extra = o.filterKeys { it !in COMMENT_FIELDS },
        )

        private fun JsonObject.string(key: String) = getValue(key).jsonPrimitive.content
    }
}

private fun Comment.toJsonObject(): JsonObject = buildJsonObject {
    extra.forEach { (k, v) -> put(k, v) }
    put("id", JsonPrimitive(id))
    put("author", JsonPrimitive(author))
    put("timestamp", JsonPrimitive(timestamp))
    put("text", JsonPrimitive(text))
    put("resolved", JsonPrimitive(resolved))
    put("selected_text", JsonPrimitive(anchor.selectedText))
    put("selected_text_hash", JsonPrimitive(anchor.selectedTextHash))
    put("line", JsonPrimitive(anchor.line))
    put("end_line", JsonPrimitive(anchor.endLine))
    put("start_column", JsonPrimitive(anchor.startColumn))
    put("end_column", JsonPrimitive(anchor.endColumn))
    put("x_prefix", JsonPrimitive(anchor.prefix))
    put("x_suffix", JsonPrimitive(anchor.suffix))
    updated?.let { put("x_updated", JsonPrimitive(it)) }
}
