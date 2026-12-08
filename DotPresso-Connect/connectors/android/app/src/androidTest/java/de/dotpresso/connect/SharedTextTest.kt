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
import android.widget.ListView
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

    @Test(timeout = 60000) fun sharedHtmlIsReviewedBeforeAnAtomicNumberedSendAndExistingDraftsCanBeKept() {
        isolated()
        main {
            BridgeState.initialize(context); assertNull(ConnectionService.current)
            BridgeState.save(AppConfig(host = "irc.example.invalid", channel = "#test", groupPassword = "synthetic-only"))
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.ready = true // No service or external network is allowed in this fixture.
            UiSettings.select(context, UiLanguage.EN)
        }
        val activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val draft = activity.window.decorView.findViewWithTag<MessageEditText>("message-draft")
        fun share(text: String, html: String?) {
            main { context.startActivity(Intent(context, ShareActivity::class.java).setAction(Intent.ACTION_SEND)
                .setType("text/html").putExtra(Intent.EXTRA_TEXT, text).putExtra(Intent.EXTRA_HTML_TEXT, html)
                .putExtra(Intent.EXTRA_SUBJECT, "Example selection").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            await("Share options missing") { allWindows().filterIsInstance<TextView>().any { it.text.toString() == "Prepare as a message" } }
            main {
                val list = allWindows().filterIsInstance<ListView>().last()
                list.performItemClick(list.getChildAt(0), 0, list.adapter.getItemId(0))
            }
        }
        try {
            val body = "<h1>Example</h1><p><b>Bold</b> <a href='https://example.invalid/'>link</a></p>" + "<p>消息 😀 text</p>".repeat(1300)
            share("Selected source text", body)
            await("HTML did not reach editor") { draft.text.startsWith("# Example") }
            main {
                assertEquals(0, BridgeState.queuedCount)
                assertTrue(draft.text.contains("**Bold**"))
                val row = draft.parent as ViewGroup
                (0 until row.childCount).map(row::getChildAt).filterIsInstance<Button>().single().performClick()
                val queued = checkNotNull(BridgeState.outbox).snapshot()
                assertTrue(queued.size > 1)
                assertTrue(queued.all { it.text.startsWith("**Shared text · Example selection · ") })
                assertTrue(queued.first().text.contains("(Part 1/"))
                assertTrue(queued.all { it.text.toByteArray(Charsets.UTF_8).size <= 32768 })
                assertEquals("", draft.text.toString())
                assertNull(ConnectionService.current)
                checkNotNull(BridgeState.outbox).discard()
                draft.setText("Existing private draft")
            }
            share("new text", null)
            await("Draft protection missing") { allWindows().filterIsInstance<Button>().any { it.text.toString() == "Cancel" } }
            main {
                allWindows().filterIsInstance<Button>().last { it.text.toString() == "Cancel" }.performClick()
                assertEquals("Existing private draft", draft.text.toString())
                assertEquals(0, BridgeState.queuedCount)
            }
        } finally {
            main {
                activity.finish(); BridgeState.ready = false
                checkNotNull(BridgeState.outbox).discard(); BridgeState.save(AppConfig())
                assertNull(ConnectionService.current)
            }
        }
    }
}
