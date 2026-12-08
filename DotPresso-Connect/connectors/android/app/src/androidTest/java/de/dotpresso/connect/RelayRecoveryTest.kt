// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Intent
import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayInputStream
import java.net.InetAddress
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.cert.CertificateFactory
import java.util.Base64
import java.util.Date
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory
import org.bouncycastle.asn1.ASN1Integer
import org.bouncycastle.asn1.DERBitString
import org.bouncycastle.asn1.DERNull
import org.bouncycastle.asn1.DERSequence
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.*
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Real service, Android Keystore and local TLS; never uses a user's app ID or IRC/printer. */
class RelayRecoveryTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)
    private fun await(reason: String, timeout: Long = 15000, check: () -> Boolean) {
        val end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeout)
        while (System.nanoTime() < end) {
            var ready = false
            main { ready = check() }
            if (ready) return
            Thread.sleep(50)
        }
        fail(reason)
    }

    private fun allViews(view: View): List<View> = listOf(view) + if (view is ViewGroup)
        (0 until view.childCount).flatMap { allViews(view.getChildAt(it)) } else emptyList()

    @Test(timeout = 45000)
    fun languageToggleRetainsUnsavedInputsAndPersistsTheChoice() {
        assumeTrue(context.packageName == "de.dotpresso.connect.testlab")
        main {
            ConnectionService.stop(context)
            BridgeState.initialize(context)
            BridgeState.save(AppConfig())
            UiSettings.select(context, UiLanguage.DE)
        }
        await("Old test connection did not stop") { ConnectionService.current == null }
        var activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val draft = "Draft stays here / Entwurf bleibt hier"
        val secret = "test-only-memory-value"
        fun toggle(): Activity {
            val monitor = instrumentation.addMonitor(MainActivity::class.java.name, null, false)
            try {
                main { activity.findViewById<View>(android.R.id.content).findViewWithTag<Button>("ui-language").performClick() }
                return checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 10000))
            } finally { instrumentation.removeMonitor(monitor) }
        }
        try {
            main {
                activity.window.decorView.findViewWithTag<EditText>("message-draft").setText(draft)
                activity.window.decorView.findViewWithTag<EditText>("setup-groupPassword").setText(secret)
                BridgeState.launchConnection.pause()
            }
            activity = toggle()
            main {
                val labels = allViews(activity.window.decorView).filterIsInstance<TextView>().map { it.text.toString() }
                assertTrue(labels.containsAll(listOf("Messages", "Apps", "Setup", "Save setup", "Allow notification access")))
                assertEquals(draft, activity.window.decorView.findViewWithTag<EditText>("message-draft").text.toString())
                assertEquals(secret, activity.window.decorView.findViewWithTag<EditText>("setup-groupPassword").text.toString())
                assertEquals("en", context.getSharedPreferences("connect-ui", 0).getString("language", null))
                assertEquals("", ConfigStore(context).load().groupPassword)
                assertNull(ConnectionService.current)
            }
            activity = toggle()
            main {
                val labels = allViews(activity.window.decorView).filterIsInstance<TextView>().map { it.text.toString() }
                assertTrue(labels.containsAll(listOf("Nachrichten", "Apps", "Einrichtung", "Einrichtung speichern")))
                assertEquals(draft, activity.window.decorView.findViewWithTag<EditText>("message-draft").text.toString())
                assertEquals(secret, activity.window.decorView.findViewWithTag<EditText>("setup-groupPassword").text.toString())
                assertEquals("de", context.getSharedPreferences("connect-ui", 0).getString("language", null))
            }
        } finally {
            main { ConnectionService.stop(context); activity.finish(); UiSettings.select(context, UiLanguage.DE) }
        }
    }

    @Test(timeout = 120000)
    fun reconnectsDrainsDurableMessagesAndRespectsExplicitStop() {
        // The property changes only the test build's package. A normal installation is never touched.
        assumeTrue("Build with -PconnectTestApp=true", context.packageName == "de.dotpresso.connect.testlab")
        val oldContext = SSLContext.getDefault()
        val tls = localTls()
        SSLContext.setDefault(tls)
        val server = tls.serverSocketFactory.createServerSocket(0, 5,
            InetAddress.getByName("127.0.0.1")) as SSLServerSocket
        server.soTimeout = 1000
        val executor = Executors.newSingleThreadExecutor()
        val connections = AtomicInteger()
        val bodies = LinkedBlockingQueue<String>()
        val failures = LinkedBlockingQueue<Throwable>()
        val peer = java.util.concurrent.atomic.AtomicReference<SSLSocket?>()
        val dropFirstPart = java.util.concurrent.atomic.AtomicBoolean(false)
        val running = java.util.concurrent.atomic.AtomicBoolean(true)
        executor.submit {
            while (running.get()) try {
                (server.accept() as SSLSocket).use { socket ->
                    connections.incrementAndGet()
                    peer.set(socket)
                    socket.soTimeout = 10000
                    val reader = socket.inputStream.bufferedReader()
                    val writer = socket.outputStream.bufferedWriter()
                    fun reply(line: String) { writer.write(line + "\r\n"); writer.flush() }
                    val fragments = mutableMapOf<String, MutableMap<Int, String>>()
                    while (running.get()) {
                        val line = reader.readLine() ?: break
                        when {
                            line.startsWith("USER ") -> reply(":test 001 DPTest :Welcome")
                            line == "JOIN #test" -> reply(":DPTest!u@localhost JOIN :#test")
                            line.startsWith("PING :") -> reply("PONG :" + line.substringAfter(" :"))
                            line.startsWith("PRIVMSG #test :") -> {
                                val p = line.substringAfter(" :").split(' ')
                                val (index, total) = p[2].split('/').map(String::toInt)
                                if (index == 1 && total > 1 && dropFirstPart.compareAndSet(true, false)) break
                                val parts = fragments.getOrPut(p[1]) { mutableMapOf() }
                                parts[index] = p[3]
                                if (parts.size == total) {
                                    val blob = Base64.getDecoder().decode((1..total).joinToString("") { parts.getValue(it) })
                                    bodies.add(decrypt(blob))
                                    fragments.remove(p[1])
                                }
                            }
                        }
                    }
                }
            } catch (_: java.net.SocketTimeoutException) {
                // Accept/read timeouts allow the fixture to terminate without touching external networks.
            } catch (error: Exception) {
                if (running.get() && error !is java.net.SocketException) failures.add(error)
            }
        }
        main {
            BridgeState.initialize(context)
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.save(AppConfig(host = "127.0.0.1", port = server.localPort,
                nick = "DPTest", channel = "#test", groupPassword = "synthetic-test-group",
                rules = mapOf(Messenger.WHATSAPP to SourceRule(true, chats = setOf("Test Chat")),
                    Messenger.SIGNAL to SourceRule(true, chats = setOf("Test Chat")))))
        }
        var activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            await("Opening the configured app did not connect automatically") { BridgeState.ready }
            assertEquals("Duplicate initial connection", 1, connections.get())
            peer.get()?.close()
            await("Unexpected disconnect did not schedule reconnect") { !BridgeState.ready && BridgeState.connecting }
            val postedAt = System.currentTimeMillis()
            val whatsappRaw = "*offline-whatsapp* ~strike~ `*literal*`"
            val signalRaw = "**offline-signal** x^2^ H<sub>2</sub>O"
            main {
                postSynthetic("com.whatsapp", whatsappRaw, postedAt)
                postSynthetic("org.thoughtcrime.securesms", signalRaw, postedAt + 1)
                postSynthetic("com.whatsapp", whatsappRaw, postedAt)
                postSynthetic("com.whatsapp", "before-upgrade", BridgeState.captureSince - 1)
                postSynthetic("com.whatsapp", "unapproved-chat", postedAt + 2, "Other Chat")
            }
            val stored = DurableOutbox(OutboxStore(context)::load, {})
            assertEquals("Capture/deduplication did not survive re-opening storage", 2, stored.snapshot().size)
            val encrypted = java.io.File(context.noBackupFilesDir, "outbox-v1.aesgcm").readBytes()
            assertFalse(String(encrypted, Charsets.ISO_8859_1).contains("offline-whatsapp"))
            val whatsapp = checkNotNull(bodies.poll(15, TimeUnit.SECONDS))
            val signal = checkNotNull(bodies.poll(15, TimeUnit.SECONDS))
            assertTrue(whatsapp.contains("WhatsApp") && whatsapp.contains("offline-whatsapp"))
            assertTrue(signal.contains("Signal") && signal.contains("offline-signal"))
            assertTrue(whatsapp.endsWith("**\n**offline-whatsapp** ~~strike~~ `*literal*`"))
            assertTrue(signal.endsWith("**\n$signalRaw"))
            assertFalse(whatsapp.startsWith("~~~"))
            assertFalse(signal.endsWith("\n~~~"))
            await("Sent entry remained queued") { BridgeState.queuedCount == 0 }
            assertTrue("Service never reconnected", connections.get() >= 2)

            // Partial multipart transmission is incomplete and therefore safe to retry automatically.
            dropFirstPart.set(true)
            val longText = "multipart-test ".repeat(100)
            main { assertTrue(BridgeState.enqueue(longText, "Test")) }
            assertEquals(longText, bodies.poll(20, TimeUnit.SECONDS))
            await("Partial-send retry was not removed") { BridgeState.queuedCount == 0 }

            main { ConnectionService.stop(context) }
            await("Explicit stop did not finish") { ConnectionService.current == null }
            main { assertTrue(BridgeState.enqueue("paused-one", "Test")) }
            val countAtStop = connections.get()
            Thread.sleep(6000)
            assertEquals("Explicit stop reconnected automatically", countAtStop, connections.get())
            assertNull("Paused queue was sent", bodies.poll())
            main { assertEquals(1, BridgeState.queuedCount); activity.finish() }
            instrumentation.waitForIdleSync()
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            assertEquals("paused-one", bodies.poll(15, TimeUnit.SECONDS))
            await("Paused entry remained queued") { BridgeState.queuedCount == 0 }

            main { ConnectionService.stop(context) }
            await("Second stop did not finish") { ConnectionService.current == null }
            main {
                assertTrue(BridgeState.enqueue("uncertain-one", "Test"))
                val queue = checkNotNull(BridgeState.outbox)
                queue.beforeFinalWrite(queue.snapshot().single().id)
                ConnectionService.start(context, BridgeState.config)
            }
            await("Final reconnect was not ready") { BridgeState.ready }
            assertNull("Uncertain send was blindly repeated", bodies.poll(1000, TimeUnit.MILLISECONDS))
            main {
                assertEquals(1, BridgeState.uncertainCount)
                checkNotNull(BridgeState.outbox).retryUncertain()
                ConnectionService.current?.requestPump()
            }
            assertEquals("uncertain-one", bodies.poll(10, TimeUnit.SECONDS))
            await("Reviewed send remained queued") { BridgeState.queuedCount == 0 }
            assertNull("Unexpected duplicate message", bodies.poll(500, TimeUnit.MILLISECONDS))

            // A new share is an explicit send: resume the paused session and deliver over real local TLS/DP1.
            main { ConnectionService.stop(context) }
            await("Share precondition did not stop") { ConnectionService.current == null }
            main {
                context.startActivity(Intent(context, ShareActivity::class.java).setAction(Intent.ACTION_SEND)
                    .setType("text/html").putExtra(Intent.EXTRA_TEXT, "Automatic shared text")
                    .putExtra(Intent.EXTRA_HTML_TEXT, "<h2>Automatic share</h2><p><b>Formatted</b> text</p>")
                    .putExtra(Intent.EXTRA_SUBJECT, "Synthetic share")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            val shared = checkNotNull(bodies.poll(15, TimeUnit.SECONDS))
            assertTrue(shared.startsWith("**Shared text · Synthetic share · "))
            assertTrue(shared.endsWith("## Automatic share\n\n**Formatted** text"))
            await("Automatic share remained queued") { BridgeState.queuedCount == 0 }
            assertNull("Automatic share was repeated", bodies.poll(500, TimeUnit.MILLISECONDS))
            assertTrue("Local TLS fixture failed: $failures", failures.isEmpty())
        } finally {
            main { ConnectionService.stop(context); activity.finish() }
            running.set(false)
            peer.get()?.close()
            server.close()
            executor.shutdownNow()
            SSLContext.setDefault(oldContext)
        }
    }

    private fun decrypt(blob: ByteArray): String {
        val key = org.bouncycastle.crypto.generators.SCrypt.generate("synthetic-test-group".toByteArray(),
            "DotPresso-Online|#test".toByteArray(), 16384, 8, 1, 32)
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(javax.crypto.Cipher.DECRYPT_MODE, javax.crypto.spec.SecretKeySpec(key, "AES"),
            javax.crypto.spec.GCMParameterSpec(128, blob.copyOfRange(1, 13)))
        cipher.updateAAD(byteArrayOf(blob[0]) + "#test".toByteArray())
        return String(cipher.doFinal(blob.copyOfRange(13, blob.size)), Charsets.UTF_8)
    }

    private fun postSynthetic(pkg: String, text: String, timestamp: Long, chat: String = "Test Chat") {
        val own = androidx.core.app.Person.Builder().setName("Local User").setKey("self").build()
        val sender = androidx.core.app.Person.Builder().setName("Alice").setKey("alice").build()
        val style = androidx.core.app.NotificationCompat.MessagingStyle(own)
            .setConversationTitle(chat).addMessage(text, timestamp, sender)
        val notification = androidx.core.app.NotificationCompat.Builder(context, "synthetic-test")
            .setSmallIcon(R.drawable.ic_connect).setStyle(style).build()
        val sbn = android.service.notification.StatusBarNotification(pkg, pkg, 1, null,
            android.os.Process.myUid(), android.os.Process.myPid(), 0, notification,
            android.os.Process.myUserHandle(), timestamp)
        MessengerNotifications().onNotificationPosted(sbn)
    }

    /** Generate a short-lived self-signed loopback certificate; no test private key is shipped. */
    private fun localTls(): SSLContext {
        val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val algorithm = AlgorithmIdentifier(PKCSObjectIdentifiers.sha256WithRSAEncryption, DERNull.INSTANCE)
        val generator = V3TBSCertificateGenerator().apply {
            setSerialNumber(ASN1Integer(1))
            setSignature(algorithm)
            setIssuer(X500Name("CN=localhost"))
            setSubject(X500Name("CN=localhost"))
            setStartDate(Time(Date(System.currentTimeMillis() - 60000)))
            setEndDate(Time(Date(System.currentTimeMillis() + 3600000)))
            setSubjectPublicKeyInfo(SubjectPublicKeyInfo.getInstance(pair.public.encoded))
            setExtensions(Extensions(Extension(Extension.subjectAlternativeName, false,
                GeneralNames(GeneralName(GeneralName.iPAddress, "127.0.0.1")).encoded)))
        }
        val tbs = generator.generateTBSCertificate()
        val signed = Signature.getInstance("SHA256withRSA").run {
            initSign(pair.private); update(tbs.encoded); sign()
        }
        val cert = CertificateFactory.getInstance("X.509").generateCertificate(ByteArrayInputStream(
            DERSequence(arrayOf(tbs, algorithm, DERBitString(signed))).encoded))
        val keys = KeyStore.getInstance("PKCS12").apply {
            load(null, null); setKeyEntry("test", pair.private, "test-only".toCharArray(), arrayOf(cert))
        }
        val km = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply {
            init(keys, "test-only".toCharArray())
        }
        val tm = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(keys) }
        return SSLContext.getInstance("TLS").apply { init(km.keyManagers, tm.trustManagers, null) }
    }
}
