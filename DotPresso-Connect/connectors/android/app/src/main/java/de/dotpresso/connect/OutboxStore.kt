// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Atomic, authenticated storage excluded from Android backup and device transfer. */
class OutboxStore(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "outbox-v1.aesgcm"))
    private val aad = "DotPresso-Connect-Outbox-v1".toByteArray(Charsets.UTF_8)

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val alias = "dotpresso-connect-outbox-v1"
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    fun load(): ByteArray? {
        val bytes = try {
            file.openRead().use {
                val result = it.readBytes()
                require(result.size in 28..DurableOutbox.MAX_FILE_BYTES + 28)
                result
            }
        } catch (_: java.io.FileNotFoundException) { return null }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        cipher.updateAAD(aad)
        return cipher.doFinal(bytes.copyOfRange(12, bytes.size))
    }

    fun save(bytes: ByteArray) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        cipher.updateAAD(aad)
        val encrypted = cipher.iv + cipher.doFinal(bytes)
        val output = file.startWrite()
        try {
            output.write(encrypted)
            output.fd.sync()
            file.finishWrite(output)
            // AtomicFile logs some rename failures instead of throwing them.
            check(file.openRead().use { it.readBytes().contentEquals(encrypted) }) { "Outbox commit failed." }
        } catch (error: Exception) {
            file.failWrite(output)
            throw error
        }
    }
}

/** Never send stored messages to a different host, channel or encryption group. */
fun AppConfig.outboxRoute(): String = DurableOutbox.digest(listOf(host.lowercase(Locale.ROOT),
    port.toString(), channel.lowercase(Locale.ROOT), groupPassword))

fun IncomingText.fingerprint(): String = DurableOutbox.digest(listOf(source.fingerprintSource,
    conversationId, chat, sender, text, timestamp.toString()))

fun OutboxItem.allowedBy(config: AppConfig): Boolean {
    if (route != config.outboxRoute()) return false
    if (source.isEmpty()) return true
    val rule = if (source.startsWith("app:")) {
        val pkg = source.removePrefix("app:")
        runCatching { config.ruleFor(config.sourceFor(pkg)) }.getOrNull() ?: return false
    } else {
        val messenger = Messenger.entries.firstOrNull { it.name == source } ?: return false
        config.rules[messenger] ?: return false
    }
    return rule.allows(chat) && created >= rule.enabledSince
}
