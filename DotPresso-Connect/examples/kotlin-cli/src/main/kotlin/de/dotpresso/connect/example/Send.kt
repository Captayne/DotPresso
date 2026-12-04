// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.example

import de.dotpresso.connect.transport.*
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.system.exitProcess

private const val USAGE = """Usage: dotpresso-send [--file UTF8_FILE]
       dotpresso-send --help

Without --file, read UTF-8 message text from standard input until EOF.
Required environment: DOTPRESSO_CHANNEL, DOTPRESSO_NICK, DOTPRESSO_GROUP_PASSWORD
Optional: DOTPRESSO_HOST (irc.libera.chat), DOTPRESSO_PORT (6697),
          DOTPRESSO_ACCOUNT, DOTPRESSO_ACCOUNT_PASSWORD (SASL).
Sends once over TLS after joining. No automatic retries. A send receipt is not a print receipt.
"""

fun main(args: Array<String>) {
    if (args.contentEquals(arrayOf("--help"))) { println(USAGE); return }
    try { send(args) } catch (e: Exception) {
        System.err.println("DotPresso send failed: ${e.message ?: e.javaClass.simpleName}")
        exitProcess(1)
    }
}

private fun send(args: Array<String>) {
    require(args.isEmpty() || (args.size == 2 && args[0] == "--file")) { USAGE }
    fun env(name: String, default: String? = null): String = System.getenv(name)
        ?: default ?: error("Missing environment variable $name. See --help.")
    val config = IrcConfig(
        env("DOTPRESSO_HOST", "irc.libera.chat"), env("DOTPRESSO_PORT", "6697").toIntOrNull()
            ?: error("DOTPRESSO_PORT must be a number."),
        env("DOTPRESSO_NICK"), env("DOTPRESSO_CHANNEL"), env("DOTPRESSO_GROUP_PASSWORD"),
        env("DOTPRESSO_ACCOUNT", ""), env("DOTPRESSO_ACCOUNT_PASSWORD", ""),
        clientName = "DotPresso Connect CLI example"
    )
    config.validate()
    // Read one byte beyond the limit so oversized input is rejected without unbounded allocation.
    val limit = config.options.maxMessageBytes
    val bytes = if (args.isEmpty()) System.`in`.readNBytes(limit + 1)
        else Files.newInputStream(Path.of(args[1])).use { it.readNBytes(limit + 1) }
    require(bytes.size <= limit) { "Message exceeds $limit UTF-8 bytes." }
    val text = Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
    require(text.isNotBlank()) { "Message is empty." }
    val ready = CountDownLatch(1)
    val finished = CountDownLatch(1)
    val failure = AtomicReference<String?>()
    val receipt = AtomicReference<SentMessage?>()
    IrcClient(config,
        onState = { if (it.isReady) ready.countDown() },
        onSent = { receipt.set(it); finished.countDown() },
        onError = { failure.compareAndSet(null, it); ready.countDown(); finished.countDown() }
    ).use { client ->
        client.connect()
        check(ready.await(45, TimeUnit.SECONDS)) { "Timed out while connecting." }
        failure.get()?.let { error(it) }
        check(client.send(text)) { "Connection was not ready; message was not queued." }
        check(finished.await(180, TimeUnit.SECONDS)) { "Timed out while sending; delivery is uncertain. No retry was performed." }
        failure.get()?.let { error(it) }
        val sent = checkNotNull(receipt.get()) { "Connection ended without a send receipt." }
        println("Written to IRC: id=${sent.id}, parts=${sent.parts}. Printing is not acknowledged.")
    }
}
