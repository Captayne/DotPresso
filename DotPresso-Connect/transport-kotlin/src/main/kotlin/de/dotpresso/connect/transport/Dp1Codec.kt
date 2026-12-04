// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.bouncycastle.crypto.generators.SCrypt

data class EncodedMessage(val id: String, val lines: List<String>)

/**
 * Wire-compatible with Projekt/dp_online.py, VERSION 1.
 * This sender deliberately uses the supported uncompressed payload (header 0x10).
 */
class Dp1Codec(password: String, channel: String, private val maxTextBytes: Int = 32768) {
    private val channel = channel.lowercase(Locale.ROOT)
    private val random = SecureRandom()
    private val key: SecretKeySpec

    init {
        require(password.isNotEmpty()) { "The group password is required." }
        require(maxTextBytes in 1..262144) { "The payload limit must be between 1 and 262144 bytes." }
        val passwordBytes = password.toByteArray(Charsets.UTF_8)
        val derived = try {
            SCrypt.generate(passwordBytes,
                ("DotPresso-Online|" + this.channel).toByteArray(Charsets.UTF_8),
                16384, 8, 1, 32)
        } finally { passwordBytes.fill(0) }
        key = SecretKeySpec(derived, "AES")
        derived.fill(0)
    }

    fun encrypt(text: String): ByteArray =
        encryptWithNonce(text, ByteArray(12).also(random::nextBytes))

    internal fun encryptWithNonce(text: String, nonce: ByteArray): ByteArray {
        require(nonce.size == 12)
        val raw = text.toByteArray(Charsets.UTF_8)
        require(raw.size <= maxTextBytes) { "The message exceeds the configured UTF-8 payload limit ($maxTextBytes bytes)." }
        val header = byteArrayOf(0x10)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, nonce))
        cipher.updateAAD(header + channel.toByteArray(Charsets.UTF_8))
        return header + nonce + cipher.doFinal(raw)
    }

    fun encode(text: String): EncodedMessage {
        val lines = split(encrypt(text), channel)
        return EncodedMessage(lines.first().split(' ')[1], lines)
    }

    fun lines(text: String): List<String> = encode(text).lines

    companion object {
        internal fun split(blob: ByteArray, channel: String, id: String? = null): List<String> {
            // Reserve 100 bytes for the server-added :nick!user@host prefix.
            val size = 512 - ("PRIVMSG " + channel + " :").toByteArray(Charsets.UTF_8).size -
                2 - 100 - "DP1 xxxxxx 999/999 ".length
            require(size > 0) { "The channel name is too long." }
            val data = Base64.getEncoder().withoutPadding().encodeToString(blob)
            val chunks = data.chunked(size)
            require(chunks.size in 1..999) { "The message exceeds the DP1 fragment limit." }
            val mid = id ?: ByteArray(3).also(SecureRandom()::nextBytes)
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            require(mid.matches(Regex("[0-9a-f]{6}")))
            return chunks.mapIndexed { i, part -> "DP1 $mid ${i + 1}/${chunks.size} $part" }
        }
    }
}
