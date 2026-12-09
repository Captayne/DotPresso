// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

/** Text-only Messenger formatting. Never resolves a file, image, URL or provider attachment. */
object MessengerMarkdown {
    fun textOnly(text: String): String = protect(clean(text))
    private val pageCommand = Regex("""(?i)(?<!\\)\\(?:newpage|pagebreak)\b""")
    private val pageComment = Regex("""(?is)<!--\s*(?:pagebreak|newpage)\s*-->""")
    private val pageHtml = Regex("""(?is)<(?:div|p|br)\b[^>]*\b(?:page-break-(?:after|before)|break-(?:after|before))\s*:\s*(?:always|page|left|right|recto|verso)\b[^>]*>(?:[ \t]*</(?:div|p)\s*>)?""")
    private val resourceDirective = Regex("""(?i)(?<!\\):::[ \t]*(?:formular|form|daten|data)(?=[ \t\r\n]|$)""")
    private val url = Regex("""(?:[A-Za-z][A-Za-z0-9+.-]*://|mailto:)[^\s<>]+""")
    private val headerEscapes = "\\`*_{}[]()#+-.!|~>^".toSet()

    fun body(source: NotificationSource, text: String): String {
        val normalized = clean(text)
        return protect(if (source.messenger == Messenger.WHATSAPP) whatsapp(normalized) else normalized)
    }

    /** Reject raw printer controls and invisible bidi markers, preserving text/emoji joiners. */
    fun clean(text: String): String = text.replace("\r\n", "\n").replace('\r', '\n').filter {
        (it == '\n' || it == '\t' || it.code >= 32 && it.code !in 127..159) &&
            !NotificationRules.isDirectionalMark(it)
    }

    fun metadata(text: String): String = buildString {
        clean(text).replace('\n', ' ').replace('\t', ' ').take(200).forEach { char ->
            when {
                char == '<' -> append('‹') // Old Core does not support a backslash escape for HTML.
                char == '>' -> append('›')
                char in headerEscapes -> append('\\').append(char)
                else -> append(char)
            }
        }
    }

    /**
     * Defence for Core releases predating their own online filter. Apply throughout the
     * text, including nested quotes/divs and code examples: parsing scope must not hide a
     * resource or page directive from this guard. Only these specific constructs change.
     */
    private fun protect(text: String): String {
        var result = neutralizeImages(text)
        result = pageCommand.replace(result) { "\\" + it.value }
        result = pageComment.replace(result, ui("[Seitenumbruch entfernt]", "[Page break removed]"))
        result = pageHtml.replace(result, ui("[Seitenumbruch entfernt]", "[Page break removed]"))
        return resourceDirective.replace(result) { "\\" + it.value }
    }

    private fun neutralizeImages(text: String): String = buildString {
        var at = 0
        while (at < text.length) {
            if (text.startsWith("![", at)) {
                val label = text.indexOf(']', at + 2)
                val end = if (label >= 0 && text.getOrNull(label + 1) == '(') linkEnd(text, at + 1) else -1
                if (end >= 0) {
                    if (escaped(text, at)) deleteCharAt(length - 1)
                    val alt = metadata(text.substring(at + 2, label).substringBefore('|').trim())
                    append("\\[").append(ui("Bild", "Image")).append(if (alt.isEmpty()) "" else ": $alt").append("\\]")
                    at = end + 1; continue
                }
                if (!escaped(text, at)) append('\\')
            }
            append(text[at]); at++
        }
    }

    private fun escaped(text: String, at: Int): Boolean {
        var before = at - 1
        while (before >= 0 && text[before] == '\\') before--
        return (at - before - 1) % 2 == 1
    }

    private fun nextUnescaped(text: String, token: String, from: Int): Int {
        var at = text.indexOf(token, from)
        while (at >= 0 && escaped(text, at)) at = text.indexOf(token, at + token.length)
        return at
    }

    private fun linePrefix(text: String, at: Int): String =
        text.substring(text.lastIndexOf('\n', at - 1) + 1, at)

    private fun atBlockStart(text: String, at: Int): Boolean =
        linePrefix(text, at).all { it.isWhitespace() || it == '>' }

    private fun blockEnd(text: String, marker: String, from: Int): Int {
        var at = text.indexOf('\n', from)
        while (at >= 0) {
            val start = at + 1
            val end = text.indexOf('\n', start).let { if (it < 0) text.length else it }
            if (text.substring(start, end).trimStart(' ', '\t', '>').startsWith(marker)) return end
            at = if (end < text.length) end else -1
        }
        return text.length
    }

    private fun pairedStyle(text: String, from: Int, marker: Char): Int {
        if (from > 0 && text[from - 1].isLetterOrDigit()) return -1
        if (from + 1 >= text.length || text[from + 1].isWhitespace()) return -1
        var at = from + 1
        while (at < text.length && text[at] != '\n') {
            if (text[at] == '\\') { at += 2; continue }
            if (text[at] == '`' || text[at] == '$') {
                val token = if (text.startsWith("```", at)) "```" else text[at].toString()
                val end = nextUnescaped(text, token, at + token.length)
                if (end >= 0) { at = end + token.length; continue }
            }
            if (text[at] == marker && !text[at - 1].isWhitespace() &&
                text[at - 1] != marker && text.getOrNull(at + 1) != marker &&
                text.getOrNull(at + 1)?.isLetterOrDigit() != true) return at
            at++
        }
        return -1
    }

    private fun whatsapp(text: String, depth: Int = 0): String = if (depth >= 16) text else buildString {
        var at = 0
        while (at < text.length) {
            if (text.startsWith("\\(", at) || text.startsWith("\\[", at)) {
                val closing = if (text[at + 1] == '(') "\\)" else "\\]"
                val end = nextUnescaped(text, closing, at + 2)
                if (end >= 0) { append(text, at, end + 2); at = end + 2; continue }
            }
            if (text[at] == '\\' && at + 1 < text.length) {
                append(text, at, at + 2); at += 2; continue
            }
            if (text.startsWith("~~~", at) && atBlockStart(text, at)) {
                val end = blockEnd(text, "~~~", at + 3)
                append(text, at, end); at = end; continue
            }
            if (text.startsWith("```", at)) {
                val close = nextUnescaped(text, "```", at + 3)
                if (atBlockStart(text, at) && (close < 0 ||
                    text.substring(at + 3, close).contains('\n') && atBlockStart(text, close))) {
                    val end = blockEnd(text, "```", at + 3)
                    append(text, at, end); at = end; continue
                }
                if (close >= 0) {
                    val inside = text.substring(at + 3, close)
                    if ('\n' !in inside && '`' !in inside) append('`').append(inside).append('`')
                    else {
                        if (isNotEmpty() && last() != '\n') append('\n')
                        append("```\n").append(inside)
                        if (!inside.endsWith('\n')) append('\n')
                        append("```\n")
                    }
                    at = close + 3; continue
                }
            }
            if (text[at] == '`' || text[at] == '$') {
                val token = if (text.startsWith("$$", at)) "$$" else text[at].toString()
                val close = nextUnescaped(text, token, at + token.length)
                if (close >= 0) {
                    append(text, at, close + token.length); at = close + token.length; continue
                }
            }
            if (text[at] == '<' || text[at] == '[') {
                val end = if (text[at] == '<') text.indexOf('>', at + 1) else linkEnd(text, at)
                if (end >= 0) { append(text, at, end + 1); at = end + 1; continue }
            }
            val previous = text.getOrNull(at - 1)
            val address = if (previous == null || !previous.isLetterOrDigit() && previous !in "+.-")
                url.matchAt(text, at) else null
            if (address != null) { append(address.value); at = address.range.last + 1; continue }
            val char = text[at]
            if (char == '*' || char == '~') {
                if (text.getOrNull(at + 1) == char) {
                    var end = at + 2
                    while (text.getOrNull(end) == char) end++
                    append(text, at, end); at = end; continue
                }
                val close = pairedStyle(text, at, char)
                if (close >= 0) {
                    append(char).append(char).append(whatsapp(text.substring(at + 1, close), depth + 1))
                        .append(char).append(char)
                    at = close + 1; continue
                }
            }
            append(char); at++
        }
    }

    private fun linkEnd(text: String, from: Int): Int {
        val label = text.indexOf(']', from + 1)
        if (label < 0 || text.getOrNull(label + 1) != '(') return -1
        var depth = 1
        var at = label + 2
        while (at < text.length) {
            if (text[at] == '\\') { at += 2; continue }
            if (text[at] == '(') depth++
            if (text[at] == ')' && --depth == 0) return at
            at++
        }
        return -1
    }
}
