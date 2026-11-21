// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

/**
 * Hidden characters (docs/v0.2_spec.md, Definitions; FR-49, FR-64, NFR-33): Unicode general
 * category Cc, Cf, Zl, Zp, or Zs other than the space U+0020, or the property
 * Default_Ignorable_Code_Point. `java.lang.Character` has no such property, so the list below
 * copies Unicode's DerivedCoreProperties.txt; an instrumented test compares it with the phone's
 * ICU data.
 */
object HiddenCharacters {
    /** Default_Ignorable_Code_Point, as inclusive ranges. */
    val DEFAULT_IGNORABLE: List<IntRange> = listOf(
        0x00AD..0x00AD, 0x034F..0x034F, 0x061C..0x061C, 0x115F..0x1160, 0x17B4..0x17B5,
        0x180B..0x180F, 0x200B..0x200F, 0x202A..0x202E, 0x2060..0x206F, 0x3164..0x3164,
        0xFE00..0xFE0F, 0xFEFF..0xFEFF, 0xFFA0..0xFFA0, 0xFFF0..0xFFF8, 0x1BCA0..0x1BCA3,
        0x1D173..0x1D17A, 0xE0000..0xE0FFF,
    )

    private val HIDDEN_TYPES = setOf(
        Character.CONTROL, Character.FORMAT, Character.LINE_SEPARATOR,
        Character.PARAGRAPH_SEPARATOR, Character.SPACE_SEPARATOR,
    ).map(Byte::toInt).toSet()

    fun isDefaultIgnorable(codePoint: Int): Boolean = DEFAULT_IGNORABLE.any { codePoint in it }

    fun isHidden(codePoint: Int): Boolean =
        codePoint != 0x20 && (Character.getType(codePoint) in HIDDEN_TYPES || isDefaultIgnorable(codePoint))

    fun contains(s: String): Boolean = s.codePoints().anyMatch(::isHidden)

    /** FR-49: each hidden character becomes `<U+XXXX>`, four to six hexadecimal digits. */
    fun show(s: String): String = map(s) { cp -> append("<U+").append(Integer.toHexString(cp).uppercase().padStart(4, '0')).append('>') }

    /** NFR-33: the text without its hidden characters. */
    fun remove(s: String): String = map(s) {}

    private inline fun map(s: String, hidden: StringBuilder.(Int) -> Unit): String = buildString(s.length) {
        var i = 0
        while (i < s.length) {
            val cp = s.codePointAt(i)
            if (isHidden(cp)) hidden(cp) else appendCodePoint(cp)
            i += Character.charCount(cp)
        }
    }
}
