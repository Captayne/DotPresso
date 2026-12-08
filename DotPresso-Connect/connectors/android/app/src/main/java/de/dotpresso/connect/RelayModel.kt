// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

interface NotificationSource {
    val title: String
    val key: String
    val fingerprintSource: String
    val messenger: Messenger?
}

enum class Messenger(override val title: String, val packages: Set<String>) : NotificationSource {
    WHATSAPP("WhatsApp", setOf("com.whatsapp", "com.whatsapp.w4b")),
    SIGNAL("Signal", setOf("org.thoughtcrime.securesms")),
    THREEMA("Threema", setOf("ch.threema.app", "ch.threema.app.work", "ch.threema.app.libre")),
    TELEGRAM("Telegram", setOf("org.telegram.messenger", "org.telegram.messenger.web"));

    override val key: String get() = name
    override val fingerprintSource: String get() = name
    override val messenger: Messenger get() = this

    companion object {
        fun forPackage(packageName: String): Messenger? = entries.firstOrNull { packageName in it.packages }
    }
}

/** A package is the consent boundary; labels are display metadata, never identifiers. */
data class AppSource(val packageName: String, override val title: String) : NotificationSource {
    init { require(packageName.length in 1..255 && packageName.matches(Regex("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)*"))) }
    override val key: String get() = "app:$packageName"
    override val messenger: Messenger? get() = Messenger.forPackage(packageName)
    // Keep pre-0.6 Messenger fingerprints so an update cannot replay visible old histories.
    override val fingerprintSource: String get() = messenger?.name ?: key
}

data class AppRule(val label: String, val rule: SourceRule = SourceRule(allChats = true))

data class SourceRule(val enabled: Boolean = false, val allChats: Boolean = false,
                      val chats: Set<String> = emptySet(), val enabledSince: Long = 0) {
    fun allows(chat: String): Boolean = enabled && (allChats || chats.any {
        it.trim().lowercase(Locale.ROOT) == chat.trim().lowercase(Locale.ROOT)
    })
}

data class IncomingText(val source: NotificationSource, val conversationId: String, val chat: String,
                        val sender: String, val text: String, val timestamp: Long)

/** Deduplicates repeated notification histories; it never creates an offline backlog. */
class LiveMessageFilter(private val capacity: Int = 1024) {
    private val seen = LinkedHashSet<String>()
    init { require(capacity > 0) }

    @Synchronized fun consume(messages: List<IncomingText>, rule: SourceRule,
                              liveSince: Long): List<IncomingText> {
        return messages.filter { message ->
            val hash = MessageDigest.getInstance("SHA-256")
            listOf(message.source.fingerprintSource, message.conversationId, message.chat, message.sender,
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

fun printableHeader(service: String, name: String, timestamp: Long, chat: String = name): String {
    val time = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    fun singleLine(value: String) = MessengerMarkdown.metadata(value)
    val who = if (name == chat) singleLine(name) else "${singleLine(name)} · ${singleLine(chat)}"
    return "**${singleLine(service)} · $who · $time**"
}

fun IncomingText.printableText(): String = printableHeader(source.title, sender, timestamp, chat) +
    "\n" + MessengerMarkdown.body(source, text)
