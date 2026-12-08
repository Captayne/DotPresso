// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

/** Ordered logical print messages; each is then fragmented by the unchanged DP1 transport. */
object MessageParts {
    private const val BODY_BYTES = 11000
    private const val BODY_LINES = 300
    private val fenceLine = Regex("^ {0,3}(`{3,}|~{3,})(.*)$")
    data class Piece(val text: String, val continuation: String = "", val closing: String = "")

    fun split(text: String): List<Piece> {
        require(text.length <= 1048576) { "Message is too large." }
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        val pieces = mutableListOf<Piece>()
        var offset = 0
        var openFence = ""
        var openMarker = ""
        while (offset < normalized.length) {
            var end = offset; var bytes = 0; var lines = 0
            while (end < normalized.length) {
                val point = Character.codePointAt(normalized, end)
                val cost = when { point < 128 -> 1; point < 2048 -> 2; point < 65536 -> 3; else -> 4 }
                if (bytes + cost > BODY_BYTES || lines >= BODY_LINES) break
                bytes += cost; if (point == 10) lines++
                end += Character.charCount(point)
            }
            check(end > offset)
            if (end < normalized.length) {
                val newline = normalized.lastIndexOf('\n', end - 1)
                if (newline >= offset + (end - offset) / 2) end = newline + 1
                else {
                    var space = end - 1
                    while (space > offset + (end - offset) / 2 && !normalized[space].isWhitespace()) space--
                    if (space > offset + (end - offset) / 2) end = space + 1
                }
            }
            val chunk = normalized.substring(offset, end)
            val opening = openFence
            chunk.lineSequence().forEach { line ->
                val match = fenceLine.matchEntire(line) ?: return@forEach
                val marker = match.groupValues[1]
                if (openFence.isEmpty()) { openFence = line; openMarker = marker }
                else if (marker[0] == openMarker[0] && marker.length >= openMarker.length && match.groupValues[2].isBlank()) {
                    openFence = ""; openMarker = ""
                }
            }
            pieces.add(Piece(chunk, opening, if (end < normalized.length) openMarker else ""))
            offset = end
        }
        return pieces
    }

    fun payloads(text: String, header: String? = null, partLabel: String = "Part"): List<String> {
        val parts = split(text)
        return parts.mapIndexed { index, piece ->
            buildString {
                if (!header.isNullOrBlank()) append(header).append('\n')
                if (parts.size > 1) append('(').append(partLabel).append(' ').append(index + 1).append('/').append(parts.size).append(")\n")
                if (piece.continuation.isNotEmpty()) append(piece.continuation).append('\n')
                append(piece.text)
                if (piece.closing.isNotEmpty()) {
                    if (!endsWith("\n")) append('\n')
                    append(piece.closing)
                }
            }.also { require(it.toByteArray(Charsets.UTF_8).size <= 32768) }
        }
    }
}
