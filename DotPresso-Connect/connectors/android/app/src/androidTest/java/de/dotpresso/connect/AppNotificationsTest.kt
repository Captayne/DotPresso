// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Activity
import android.app.Notification
import android.content.Intent
import android.service.notification.StatusBarNotification
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.core.app.NotificationCompat
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey

/** Synthetic notification fixtures, Keystore migration and UI consent; no external service. */
class AppNotificationsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)
    private fun isolated() = assumeTrue(context.packageName == "de.dotpresso.connect.testlab")
    private val pkg = "example.demo.mail"
    private fun base() = AppConfig(host = "irc.example.invalid", channel = "#test", groupPassword = "synthetic-only")
    private fun notice(title: String?, text: String?, at: Long, packageId: String = pkg,
                       change: NotificationCompat.Builder.() -> Unit = {}): StatusBarNotification {
        val n = NotificationCompat.Builder(context, "synthetic-only")
            .setSmallIcon(R.drawable.ic_connect).setContentTitle(title).setContentText(text)
            .setWhen(at).apply(change).build()
        return StatusBarNotification(packageId, packageId, 17, null, android.os.Process.myUid(),
            android.os.Process.myPid(), 0, n, android.os.Process.myUserHandle(), at)
    }
    private fun views(v: View): List<View> = listOf(v) + if (v is ViewGroup)
        (0 until v.childCount).flatMap { views(v.getChildAt(it)) } else emptyList()

    @Test fun selectedGeneralNotificationsAreDurableFilteredAndDeduplicated() {
        isolated()
        main {
            BridgeState.initialize(context)
            assertNull(ConnectionService.current)
            checkNotNull(BridgeState.outbox).discard()
            val now = System.currentTimeMillis() + 1000
            BridgeState.save(base().withAppSelection(mapOf(pkg to AppRule("Demo Mail",
                SourceRule(true, chats = setOf("Approved")))), now - 1))
            val listener = MessengerNotifications()
            val email = notice("Approved", "Short", now) {
                setCategory(Notification.CATEGORY_EMAIL)
                setStyle(NotificationCompat.BigTextStyle().bigText("Full available email preview"))
            }
            listener.onNotificationPosted(email)
            listener.onNotificationPosted(email)
            listener.onNotificationPosted(notice("Other subject", "Not selected", now + 1))
            listener.onNotificationPosted(notice("Approved", "Unknown app", now + 2, "example.unselected"))
            listener.onNotificationPosted(notice("Approved", "Summary", now + 3) { setGroup("group"); setGroupSummary(true) })
            listener.onNotificationPosted(notice("Approved", "Persistent status", now + 4) { setOngoing(true) })
            listener.onNotificationPosted(notice("Approved", "Before consent", now - 100))
            val stored = DurableOutbox(OutboxStore(context)::load, {}).snapshot()
            assertEquals(1, stored.size)
            assertEquals("app:$pkg", stored.single().source)
            assertTrue(stored.single().text.endsWith("**\nFull available email preview"))
            assertFalse(java.io.File(context.noBackupFilesDir, "outbox-v1.aesgcm").readText(Charsets.ISO_8859_1)
                .contains("Full available email preview"))
            val source = AppSource(pkg, "Demo Mail")
            assertEquals("Line one\nLine two", NotificationText.read(source, notice("Approved", null, now) {
                setStyle(NotificationCompat.InboxStyle().addLine("Line one").addLine("Line two"))
            }).single().text)
            val titleOnly = NotificationText.read(source, notice("Approved", null, now)).single()
            assertEquals("Approved", titleOnly.chat)
            assertEquals("Approved", titleOnly.text)
            assertTrue(BridgeState.config.ruleFor(source).allows(titleOnly.chat))
            assertTrue(NotificationText.read(source, notice(null, null, now)).isEmpty())
            checkNotNull(BridgeState.outbox).discard()
            BridgeState.save(AppConfig())
        }
    }

    @Test fun olderEncryptedSettingsDefaultToHiddenGroupAndPreserveConsent() {
        isolated()
        main {
            val store = ConfigStore(context)
            store.save(base()) // Creates the same Keystore alias used by the released v1 format.
            val fixture = JSONObject("""{"version":1,"host":"irc.example.invalid","port":6697,
                "nick":"Test","channel":"#test","groupPassword":"v1-synthetic-secret",
                "sources":{"WHATSAPP":{"enabled":true,"allChats":false,"chats":["Alex"],"enabledSince":123}}} """)
            val key = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                .getKey("dotpresso-connect-settings-v1", null) as SecretKey
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.ENCRYPT_MODE, key); updateAAD("DotPresso-Connect-Settings-v1".toByteArray())
            }
            fun writeFixture() {
                cipher.init(Cipher.ENCRYPT_MODE, key)
                cipher.updateAAD("DotPresso-Connect-Settings-v1".toByteArray())
                val bytes = cipher.iv + cipher.doFinal(fixture.toString().toByteArray())
                context.getSharedPreferences("connect-settings", 0).edit().putString("encrypted",
                    android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)).commit()
            }
            writeFixture()
            val before = store.load()
            assertFalse(before.showChatInHeader)
            val whatsapp = before.sourceFor("com.whatsapp")
            assertTrue(before.ruleFor(whatsapp).allows("Alex"))
            assertFalse(before.ruleFor(whatsapp).allows("Anyone else"))
            assertEquals(123L, before.ruleFor(whatsapp).enabledSince)
            assertEquals("v1-synthetic-secret", before.groupPassword)
            store.save(before.withAppSelection(mapOf("com.whatsapp" to AppRule("WhatsApp", before.ruleFor(whatsapp))), 999))
            val after = store.load()
            assertEquals(before.groupPassword, after.groupPassword)
            assertEquals(before.ruleFor(whatsapp), after.ruleFor(whatsapp))
            assertFalse(after.legacyAppFallback)
            assertFalse(after.ruleFor(after.sourceFor("com.whatsapp.w4b")).enabled)
            assertFalse(after.ruleFor(after.sourceFor("example.new.app")).enabled)
            fixture.put("version", 2).put("legacyAppFallback", true)
            writeFixture()
            assertFalse(store.load().showChatInHeader)
            assertEquals(before.ruleFor(whatsapp), store.load().ruleFor(whatsapp))
            for (showChat in listOf(true, false)) {
                store.save(after.copy(showChatInHeader = showChat))
                assertEquals(after.copy(showChatInHeader = showChat), store.load())
            }
            store.save(AppConfig())
        }
    }

    @Test(timeout = 45000) fun appSelectionStaysDraftAcrossLanguageChangesUntilSaved() {
        isolated()
        main {
            BridgeState.initialize(context)
            assertNull(ConnectionService.current)
            BridgeState.save(base().copy(appRules = mapOf(pkg to AppRule("Demo Mail")), legacyAppFallback = false))
            BridgeState.ready = true // Prevent auto-connect, including after recreation.
            UiSettings.select(context, UiLanguage.EN)
        }
        var activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            main {
                activity.window.decorView.findViewWithTag<CheckBox>("app-enabled:$pkg").isChecked = true
                activity.window.decorView.findViewWithTag<CheckBox>("show-chat-in-header").isChecked = true
                activity.window.decorView.findViewWithTag<EditText>("app-search").setText("Demo Mail")
                assertFalse(ConfigStore(context).load().ruleFor(AppSource(pkg, "Demo Mail")).enabled)
                assertFalse(ConfigStore(context).load().showChatInHeader)
            }
            val monitor = instrumentation.addMonitor(MainActivity::class.java.name, null, false)
            try {
                main { activity.window.decorView.findViewWithTag<Button>("ui-language").performClick() }
                activity = checkNotNull(instrumentation.waitForMonitorWithTimeout(monitor, 10000))
            } finally { instrumentation.removeMonitor(monitor) }
            main {
                val decor = activity.window.decorView
                assertTrue(decor.findViewWithTag<CheckBox>("app-enabled:$pkg").isChecked)
                assertTrue(decor.findViewWithTag<CheckBox>("show-chat-in-header").isChecked)
                assertFalse(ConfigStore(context).load().showChatInHeader)
                assertEquals("Demo Mail", decor.findViewWithTag<EditText>("app-search").text.toString())
                assertFalse(ConfigStore(context).load().ruleFor(AppSource(pkg, "Demo Mail")).enabled)
                val selected = views(decor).filterIsInstance<CheckBox>().single { it.text.toString() == "Nur angehakte Apps anzeigen" }
                selected.isChecked = true
                assertEquals(View.GONE, decor.findViewWithTag<CheckBox>("app-enabled:com.whatsapp").parent.let { (it as View).parent as View }.visibility)
                decor.findViewWithTag<Button>("save-app-selection").performClick()
                assertTrue(ConfigStore(context).load().ruleFor(AppSource(pkg, "Demo Mail")).enabled)
                val saved = ConfigStore(context).load()
                // Saving only the presentation preference must retain all source activation times.
                decor.findViewWithTag<CheckBox>("show-chat-in-header").isChecked = !saved.showChatInHeader
                views(decor).filterIsInstance<Button>().single { it.text.toString() == "Einrichtung speichern" }.performClick()
                val changed = ConfigStore(context).load()
                assertEquals(!saved.showChatInHeader, changed.showChatInHeader)
                assertEquals(saved.appRules, changed.appRules)
                assertEquals(saved.rules, changed.rules)
                assertNull(ConnectionService.current)
            }
        } finally {
            main { activity.finish(); BridgeState.ready = false; BridgeState.save(AppConfig()); UiSettings.select(context, UiLanguage.EN) }
        }
    }
}
