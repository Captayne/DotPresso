// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Messenger(val title: String, val packages: Set<String>) {
    WHATSAPP("WhatsApp", setOf("com.whatsapp", "com.whatsapp.w4b")),
    SIGNAL("Signal", setOf("org.thoughtcrime.securesms")),
    THREEMA("Threema", setOf("ch.threema.app", "ch.threema.app.work", "ch.threema.app.libre")),
    TELEGRAM("Telegram", setOf("org.telegram.messenger", "org.telegram.messenger.web"));

    companion object {
        fun forPackage(packageName: String): Messenger? = entries.firstOrNull { packageName in it.packages }
    }
}

data class SourceRule(val enabled: Boolean = false, val allChats: Boolean = false,
                      val chats: Set<String> = emptySet(), val enabledSince: Long = 0) {
    fun allows(chat: String): Boolean = enabled && (allChats || chats.any {
        it.trim().lowercase(Locale.ROOT) == chat.trim().lowercase(Locale.ROOT)
    })
}

data class IncomingText(val source: Messenger, val conversationId: String, val chat: String,
                        val sender: String, val text: String, val timestamp: Long)

/** Deduplicates repeated notification histories; it never creates an offline backlog. */
class LiveMessageFilter(private val capacity: Int = 1024) {
    private val seen = LinkedHashSet<String>()
    init { require(capacity > 0) }

    @Synchronized fun consume(messages: List<IncomingText>, rule: SourceRule,
                              liveSince: Long): List<IncomingText> {
        return messages.filter { message ->
            val hash = MessageDigest.getInstance("SHA-256")
            listOf(message.source.name, message.conversationId, message.chat, message.sender,
                message.text, message.timestamp.toString()).forEach { field ->
                val bytes = field.toByteArray(Charsets.UTF_8)
                hash.update(java.nio.ByteBuffer.allocate(4).putInt(bytes.size).array())
                hash.update(bytes)
            }
            val id = hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            val fresh = seen.add(id)
            while (seen.size > capacity) seen.remove(seen.first())
            fresh && message.timestamp >= maxOf(liveSince, rule.enabledSince) &&
                message.text.isNotBlank() && rule.allows(message.chat)
        }
    }
}

fun IncomingText.printableText(): String {
    val time = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    fun singleLine(value: String) = value.replace('\r', ' ').replace('\n', ' ').take(200)
    val who = if (sender == chat) singleLine(sender) else "${singleLine(sender)} · ${singleLine(chat)}"
    val lines = ("${source.title} · $who · $time\n$text").replace("\r\n", "\n")
        .replace('\r', '\n').lines()
    // The existing receiver recognizes three-character fences, not variable-length fences.
    val fence = if (lines.any { it.trimStart().startsWith("~~~") } &&
        lines.none { it.trimStart().startsWith("```") }) "```" else "~~~"
    val literal = lines.joinToString("\n") { if (it.trimStart().startsWith(fence)) "\\$it" else it }
    return "$fence\n$literal\n$fence"
}
