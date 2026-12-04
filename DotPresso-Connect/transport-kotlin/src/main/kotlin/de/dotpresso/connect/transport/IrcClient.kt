// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

data class SentMessage(val id: String, val parts: Int)

enum class ConnectionState { CONNECTING, READY, DISCONNECTED }
data class ConnectionStatus(val state: ConnectionState, val message: String) {
    val isReady: Boolean get() = state == ConnectionState.READY
}

/** Platform-independent, single-use TLS sender. Callbacks execute on transport threads. */
class IrcClient(
    private val config: IrcConfig,
    private val onState: (ConnectionStatus) -> Unit = {},
    private val onSent: (SentMessage) -> Unit = {},
    private val onError: (String) -> Unit = {}
) : AutoCloseable {
    private val sender = Executors.newSingleThreadExecutor()
    private val lock = Any()
    private val sending = AtomicBoolean(false)
    private val started = AtomicBoolean(false)
    @Volatile private var running = true
    @Volatile private var ready = false
    @Volatile private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private var codec: Dp1Codec? = null
    private var lastDataLineAt = 0L // Accessed only by the sender executor.

    fun connect() {
        config.validate()
        check(running && started.compareAndSet(false, true)) { "Create a new IrcClient for each connection." }
        Thread({
            try {
                onState(ConnectionStatus(ConnectionState.CONNECTING, "Connecting to ${config.host}:${config.port}"))
                codec = Dp1Codec(config.groupPassword, config.channel, config.options.maxMessageBytes)
                if (!running) return@Thread
                val raw = Socket()
                socket = raw
                if (!running) { raw.close(); return@Thread }
                raw.connect(InetSocketAddress(config.host, config.port), config.options.connectTimeoutMillis)
                raw.soTimeout = config.options.registrationTimeoutMillis
                val tls = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                    .createSocket(raw, config.host, config.port, true) as SSLSocket
                socket = tls
                tls.sslParameters = tls.sslParameters.apply { endpointIdentificationAlgorithm = "HTTPS" }
                tls.startHandshake()
                synchronized(lock) { writer = tls.outputStream.bufferedWriter(Charsets.UTF_8) }
                val protocol = IrcProtocol(config, ::write)
                protocol.start()
                val reader = tls.inputStream.bufferedReader(Charsets.UTF_8)
                while (running) {
                    val line = readLine(reader) ?: throw IOException("The IRC server closed the connection.")
                    protocol.handle(line)
                    if (protocol.ready && !ready) {
                        ready = true
                        tls.soTimeout = config.options.idleTimeoutMillis
                        onState(ConnectionStatus(ConnectionState.READY, "Connected as ${protocol.nick} in ${config.channel}"))
                    }
                }
            } catch (e: Exception) {
                if (running) onError(e.message ?: "Connection failed.")
            } finally {
                ready = false
                running = false
                try { socket?.close() } catch (_: IOException) {}
                synchronized(lock) { writer = null }
                sender.shutdownNow()
                onState(ConnectionStatus(ConnectionState.DISCONNECTED, "Disconnected"))
            }
        }, "DotPresso-IRC").start()
    }

    fun send(text: String): Boolean {
        if (!running || !ready || sender.isShutdown) return false
        if (!sending.compareAndSet(false, true)) return false
        return try {
            sender.execute {
                var error: String? = null
                val receipt = try {
                    val encoded = checkNotNull(codec).encode(text)
                    val parts = encoded.lines
                    parts.forEach { part ->
                        if (lastDataLineAt != 0L) {
                            val delay = TimeUnit.MILLISECONDS.toNanos(config.options.sendPauseMillis) -
                                (System.nanoTime() - lastDataLineAt)
                            if (delay > 0) TimeUnit.NANOSECONDS.sleep(delay)
                        }
                        check(ready && running) { "Connection interrupted; the message was not retried." }
                        write("PRIVMSG ${config.channel} :$part")
                        lastDataLineAt = System.nanoTime()
                    }
                    SentMessage(encoded.id, parts.size)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    null
                } catch (e: Exception) {
                    error = e.message ?: "Sending failed."
                    null
                } finally {
                    sending.set(false)
                }
                if (receipt != null) onSent(receipt)
                error?.let(onError)
            }
            true
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            sending.set(false)
            false
        }
    }

    private fun write(line: String) = synchronized(lock) {
        check(running) { "The connection is closed." }
        require('\r' !in line && '\n' !in line) { "Invalid IRC line." }
        require(line.toByteArray(Charsets.UTF_8).size + 2 <= 512) { "The IRC line exceeds 512 bytes." }
        val out = writer ?: throw IOException("Not connected.")
        out.write(line + "\r\n")
        out.flush()
    }

    private fun readLine(reader: BufferedReader): String? {
        val line = StringBuilder()
        while (true) {
            val ch = reader.read()
            if (ch == -1) return null
            if (ch == 10) return line.toString().removeSuffix("\r")
            check(line.length < 8192) { "The IRC server sent an oversized line." }
            line.append(ch.toChar())
        }
    }

    override fun close() {
        running = false
        ready = false
        try { socket?.close() } catch (_: IOException) {}
        sender.shutdownNow()
    }
}
