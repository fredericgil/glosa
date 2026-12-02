// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

import java.io.File
import java.nio.file.FileSystems
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Storage per document version (FR-05, FR-06, FR-27, FR-78 to FR-80, NFR-11, spec §3.1). */
class DocumentStoreTest {
    private val dir: File = Files.createTempDirectory("glosa-store").toFile()
    private val store = DocumentStore(dir)
    private val doc = (DocumentText.decode("# A\n\nText\n".toByteArray()) as DocumentText.Result.Ok).document
    private val other = (DocumentText.decode("# B\n".toByteArray()) as DocumentText.Result.Ok).document
    private val recentsFile = File(dir, "recents.json")
    private val position = ReadingPosition(topBlock = 1, topOffset = 40, blockCount = 3)

    private fun review(vararg texts: String) = ReviewFile(
        "a.md", doc.sha256, "Glosa 0.1.0",
        texts.mapIndexed { i, t -> Comment("id$i", "Reviewer (Glosa)", "2026-11-18T10:00:0${i}Z", t, false, Anchor.fromSourceRange(doc.text, 4, 8)!!) },
    )

    private fun stored(sha: String) = store.recents().firstOrNull { it.sha256 == sha }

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

    // FR-78, FR-79: a saved position reads back, also from a new store on the same folder.

    @Test fun aSavedPositionReadsBack() {
        store.open("a.md", doc, nowMs = 1)
        store.open("b.md", other, nowMs = 2)
        assertNull(stored(doc.sha256)?.position)
        store.savePosition(doc.sha256, position)
        assertEquals(position, stored(doc.sha256)?.position)
        assertNull(stored(other.sha256)?.position)
        assertEquals(position, DocumentStore(dir).recents().first { it.sha256 == doc.sha256 }.position)
        val moved = ReadingPosition(topBlock = 2, topOffset = 0, blockCount = 3)
        store.savePosition(doc.sha256, moved)
        assertEquals(moved, stored(doc.sha256)?.position)
        assertEquals(listOf("b.md", "a.md"), store.recents().map { it.name })
    }

    @Test fun theFileHoldsTheThreeKeys() {
        store.open("a.md", doc, nowMs = 1)
        store.savePosition(doc.sha256, position)
        val text = recentsFile.readText()
        assertTrue("\"top_block\":1" in text, text)
        assertTrue("\"top_offset\":40" in text, text)
        assertTrue("\"block_count\":3" in text, text)
    }

    @Test fun openingTheSameVersionKeepsItsPosition() {
        store.open("a.md", doc, nowMs = 1)
        store.savePosition(doc.sha256, position)
        store.open("a.md", doc, nowMs = 2)
        assertEquals(position, stored(doc.sha256)?.position)
        // FR-79: the same bytes under another name are the same version.
        store.open("renamed.md", doc, nowMs = 3)
        assertEquals("renamed.md", stored(doc.sha256)!!.name)
        assertEquals(position, stored(doc.sha256)?.position)
        // Opening another version leaves it alone.
        store.open("b.md", other, nowMs = 4)
        assertEquals(position, stored(doc.sha256)?.position)
    }

    @Test fun aNewCommentCountKeepsThePosition() {
        store.open("a.md", doc, nowMs = 1)
        store.savePosition(doc.sha256, position)
        store.saveReview(review("one", "two"))
        assertEquals(2, stored(doc.sha256)!!.comments)
        assertEquals(position, stored(doc.sha256)?.position)
        store.saveReview(review("one"))
        assertEquals(1, stored(doc.sha256)!!.comments)
        assertEquals(position, stored(doc.sha256)?.position)
    }

    // FR-27: removing a document removes its position.

    @Test fun removeDeletesThePositionWithTheEntry() {
        store.open("a.md", doc, nowMs = 1)
        store.open("b.md", other, nowMs = 2)
        store.savePosition(doc.sha256, position)
        store.savePosition(other.sha256, position)
        store.remove(doc.sha256)
        assertNull(stored(doc.sha256))
        assertFalse(doc.sha256 in recentsFile.readText())
        assertEquals(position, stored(other.sha256)?.position)
        // FR-80: opened again, the version starts at the top.
        store.open("a.md", doc, nowMs = 3)
        assertNull(stored(doc.sha256)?.position)
    }

    @Test fun savingThePositionOfAVersionWithNoEntryDoesNothing() {
        store.savePosition(doc.sha256, position)
        assertFalse(recentsFile.exists())
        store.open("b.md", other, nowMs = 1)
        val before = recentsFile.readText()
        store.savePosition(doc.sha256, position)
        assertEquals(before, recentsFile.readText())
        assertEquals(listOf(other.sha256), store.recents().map { it.sha256 })
    }

    @Test fun aPositionNoDocumentCanUseIsNotStored() {
        val unusable = listOf(
            ReadingPosition(topBlock = -1, topOffset = 0, blockCount = 3),
            ReadingPosition(topBlock = 0, topOffset = -5, blockCount = 3),
            ReadingPosition(topBlock = 0, topOffset = 0, blockCount = -1),
            ReadingPosition(topBlock = 3, topOffset = 0, blockCount = 3),
            ReadingPosition(topBlock = 0, topOffset = 0, blockCount = 0),
        )
        store.open("a.md", doc, nowMs = 1)
        for (bad in unusable) {
            store.savePosition(doc.sha256, position)
            store.savePosition(doc.sha256, bad)
            val entry = stored(doc.sha256)
            assertNotNull(entry, "$bad")
            assertNull(entry.position, "$bad")
            assertFalse("top_block" in recentsFile.readText(), "$bad")
        }
    }

    // §3.1: v0.2.0's data is kept as it is, and its entries have no position (FR-80).

    @Test fun anIndexWrittenByV020LoadsWithNoPosition() {
        // The exact form v0.2.0's DocumentStore writes: four keys per entry, no position.
        store.open("a.md", doc, nowMs = 1)
        store.open("b.md", other, nowMs = 2)
        recentsFile.writeText(
            """[{"sha256":"${other.sha256}","name":"b.md","opened":1764000000002,"comments":0},""" +
                """{"sha256":"${doc.sha256}","name":"a.md","opened":1764000000001,"comments":2}]""",
        )
        val recents = store.recents()
        assertEquals(listOf("b.md", "a.md"), recents.map { it.name })
        assertEquals(listOf(0, 2), recents.map { it.comments })
        assertEquals(listOf(1764000000002L, 1764000000001L), recents.map { it.openedAtMs })
        assertTrue(recents.all { it.position == null })
        // The v0.3 store goes on using it.
        store.open("a.md", doc, nowMs = 1764000000003)
        assertEquals(2, stored(doc.sha256)!!.comments)
        store.savePosition(doc.sha256, position)
        assertEquals(position, stored(doc.sha256)?.position)
        assertNull(stored(other.sha256)?.position)
    }

    // §3.1: a bad value never removes the entry; each number is parsed on its own.

    @Test fun aBadPositionValueGivesNoPositionAndKeepsTheList() {
        val bad = listOf(
            "-1", // negative
            "\"1\"", // a string
            "2.5", // a fraction
            "1.0", // written as a fraction
            "1e0", // an exponent
            "2147483648", // beyond Int
            "99999999999999999999999999999999",
            "null", "true", "{}", "[]",
        )
        for (key in listOf("top_block", "top_offset", "block_count")) {
            for (value in bad) {
                val values = mutableMapOf("top_block" to "1", "top_offset" to "40", "block_count" to "3")
                values[key] = value
                writeIndex(values)
                assertBadEntryKept("$key = $value")
            }
        }
    }

    @Test fun aMissingPositionKeyGivesNoPositionAndKeepsTheList() {
        for (key in listOf("top_block", "top_offset", "block_count")) {
            val values = mutableMapOf("top_block" to "1", "top_offset" to "40", "block_count" to "3")
            values.remove(key)
            writeIndex(values)
            assertBadEntryKept("without $key")
        }
    }

    @Test fun aTopBlockBeyondItsOwnCountGivesNoPosition() {
        writeIndex(mapOf("top_block" to "3", "top_offset" to "0", "block_count" to "3"))
        assertBadEntryKept("top_block = block_count")
        writeIndex(mapOf("top_block" to "0", "top_offset" to "0", "block_count" to "0"))
        assertBadEntryKept("block_count = 0")
    }

    @Test fun theLargestWholeNumbersAreRead() {
        val max = Int.MAX_VALUE
        writeIndex(mapOf("top_block" to "0", "top_offset" to "$max", "block_count" to "$max"))
        assertEquals(ReadingPosition(0, max, max), stored(doc.sha256)?.position)
    }

    // Security review of v0.3, finding 5: a fingerprint that is not a SHA-256 names no file.

    @Test fun anEntryWhoseFingerprintIsNotASha256IsLeftOutAndNamesNoFile() {
        store.open("a.md", doc, nowMs = 1)
        val outside = File(dir.parentFile, "${dir.name}-outside.md").apply { writeText("keep") }
        val bad = listOf("../${dir.name}-outside", doc.sha256.uppercase(), doc.sha256 + "0", "")
        for (sha in bad) {
            recentsFile.writeText(
                """[{"sha256":"$sha","name":"bad.md","opened":2,"comments":0},""" +
                    """{"sha256":"${doc.sha256}","name":"a.md","opened":1,"comments":0}]""",
            )
            assertEquals(listOf("a.md"), store.recents().map { it.name }, sha)
            assertNull(store.text(sha), sha)
            assertNull(store.review(sha), sha)
            store.remove(sha)
            assertTrue(outside.exists(), sha)
            assertTrue(File(dir, "${doc.sha256}.md").exists(), sha)
        }
        outside.delete()
    }

    /** An index with [doc]'s entry holding [values] (raw JSON), and a valid entry for [other]. */
    private fun writeIndex(values: Map<String, String>) {
        val extra = values.entries.joinToString("") { (k, v) -> ""","$k":$v""" }
        recentsFile.writeText(
            """[{"sha256":"${doc.sha256}","name":"a.md","opened":2,"comments":1$extra},""" +
                """{"sha256":"${other.sha256}","name":"b.md","opened":1,"comments":0,"top_block":1,"top_offset":40,"block_count":3}]""",
        )
    }

    private fun assertBadEntryKept(case: String) {
        val recents = store.recents()
        assertEquals(listOf("a.md", "b.md"), recents.map { it.name }, case)
        assertEquals(1, recents[0].comments, case)
        assertNull(recents[0].position, case)
        assertEquals(position, recents[1].position, case)
        // The entry stays through a rewrite, now with no position.
        store.open("a.md", doc, nowMs = 3)
        assertEquals(1, stored(doc.sha256)!!.comments, case)
        assertNull(stored(doc.sha256)?.position, case)
        assertEquals(position, stored(other.sha256)?.position, case)
    }

    // §3.1: an unreadable recents index gives an empty Home list, and the copies and comment files stay.

    @Test fun anUnreadableIndexGivesAnEmptyListAndKeepsTheFiles() {
        store.open("a.md", doc, nowMs = 1)
        store.saveReview(review("one"))
        store.savePosition(doc.sha256, position)
        for (unreadable in listOf("not json {", "", "{\"sha256\":1}", "[1,2]", "[{\"name\":\"a.md\"}]")) {
            recentsFile.writeText(unreadable)
            assertTrue(store.recents().isEmpty(), unreadable)
            store.savePosition(doc.sha256, position)
            assertEquals(unreadable, recentsFile.readText(), unreadable)
            assertEquals(doc.text, store.text(doc.sha256)!!.text, unreadable)
            assertEquals(listOf("one"), store.review(doc.sha256)!!.comments.map { it.text }, unreadable)
        }
        store.open("b.md", other, nowMs = 2)
        assertEquals(listOf("b.md"), store.recents().map { it.name })
        assertTrue(File(dir, "${doc.sha256}.md").exists())
        assertTrue(File(dir, "${doc.sha256}.review.json").exists())
    }

    // §3.1: validFor, used by the app with the rendered document's block count.

    @Test fun validForChecksTheBlockCountAndTheValues() {
        val p = ReadingPosition(topBlock = 2, topOffset = 15, blockCount = 5)
        assertSame(p, p.validFor(5))
        val first = ReadingPosition(topBlock = 0, topOffset = 0, blockCount = 5)
        assertSame(first, first.validFor(5))
        val last = ReadingPosition(topBlock = 4, topOffset = 0, blockCount = 5)
        assertSame(last, last.validFor(5))
        assertNull(p.validFor(4))
        assertNull(p.validFor(6))
        assertNull(ReadingPosition(5, 0, 5).validFor(5))
        assertNull(ReadingPosition(6, 0, 5).validFor(5))
        assertNull(ReadingPosition(-1, 0, 5).validFor(5))
        assertNull(ReadingPosition(2, -1, 5).validFor(5))
        assertNull(ReadingPosition(0, 0, -1).validFor(-1))
        assertNull(ReadingPosition(0, 0, 0).validFor(0))
    }

    // NFR-11: the recents index is written through a temporary file and a rename.

    @Test fun theIndexIsWrittenThroughATemporaryFileAndARename() {
        store.open("a.md", doc, nowMs = 1)
        store.savePosition(doc.sha256, position)
        val tmp = File(dir, "recents.json.tmp")
        // A crash after writing part of the temporary file and before the rename.
        tmp.writeText("[{\"sha256\":\"${doc.sha256}\",\"na")
        assertEquals(position, stored(doc.sha256)?.position)
        val unix = "unix" in FileSystems.getDefault().supportedFileAttributeViews()
        val before = if (unix) Files.getAttribute(recentsFile.toPath(), "unix:ino") else null
        val moved = ReadingPosition(topBlock = 2, topOffset = 7, blockCount = 3)
        store.savePosition(doc.sha256, moved)
        assertEquals(moved, stored(doc.sha256)?.position)
        assertFalse(tmp.exists())
        // A rename puts a new file in place; a rewrite in place would keep the same one.
        if (unix) assertNotEquals(before, Files.getAttribute(recentsFile.toPath(), "unix:ino"))
    }
}
