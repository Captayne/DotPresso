// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class HistoryItem(val title: String, val text: String, val time: Long, val id: String)
sealed class BridgeEvent {
    data object Changed : BridgeEvent()
}

/** All state mutations and listener callbacks run on the main looper. No history is persisted. */
object BridgeState {
    val handler = Handler(Looper.getMainLooper())
    private val listeners = mutableSetOf<(BridgeEvent) -> Unit>()
    private var store: ConfigStore? = null
    var config = AppConfig()
        private set
    var ready = false
    var connecting = false
    var status = "Nicht verbunden"
    var connectionError: String? = null
    val ircPhase: LinkPhase
        get() = if (ready) LinkPhase.READY else if (connecting) LinkPhase.CONNECTING else LinkPhase.OFFLINE
    var notificationPhase = LinkPhase.OFFLINE
        private set
    private var notificationAttempt = 0
    var outbox: DurableOutbox? = null
        private set
    var outboxError: String? = null
        private set
    var captureSince = Long.MAX_VALUE
        private set
    val queuedCount: Int get() = outbox?.snapshot()?.size ?: 0
    val uncertainCount: Int get() = outbox?.snapshot()?.count { it.state == DeliveryState.UNCERTAIN } ?: 0
    val log = ArrayDeque<String>()
    val history = ArrayDeque<HistoryItem>()

    fun initialize(context: Context) {
        if (store != null) return
        store = ConfigStore(context)
        try { config = checkNotNull(store).load() } catch (_: Exception) {
            addLog("Gespeicherte Zugangsdaten konnten nicht geöffnet werden. Bitte erneut eingeben.")
        }
        try {
            val session = context.getSharedPreferences("connect-session", Context.MODE_PRIVATE)
            captureSince = session.getLong("capture-since", 0).takeIf { it > 0 } ?: System.currentTimeMillis().also {
                check(session.edit().putLong("capture-since", it).commit())
            }
            val storage = OutboxStore(context.applicationContext)
            outbox = DurableOutbox(storage::load, storage::save)
        } catch (_: Exception) {
            outboxError = "Warteschlange konnte nicht geöffnet werden. Gespeicherte Nachrichten bleiben unangetastet."
            addLog(checkNotNull(outboxError))
        }
    }

    fun save(value: AppConfig) {
        checkNotNull(store).save(value)
        config = value
        changed()
        ConnectionService.current?.requestPump()
    }

    fun enqueue(text: String, title: String, preview: String = text,
                incoming: IncomingText? = null): Boolean {
        if (text.isBlank() || text.toByteArray(Charsets.UTF_8).size > 32768) return false
        if (incoming != null) {
            val rule = config.rules[incoming.source] ?: return false
            if (!rule.allows(incoming.chat) || incoming.timestamp < rule.enabledSince) return false
        }
        try { config.transport().validate() } catch (_: IllegalArgumentException) { return false }
        val queue = outbox ?: return false
        return try {
            when (queue.enqueue(OutboxItem(DurableOutbox.id(), config.outboxRoute(), text, title,
                preview.take(4000), incoming?.timestamp ?: System.currentTimeMillis(),
                incoming?.fingerprint().orEmpty(), incoming?.source?.name.orEmpty(), incoming?.chat.orEmpty()))) {
                EnqueueResult.FULL -> {
                    addLog("Warteschlange voll (höchstens 500 Nachrichten / 4 MiB). Nachricht nicht übernommen.")
                    false
                }
                EnqueueResult.STORED -> {
                    addLog("$title: Verschlüsselt vorgemerkt · $queuedCount wartend")
                    ConnectionService.current?.requestPump()
                    true
                }
                EnqueueResult.DUPLICATE -> true
            }
        } catch (_: Exception) {
            addLog("Nachricht konnte nicht sicher gespeichert werden und wurde nicht übernommen.")
            false
        }
    }

    fun listen(listener: (BridgeEvent) -> Unit) { listeners.add(listener) }
    fun remove(listener: (BridgeEvent) -> Unit) { listeners.remove(listener) }
    fun emit(event: BridgeEvent) { listeners.toList().forEach { it(event) } }
    fun changed() = emit(BridgeEvent.Changed)

    fun notificationState(phase: LinkPhase) {
        notificationPhase = phase
        val attempt = ++notificationAttempt
        changed()
        if (phase == LinkPhase.CONNECTING) handler.postDelayed({
            if (attempt == notificationAttempt && notificationPhase == LinkPhase.CONNECTING) {
                notificationState(LinkPhase.OFFLINE)
                addLog("Benachrichtigungszugriff konnte nicht verbunden werden. Bitte die Android-Freigabe prüfen.")
            }
        }, 15000)
    }

    fun addLog(message: String) {
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        log.addLast("$time  $message")
        while (log.size > 100) log.removeFirst()
        changed()
    }

    fun addHistory(item: HistoryItem) {
        history.addLast(item.copy(text = item.text.take(4000)))
        while (history.size > 40) history.removeFirst()
        changed()
    }
}
