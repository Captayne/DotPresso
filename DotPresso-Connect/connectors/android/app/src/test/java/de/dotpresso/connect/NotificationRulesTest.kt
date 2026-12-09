// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class NotificationRulesTest {
    private val source = AppSource("com.whatsapp", "WhatsApp")
    private fun raw(chat: String = "Project (3 Nachrichten)", time: Long = 100,
                    text: String = "Message", key: String = "old-notification-key") =
        IncomingText(source, key, chat, "Alex", text, time)

    @Test fun changingCounterAndNotificationKeyDoNotChangeMessageIdentity() {
        val first = NotificationRules.prepare(raw(chat = "\u200eProject (3 Nachrichten)"), null)
        val next = NotificationRules.prepare(raw(chat = "Project (4 Nachrichten)", key = "another-key"), null)
        assertEquals("Project", first.chat)
        assertEquals(first.deduplicationFingerprint(), next.deduplicationFingerprint())
        assertNotEquals(first.legacyFingerprint, next.legacyFingerprint)
        assertEquals(raw(chat = "\u200eProject (3 Nachrichten)").fingerprint(), first.legacyFingerprint)
        assertEquals("Project", NotificationRules.chat(source, "Project (1 Nachricht)"))
        assertEquals("Project", NotificationRules.chat(source, "Project (1 message)"))
        assertEquals("Project (three messages)", NotificationRules.chat(source, "Project (three messages)"))
    }

    @Test fun repeatedTextNewMessagesAndDistinctConversationsRemainDistinct() {
        fun id(message: IncomingText, shortcut: String? = null) = NotificationRules.prepare(message, shortcut).deduplicationFingerprint()
        assertNotEquals(id(raw()), id(raw(time = 101)))
        assertNotEquals(id(raw()), id(raw(chat = "Another project (3 messages)")))
        assertNotEquals(id(raw(), "chat-one"), id(raw(), "chat-two"))
        assertNotEquals(id(raw()), id(raw().copy(source = AppSource("com.whatsapp.w4b", "WhatsApp Business"))))
        assertNotEquals(id(raw()), id(raw().copy(sender = "Sam")))
        assertNotEquals(id(raw()), id(raw(text = "Different")))
    }

    @Test fun shortcutDisambiguatesIdenticalNamesAndSurvivesCounterUpdates() {
        val a = NotificationRules.prepare(raw(), "chat-id")
        val b = NotificationRules.prepare(raw(chat = "Project (4 messages)", key = "new-key"), "chat-id")
        assertEquals(a.deduplicationFingerprint(), b.deduplicationFingerprint())
        assertNotEquals(a.deduplicationFingerprint(), NotificationRules.prepare(raw(), "other-id").deduplicationFingerprint())
    }

    @Test fun chatFiltersFollowTheConversationAndOtherAppsRetainLiteralTitles() {
        val rule = SourceRule(true, chats = setOf("\u200eProject (3 Nachrichten)"))
        assertTrue(rule.allows("Project (4 messages)", source))
        assertFalse(rule.allows("Project elsewhere (4 messages)", source))
        val mail = AppSource("example.mail", "Mail")
        assertFalse(rule.allows("Project (4 messages)", mail))
        val message = raw().copy(source = mail)
        assertSame(message, NotificationRules.prepare(message, "shortcut"))
        assertEquals(message.fingerprint(), message.deduplicationFingerprint())
    }

    @Test fun printingRemovesBidiMarkersAndPreservesEmojiAndLanguageJoiners() {
        val joined = "\u200c\u200d👩\u200d💻👨\u200d👩\u200d👧\u200d👦"
        val input = "\u061c\u200e\u200f\u202aA\u202b\u202c\u202d\u202e\u2066B\u2067\u2068\u2069" + joined
        assertEquals("AB$joined", MessengerMarkdown.clean(input))
        assertEquals("?Project", NotificationRules.chat(source, "?Project"))
        assertEquals("Project\u200d", NotificationRules.chat(source, "\u2068Project\u200d\u2069"))
    }

    @Test fun exactProviderStatusesDoNotBecomeAGeneralTextOrSenderFilter() {
        assertTrue(NotificationRules.isWhatsAppStatus(source, "\u200eWhatsApp", "Überprüfe auf neue Nachrichten"))
        assertTrue(NotificationRules.isWhatsAppStatus(source, "WhatsApp", "Checking for new messages…"))
        assertFalse(NotificationRules.isWhatsAppStatus(source, "Alex", "Überprüfe auf neue Nachrichten"))
        assertFalse(NotificationRules.isWhatsAppStatus(source, "WhatsApp", "A real message"))
        assertFalse(NotificationRules.isWhatsAppStatus(AppSource("example.mail", "WhatsApp"), "WhatsApp", "Checking for new messages"))
    }

    @Test fun identityUpgradeHasAOneTimeWhatsAppBaselineAndRetainsOtherAppRecovery() {
        val disk = mutableMapOf(CaptureWindows.ALL_KEY to 10L)
        fun open(now: Long) = CaptureWindows.load(now, { disk[it] ?: 0 }, { disk.putAll(it) })
        val upgraded = open(100)
        val mail = AppSource("example.mail", "Mail")
        assertTrue(raw(time = 80).timestamp < upgraded.since(source))
        assertTrue(raw(time = 80).timestamp >= upgraded.since(mail))
        assertTrue(raw(time = 101).timestamp >= upgraded.since(source))
        // Restart does not move the baseline and lose messages arriving while the process was stopped.
        assertEquals(100L, open(200).since(source))
        assertTrue(raw(time = 150).timestamp >= open(200).since(source))
        assertEquals(10L, disk[CaptureWindows.ALL_KEY])
    }

    @Test fun failedBaselinePersistenceDoesNotPretendThatAnUpgradeWasCommitted() {
        val disk = mutableMapOf(CaptureWindows.ALL_KEY to 10L)
        assertThrows(IOException::class.java) {
            CaptureWindows.load(100, { disk[it] ?: 0 }, { throw IOException("unavailable") })
        }
        assertFalse(disk.containsKey(CaptureWindows.WHATSAPP_KEY))
        val recovered = CaptureWindows.load(101, { disk[it] ?: 0 }, { disk.putAll(it) })
        assertEquals(101L, recovered.since(source))
    }
}
