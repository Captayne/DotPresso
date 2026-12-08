// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class MessagePartsTest {
    @Test fun shortMessagesRemainUnchanged() { assertEquals(listOf("Hello"), MessageParts.payloads("Hello")) }
    @Test fun utf8BoundariesAndAllOriginalTextSurvive() {
        val text = "消息 😀 line\n".repeat(6000)
        val pieces = MessageParts.split(text)
        assertEquals(text, pieces.joinToString("") { it.text })
        assertTrue(pieces.all { it.text.toByteArray(Charsets.UTF_8).size <= 11000 })
        assertTrue(pieces.none { it.text.firstOrNull()?.isLowSurrogate() == true || it.text.lastOrNull()?.isHighSurrogate() == true })
    }
    @Test fun longUnbrokenTextAndManyShortLinesAreBounded() {
        for (text in listOf("界".repeat(14000), "x\n".repeat(1000))) {
            val pieces = MessageParts.split(text)
            assertEquals(text, pieces.joinToString("") { it.text })
            assertTrue(pieces.all { it.text.count { ch -> ch == '\n' } <= 300 })
        }
    }
    @Test fun codeFencesReopenInTheNextPrintMessage() {
        val text = "```kotlin\n" + "val x = 1\n".repeat(1000) + "```"
        val pieces = MessageParts.split(text)
        assertEquals(text, pieces.joinToString("") { it.text })
        assertEquals("```", pieces.first().closing)
        assertEquals("```kotlin", pieces[1].continuation)
        val payloads = MessageParts.payloads(text, "**Browser · Title · 08.12.2026 10:15**")
        assertTrue(payloads.all { it.startsWith("**Browser · Title · 08.12.2026 10:15**\n(Part ") })
        assertTrue(payloads.all { it.toByteArray(Charsets.UTF_8).size < 16000 })
    }
    @Test fun batchCapacityIsAtomicAndNoPrefixIsLost() {
        var stored: ByteArray? = null
        val queue = DurableOutbox({ stored }, { stored = it }, capacity = 2)
        fun item(id: String) = OutboxItem(id, "route", "part", "You", "part", 1)
        assertEquals(EnqueueResult.FULL, queue.enqueueAll(listOf(item("a"), item("b"), item("c"))))
        assertTrue(queue.snapshot().isEmpty()); assertNull(stored)
        assertEquals(EnqueueResult.STORED, queue.enqueueAll(listOf(item("a"), item("b"))))
        assertEquals(listOf("a", "b"), DurableOutbox({ stored }, {}).snapshot().map { it.id })
    }
    @Test fun failedBatchWriteKeepsTheOriginalQueue() {
        val queue = DurableOutbox({ null }, { throw java.io.IOException("test disk failure") })
        assertThrows(java.io.IOException::class.java) { queue.enqueueAll(listOf(OutboxItem("a", "r", "text", "You", "text", 1))) }
        assertTrue(queue.snapshot().isEmpty())
    }
}
