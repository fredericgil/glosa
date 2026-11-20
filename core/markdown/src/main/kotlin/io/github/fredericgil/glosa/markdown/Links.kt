// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import java.net.IDN

/** What a tap on a link may lead to (docs/v0.2_spec.md FR-11, FR-41, FR-47 to FR-51). */
sealed interface LinkTarget {
    /**
     * An address Glosa may hand to another app once the reviewer confirms dialog D4.
     * [uri] is what gets opened; [shown] is what D4 displays, with a non-ASCII host in its
     * ASCII form and invisible or direction-changing characters as visible codes.
     * [realHost] is set when a web address has a user part before the host (`user@host`):
     * the host it really goes to, for warning W1 (FR-51).
     */
    data class Open(val uri: String, val shown: String, val realHost: String? = null) : LinkTarget

    /** Anything else: relative paths, `#headings`, other schemes, malformed addresses (message M6). */
    data object Refused : LinkTarget
}

object Links {
    private val SCHEME = Regex("^([A-Za-z][A-Za-z0-9+.-]*):")

    fun classify(destination: String?): LinkTarget {
        val d = destination?.trim().orEmpty()
        val scheme = SCHEME.find(d)?.groupValues?.get(1)?.lowercase() ?: return LinkTarget.Refused
        val rest = d.substring(scheme.length + 1)
        return when (scheme) {
            "http", "https" -> web(scheme, rest)
            "mailto" -> mail(rest)
            else -> LinkTarget.Refused
        }
    }

    /** `scheme://[userinfo@]host[:port][path][?query][#fragment]`, with a non-empty host. */
    private fun web(scheme: String, rest: String): LinkTarget {
        if (!rest.startsWith("//")) return LinkTarget.Refused
        val afterSlashes = rest.substring(2)
        val authorityEnd = afterSlashes.indexOfAny(charArrayOf('/', '?', '#')).let { if (it < 0) afterSlashes.length else it }
        val authority = afterSlashes.substring(0, authorityEnd)
        val tail = afterSlashes.substring(authorityEnd)
        val at = authority.lastIndexOf('@')
        val userInfo = if (at >= 0) authority.substring(0, at + 1) else ""
        val hostPort = authority.substring(at + 1)
        val colon = hostPort.lastIndexOf(':')
        val host = if (colon >= 0 && !hostPort.endsWith("]")) hostPort.substring(0, colon) else hostPort
        val port = hostPort.substring(host.length)
        if (port.isNotEmpty() && !port.substring(1).all(Char::isDigit)) return LinkTarget.Refused
        val asciiHost = asciiHost(host) ?: return LinkTarget.Refused
        val uri = "$scheme://$userInfo$asciiHost$port$tail"
        return LinkTarget.Open(uri, visible(uri), realHost = if (userInfo.isNotEmpty()) visible(asciiHost) else null)
    }

    /** Only the address is kept; subject, body, attachments and copies are dropped. */
    private fun mail(rest: String): LinkTarget {
        val address = rest.substringBefore('?').substringBefore('#')
        val at = address.lastIndexOf('@')
        if (at <= 0 || at == address.length - 1 || address.any { it == ',' || it.isWhitespace() }) return LinkTarget.Refused
        val domain = asciiHost(address.substring(at + 1)) ?: return LinkTarget.Refused
        val uri = "mailto:" + address.substring(0, at + 1) + domain
        return LinkTarget.Open(uri, visible(uri))
    }

    /** The host in ASCII (IDNA), or null if it is empty or not a valid host name. */
    private fun asciiHost(host: String): String? {
        if (host.isEmpty() || host.any { it.isWhitespace() }) return null
        if (host.startsWith("[") && host.endsWith("]")) return host
        return try {
            IDN.toASCII(host, IDN.ALLOW_UNASSIGNED).lowercase().takeIf { it.isNotEmpty() }
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /** Invisible and direction-changing characters become `<U+XXXX>` so D4 shows them. */
    fun visible(s: String): String = buildString {
        var i = 0
        while (i < s.length) {
            val cp = s.codePointAt(i)
            val type = Character.getType(cp)
            if (type == Character.FORMAT.toInt() || type == Character.CONTROL.toInt()) {
                append("<U+").append(Integer.toHexString(cp).uppercase().padStart(4, '0')).append('>')
            } else {
                appendCodePoint(cp)
            }
            i += Character.charCount(cp)
        }
    }
}
