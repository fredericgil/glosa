// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** docs/v0.2_spec.md NFR-33: a received name never places an export file outside the export folder. */
class ExportNameTest {
    private val root = Files.createTempDirectory("glosa").toFile()
    private val exports = File(root, "exports").apply { mkdirs() }

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    @Test
    fun aNameWithAPathGivesAFileInsideTheExportFolder() {
        listOf(
            "../../files/documents/x.json" to "x.review.json",
            "..\\..\\files\\x.md" to "x.review.md",
            "/data/data/other/notes.md" to "notes.review.md",
            ".." to "..review.",
            "." to "..review.md",
            "dir/" to ".review.md",
        ).forEach { (received, expected) ->
            val name = ExportName.annotatedCopy(received)
            assertEquals(expected, name, received)
            val file = ExportName.fileIn(exports, name)
            assertEquals(exports.canonicalFile, file?.canonicalFile?.parentFile, received)
        }
    }

    @Test
    fun hiddenCharactersAreRemovedFromTheBase() {
        assertEquals("notes.review.md", ExportName.annotatedCopy("no​tes‮.md"))
        assertEquals("a.review.md", ExportName.annotatedCopy("a\u0000.md"))
    }

    @Test
    fun aFileOutsideTheFolderIsRefused() {
        assertNull(ExportName.fileIn(exports, "../x.md"))
        assertNull(ExportName.fileIn(exports, "sub/x.md"))
        assertNull(ExportName.fileIn(exports, ".."))
    }
}
