// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.MessageDigest
import java.util.UUID

enum class DeliveryState { WAITING, UNCERTAIN }
enum class EnqueueResult { STORED, DUPLICATE, FULL }

data class OutboxItem(val id: String, val route: String, val text: String, val title: String,
                      val preview: String, val created: Long, val fingerprint: String = "",
                      val source: String = "", val chat: String = "",
                      val state: DeliveryState = DeliveryState.WAITING) {
    override fun toString() = "OutboxItem(id=$id, state=$state, content=redacted)"
}

/**
 * Transactional, platform-independent FIFO. [write] must atomically replace durable storage.
 * Memory is changed only after storage succeeds; a failed enqueue is never deduplicated.
 * The final-write marker survives process death and prevents blind duplicate printing.
 */
class DurableOutbox(read: () -> ByteArray?, private val write: (ByteArray) -> Unit,
                    private val capacity: Int = 500, private val maxBytes: Int = 4 * 1024 * 1024) {
    private var items = emptyList<OutboxItem>()
    private var seen = emptyList<String>()

    init {
        require(capacity > 0 && maxBytes > 0)
        read()?.let { bytes ->
            require(bytes.size <= MAX_FILE_BYTES)
            DataInputStream(ByteArrayInputStream(bytes)).use { input ->
                require(input.readInt() == 1) { "Unsupported outbox version." }
                val count = input.readInt().also { require(it in 0..500) }
                items = List(count) {
                    OutboxItem(input.field(), input.field(), input.field(), input.field(),
                        input.field(), input.readLong(), input.field(), input.field(), input.field(),
                        DeliveryState.entries[input.readInt().also { require(it in 0..1) }])
                }
                seen = List(input.readInt().also { require(it in 0..2048) }) { input.field() }
                require(input.read() == -1)
                require(items.map { it.id }.distinct().size == items.size)
            }
        }
    }

    @Synchronized fun snapshot(): List<OutboxItem> = items.toList()

    @Synchronized fun enqueue(item: OutboxItem, aliases: List<String> = emptyList()): EnqueueResult {
        if (item.fingerprint.isNotEmpty() && (item.fingerprint in seen || aliases.any { it in seen })) {
            if (item.fingerprint !in seen) {
                val fingerprints = (seen + item.fingerprint).takeLast(2048)
                val bytes = encode(items, fingerprints)
                if (bytes.size > maxBytes) return EnqueueResult.FULL
                commit(items, fingerprints, bytes)
            }
            return EnqueueResult.DUPLICATE
        }
        return enqueueAll(listOf(item))
    }

    /** Accept all new pieces in one durable transaction, or leave the entire draft pending. */
    @Synchronized fun enqueueAll(batch: List<OutboxItem>): EnqueueResult {
        require(batch.isNotEmpty())
        val fingerprintsInBatch = seen.toMutableSet()
        val fresh = batch.filter { it.fingerprint.isEmpty() || fingerprintsInBatch.add(it.fingerprint) }
        if (fresh.isEmpty()) return EnqueueResult.DUPLICATE
        val ids = items.map { it.id }.toMutableSet()
        fresh.forEach { item ->
            require(ids.add(item.id))
            require(item.text.toByteArray(Charsets.UTF_8).size in 1..32768)
        }
        if (items.size + fresh.size > capacity) return EnqueueResult.FULL
        val next = items + fresh
        val fingerprints = (seen + fresh.map { it.fingerprint }.filter(String::isNotEmpty)).takeLast(2048)
        val bytes = encode(next, fingerprints)
        if (bytes.size > maxBytes) return EnqueueResult.FULL
        commit(next, fingerprints, bytes)
        return EnqueueResult.STORED
    }

    @Synchronized fun beforeFinalWrite(id: String) {
        check(items.any { it.id == id }) { "Outbox entry no longer exists." }
        commit(items.map { if (it.id == id) it.copy(state = DeliveryState.UNCERTAIN) else it }, seen)
    }

    @Synchronized fun complete(id: String) = commit(items.filterNot { it.id == id }, seen)

    @Synchronized fun retryUncertain() = commit(items.map { it.copy(state = DeliveryState.WAITING) }, seen)

    /** Keep fingerprints so still-visible notifications are not immediately queued again. */
    @Synchronized fun discard() = commit(emptyList(), seen)

    private fun commit(next: List<OutboxItem>, fingerprints: List<String>,
                       bytes: ByteArray = encode(next, fingerprints)) {
        write(bytes)
        items = next
        seen = fingerprints
    }

    private fun encode(entries: List<OutboxItem>, fingerprints: List<String>): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(1)
            output.writeInt(entries.size)
            entries.forEach { item ->
                listOf(item.id, item.route, item.text, item.title, item.preview).forEach { output.field(it) }
                output.writeLong(item.created)
                listOf(item.fingerprint, item.source, item.chat).forEach { output.field(it) }
                output.writeInt(item.state.ordinal)
            }
            output.writeInt(fingerprints.size)
            fingerprints.forEach { output.field(it) }
        }
        return buffer.toByteArray()
    }

    companion object {
        const val MAX_FILE_BYTES = 5 * 1024 * 1024
        fun id(): String = UUID.randomUUID().toString()

        fun digest(fields: List<String>): String {
            val hash = MessageDigest.getInstance("SHA-256")
            fields.forEach { field ->
                val bytes = field.toByteArray(Charsets.UTF_8)
                hash.update(java.nio.ByteBuffer.allocate(4).putInt(bytes.size).array())
                hash.update(bytes)
            }
            return hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
        }

        private fun DataOutputStream.field(value: String) {
            val bytes = value.toByteArray(Charsets.UTF_8)
            require(bytes.size <= 65536)
            writeInt(bytes.size)
            write(bytes)
        }

        private fun DataInputStream.field(): String {
            val length = readInt().also { require(it in 0..65536) }
            return String(ByteArray(length).also(::readFully), Charsets.UTF_8)
        }
    }
}

/** Bounded retries; a successful registration resets the next failure to five seconds. */
class ReconnectBackoff {
    private var attempt = 0
    fun nextMillis(): Long = longArrayOf(5000, 10000, 20000, 30000, 60000)[attempt.coerceAtMost(4)]
        .also { if (attempt < 4) attempt++ }
    fun reset() { attempt = 0 }
}
