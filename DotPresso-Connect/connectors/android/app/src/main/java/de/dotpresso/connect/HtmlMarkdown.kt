// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import java.net.URI

/** Local, text-only DOM conversion. Never fetches a URL, image, stylesheet or file. */
object HtmlMarkdown {
    const val MAX_INPUT_CHARS = 1048576
    private val blocks = setOf("p", "div", "section", "article", "header", "footer", "main", "address",
        "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li", "blockquote", "pre", "table", "hr", "dl", "dt", "dd")
    private val omitted = setOf("head", "script", "style", "title", "template", "noscript", "img", "svg", "canvas", "iframe", "object")
    private data class Block(val value: String, val list: Boolean = false)
    private data class Style(val bold: Boolean = false, val italic: Boolean = false,
        val underline: Boolean = false, val strike: Boolean = false) {
        fun markers() = buildList {
            if (bold) add("**" to "**")
            if (italic) add("*" to "*")
            if (underline) add("<u>" to "</u>")
            if (strike) add("~~" to "~~")
        }
    }

    fun convert(html: String): String {
        require(html.length <= MAX_INPUT_CHARS) { "Shared HTML is too large." }
        val body = Jsoup.parse(html).body()
        return join(children(body, Style(), 0, 0)).trim()
    }

    fun plain(html: String): String {
        require(html.length <= MAX_INPUT_CHARS)
        val body = Jsoup.parse(html).body()
        body.getAllElements().toList().filter(::hidden).forEach { it.remove() }
        return body.text()
    }

    private fun css(e: Element) = e.attr("style").split(';').mapNotNull {
        val pair = it.split(':', limit = 2)
        if (pair.size == 2) pair[0].trim().lowercase() to pair[1].trim().lowercase() else null
    }.toMap()

    private fun hidden(e: Element): Boolean {
        val css = css(e)
        return e.normalName() in omitted || e.hasAttr("hidden") || e.attr("aria-hidden") == "true" ||
            css["display"] == "none" || css["visibility"] == "hidden" || css["mso-list"] == "ignore"
    }

    private fun style(e: Element, inherited: Style): Style {
        val c = css(e); val tag = e.normalName()
        val weight = c["font-weight"]
        val decoration = c["text-decoration"] ?: c["text-decoration-line"]
        return Style(
            when { weight in setOf("normal", "lighter") -> false
                weight?.toIntOrNull() != null -> weight.toInt() >= 600
                weight in setOf("bold", "bolder") || tag in setOf("b", "strong") -> true
                else -> inherited.bold },
            when { c["font-style"] == "normal" -> false
                c["font-style"] in setOf("italic", "oblique") || tag in setOf("i", "em", "cite") -> true
                else -> inherited.italic },
            if (decoration != null) "underline" in decoration else tag in setOf("u", "ins") || inherited.underline,
            if (decoration != null) "line-through" in decoration else tag in setOf("s", "strike", "del") || inherited.strike)
    }

    private fun escaped(text: String): String = buildString {
        text.forEach { ch -> when {
            ch == '<' -> append('‹')
            ch == '>' -> append('›')
            ch in "\\`*_{}[]()#+-.!|~" -> { append('\\'); append(ch) }
            else -> append(ch)
        } }
    }

    private class Inline {
        private val out = StringBuilder()
        private var active = emptyList<Pair<String, String>>()
        private var spaces = ""
        fun append(value: String, style: Style, raw: Boolean = false) {
            val text = if (raw) value else value.replace(Regex("[\\s\\u00a0]+"), " ")
            val core = text.trim()
            if (core.isEmpty()) { if (text.isNotEmpty()) spaces = if ('\n' in text) "\n" else " "; return }
            val next = style.markers()
            val same = active.zip(next).takeWhile { it.first == it.second }.size
            for (i in active.lastIndex downTo same) out.append(active[i].second)
            val leading = text.takeWhile(Char::isWhitespace)
            out.append(spaces)
            if (spaces.isEmpty()) out.append(leading)
            for (i in same until next.size) out.append(next[i].first)
            out.append(if (raw) core else escaped(core))
            active = next
            spaces = text.takeLastWhile(Char::isWhitespace)
        }
        fun line() { append("<br>", Style(), true) }
        fun finish(): String {
            for (marker in active.asReversed()) out.append(marker.second)
            active = emptyList()
            return out.toString().trim()
        }
    }

    private fun inline(nodes: List<Node>, inherited: Style, depth: Int): String {
        val writer = Inline()
        fun walk(node: Node, flags: Style, level: Int) {
            when (node) {
                is TextNode -> writer.append(node.wholeText, flags)
                is Element -> {
                    if (hidden(node)) return
                    val next = style(node, flags)
                    if (level > 100) { writer.append(node.text(), next); return }
                    when (node.normalName()) {
                        "br" -> writer.line()
                        "code", "kbd", "samp" -> {
                            val text = node.wholeText().replace('\n', ' ').trim()
                            val ticks = "`".repeat(maxOf(1, Regex("`+").findAll(text).maxOfOrNull { it.value.length + 1 } ?: 1))
                            val pad = if (text.startsWith('`') || text.endsWith('`')) " " else ""
                            if (text.isNotEmpty()) writer.append(ticks + pad + text + pad + ticks, next, true)
                        }
                        "a" -> {
                            val label = inline(node.childNodes(), next, level + 1)
                            val url = safeLink(node.attr("href"))
                            writer.append(if (url != null && label.isNotBlank()) "[$label]($url)" else label, Style(), true)
                        }
                        "sup", "sub" -> {
                            val content = inline(node.childNodes(), next, level + 1)
                            val tag = node.normalName()
                            writer.append("<$tag>$content</$tag>", Style(), true)
                        }
                        else -> node.childNodes().forEach { walk(it, next, level + 1) }
                    }
                }
            }
        }
        nodes.forEach { walk(it, inherited, depth) }
        return writer.finish()
    }

    fun safeLink(value: String): String? = runCatching {
        val url = value.trim()
        require(url.none { it.code < 32 || it.code == 127 })
        val parsed = URI(url.replace(" ", "%20"))
        require(parsed.scheme?.lowercase() in setOf("http", "https", "mailto"))
        if (parsed.scheme.lowercase() != "mailto") require(!parsed.host.isNullOrBlank())
        url.replace(" ", "%20").replace("(", "%28").replace(")", "%29").replace("<", "%3C").replace(">", "%3E")
    }.getOrNull()

    private fun children(parent: Element, flags: Style, indent: Int, depth: Int): List<Block> {
        if (depth > 100) return listOf(Block(escaped(parent.text())))
        val result = mutableListOf<Block>(); val pending = mutableListOf<Node>()
        fun flush() {
            inline(pending, flags, depth).takeIf(String::isNotBlank)?.let { result.add(Block(it)) }
            pending.clear()
        }
        parent.childNodes().forEach { node ->
            if (node is Element && node.normalName() in blocks) {
                flush(); result += block(node, flags, indent, depth + 1)
            } else pending += node
        }
        flush()
        return result
    }

    private fun block(e: Element, inherited: Style, indent: Int, depth: Int): List<Block> {
        if (hidden(e)) return emptyList()
        val tag = e.normalName(); val flags = style(e, inherited)
        if (depth > 100) return listOf(Block(escaped(e.text())))
        return when {
            tag.matches(Regex("h[1-6]")) -> listOf(Block("#".repeat(tag[1].digitToInt()) + " " + inline(e.childNodes(), flags, depth)))
            tag == "hr" -> listOf(Block("---"))
            tag == "pre" -> {
                val value = e.wholeText().replace("\r\n", "\n").replace('\r', '\n').trim('\n')
                val fence = "`".repeat(maxOf(3, Regex("`+").findAll(value).maxOfOrNull { it.value.length + 1 } ?: 3))
                if (value.isBlank()) emptyList() else listOf(Block("$fence\n$value\n$fence"))
            }
            tag == "blockquote" -> listOf(Block(join(children(e, flags, indent, depth)).lines().joinToString("\n") { "> $it" }))
            tag in setOf("ul", "ol") -> {
                var number = e.attr("start").toIntOrNull() ?: 1
                e.children().filter { it.normalName() == "li" }.map { li ->
                    val body = join(children(li, style(li, flags), indent + 1, depth + 1), true)
                    val marker = if (tag == "ol") "${number++}." else "-"
                    val lines = body.lines()
                    Block("  ".repeat(indent) + marker + " " + lines.firstOrNull().orEmpty() +
                        lines.drop(1).joinToString("") { line -> "\n" + if (line.startsWith("  ")) line else "  ".repeat(indent + 1) + line }, true)
                }
            }
            tag == "table" -> table(e, flags, indent, depth)
            else -> {
                val content = children(e, flags, indent, depth)
                val wordList = Regex("(?i)mso-list\\s*:[^;]*?level(\\d+)").find(e.attr("style"))
                val heading = when { e.classNames().any { it.equals("MsoTitle", true) } -> "# "
                    e.classNames().any { it.equals("MsoSubtitle", true) } -> "## " else -> "" }
                val wordMarker = e.getElementsByTag("span").firstOrNull { css(it)["mso-list"] == "ignore" }
                    ?.text()?.trim()?.takeIf { it.matches(Regex("\\d+[.)]")) } ?: "-"
                when { wordList != null -> listOf(Block("  ".repeat((wordList.groupValues[1].toIntOrNull() ?: 1).coerceIn(1, 16) - 1) + "$wordMarker " + join(content), true))
                    heading.isNotEmpty() -> listOf(Block(heading + join(content).replace('\n', ' ')))
                    else -> content }
            }
        }.filter { it.value.isNotBlank() }
    }

    private fun table(e: Element, flags: Style, indent: Int, depth: Int): List<Block> {
        val rows = e.select("tr").filter { it.parents().firstOrNull { p -> p.normalName() == "table" } === e }.map { row ->
            row.children().filter { it.normalName() in setOf("td", "th") }.map { cell ->
                val flattened = cell.clone()
                flattened.select("table").forEach { nested -> nested.replaceWith(TextNode(nested.text())) }
                join(children(flattened, style(cell, flags), indent, depth + 1)).replace("\n", "<br>")
            }
        }.filter { row -> row.any(String::isNotBlank) }
        val columns = rows.maxOfOrNull { it.size } ?: return emptyList()
        if (columns == 1) return rows.map { Block(it.firstOrNull().orEmpty()) }
        fun line(row: List<String>) = "| " + (row + List(columns - row.size) { "" }).joinToString(" | ") { it.ifBlank { " " } } + " |"
        return listOf(Block((listOf(line(rows.first()), "|" + List(columns) { "---" }.joinToString("|") + "|") + rows.drop(1).map(::line)).joinToString("\n")))
    }

    private fun join(blocks: List<Block>, insideList: Boolean = false): String = buildString {
        var previousList = false
        blocks.forEach { block ->
            if (isNotEmpty()) append(if (previousList && block.list || insideList && (previousList || block.list)) "\n" else "\n\n")
            append(block.value); previousList = block.list
        }
    }
}
