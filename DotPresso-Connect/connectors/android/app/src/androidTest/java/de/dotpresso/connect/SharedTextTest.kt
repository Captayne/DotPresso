// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.os.Build
import android.os.ParcelFileDescriptor
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import android.widget.Button
import android.widget.TextView
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class SharedTextTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)
    private fun isolated() = assumeTrue(context.packageName == "de.dotpresso.connect.testlab" && Build.VERSION.SDK_INT >= 29)
    private fun views(v: View): List<View> = listOf(v) + if (v is ViewGroup)
        (0 until v.childCount).flatMap { views(v.getChildAt(it)) } else emptyList()
    private fun await(reason: String, check: () -> Boolean) {
        val end = System.nanoTime() + TimeUnit.SECONDS.toNanos(15)
        while (System.nanoTime() < end) {
            var ready = false; main { ready = check() }
            if (ready) return
            Thread.sleep(50)
        }
        fail(reason)
    }
    private fun allWindows() = WindowInspector.getGlobalWindowViews().flatMap(::views)

    @Test fun shareAndSelectionTargetsResolveWithTheSuppliedAdaptiveIcon() {
        isolated()
        for (type in listOf("text/plain", "text/html", "text/markdown")) {
            val matches = context.packageManager.queryIntentActivities(Intent(Intent.ACTION_SEND).setType(type)
                .setPackage(context.packageName), PackageManager.MATCH_DEFAULT_ONLY)
            assertEquals(1, matches.size)
            assertEquals(ShareActivity::class.java.name, matches.single().activityInfo.name)
        }
        assertEquals(ShareActivity::class.java.name, context.packageManager.resolveActivity(
            Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain").setPackage(context.packageName),
            PackageManager.MATCH_DEFAULT_ONLY)!!.activityInfo.name)
        val icon = context.packageManager.getApplicationIcon(context.packageName)
        assertTrue(icon is AdaptiveIconDrawable)
        if (Build.VERSION.SDK_INT < 31) return
        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        icon.setBounds(0, 0, 512, 512); icon.draw(Canvas(bitmap))
        // Native resource rendering for review, not a modified copy of the supplied artwork.
        fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(
            instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes().toString(Charsets.UTF_8) }
        shell("mkdir -p /data/local/tmp/dotpresso-connect-review")
        val bytes = java.io.ByteArrayOutputStream().use { out ->
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)); out.toByteArray()
        }
        val pipe = instrumentation.uiAutomation.executeShellCommandRw("dd of=/data/local/tmp/dotpresso-connect-review/icon-070.png")
        ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]).use { it.write(bytes) }
        ParcelFileDescriptor.AutoCloseInputStream(pipe[0]).use { it.readBytes() }
        val hash = java.security.MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 255) }
        assertEquals(hash, shell("sha256sum /data/local/tmp/dotpresso-connect-review/icon-070.png").substringBefore(' '))
        bitmap.recycle()
    }

    @Test fun clipHtmlAndAndroidStyleSpansBecomeMarkdownWithoutReadingTheSystemClipboard() {
        isolated()
        val clip = ClipData.newHtmlText("example", "Heading bold", "<h2>Heading</h2><b>bold</b><img src='file:///not-read'>")
        val html = checkNotNull(SharedTextReader.clip(clip))
        assertEquals("## Heading\n\n**bold**", html.markdown)
        val spans = SpannableString("bold plain").apply { setSpan(StyleSpan(Typeface.BOLD), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
        assertTrue(checkNotNull(SharedTextReader.text(spans)).markdown.contains("**bold** plain"))
        main {
            val editor = MessageEditText(context)
            editor.setText("before after"); editor.setSelection(7, 12)
            editor.insertShared(html)
            assertTrue(editor.text.startsWith("before ## Heading"))
        }
        val uri = ClipData.newRawUri("not opened", android.net.Uri.parse("content://invalid.example/private"))
        assertNull(SharedTextReader.clip(uri))
    }

    @Test(timeout = 60000) fun sharesSendImmediatelyWithoutChangingDraftsSettingsOrSendingAgainOnRecreation() {
        isolated()
        main {
            BridgeState.initialize(context); assertNull(ConnectionService.current)
            BridgeState.save(AppConfig(host = "irc.example.invalid", channel = "#test", groupPassword = "synthetic-only"))
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.ready = true // No service or external network is allowed in this fixture.
            UiSettings.select(context, UiLanguage.EN)
        }
        var activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        fun share(text: String, html: String?, process: Boolean = false) {
            main { context.startActivity(Intent(context, ShareActivity::class.java)
                .setAction(if (process) Intent.ACTION_PROCESS_TEXT else Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text).putExtra(Intent.EXTRA_PROCESS_TEXT, text)
                .putExtra(Intent.EXTRA_HTML_TEXT, html).putExtra(Intent.EXTRA_SUBJECT, "Example selection")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        try {
            main { activity.window.decorView.findViewWithTag<MessageEditText>("message-draft").setText("Existing private draft") }
            val body = "<h1>Example</h1><p><b>Bold</b> <a href='https://example.invalid/'>link</a></p>" + "<p>消息 😀 text</p>".repeat(1300)
            share("Selected source text", body)
            await("Share was not queued automatically") { BridgeState.queuedCount > 1 }
            main {
                val queued = checkNotNull(BridgeState.outbox).snapshot()
                assertTrue(queued.first().text.contains("# Example"))
                assertTrue(queued.first().text.contains("**Bold**"))
                assertTrue(queued.all { it.text.startsWith("**Shared text · Example selection · ") })
                assertTrue(queued.first().text.contains("(Part 1/"))
                assertTrue(queued.all { it.text.toByteArray(Charsets.UTF_8).size <= 32768 })
                assertEquals("Existing private draft", activity.window.decorView.findViewWithTag<MessageEditText>("message-draft").text.toString())
                assertEquals("synthetic-only", BridgeState.config.groupPassword)
                assertEquals(Intent.ACTION_MAIN, activity.intent.action)
                assertFalse(allWindows().filterIsInstance<TextView>().any { it.text.toString() in
                    setOf("Use as group password", "Prepare as a message", "Append", "Replace") })
                assertNull(ConnectionService.current)
                checkNotNull(BridgeState.outbox).discard()
            }
            share("new group password", null)
            await("Plain text share did not send immediately") { BridgeState.queuedCount == 1 }
            main {
                assertTrue(checkNotNull(BridgeState.outbox).snapshot().single().text.endsWith("\nnew group password"))
                assertEquals("synthetic-only", BridgeState.config.groupPassword)
                checkNotNull(BridgeState.outbox).discard()
            }
            share("Selected toolbar text", null, process = true)
            await("Selection toolbar did not send immediately") { BridgeState.queuedCount == 1 }
            val monitor = instrumentation.addMonitor(MainActivity::class.java.name, null, false)
            try {
                main { activity.recreate() }
                activity = checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 10000))
            } finally { instrumentation.removeMonitor(monitor) }
            instrumentation.waitForIdleSync()
            main {
                assertEquals("Recreation repeated a share", 1, BridgeState.queuedCount)
                assertEquals("Existing private draft", activity.window.decorView.findViewWithTag<MessageEditText>("message-draft").text.toString())
                assertNull(ConnectionService.current)
            }
        } finally {
            main {
                activity.finish(); BridgeState.ready = false
                checkNotNull(BridgeState.outbox).discard(); BridgeState.save(AppConfig())
                assertNull(ConnectionService.current)
            }
        }
    }

    @Test(timeout = 30000) fun failedShareRetainsTheTextAlongsideAnExistingDraftWithoutAQuestion() {
        isolated()
        main {
            BridgeState.initialize(context); BridgeState.save(AppConfig())
            checkNotNull(BridgeState.outbox).discard(); UiSettings.select(context, UiLanguage.EN)
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val draft = activity.window.decorView.findViewWithTag<MessageEditText>("message-draft")
        try {
            main {
                draft.setText("Existing private draft")
                context.startActivity(Intent(context, ShareActivity::class.java).setAction(Intent.ACTION_SEND)
                    .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Unsent shared text")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            await("Failed shared text was lost") { draft.text.toString() == "Existing private draft\n\nUnsent shared text" }
            main {
                assertEquals(0, BridgeState.queuedCount)
                assertEquals("", BridgeState.config.groupPassword)
                assertEquals(Intent.ACTION_MAIN, activity.intent.action)
                assertNull(ConnectionService.current)
            }
        } finally { main { activity.finish(); draft.text.clear() } }
    }
}
