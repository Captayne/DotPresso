// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.nio.file.Files
import java.security.KeyStore
import java.util.Base64
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory
import org.bouncycastle.crypto.generators.SCrypt
import org.junit.Assert.*
import org.junit.Test

/** Counts actual IRC messages on a local TLS connection, independently of UI callbacks. */
class IrcClientTest {
    private data class WireMessage(val id: String, val blob: ByteArray, val parts: Int)

    @Test fun closedClientsCannotStartANewConnection() {
        val client = IrcClient(IrcConfig("localhost", 6697, "Test", "#test", "group"))
        client.close()
        assertThrows(IllegalStateException::class.java) { client.connect() }
    }

    @Test(timeout = 30000)
    fun sendsOnceRejectsConcurrentSubmissionAndAllowsANewExplicitSend() {
        val folder = Files.createTempDirectory("dotpresso-irc-test-").toFile()
        val keyFile = File(folder, "localhost.p12")
        val keytool = File(System.getProperty("java.home"),
            "bin/keytool" + if (System.getProperty("os.name").orEmpty().startsWith("Windows")) ".exe" else "")
        val previousContext = SSLContext.getDefault()
        val executor = Executors.newSingleThreadExecutor()
        var client: IrcClient? = null
        var listener: SSLServerSocket? = null
        try {
            // Ephemeral test key only. It is never packaged in the Android application.
            val process = ProcessBuilder(keytool.path, "-genkeypair", "-noprompt",
                "-alias", "localhost", "-keyalg", "RSA", "-keysize", "2048",
                "-dname", "CN=localhost", "-ext", "SAN=ip:127.0.0.1,dns:localhost",
                "-validity", "2", "-storetype", "PKCS12", "-keystore", keyFile.path,
                "-storepass", "test-password", "-keypass", "test-password")
                .redirectErrorStream(true).redirectOutput(File(folder, "keytool.log")).start()
            assertTrue("keytool did not finish", process.waitFor(10, TimeUnit.SECONDS))
            assertEquals(0, process.exitValue())
            val keys = KeyStore.getInstance("PKCS12").apply {
                keyFile.inputStream().use { load(it, "test-password".toCharArray()) }
            }
            val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply {
                init(keys, "test-password".toCharArray())
            }
            val trusted = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
                load(null, null)
                setCertificateEntry("localhost", keys.getCertificate("localhost"))
            }
            val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply {
                init(trusted)
            }
            val serverContext = SSLContext.getInstance("TLS").apply { init(kmf.keyManagers, null, null) }
            SSLContext.setDefault(SSLContext.getInstance("TLS").apply { init(null, tmf.trustManagers, null) })
            listener = serverContext.serverSocketFactory.createServerSocket(
                0, 1, InetAddress.getByName("127.0.0.1")) as SSLServerSocket
            listener.soTimeout = 10000
            val server = listener
            val wire = LinkedBlockingQueue<WireMessage>()
            val receipts = LinkedBlockingQueue<SentMessage>()
            val errors = LinkedBlockingQueue<String>()
            val ready = CountDownLatch(1)
            val peer = executor.submit {
                (server.accept() as SSLSocket).use { socket ->
                    socket.soTimeout = 10000
                    val reader = socket.inputStream.bufferedReader(Charsets.UTF_8)
                    val writer = socket.outputStream.bufferedWriter(Charsets.UTF_8)
                    val fragments = mutableMapOf<String, MutableMap<Int, String>>()
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.startsWith("USER ")) {
                            writer.write(":test 001 DPConnect :Welcome\r\n")
                            writer.flush()
                        } else if (line == "JOIN #test") {
                            writer.write(":DPConnect!u@localhost JOIN :#test\r\nPING :test\r\n")
                            writer.flush()
                        } else if (line.startsWith("PRIVMSG #test :")) {
                            val p = line.substringAfter(" :").split(' ')
                            check(p.size == 4 && p[0] == "DP1")
                            val (index, total) = p[2].split('/').map(String::toInt)
                            val parts = fragments.getOrPut(p[1]) { mutableMapOf() }
                            check(parts.put(index, p[3]) == null) { "Duplicate fragment received" }
                            if (parts.size == total) {
                                val data = (1..total).joinToString("") { parts.getValue(it) }
                                wire.add(WireMessage(p[1], Base64.getDecoder().decode(data), total))
                                fragments.remove(p[1])
                            }
                        }
                    }
                }
            }
            val connection = IrcClient(
                IrcConfig("127.0.0.1", server.localPort, "DPConnect", "#test", "group-password"),
                onState = { status -> if (status.isReady) ready.countDown() },
                onSent = { receipts.add(it) }, onError = { errors.add(it) })
            client = connection
            connection.connect()
            assertTrue("Registration failed: $errors", ready.await(10, TimeUnit.SECONDS))

            // More than one fragment keeps the first transfer active during the second call.
            val text = "Grüße vom Smartphone 🌍\n".repeat(30)
            val finalMarkers = AtomicInteger()
            assertTrue(connection.send(text) { finalMarkers.incrementAndGet() })
            assertFalse("A second submission during an active send must be rejected", connection.send(text))
            val first = checkNotNull(receipts.poll(5, TimeUnit.SECONDS)) { "Missing send receipt: $errors" }
            val firstWire = checkNotNull(wire.poll(5, TimeUnit.SECONDS))
            assertTrue(first.parts > 1)
            assertEquals(first.id, firstWire.id)
            assertEquals(first.parts, firstWire.parts)
            assertEquals(text, decrypt(firstWire.blob))
            assertEquals("Exactly one final-write marker per message", 1, finalMarkers.get())
            assertNull("Unexpected duplicate message", wire.poll(200, TimeUnit.MILLISECONDS))

            // Intentionally sending identical text again is valid; no content/time heuristic drops it.
            assertTrue(connection.send(text))
            val second = checkNotNull(receipts.poll(5, TimeUnit.SECONDS))
            val secondWire = checkNotNull(wire.poll(5, TimeUnit.SECONDS))
            assertEquals(second.id, secondWire.id)
            assertNotEquals(first.id, second.id)
            assertEquals(text, decrypt(secondWire.blob))
            assertNull("Unexpected third message", wire.poll(200, TimeUnit.MILLISECONDS))
            assertNull("Unexpected extra callback", receipts.poll())
            assertTrue("Client reported errors: $errors", errors.isEmpty())
            // A failed durable commit must prevent the final fragment from reaching the wire.
            assertTrue(connection.send("Must remain queued") { throw IOException("Journal unavailable") })
            assertEquals("Journal unavailable", errors.poll(5, TimeUnit.SECONDS))
            assertNull("Final fragment escaped a failed journal commit", wire.poll(200, TimeUnit.MILLISECONDS))
            assertNull("Failed journal produced a receipt", receipts.poll())
            connection.close()
            peer.get(5, TimeUnit.SECONDS)
        } finally {
            client?.close()
            listener?.close()
            executor.shutdownNow()
            SSLContext.setDefault(previousContext)
            Files.deleteIfExists(keyFile.toPath())
            Files.deleteIfExists(File(folder, "keytool.log").toPath())
            Files.deleteIfExists(folder.toPath())
        }
    }

    private fun decrypt(blob: ByteArray): String {
        val key = SCrypt.generate("group-password".toByteArray(),
            "DotPresso-Online|#test".toByteArray(), 16384, 8, 1, 32)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"),
            GCMParameterSpec(128, blob.copyOfRange(1, 13)))
        cipher.updateAAD(byteArrayOf(blob[0]) + "#test".toByteArray())
        return String(cipher.doFinal(blob.copyOfRange(13, blob.size)), Charsets.UTF_8)
    }
}
