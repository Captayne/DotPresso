// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.Locale
import java.util.zip.Inflater
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.bouncycastle.crypto.generators.SCrypt

/** Reads the existing Windows DPINV1 invitation. The plaintext is JSON, parsed by the caller. */
object InvitationCodec {
    private val pattern = Regex("DPINV1:[A-Za-z0-9_-]{40,65536}")
    fun find(text: String): String? {
        require(text.length <= 1048576) { "Invitation input is too large." }
        return pattern.find(text)?.value
    }

    fun decryptJson(text: String, pin: String, maxExpandedBytes: Int = 65536): String {
        require(maxExpandedBytes in 1..1048576)
        try {
            val token = requireNotNull(find(text))
            val packet = Base64.getUrlDecoder().decode(token.removePrefix("DPINV1:"))
            require(packet.size >= 44)
            val normalized = pin.uppercase(Locale.ROOT).filter(Char::isLetterOrDigit)
            require(normalized.isNotEmpty() && normalized.length <= 128)
            val password = normalized.toByteArray(Charsets.UTF_8)
            val key = try {
                SCrypt.generate(password, packet.copyOfRange(0, 16), 32768, 8, 1, 32)
            } finally { password.fill(0) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            try {
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"),
                    GCMParameterSpec(128, packet.copyOfRange(16, 28)))
            } finally { key.fill(0) }
            cipher.updateAAD("DPINV1:".toByteArray(Charsets.US_ASCII))
            val packed = cipher.doFinal(packet.copyOfRange(28, packet.size))
            val inflater = Inflater()
            val output = ByteArrayOutputStream()
            try {
                inflater.setInput(packed)
                val chunk = ByteArray(4096)
                while (!inflater.finished()) {
                    val count = inflater.inflate(chunk)
                    require(count > 0 || inflater.finished())
                    require(output.size() + count <= maxExpandedBytes)
                    output.write(chunk, 0, count)
                }
            } finally { inflater.end() }
            return output.toByteArray().toString(Charsets.UTF_8)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid invitation, incorrect PIN or invitation size limit exceeded.", e)
        }
    }
}
