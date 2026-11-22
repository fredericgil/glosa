// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import java.net.IDN

/** What a tap on a link may lead to (docs/v0.2_spec.md FR-11, FR-41, FR-47 to FR-51, FR-64). */
sealed interface LinkTarget {
    /**
     * An openable link (spec Definitions), which Glosa hands to another app once the reviewer
     * confirms dialog D4. [uri] is what gets opened; [shown] is what D4 displays, the same address
     * with each hidden character as a visible code (FR-49). [realHost] is set when a web address
     * has a user part before the host (`user@host`): the host it really goes to, for warning W1
     * (FR-51). [hidden] is true when the address holds a hidden character, for warning W2 (FR-64).
     */
    data class Open(
        val uri: String,
        val shown: String,
        val realHost: String? = null,
        val hidden: Boolean = false,
    ) : LinkTarget

    /** Anything else: relative paths, `#headings`, other schemes, malformed addresses (message M6). */
    data object Refused : LinkTarget
}

/**
 * The spec's Definitions of an openable link, applied so that the address D4 shows is the one the
 * browser opens (decisions.md 2026-11-21 — Gap detected: a link's host is checked more loosely
 * than FR-41 says).
 */
object Links {
    private val SCHEME = Regex("^([A-Za-z][A-Za-z0-9+.-]*):")
    private val LABEL = Regex("[a-z0-9_-]+")
    private val PORT = Regex(":[0-9]+")
    private val IPV4_PART = Regex("0|[1-9][0-9]{0,2}")
    private val IPV6_PIECE = Regex("[0-9a-f]{1,4}")

    /** Definitions, Email address: groups of ASCII letters, digits and ``!#$&'*+-/=^_`{|}~``, separated by single dots. */
    private val LOCAL_PART = Regex("[A-Za-z0-9!#$&'*+/=^_`{|}~-]+(\\.[A-Za-z0-9!#$&'*+/=^_`{|}~-]+)*")

    /** Definitions, Openable link: a longer target would freeze D4 and is too long to hand to another app. */
    const val MAX_LENGTH = 8_192

    /** Each can add a second recipient: space, tab, the line breaks (Unicode UAX #14 BK, CR, LF, NL), comma, semicolon, `%`. */
    private const val MAIL_FORBIDDEN = " \t\n\r\u000B\u000C\u0085  ,;%"

    fun classify(destination: String?): LinkTarget {
        val d = destination?.trim().orEmpty()
        if (d.codePointCount(0, d.length) > MAX_LENGTH) return LinkTarget.Refused
        val scheme = SCHEME.find(d)?.groupValues?.get(1)?.lowercase() ?: return LinkTarget.Refused
        val rest = d.substring(scheme.length + 1)
        return when (scheme) {
            "http", "https" -> web(scheme, rest)
            "mailto" -> mail(rest)
            else -> LinkTarget.Refused
        }
    }

    /** Web address: `scheme://[user part@]valid host[:digits][path][?query][#fragment]`. */
    private fun web(scheme: String, rest: String): LinkTarget {
        if (!rest.startsWith("//")) return LinkTarget.Refused
        val afterSlashes = rest.substring(2)
        val authorityEnd = afterSlashes.indexOfAny(charArrayOf('/', '?', '#')).let { if (it < 0) afterSlashes.length else it }
        val authority = afterSlashes.substring(0, authorityEnd)
        // Browsers read `\` as `/`: the host they open would not be the one D4 shows.
        if ('\\' in authority) return LinkTarget.Refused
        val tail = afterSlashes.substring(authorityEnd)
        val at = authority.lastIndexOf('@')
        val userPart = if (at >= 0) authority.substring(0, at + 1) else ""
        val hostPort = authority.substring(at + 1)
        val portStart = if (hostPort.startsWith("[")) hostPort.indexOf(']') + 1 else hostPort.lastIndexOf(':')
        val host = if (portStart > 0) hostPort.substring(0, portStart) else hostPort
        val port = hostPort.substring(host.length)
        if (port.isNotEmpty() && !PORT.matches(port)) return LinkTarget.Refused
        val asciiHost = validHost(host) ?: return LinkTarget.Refused
        return open("$scheme://$userPart$asciiHost$port$tail", realHost = asciiHost.takeIf { userPart.isNotEmpty() })
    }

    /** Email address: one address up to the first `?` or `#`; subject, body, attachments and copies are dropped (FR-47). */
    private fun mail(rest: String): LinkTarget {
        val address = rest.substringBefore('?').substringBefore('#')
        if (address.any { it in MAIL_FORBIDDEN }) return LinkTarget.Refused
        val at = address.lastIndexOf('@')
        // The local part holds no second `@`, no `<` or `>` and no quotes, which an email app may read as another address.
        if (at <= 0 || !LOCAL_PART.matches(address.substring(0, at))) return LinkTarget.Refused
        val domain = validHost(address.substring(at + 1)) ?: return LinkTarget.Refused
        return open("mailto:" + address.substring(0, at + 1) + domain)
    }

    private fun open(uri: String, realHost: String? = null) =
        LinkTarget.Open(uri, HiddenCharacters.show(uri), realHost, hidden = HiddenCharacters.contains(uri))

    /**
     * The host in its ASCII form (FR-48, IDNA 2003) and in lower case (FR-50), or null if it is not
     * a valid host: a domain name, an IPv4 address, or an IPv6 address in brackets without a zone.
     */
    private fun validHost(host: String): String? {
        if (host.startsWith("[")) {
            if (!host.endsWith("]")) return null
            val inner = host.substring(1, host.length - 1).lowercase()
            return if (isIpv6(inner)) "[$inner]" else null
        }
        if (host.isEmpty()) return null
        val ascii = try {
            IDN.toASCII(host, IDN.ALLOW_UNASSIGNED).lowercase()
        } catch (_: IllegalArgumentException) {
            return null
        }
        return ascii.takeIf { isDomain(it) || isIpv4(it) }
    }

    /** Labels of `a`–`z`, digits, `-` and `_`, separated by single dots; the last label starts with a letter. */
    private fun isDomain(s: String): Boolean {
        val labels = s.split('.')
        return labels.all { LABEL.matches(it) } && labels.last().first() in 'a'..'z'
    }

    /** Four decimal numbers from 0 to 255, no leading zeros. */
    private fun isIpv4(s: String): Boolean {
        val parts = s.split('.')
        return parts.size == 4 && parts.all { IPV4_PART.matches(it) && it.toInt() <= 255 }
    }

    /** RFC 4291 text form, lower case: eight pieces, or fewer with one `::`; the last two may be an IPv4 address. */
    private fun isIpv6(s: String): Boolean {
        val gap = s.indexOf("::")
        if (gap >= 0 && s.indexOf("::", gap + 1) >= 0) return false
        val pieces = if (gap < 0) s.split(':') else pieces(s.substring(0, gap)) + pieces(s.substring(gap + 2))
        val ipv4 = pieces.lastOrNull()?.takeIf { '.' in it }
        if (ipv4 != null && !isIpv4(ipv4)) return false
        val hex = if (ipv4 != null) pieces.dropLast(1) else pieces
        if (!hex.all { IPV6_PIECE.matches(it) }) return false
        val count = hex.size + if (ipv4 != null) 2 else 0
        return if (gap >= 0) count <= 7 else count == 8
    }

    private fun pieces(s: String): List<String> = if (s.isEmpty()) emptyList() else s.split(':')
}
