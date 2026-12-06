// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.view.PixelCopy
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.inspector.WindowInspector
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.time.Instant
import java.security.MessageDigest
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in documentation fixture. Simulates states; never connects or grants notification access. */
class DocumentationScreenshots {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)
    private fun views(view: View): List<View> = listOf(view) + if (view is ViewGroup)
        (0 until view.childCount).flatMap { views(view.getChildAt(it)) } else emptyList()

    @Test(timeout = 90000)
    fun captureEnglishGuide() {
        assumeTrue("Requires an isolated test app and explicit screenshot opt-in",
            Build.VERSION.SDK_INT >= 31 && context.packageName == "de.dotpresso.connect.testlab" &&
                InstrumentationRegistry.getArguments().getString("documentationScreenshots") == "true")
        val now = Instant.parse("2026-12-05T13:20:00Z").toEpochMilli()
        val config = AppConfig(name = "My DotPresso printer", host = "irc.example.invalid",
            nick = "PaperPhone", channel = "#dotpresso-demo", groupPassword = "demo-only-not-a-real-secret",
            rules = Messenger.entries.associateWith { source -> when (source) {
                Messenger.WHATSAPP -> SourceRule(true, chats = setOf("Alex", "Family"))
                Messenger.SIGNAL -> SourceRule(true, chats = setOf("Sam"))
                else -> SourceRule()
            } }, appRules = mapOf(
                "com.whatsapp" to AppRule("WhatsApp", SourceRule(true, chats = setOf("Alex", "Family"))),
                "org.thoughtcrime.securesms" to AppRule("Signal", SourceRule(true, chats = setOf("Sam"))),
                "example.demo.mail" to AppRule("Demo Mail", SourceRule(true, true)),
                "example.demo.calendar" to AppRule("Demo Calendar", SourceRule(true, true))), legacyAppFallback = false)
        main {
            assertNull("No service is permitted in this fixture", ConnectionService.current)
            BridgeState.initialize(context)
            UiSettings.select(context, UiLanguage.EN)
            BridgeState.save(config)
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.history.clear()
            BridgeState.log.clear()
            // In-memory demo state prevents automatic connection. The host is deliberately invalid too.
            BridgeState.ready = true
            BridgeState.connecting = false
            BridgeState.connectionError = null
            BridgeState.setStatus("Verbunden · #dotpresso-demo", "Connected · #dotpresso-demo")
            val whatsapp = IncomingText(Messenger.WHATSAPP, "demo-alex", "Alex", "Alex",
                "See you at *18:30*!", now)
            BridgeState.addHistory(HistoryItem("WhatsApp", whatsapp.printableText(), now, "demo-1"))
            val mail = IncomingText(AppSource("example.demo.mail", "Demo Mail"), "demo-mail", "Delivery update",
                "Delivery update", "Your parcel arrives tomorrow.", now + 120000)
            BridgeState.addHistory(HistoryItem("Demo Mail", mail.printableText(), now + 120000, "demo-3"))
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        main { activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        fun all() = views(activity.window.decorView)
        fun button(label: String) = all().filterIsInstance<Button>().single { it.text.toString() == label }
        fun demoIndicators() {
            all().filterIsInstance<ConnectionIndicator>().forEach { indicator ->
                val label = indicator.contentDescription.toString().substringBefore(":")
                val rule = config.appRules.values.firstOrNull { it.label == label }?.rule ?: SourceRule()
                indicator.update(providerHealth(ProviderAppState.AVAILABLE, rule, true,
                    LinkPhase.READY, BridgeState.ircPhase))
            }
            all().filterIsInstance<TextView>().first { it.text.toString().startsWith("Notification access:") }
                .text = "Notification access: connected"
        }
        fun settle() {
            instrumentation.waitForIdleSync()
            main {
                // A stopped/locked window may defer traversal. Lay out only our own native
                // views at their existing window dimensions before drawing documentation.
                val decor = activity.window.decorView
                val width = decor.width; val height = decor.height
                assertTrue(width > 0 && height > 0)
                views(decor).forEach { it.forceLayout() }
                decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
                decor.layout(0, 0, width, height)
                views(decor).forEach { it.jumpDrawablesToCurrentState() }
            }
            Thread.sleep(350)
        }
        fun export(target: File) {
            // Gradle removes the disposable package after the run. Preserve only our six
            // synthetic PNGs in a shell-owned directory for the documented adb pull step.
            require(target.name.matches(Regex("[0-9]{2}-[a-z-]+\\.png")))
            val output = "/data/local/tmp/dotpresso-connect-documentation/${target.name}"
            fun shell(command: String): String = ParcelFileDescriptor.AutoCloseInputStream(
                instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes().toString(Charsets.UTF_8) }
            shell("mkdir -p /data/local/tmp/dotpresso-connect-documentation")
            // UiAutomation executes an argv command, not shell quote/redirection syntax.
            // Stream our PNG to dd's stdin; do not make shell read app-private storage.
            val descriptors = instrumentation.uiAutomation.executeShellCommandRw("dd of=$output")
            ParcelFileDescriptor.AutoCloseOutputStream(descriptors[1]).use { stream ->
                target.inputStream().use { it.copyTo(stream) }
            }
            ParcelFileDescriptor.AutoCloseInputStream(descriptors[0]).use { it.readBytes() }
            val expected = MessageDigest.getInstance("SHA-256").digest(target.readBytes())
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            assertEquals("Screenshot export checksum mismatch", expected, shell("sha256sum $output").substringBefore(' '))
        }
        fun capture(name: String, window: Window = activity.window) {
            settle()
            val done = CountDownLatch(1)
            var result = -1
            lateinit var bitmap: Bitmap
            main {
                assertNull("Screenshots must never start a connection", ConnectionService.current)
                val decor = window.decorView
                val frame = if (window === activity.window)
                    (activity.findViewById<ViewGroup>(android.R.id.content)).getChildAt(0) else decor
                val position = IntArray(2).also(frame::getLocationInWindow)
                val rect = Rect(position[0] + frame.paddingLeft, position[1] + frame.paddingTop,
                    position[0] + frame.width - frame.paddingRight, position[1] + frame.height - frame.paddingBottom)
                bitmap = Bitmap.createBitmap(rect.width(), rect.height(), Bitmap.Config.ARGB_8888)
                try {
                    PixelCopy.request(window, rect, bitmap, { result = it; done.countDown() }, Handler(Looper.getMainLooper()))
                } catch (_: IllegalArgumentException) {
                    // A locked development phone has no active window surface. Capture only
                    // our own laid-out native view tree, without interacting with the lock screen.
                    val canvas = Canvas(bitmap)
                    canvas.translate(-rect.left.toFloat(), -rect.top.toFloat())
                    decor.draw(canvas)
                    result = PixelCopy.SUCCESS
                    done.countDown()
                }
            }
            assertTrue("Screenshot timed out", done.await(5, TimeUnit.SECONDS))
            assertEquals("Could not capture app window", PixelCopy.SUCCESS, result)
            val target = File(context.getExternalFilesDir(null), "documentation/$name.png")
            target.parentFile!!.mkdirs()
            target.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
            export(target)
        }
        fun tab(label: String) { main { button(label).performClick(); demoIndicators() }; settle() }
        fun scrollTo(view: View) {
            val page = generateSequence(view.parent) { it.parent }.filterIsInstance<ScrollView>().first()
            val pos = IntArray(2).also(view::getLocationOnScreen)
            val top = IntArray(2).also(page::getLocationOnScreen)
            page.scrollBy(0, pos[1] - top[1])
        }
        try {
            settle()
            main {
                all().filterIsInstance<CheckBox>().single { it.text.toString() == "Show checked apps only" }.isChecked = true
                demoIndicators()
                activity.window.decorView.findViewWithTag<EditText>("message-draft").setText("Hello from DotPresso!")
            }
            capture("01-messages")
            tab("Setup")
            main { scrollTo(button("Scan DotPresso invitation")) }
            capture("02-invitation")
            main {
                val server = activity.window.decorView.findViewWithTag<EditText>("setup-host")
                val page = generateSequence(server.parent) { it.parent }.filterIsInstance<ScrollView>().first()
                val pos = IntArray(2).also(server::getLocationOnScreen)
                val top = IntArray(2).also(page::getLocationOnScreen)
                page.scrollBy(0, pos[1] - top[1] - 100)
            }
            capture("03-connection-details")
            tab("Apps")
            capture("04-notification-access")
            main {
                scrollTo(activity.window.decorView.findViewWithTag<EditText>("app-search"))
            }
            capture("05-chat-selection")
            tab("Messages")
            main {
                BridgeState.launchConnection.pause()
                BridgeState.ready = false
                BridgeState.setStatus("Nicht verbunden", "Not connected")
                val queue = checkNotNull(BridgeState.outbox)
                for (index in 1..2) queue.enqueue(OutboxItem("demo-queued-$index", config.outboxRoute(),
                    "Demo queued message $index", "You", "Demo queued message $index", now))
                queue.beforeFinalWrite("demo-queued-2")
                BridgeState.changed()
                demoIndicators()
                all().filterIsInstance<Button>().single { it.text.toString().startsWith("Outbox ·") }.performClick()
            }
            settle()
            // WindowInspector lists this process's windows only. Draw the native dialog view,
            // excluding system bars, keyboard suggestions and notifications from other apps.
            lateinit var dialogBitmap: Bitmap
            main {
                assertNull(ConnectionService.current)
                val dialogRoot = WindowInspector.getGlobalWindowViews().last { root ->
                    views(root).filterIsInstance<TextView>().any { it.text.toString() == "Encrypted outbox" }
                }
                dialogBitmap = Bitmap.createBitmap(dialogRoot.width, dialogRoot.height, Bitmap.Config.ARGB_8888)
                dialogRoot.draw(Canvas(dialogBitmap))
            }
            val outboxImage = File(context.getExternalFilesDir(null), "documentation/06-outbox.png")
            outboxImage.outputStream().use {
                assertTrue(dialogBitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            dialogBitmap.recycle()
            export(outboxImage)
        } finally {
            main {
                activity.finish()
                BridgeState.ready = false
                BridgeState.connecting = false
                checkNotNull(BridgeState.outbox).discard()
                BridgeState.save(AppConfig())
                BridgeState.history.clear()
                BridgeState.log.clear()
                assertNull(ConnectionService.current)
            }
        }
    }
}
