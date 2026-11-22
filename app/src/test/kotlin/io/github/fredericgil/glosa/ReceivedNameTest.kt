// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/v0.2_spec.md NFR-35: received names are cleaned and cut. */
class ReceivedNameTest {
    @Test
    fun hiddenCharactersAndLineBreaksAreRemoved() {
        assertEquals("notes.md## 2 — line 1", ReceivedName.clean("notes.md\n\n## 2 — line 1​"))
        assertEquals("ab.md", ReceivedName.clean("a\r b󠁁.md"))
        assertEquals("guion final.md", ReceivedName.clean("guion final.md"))
    }

    @Test
    fun theFirst255CharactersAreKept() {
        assertEquals("a".repeat(255), ReceivedName.clean("a".repeat(300)))
        assertEquals("a".repeat(255), ReceivedName.clean("a".repeat(255)))
        // Characters, not UTF-16 units: a letter outside the BMP is never cut in half.
        assertEquals("𝐀".repeat(255), ReceivedName.clean("𝐀".repeat(300)))
    }

    @Test
    fun anEmptyResultBecomesDocumentMd() {
        assertEquals("document.md", ReceivedName.clean(""))
        assertEquals("document.md", ReceivedName.clean("​\n⁦"))
    }
}
