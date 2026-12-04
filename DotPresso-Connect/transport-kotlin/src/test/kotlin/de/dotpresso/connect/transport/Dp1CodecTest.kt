// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class Dp1CodecTest {
    private fun hex(text: String) = text.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private fun un64(text: String) = String(Base64.getDecoder().decode(text), Charsets.UTF_8)

    @Test fun encryptionMatchesIndependentNodeOpenSslVectors() {
        val lines = checkNotNull(javaClass.getResourceAsStream("/dp1-vectors.tsv"))
            .bufferedReader(Charsets.UTF_8).use { it.readLines() }
        var count = 0
        lines.filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            val codec = Dp1Codec(un64(p[1]), un64(p[2]))
            assertArrayEquals(p[0], hex(p[5]), codec.encryptWithNonce(un64(p[3]), hex(p[4])))
            ++count
        }
        assertEquals(3, count)
    }

    @Test fun longUnicodeMessageSurvivesFragmentationWithinIrcByteLimit() {
        val channel = "##familie"
        val blob = Dp1Codec("Test", channel).encrypt("Grüße 🌍\n".repeat(800))
        val lines = Dp1Codec.split(blob, channel, "123abc")
        assertTrue(lines.size > 1)
        val data = lines.mapIndexed { i, line ->
            val p = line.split(' ')
            assertEquals("DP1", p[0])
            assertEquals("123abc", p[1])
            assertEquals("${i+1}/${lines.size}", p[2])
            assertTrue(("PRIVMSG $channel :$line\r\n").toByteArray().size + 100 <= 512)
            p[3]
        }.joinToString("")
        assertArrayEquals(blob, Base64.getDecoder().decode(data))
    }

    @Test fun everySendUsesANewNonce() {
        val codec = Dp1Codec("Test", "#test")
        val first = codec.encrypt("Hallo")
        val second = codec.encrypt("Hallo")
        assertFalse(first.copyOfRange(1,13).contentEquals(second.copyOfRange(1,13)))
        assertEquals(0x10.toByte(), first[0])
    }

    @Test fun encodingReportsTheActualIdOfAllFragments() {
        val encoded = Dp1Codec("Test", "#test").encode("Grüße 🌍".repeat(200))
        assertTrue(encoded.lines.size > 1)
        assertTrue(encoded.id.matches(Regex("[0-9a-f]{6}")))
        encoded.lines.forEach { assertEquals(encoded.id, it.split(' ')[1]) }
    }

    @Test fun channelIsPartOfEncryptionContext() {
        val nonce = ByteArray(12)
        val a = Dp1Codec("Test", "#familie").encryptWithNonce("Hallo", nonce)
        val b = Dp1Codec("Test", "#anders").encryptWithNonce("Hallo", nonce)
        assertFalse(a.contentEquals(b))
        assertArrayEquals(a, Dp1Codec("Test", "#FAMILIE").encryptWithNonce("Hallo", nonce))
    }

    @Test(expected = IllegalArgumentException::class)
    fun hugePayloadIsRejected() {
        Dp1Codec("Test", "#test").encrypt("🌍".repeat(9000))
    }

    @Test fun configuredPayloadLimitCountsUtf8BytesRatherThanCharacters() {
        val codec = Dp1Codec("Test", "#test", maxTextBytes = 8)
        codec.encrypt("🌍🌍")
        assertThrows(IllegalArgumentException::class.java) { codec.encrypt("🌍🌍🌍") }
    }
}
