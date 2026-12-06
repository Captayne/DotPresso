// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class AppSourceTest {
    private val source = AppSource("com.example.mail", "Mail")
    private fun config() = AppConfig(host = "irc.example.invalid", channel = "#test", groupPassword = "synthetic")

    @Test fun unknownAppsStayOffUntilExplicitlySelected() {
        val c = config()
        assertFalse(c.ruleFor(source).enabled)
        assertFalse(c.withAppSelection(emptyMap(), 100).ruleFor(source).enabled)
        assertTrue(c.withAppSelection(mapOf(source.packageName to AppRule("Mail", SourceRule(true, true))), 100)
            .ruleFor(source).allows("Any subject"))
    }

    @Test fun existingMessengerConsentAndFingerprintsSurviveUpgrade() {
        val rule = SourceRule(true, chats = setOf("Alex"), enabledSince = 10)
        val c = config().copy(rules = mapOf(Messenger.WHATSAPP to rule))
        val app = c.sourceFor("com.whatsapp", "WhatsApp")
        val migrated = c.withAppSelection(mapOf(app.packageName to AppRule(app.title, rule)), 100)
        assertEquals(rule, migrated.ruleFor(app))
        assertEquals(rule, migrated.rules[Messenger.WHATSAPP])
        val old = IncomingText(Messenger.WHATSAPP, "chat-id", "Alex", "Alex", "Hello", 20)
        assertEquals(old.fingerprint(), old.copy(source = app).fingerprint())
        assertEquals(old.printableText(), old.copy(source = app).printableText())
    }

    @Test fun aNewPackageVariantCannotInheritPermissionAfterAppSelection() {
        val rule = SourceRule(true, true, enabledSince = 10)
        val c = config().copy(rules = mapOf(Messenger.WHATSAPP to rule))
            .withAppSelection(mapOf("com.whatsapp" to AppRule("WhatsApp", rule)), 100)
        assertTrue(c.ruleFor(c.sourceFor("com.whatsapp")).enabled)
        assertFalse(c.ruleFor(c.sourceFor("com.whatsapp.w4b")).enabled)
    }

    @Test fun revokingOneVariantHoldsLegacyQueueWithoutAuthorizingAnotherApp() {
        val rule = SourceRule(true, true, enabledSince = 10)
        val original = config().copy(rules = mapOf(Messenger.WHATSAPP to rule))
        val legacy = OutboxItem("old", original.outboxRoute(), "hello", "WhatsApp", "hello", 20,
            source = "WHATSAPP", chat = "Alex")
        assertTrue(legacy.allowedBy(original))
        val updated = original.withAppSelection(mapOf("com.whatsapp" to AppRule("WhatsApp", rule.copy(enabled = false))), 100)
        assertFalse(legacy.allowedBy(updated))
        assertFalse(updated.ruleFor(updated.sourceFor("com.whatsapp.w4b")).enabled)
    }

    @Test fun changingLabelOrSavingAgainPreservesCaptureTime() {
        val enabled = config().withAppSelection(mapOf(source.packageName to AppRule("Mail", SourceRule(true, true))), 100)
        val again = enabled.withAppSelection(mapOf(source.packageName to AppRule("New label", SourceRule(true, true))), 200)
        assertEquals(100L, again.ruleFor(source).enabledSince)
        val disabled = again.withAppSelection(mapOf(source.packageName to AppRule("New label", SourceRule(false, true))), 300)
        assertEquals(300L, disabled.ruleFor(source).enabledSince)
    }

    @Test fun queuedAppNotificationsRespectPackageTitleTimeAndDestination() {
        val c = config().withAppSelection(mapOf(source.packageName to AppRule("Mail",
            SourceRule(true, chats = setOf("Approved subject")))), 100)
        val item = OutboxItem("mail", c.outboxRoute(), "body", "Mail", "body", 110,
            source = source.key, chat = "approved SUBJECT")
        assertTrue(item.allowedBy(c))
        assertFalse(item.copy(source = "app:com.other.mail").allowedBy(c))
        assertFalse(item.copy(chat = "Other subject").allowedBy(c))
        assertFalse(item.copy(created = 90).allowedBy(c))
        assertFalse(item.allowedBy(c.copy(channel = "#other")))
    }

    @Test fun arbitraryAppTextUsesTheExistingHeaderAndTextGuards() {
        val message = IncomingText(source, "mail-id", "Subject", "Subject", "Hi\u001b\u000c\n![x](file:///private)", 0)
        val body = message.printableText()
        assertTrue(body.startsWith("**Mail · Subject · "))
        assertTrue(body.contains("**\nHi\n"))
        assertFalse(body.contains("\u001b"))
        assertFalse(body.contains("\u000c"))
        assertFalse(body.contains("file:///private"))
    }

    @Test fun appLabelsCannotInjectHeaderLinesOrActiveMarkup() {
        val source = AppSource("com.example.mail", "Mail**\n<div pagebreak>\u001b![x](file:///private)")
        val payload = IncomingText(source, "id", "Subject", "Subject", "body", 0).printableText()
        assertEquals(2, payload.lines().size)
        assertFalse(payload.contains("<div"))
        assertFalse(payload.contains("\u001b"))
        assertTrue(payload.startsWith("**Mail\\*\\* ‹div pagebreak›\\!\\[x\\]"))
    }
}
