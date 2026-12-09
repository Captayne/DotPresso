// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import java.util.Locale

/** Provider-specific text identity; never treats an arbitrary app name as a provider. */
object NotificationRules {
    private val countSuffix = Regex("""\s+\(\d+\s+(?:Nachricht(?:en)?|messages?)\)$""", RegexOption.IGNORE_CASE)
    private val whatsAppStatus = setOf("überprüfe auf neue nachrichten", "checking for new messages",
        "check for new messages", "you may have new messages")

    // Keep ZWJ/ZWNJ, emoji tags and variation selectors. Removing every Cf character damages text.
    fun isDirectionalMark(ch: Char): Boolean = ch == '\u061c' || ch in '\u200e'..'\u200f' ||
        ch in '\u202a'..'\u202e' || ch in '\u2066'..'\u2069'

    fun withoutDirectionalMarks(text: String): String = text.filterNot(::isDirectionalMark)

    fun chat(source: NotificationSource, text: String): String =
        if (source.messenger == Messenger.WHATSAPP)
            countSuffix.replace(withoutDirectionalMarks(text).trim(), "").trim()
        else text

    /** Only unstructured app-brand status notices; real MessagingStyle senders are not rejected. */
    fun isWhatsAppStatus(source: NotificationSource, title: String, text: String): Boolean {
        if (source.messenger != Messenger.WHATSAPP) return false
        val name = withoutDirectionalMarks(title).trim().lowercase(Locale.ROOT)
        val body = withoutDirectionalMarks(text).trim().trimEnd('.', '…').trim().lowercase(Locale.ROOT)
        return name in setOf("whatsapp", "whatsapp business") && body in whatsAppStatus
    }

    fun prepare(raw: IncomingText, shortcutId: String?): IncomingText {
        if (raw.source.messenger != Messenger.WHATSAPP) return raw
        val name = chat(raw.source, raw.chat)
        // A notification key can change between individual and aggregate notifications.
        // Prefer Android's conversation shortcut. Without one, the normalized chat name is the fallback.
        val conversation = shortcutId?.takeIf(String::isNotBlank)?.let { "shortcut:$it" } ?: "chat:$name"
        return raw.copy(conversationId = conversation, chat = name,
            sender = withoutDirectionalMarks(raw.sender).trim(), text = withoutDirectionalMarks(raw.text),
            legacyFingerprint = raw.fingerprint())
    }
}

/** One-time identity migration must not replay old, already printed visible WhatsApp histories. */
data class CaptureWindows(val allSince: Long, val whatsAppSince: Long) {
    fun since(source: NotificationSource): Long =
        if (source.messenger == Messenger.WHATSAPP) maxOf(allSince, whatsAppSince) else allSince

    companion object {
        const val ALL_KEY = "capture-since"
        const val WHATSAPP_KEY = "whatsapp-message-identity-v2-since"

        fun load(now: Long, read: (String) -> Long, persist: (Map<String, Long>) -> Unit): CaptureWindows {
            require(now > 0)
            val savedAll = read(ALL_KEY)
            val savedWhatsApp = read(WHATSAPP_KEY)
            val all = savedAll.takeIf { it > 0 } ?: now
            val whatsApp = savedWhatsApp.takeIf { it > 0 } ?: maxOf(all, now)
            val changes = buildMap {
                if (savedAll <= 0) put(ALL_KEY, all)
                if (savedWhatsApp <= 0) put(WHATSAPP_KEY, whatsApp)
            }
            if (changes.isNotEmpty()) persist(changes)
            return CaptureWindows(all, whatsApp)
        }
    }
}

fun IncomingText.deduplicationFingerprint(): String {
    if (source.messenger != Messenger.WHATSAPP) return fingerprint()
    val account = (source as? AppSource)?.packageName ?: Messenger.WHATSAPP.packages.first()
    return "wa2:" + DurableOutbox.digest(listOf(account, conversationId,
        NotificationRules.chat(source, chat), NotificationRules.withoutDirectionalMarks(sender).trim(),
        NotificationRules.withoutDirectionalMarks(text), timestamp.toString()))
}
