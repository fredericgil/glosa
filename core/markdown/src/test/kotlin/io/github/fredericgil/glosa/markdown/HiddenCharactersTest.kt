// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** docs/v0.2_spec.md Definitions (hidden character), FR-49 and NFR-33. */
class HiddenCharactersTest {
    @Test
    fun theSpaceAndVisibleLettersAreNotHidden() {
        listOf(' ', 'a', 'Z', '0', '/', 'ñ', 'а', '@').forEach { assertFalse(HiddenCharacters.isHidden(it.code), "$it") }
    }

    @Test
    fun everyCategoryOfTheDefinitionIsHidden() {
        mapOf(
            0x0000 to "Cc", 0x007F to "Cc", 0x0085 to "Cc",
            0x200B to "Cf", 0x202E to "Cf", 0x2066 to "Cf", 0xFEFF to "Cf", 0xE0001 to "Cf",
            0x2028 to "Zl", 0x2029 to "Zp",
            0x00A0 to "Zs", 0x2000 to "Zs", 0x3000 to "Zs", 0x202F to "Zs",
            0x3164 to "default ignorable", 0x115F to "default ignorable", 0xFE00 to "default ignorable",
            0x034F to "default ignorable", 0x1BCA0 to "default ignorable", 0xE0FFF to "default ignorable",
        ).forEach { (cp, kind) -> assertTrue(HiddenCharacters.isHidden(cp), "U+%04X %s".format(cp, kind)) }
    }

    @Test
    fun showUsesFourToSixHexDigits() {
        assertEquals("a<U+0009>b<U+200B>c<U+E0041>", HiddenCharacters.show("a\tb​c󠁁"))
    }

    @Test
    fun removeDropsOnlyHiddenCharacters() {
        assertEquals("notes v2.md", HiddenCharacters.remove("no​tes‮ v2\u0000.md"))
    }
}
