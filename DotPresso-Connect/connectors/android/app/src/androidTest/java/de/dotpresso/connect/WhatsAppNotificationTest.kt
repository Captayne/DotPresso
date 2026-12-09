// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import android.app.Notification
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Synthetic provider notifications in a separate package; never accesses real chats or IRC. */
class WhatsAppNotificationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val mail = "example.synthetic.mail"
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)

    private fun setup(): Long {
        assumeTrue(context.packageName == "de.dotpresso.connect.testlab")
        val now = System.currentTimeMillis() + 1000
        main {
            BridgeState.initialize(context); assertNull(ConnectionService.current)
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.save(AppConfig(host = "irc.example.invalid", channel = "#test", groupPassword = "synthetic-only",
                appRules = mapOf("com.whatsapp" to AppRule("WhatsApp", SourceRule(true, true, enabledSince = now - 10000)),
                    mail to AppRule("Mail", SourceRule(true, true, enabledSince = now - 10000))), legacyAppFallback = false))
        }
        return now
    }

    private fun notice(id: Int, title: String, text: String?, at: Long, pkg: String = "com.whatsapp",
                       change: NotificationCompat.Builder.() -> Unit = {}): StatusBarNotification {
        val n = NotificationCompat.Builder(context, "synthetic-only").setSmallIcon(R.drawable.ic_connect)
            .setContentTitle(title).setContentText(text).setCategory(Notification.CATEGORY_MESSAGE)
            .setWhen(at).apply(change).build()
        return StatusBarNotification(pkg, pkg, id, null, android.os.Process.myUid(),
            android.os.Process.myPid(), 0, n, android.os.Process.myUserHandle(), at)
    }

    private fun history(id: Int, chat: String, entries: List<Pair<String, Long>>, sender: String = "Alex",
                        shortcut: String? = null): StatusBarNotification {
        val own = Person.Builder().setName("Local").setKey("self").build()
        val person = Person.Builder().setName(sender).setKey("real-person").build()
        val style = NotificationCompat.MessagingStyle(own).setConversationTitle(chat).setGroupConversation(true)
        entries.forEach { (text, time) -> style.addMessage(text, time, person) }
        return notice(id, chat, entries.last().first, entries.last().second) {
            setStyle(style); if (shortcut != null) setShortcutId(shortcut)
        }
    }

    @Test fun changingCountersAndKeysOnlyCaptureEachIndividualMessageOnce() {
        val now = setup()
        main {
            val c = BridgeState.config
            BridgeState.save(c.copy(appRules = c.appRules + ("com.whatsapp" to
                AppRule("WhatsApp", SourceRule(true, chats = setOf("Projects (2 Nachrichten)"), enabledSince = now - 10000)))))
            val listener = MessengerNotifications()
            val first = listOf("First" to now, "Second" to now + 1)
            listener.onNotificationPosted(history(1, "\u200eProjects (2 Nachrichten)", first))
            val four = first + listOf("Third" to now + 2, "Fourth" to now + 3)
            listener.onNotificationPosted(history(2, "\u2068Projects (4 Nachrichten)\u2069", four))
            val six = four + listOf("Second" to now + 4, "Second" to now + 5)
            val updated = history(3, "Projects (6 messages)", six)
            listener.onNotificationPosted(updated); listener.onNotificationPosted(updated)
            listener.onNotificationPosted(history(4, "Other projects (2 messages)", first))
            val queue = checkNotNull(BridgeState.outbox).snapshot()
            assertEquals(6, queue.size)
            assertEquals(listOf("First", "Second", "Third", "Fourth", "Second", "Second"),
                queue.map { it.text.substringAfter('\n') })
            assertTrue(queue.all { it.chat == "Projects" && it.text.startsWith("**WhatsApp·Alex · ") })
            assertFalse(queue.any { it.text.any(NotificationRules::isDirectionalMark) })
            val stored = DurableOutbox(OutboxStore(context)::load, {})
            val messages = NotificationText.read(BridgeState.config.sourceFor("com.whatsapp"), updated)
            messages.forEach { message ->
                assertEquals(EnqueueResult.DUPLICATE, stored.enqueue(OutboxItem(DurableOutbox.id(), c.outboxRoute(),
                    message.printableText(), "WhatsApp", "synthetic", message.timestamp,
                    message.deduplicationFingerprint()), listOfNotNull(message.legacyFingerprint)))
            }
            assertEquals(6, stored.snapshot().size)
            checkNotNull(BridgeState.outbox).discard(); BridgeState.save(AppConfig())
        }
    }

    @Test fun optionalGroupOnlyChangesNewPayloadsWithoutReplayingVisibleMessages() {
        val now = setup()
        main {
            val listener = MessengerNotifications()
            val first = history(1, "Projects", listOf("First" to now))
            listener.onNotificationPosted(first)
            val queue = checkNotNull(BridgeState.outbox)
            val original = queue.snapshot().single()
            assertTrue(original.text.startsWith("**WhatsApp·Alex · "))
            val c = BridgeState.config
            BridgeState.save(c.copy(showChatInHeader = true))
            listener.onNotificationPosted(first)
            listener.onNotificationPosted(history(2, "Projects", listOf("First" to now, "Second" to now + 1)))
            assertEquals(2, queue.snapshot().size)
            assertEquals(original, queue.snapshot().first())
            assertTrue(queue.snapshot().last().text.startsWith("**WhatsApp·Alex·Projects · "))
            assertEquals(c.appRules, BridgeState.config.appRules)
            assertNull(ConnectionService.current)
            queue.discard(); BridgeState.save(AppConfig())
        }
    }

    @Test fun providerStatusesAreSkippedButRealSendersAndOtherAppsAreRetained() {
        val now = setup()
        main {
            val listener = MessengerNotifications()
            listener.onNotificationPosted(notice(1, "WhatsApp", "Überprüfe auf neue Nachrichten", now))
            listener.onNotificationPosted(notice(2, "WhatsApp", "Checking for new messages…", now + 1))
            listener.onNotificationPosted(notice(3, "WhatsApp", "Background sync", now + 2) { setCategory(Notification.CATEGORY_SERVICE) })
            listener.onNotificationPosted(notice(4, "WhatsApp", "Status", now + 3) { setOngoing(true) })
            listener.onNotificationPosted(notice(5, "WhatsApp", "Summary", now + 4) { setGroup("group"); setGroupSummary(true) })
            assertEquals(0, BridgeState.queuedCount)
            listener.onNotificationPosted(history(6, "WhatsApp", listOf("Überprüfe auf neue Nachrichten" to now + 5), sender = "WhatsApp"))
            listener.onNotificationPosted(notice(7, "Alex", "Überprüfe auf neue Nachrichten", now + 6))
            listener.onNotificationPosted(notice(8, "WhatsApp", "Checking for new messages", now + 7, pkg = mail) { setCategory(Notification.CATEGORY_EMAIL) })
            listener.onNotificationPosted(notice(9, "WhatsApp", "Actual chat text", now + 8))
            assertEquals(4, BridgeState.queuedCount)
            assertNull(ConnectionService.current)
            checkNotNull(BridgeState.outbox).discard(); BridgeState.save(AppConfig())
        }
    }

    @Test fun legacyPendingPayloadAndUncertainStateArePreservedWithoutASecondCopy() {
        val now = setup()
        main {
            val sbn = history(10, "\u200eProjects (3 Nachrichten)", listOf("Before upgrade" to now))
            val source = BridgeState.config.sourceFor("com.whatsapp")
            val raw = IncomingText(source, sbn.key, "\u200eProjects (3 Nachrichten)", "Alex", "Before upgrade", now)
            val original = OutboxItem("synthetic-legacy", BridgeState.config.outboxRoute(), "Original payload \u200e",
                "WhatsApp", "original", now, raw.fingerprint(), source.key, raw.chat)
            val queue = checkNotNull(BridgeState.outbox)
            assertEquals(EnqueueResult.STORED, queue.enqueue(original))
            queue.beforeFinalWrite(original.id)
            MessengerNotifications().onNotificationPosted(sbn)
            val stored = DurableOutbox(OutboxStore(context)::load, {}).snapshot()
            assertEquals(listOf(original.copy(state = DeliveryState.UNCERTAIN)), stored)
            queue.discard(); BridgeState.save(AppConfig())
        }
    }
}
