// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class RelayModelTest {
    private fun message(time: Long = 1000, text: String = "Hello", chat: String = "Alice",
                        source: Messenger = Messenger.WHATSAPP) =
        IncomingText(source, "conversation-1", chat, "Alice", text, time)
    private val allowed = SourceRule(enabled = true, chats = setOf("Alice"))

    @Test fun noSourceIsForwardedWithoutExplicitApproval() {
        assertTrue(LiveMessageFilter().consume(listOf(message()), SourceRule(), 0).isEmpty())
        assertTrue(LiveMessageFilter().consume(listOf(message()), SourceRule(enabled = true), 0).isEmpty())
    }

    @Test fun chatMatchingIsExactAndCaseInsensitive() {
        val filter = LiveMessageFilter()
        assertEquals(1, filter.consume(listOf(message(chat = " alice ")), allowed, 0).size)
        assertTrue(filter.consume(listOf(message(chat = "Alice's group")), allowed, 0).isEmpty())
    }

    @Test fun repeatedNotificationHistoryOnlyForwardsTheNewEntry() {
        val filter = LiveMessageFilter()
        val first = message()
        val second = message(2000, "Second message")
        assertEquals(listOf(first), filter.consume(listOf(first), allowed, 0))
        assertEquals(listOf(second), filter.consume(listOf(first, second), allowed, 0))
        assertTrue(filter.consume(listOf(first, second), allowed, 0).isEmpty())
    }

    @Test fun identicalTextWithANewMessageTimestampIsNotDropped() {
        val both = listOf(message(1000), message(2000))
        assertEquals(both, LiveMessageFilter().consume(both, allowed, 0))
    }

    @Test fun historyBeforeConnectionOrSourceActivationIsNotBackfilled() {
        val filter = LiveMessageFilter()
        val afterActivation = message(3000, "New")
        val rule = allowed.copy(enabledSince = 2500)
        assertEquals(listOf(afterActivation), filter.consume(
            listOf(message(1000), message(2000), afterActivation), rule, 1500))
    }

    @Test fun sourceIdentitySeparatesOtherwiseIdenticalMessages() {
        val texts = Messenger.entries.map { message(source = it) }
        assertEquals(texts, LiveMessageFilter().consume(texts, allowed, 0))
        assertEquals(Messenger.SIGNAL, Messenger.forPackage("org.thoughtcrime.securesms"))
        assertNull(Messenger.forPackage("com.unapproved.whatsapp"))
    }

    @Test fun notificationTextPreservesMarkdownWithoutAnOuterFence() {
        val printable = message(text = "# Heading\n![image](file:///private)\n\n**literal**").printableText()
        assertTrue(printable.startsWith("**WhatsApp·Alice · "))
        assertFalse(printable.startsWith("~~~"))
        assertFalse(printable.endsWith("\n~~~"))
        assertTrue(printable.endsWith("\n**literal**"))
        assertFalse(printable.contains("file:///private"))
    }

    @Test fun userCodeFencesRemainAvailableAndResourcesAreNeutralized() {
        val printable = message(text = "~~~\n```\n![image](file:///private)").printableText()
        assertEquals(1, printable.lines().count { it.trimStart().startsWith("~~~") })
        assertTrue(printable.contains("\\[Bild: image\\]"))
    }

    @Test fun compactHeadersKeepBoldDateAndIndependentOriginsForInterleavedMessages() {
        val first = message(chat = "Project room").copy(sender = "Alex Example Full Name")
        val other = message(source = Messenger.SIGNAL, text = "Another device")
        // The public header contract leaves the date delimiter spaced for existing receivers.
        val contract = Regex("^\\*\\*(.+?) · (\\d{2}\\.\\d{2}\\.)\\d{4} (\\d{2}:\\d{2})\\*\\*$")
        val bodies = listOf(first, other, first.copy(text = "Later reply"))
        val sources = bodies.map { text ->
            val payload = text.printableText()
            assertEquals(2, payload.lines().size)
            checkNotNull(contract.matchEntire(payload.lineSequence().first())).groupValues[1]
        }
        assertEquals(listOf("WhatsApp·Alex Example Full Name", "Signal·Alice", "WhatsApp·Alex Example Full Name"), sources)
        assertTrue(first.printableText(true).startsWith("**WhatsApp·Alex Example Full Name·Project room · "))
        assertTrue(message().printableText(true).startsWith("**WhatsApp·Alice · "))
    }

    @Test fun hidingTheGroupDoesNotChangeIdentityOrChatConsent() {
        val incoming = message(chat = "Project room")
        val config = AppConfig(rules = mapOf(Messenger.WHATSAPP to SourceRule(true, chats = setOf("Project room"))))
        val entry = OutboxItem("synthetic", config.outboxRoute(), incoming.printableText(), "WhatsApp", "Hello",
            incoming.timestamp, incoming.deduplicationFingerprint(), incoming.source.key, incoming.chat)
        assertFalse(incoming.printableText().contains("Project room"))
        assertTrue(incoming.printableText(true).contains("Project room"))
        assertTrue(entry.allowedBy(config))
        assertTrue(entry.allowedBy(config.copy(showChatInHeader = true)))
        assertFalse(entry.allowedBy(config.copy(rules = mapOf(Messenger.WHATSAPP to SourceRule(true, chats = setOf("Alice"))))))
        val queue = DurableOutbox({ null }, {})
        assertEquals(EnqueueResult.STORED, queue.enqueue(entry))
        assertEquals(EnqueueResult.DUPLICATE, queue.enqueue(entry.copy(text = incoming.printableText(true))))
        assertEquals(entry, queue.snapshot().single())
    }
}
