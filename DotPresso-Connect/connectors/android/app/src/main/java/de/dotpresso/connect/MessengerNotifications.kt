// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Reads only selected packages; no account login, databases or chat-history API is used. */
class MessengerNotifications : NotificationListenerService() {
    override fun onCreate() {
        super.onCreate()
        BridgeState.initialize(this)
        BridgeState.notificationState(LinkPhase.CONNECTING)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        BridgeState.initialize(this)
        BridgeState.notificationState(LinkPhase.READY)
        BridgeState.addLog(ui("Benachrichtigungszugriff ist aktiv.", "Notification access is active."))
        recoverVisible()
    }

    override fun onListenerDisconnected() {
        if (current === this) current = null
        BridgeState.notificationState(LinkPhase.OFFLINE)
        BridgeState.addLog(ui("Benachrichtigungszugriff wurde getrennt.", "Notification access was disconnected."))
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        if (current === this) current = null
        BridgeState.notificationState(LinkPhase.OFFLINE)
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val source = Messenger.forPackage(sbn.packageName) ?: return
        BridgeState.initialize(this)
        val rule = BridgeState.config.rules[source] ?: return
        if (!rule.enabled) return
        val notification = sbn.notification
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val messages = try { NotificationText.read(source, sbn) } catch (_: Exception) {
            BridgeState.addLog(source.title + ui(": Benachrichtigung konnte nicht gelesen werden.", ": Could not read the notification."))
            return
        }
        messages.filter { it.timestamp >= maxOf(rule.enabledSince, BridgeState.captureSince) &&
            it.text.isNotBlank() && rule.allows(it.chat) }
            .forEach { message ->
                val accepted = BridgeState.enqueue(message.printableText(), source.title,
                    "${message.sender} · ${message.chat}\n${message.text}", message)
                if (!accepted) BridgeState.addLog(ui("${source.title}: Nicht übernommen. Einrichtung und Warteschlange prüfen.", "${source.title}: Not accepted. Check setup and outbox."))
            }
    }

    private fun recoverVisible() {
        current = this
        // Android exposes only currently visible notifications, not the Messenger's chat archive.
        try { activeNotifications?.sortedBy { it.postTime }?.forEach(::onNotificationPosted) }
        catch (_: Exception) { BridgeState.addLog(ui("Sichtbare Benachrichtigungen konnten nicht erneut geprüft werden.", "Could not rescan visible notifications.")) }
    }

    companion object {
        private var current: MessengerNotifications? = null
        fun recoverVisibleNotifications() { current?.recoverVisible() }
        fun olderVisibleNotifications(): List<IncomingText> {
            val listener = current ?: return emptyList()
            return try {
                listener.activeNotifications.orEmpty().flatMap { sbn ->
                    val source = Messenger.forPackage(sbn.packageName) ?: return@flatMap emptyList()
                    val rule = BridgeState.config.rules[source] ?: return@flatMap emptyList()
                    if (!rule.enabled || sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0)
                        return@flatMap emptyList()
                    NotificationText.read(source, sbn).filter { it.timestamp < BridgeState.captureSince &&
                        it.timestamp >= rule.enabledSince && rule.allows(it.chat) && it.text.isNotBlank() }
                }.distinctBy { it.fingerprint() }.sortedBy { it.timestamp }
            } catch (_: Exception) { emptyList() }
        }
        fun ensureBound(context: Context) {
            val granted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
            if (!granted) {
                if (BridgeState.notificationPhase != LinkPhase.OFFLINE) BridgeState.notificationState(LinkPhase.OFFLINE)
            } else if (BridgeState.notificationPhase == LinkPhase.OFFLINE) {
                BridgeState.notificationState(LinkPhase.CONNECTING)
                try { NotificationListenerService.requestRebind(ComponentName(context, MessengerNotifications::class.java)) }
                catch (_: Exception) { BridgeState.notificationState(LinkPhase.OFFLINE) }
            }
        }
    }
}

object NotificationText {
    fun read(source: Messenger, sbn: StatusBarNotification): List<IncomingText> {
        val notification = sbn.notification
        val extras = notification.extras
        val style = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        val chat = (style?.conversationTitle ?: extras.getCharSequence(Notification.EXTRA_TITLE))
            ?.toString()?.trim().orEmpty()
        if (chat.isBlank()) return emptyList()
        val conversation = notification.shortcutId ?: sbn.key
        if (style != null) {
            return style.messages.mapNotNull { message ->
                val person = message.person ?: return@mapNotNull null // Own replies have no sender.
                if (!person.key.isNullOrEmpty() && person.key == style.user.key) return@mapNotNull null
                val sender = person.name?.toString()?.trim().orEmpty()
                val text = message.text?.toString().orEmpty()
                if (sender.isBlank() || text.isBlank()) return@mapNotNull null
                IncomingText(source, conversation, chat, sender, text,
                    message.timestamp.takeIf { it > 0 } ?: sbn.postTime)
            }
        }
        if (notification.category != Notification.CATEGORY_MESSAGE) return emptyList()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        if (text.isBlank()) return emptyList()
        return listOf(IncomingText(source, conversation, chat, chat, text,
            notification.`when`.takeIf { it > 0 } ?: sbn.postTime))
    }
}
