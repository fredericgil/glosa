// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import io.github.fredericgil.glosa.anchoring.AnnotatedCopy
import io.github.fredericgil.glosa.markdown.HiddenCharacters
import java.io.File

/**
 * docs/v0.2_spec.md NFR-33: the name another app gives a document is only text, never a path.
 * As the base of an export file name, everything up to its last `/` or `\` and every hidden
 * character are removed (decisions.md 2026-11-21 — Gap detected: a received file's name can
 * place the annotated copy outside its folder).
 */
object ExportName {
    fun base(name: String): String = HiddenCharacters.remove(name.substringAfterLast('/').substringAfterLast('\\'))

    /** The annotated copy's file name (v0.1 spec §3.5), from a safe base. */
    fun annotatedCopy(name: String): String = AnnotatedCopy.fileName(base(name))

    /** The file [name] directly inside [dir], or null if it would land anywhere else. */
    fun fileIn(dir: File, name: String): File? =
        File(dir, name).takeIf { it.canonicalFile.parentFile == dir.canonicalFile }
}
