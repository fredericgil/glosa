// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest

/**
 * A document version as Glosa stores it (docs/v0.1_spec.md §3.1): the text decoded as UTF-8,
 * BOM removed, line endings normalised to LF. All anchor positions refer to [text].
 * [sha256] is the fingerprint of the original bytes.
 */
class DocumentText private constructor(val text: String, val sha256: String) {

    sealed interface Result {
        data class Ok(val document: DocumentText) : Result
        /** FR-03: not valid UTF-8 or larger than [MAX_BYTES]. Message M3. */
        data object Rejected : Result
    }

    companion object {
        /** FR-03: 1 MiB. */
        const val MAX_BYTES = 1_048_576

        /** A version already stored by the app: [text] is normalised, [sha256] is the original fingerprint. */
        fun restore(text: String, sha256: String): DocumentText = DocumentText(text, sha256)

        fun decode(bytes: ByteArray): Result {
            if (bytes.size > MAX_BYTES) return Result.Rejected
            val decoded = try {
                Charsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString()
            } catch (_: CharacterCodingException) {
                return Result.Rejected
            }
            return Result.Ok(DocumentText(normalize(decoded), sha256Hex(bytes)))
        }

        /** Removes a leading BOM and turns CRLF and lone CR into LF. */
        fun normalize(text: String): String =
            text.removePrefix("﻿").replace("\r\n", "\n").replace('\r', '\n')

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
