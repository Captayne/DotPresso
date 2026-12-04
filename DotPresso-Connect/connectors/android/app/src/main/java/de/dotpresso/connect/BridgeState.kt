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
    data class SendFinished(val token: Long, val success: Boolean) : BridgeEvent()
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
    var liveSince = Long.MAX_VALUE
    val log = ArrayDeque<String>()
    val history = ArrayDeque<HistoryItem>()
    val completed = linkedMapOf<Long, Boolean>()
    val filter = LiveMessageFilter()
    private var nextToken = 0L

    fun initialize(context: Context) {
        if (store != null) return
        store = ConfigStore(context)
        try { config = checkNotNull(store).load() } catch (_: Exception) {
            addLog("Gespeicherte Zugangsdaten konnten nicht geöffnet werden. Bitte erneut eingeben.")
        }
    }

    fun save(value: AppConfig) {
        checkNotNull(store).save(value)
        config = value
        changed()
    }

    fun token(): Long = ++nextToken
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

    fun finishSend(token: Long, success: Boolean) {
        completed[token] = success
        while (completed.size > 100) completed.remove(completed.keys.first())
        emit(BridgeEvent.SendFinished(token, success))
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
