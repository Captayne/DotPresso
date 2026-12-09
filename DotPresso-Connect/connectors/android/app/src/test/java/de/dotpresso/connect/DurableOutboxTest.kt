// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class DurableOutboxTest {
    private class Disk {
        var bytes: ByteArray? = null
        var fail = false
        fun open(capacity: Int = 500, maxBytes: Int = 4 * 1024 * 1024) = DurableOutbox(
            { bytes?.clone() }, { if (fail) throw IOException("Disk unavailable") else bytes = it.clone() },
            capacity, maxBytes)
    }
    private fun item(id: String, fingerprint: String = id) = OutboxItem(id, "route-a", "Hello $id",
        "Signal", "Preview", 1234, fingerprint, "SIGNAL", "Alice")

    @Test fun offlineMessagesSurviveRestartAndDrainInOrder() {
        val disk = Disk()
        val before = disk.open()
        listOf("a", "b", "c").forEach { assertEquals(EnqueueResult.STORED, before.enqueue(item(it))) }
        val after = disk.open()
        assertEquals(listOf("a", "b", "c"), after.snapshot().map { it.id })
        after.beforeFinalWrite("a")
        after.complete("a")
        assertEquals(listOf("b", "c"), disk.open().snapshot().map { it.id })
    }

    @Test fun interruptedBeforeFinalFragmentRemainsAutomaticallyRetryable() {
        val disk = Disk()
        disk.open().enqueue(item("a"))
        // A disconnect/process death before beforeFinalWrite needs no in-memory rollback.
        assertEquals(DeliveryState.WAITING, disk.open().snapshot().single().state)
    }

    @Test fun finalWriteAmbiguitySurvivesRestartUntilExplicitReview() {
        val disk = Disk()
        val queue = disk.open()
        queue.enqueue(item("a"))
        queue.beforeFinalWrite("a")
        val recovered = disk.open()
        assertEquals(DeliveryState.UNCERTAIN, recovered.snapshot().single().state)
        recovered.retryUncertain()
        assertEquals(DeliveryState.WAITING, disk.open().snapshot().single().state)
    }

    @Test fun repeatedNotificationsAreDeduplicatedAcrossSendingAndProcessRestart() {
        val disk = Disk()
        val first = disk.open()
        first.enqueue(item("a", "notification-fingerprint"))
        first.complete("a")
        assertEquals(EnqueueResult.DUPLICATE, disk.open().enqueue(item("b", "notification-fingerprint")))
        assertTrue(disk.open().snapshot().isEmpty())
    }

    @Test fun capacityFailureDoesNotConsumeTheNotification() {
        val disk = Disk()
        val queue = disk.open(capacity = 1)
        queue.enqueue(item("a"))
        assertEquals(EnqueueResult.FULL, queue.enqueue(item("b")))
        queue.complete("a")
        assertEquals(EnqueueResult.STORED, queue.enqueue(item("b")))
    }

    @Test fun legacyFingerprintAliasLearnsNewIdentityWithoutRequeuingOrRewritingPayloads() {
        val disk = Disk()
        val old = item("old", "legacy-hash").copy(text = "Original old payload", state = DeliveryState.UNCERTAIN)
        disk.open().enqueue(old)
        val upgraded = disk.open()
        assertEquals(EnqueueResult.DUPLICATE,
            upgraded.enqueue(item("new", "wa2:canonical"), aliases = listOf("legacy-hash")))
        assertEquals(listOf(old), disk.open().snapshot())
        val restarted = disk.open()
        restarted.complete("old")
        assertEquals(EnqueueResult.DUPLICATE,
            disk.open().enqueue(item("another", "wa2:canonical"), aliases = listOf("different-raw-hash")))
        assertTrue(disk.open().snapshot().isEmpty())
    }

    @Test fun failedAliasMigrationDoesNotQueueACopyOrConsumeTheNewIdentity() {
        val disk = Disk()
        val queue = disk.open()
        queue.enqueue(item("old", "legacy-hash")); queue.complete("old")
        disk.fail = true
        assertThrows(IOException::class.java) {
            queue.enqueue(item("new", "wa2:canonical"), aliases = listOf("legacy-hash"))
        }
        assertTrue(queue.snapshot().isEmpty())
        disk.fail = false
        assertEquals(EnqueueResult.STORED, disk.open().enqueue(item("new", "wa2:canonical")))
    }

    @Test fun byteBudgetIsEnforcedWithoutDroppingPreviouslyStoredMessages() {
        val queue = Disk().open(maxBytes = 500)
        queue.enqueue(item("a"))
        assertEquals(EnqueueResult.FULL, queue.enqueue(item("b").copy(text = "x".repeat(500))))
        assertEquals(listOf("a"), queue.snapshot().map { it.id })
    }

    @Test fun failedPersistenceDoesNotChangeMemoryOrDeduplicateTheLostWrite() {
        val disk = Disk()
        val queue = disk.open()
        disk.fail = true
        assertThrows(IOException::class.java) { queue.enqueue(item("a")) }
        assertTrue(queue.snapshot().isEmpty())
        disk.fail = false
        assertEquals(EnqueueResult.STORED, queue.enqueue(item("a")))
    }

    @Test fun failedFinalMarkerPreventsTheSenderFromProceeding() {
        val disk = Disk()
        val queue = disk.open()
        queue.enqueue(item("a"))
        disk.fail = true
        assertThrows(IOException::class.java) { queue.beforeFinalWrite("a") }
        assertEquals(DeliveryState.WAITING, disk.open().snapshot().single().state)
    }

    @Test fun failedCompletionRemainsUncertainInsteadOfBeingSilentlyRetried() {
        val disk = Disk()
        val queue = disk.open()
        queue.enqueue(item("a"))
        queue.beforeFinalWrite("a")
        disk.fail = true
        assertThrows(IOException::class.java) { queue.complete("a") }
        assertEquals(DeliveryState.UNCERTAIN, disk.open().snapshot().single().state)
    }

    @Test fun discardDoesNotImmediatelyRequeueVisibleNotifications() {
        val disk = Disk()
        val queue = disk.open()
        queue.enqueue(item("a"))
        queue.discard()
        assertEquals(EnqueueResult.DUPLICATE, disk.open().enqueue(item("b", "a")))
    }

    @Test fun identicalManualMessagesAreSeparateExplicitSends() {
        val queue = Disk().open()
        assertEquals(EnqueueResult.STORED, queue.enqueue(item("a", "")))
        assertEquals(EnqueueResult.STORED, queue.enqueue(item("b", "").copy(text = "Hello a")))
        assertEquals(2, queue.snapshot().size)
    }

    @Test fun changedChannelPasswordHostAndRevokedRulesHoldStoredNotifications() {
        val config = AppConfig(host = "irc.example.test", channel = "#test", groupPassword = "synthetic",
            rules = mapOf(Messenger.SIGNAL to SourceRule(true, chats = setOf("Alice"), enabledSince = 1000)))
        val entry = item("a").copy(route = config.outboxRoute())
        assertTrue(entry.allowedBy(config))
        assertTrue(entry.allowedBy(config.copy(nick = "AnotherNick")))
        assertFalse(entry.allowedBy(config.copy(channel = "#other")))
        assertFalse(entry.allowedBy(config.copy(groupPassword = "different")))
        assertFalse(entry.allowedBy(config.copy(host = "other.example.test")))
        assertFalse(entry.allowedBy(config.copy(rules = emptyMap())))
        assertFalse(entry.allowedBy(config.copy(rules = mapOf(Messenger.SIGNAL to SourceRule(true, allChats = true, enabledSince = 2000)))))
    }

    @Test fun malformedOrFutureStorageFailsClosed() {
        assertThrows(IllegalArgumentException::class.java) {
            DurableOutbox({ byteArrayOf(0, 0, 0, 2) }, {})
        }
    }

    @Test fun reconnectBackoffIsBoundedAndResetsAfterSuccess() {
        val backoff = ReconnectBackoff()
        assertEquals(listOf(5000L, 10000L, 20000L, 30000L, 60000L, 60000L, 60000L),
            List(7) { backoff.nextMillis() })
        backoff.reset()
        assertEquals(5000L, backoff.nextMillis())
    }
}
