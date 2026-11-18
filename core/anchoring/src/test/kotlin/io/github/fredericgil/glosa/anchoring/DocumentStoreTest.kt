// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Storage per document version (FR-05, FR-06, FR-27, NFR-11). */
class DocumentStoreTest {
    private val dir: File = Files.createTempDirectory("glosa-store").toFile()
    private val store = DocumentStore(dir)
    private val doc = (DocumentText.decode("# A\n\nText\n".toByteArray()) as DocumentText.Result.Ok).document
    private val other = (DocumentText.decode("# B\n".toByteArray()) as DocumentText.Result.Ok).document

    private fun review(vararg texts: String) = ReviewFile(
        "a.md", doc.sha256, "Glosa 0.1.0",
        texts.mapIndexed { i, t -> Comment("id$i", "Reviewer (Glosa)", "2026-11-18T10:00:0${i}Z", t, false, Anchor.fromSourceRange(doc.text, 4, 8)!!) },
    )

    @Test fun keepsACopyAndListsRecentsNewestFirst() {
        store.open("a.md", doc, nowMs = 1)
        store.open("b.md", other, nowMs = 2)
        assertEquals(listOf("b.md", "a.md"), store.recents().map { it.name })
        assertEquals(doc.text, store.text(doc.sha256)!!.text)
        store.open("a.md", doc, nowMs = 3)
        assertEquals(listOf("a.md", "b.md"), store.recents().map { it.name })
    }

    @Test fun savesCommentsAndCountsThem() {
        store.open("a.md", doc, nowMs = 1)
        assertNull(store.review(doc.sha256))
        store.saveReview(review("one", "two"))
        assertEquals(listOf("one", "two"), store.review(doc.sha256)!!.comments.map { it.text })
        assertEquals(2, store.recents().single().comments)
        store.open("a.md", doc, nowMs = 2)
        assertEquals(2, store.recents().single().comments)
    }

    @Test fun removeDeletesCopyCommentsAndEntry() {
        store.open("a.md", doc, nowMs = 1)
        store.saveReview(review("one"))
        store.remove(doc.sha256)
        assertNull(store.text(doc.sha256))
        assertNull(store.review(doc.sha256))
        assertTrue(store.recents().isEmpty())
    }

    @Test fun anInterruptedWriteLeavesThePreviousVersion() {
        store.open("a.md", doc, nowMs = 1)
        store.saveReview(review("one"))
        // A crash after writing part of the temporary file and before the rename.
        File(dir, "${doc.sha256}.review.json.tmp").writeText("{\"mrsf_vers")
        assertEquals(listOf("one"), store.review(doc.sha256)!!.comments.map { it.text })
        store.saveReview(review("one", "two"))
        assertEquals(2, store.review(doc.sha256)!!.comments.size)
    }
}
