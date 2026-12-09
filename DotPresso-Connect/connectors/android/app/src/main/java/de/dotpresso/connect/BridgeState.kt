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
    val launchConnection = LaunchConnectionPolicy()
    private val listeners = mutableSetOf<(BridgeEvent) -> Unit>()
    private var store: ConfigStore? = null
    var config = AppConfig()
        private set
    var ready = false
    var connecting = false
    private var statusText = UiText("Nicht verbunden", "Not connected")
    val status: String get() = statusText.resolve()
    fun setStatus(de: String, en: String) { statusText = UiText(de, en) }
    private var failure: UiText? = null
    var connectionError: String?
        get() = failure?.resolve()
        set(value) { failure = value?.let(UiText::literal) }
    fun setError(text: UiText) { failure = text }
    fun useOutboxError() { failure = outboxErrorText }
    val ircPhase: LinkPhase
        get() = if (ready) LinkPhase.READY else if (connecting) LinkPhase.CONNECTING else LinkPhase.OFFLINE
    var notificationPhase = LinkPhase.OFFLINE
        private set
    private var notificationAttempt = 0
    var outbox: DurableOutbox? = null
        private set
    private var outboxErrorText: UiText? = null
    val outboxError: String? get() = outboxErrorText?.resolve()
    var captureSince = Long.MAX_VALUE
        private set
    private var captureWindows: CaptureWindows? = null
    fun captureSinceFor(source: NotificationSource): Long = captureWindows?.since(source) ?: captureSince
    val queuedCount: Int get() = outbox?.snapshot()?.size ?: 0
    val uncertainCount: Int get() = outbox?.snapshot()?.count { it.state == DeliveryState.UNCERTAIN } ?: 0
    val log = ArrayDeque<String>()
    val history = ArrayDeque<HistoryItem>()

    fun initialize(context: Context) {
        if (store != null) return
        UiSettings.initialize(context.applicationContext)
        store = ConfigStore(context)
        try { config = checkNotNull(store).load() } catch (_: Exception) {
            addLog(ui("Gespeicherte Zugangsdaten konnten nicht geöffnet werden. Bitte erneut eingeben.", "Could not open saved credentials. Please enter them again."))
        }
        try {
            val session = context.getSharedPreferences("connect-session", Context.MODE_PRIVATE)
            val upgradedWhatsAppIdentity = session.getLong(CaptureWindows.ALL_KEY, 0) > 0 &&
                session.getLong(CaptureWindows.WHATSAPP_KEY, 0) <= 0
            captureWindows = CaptureWindows.load(System.currentTimeMillis(),
                read = { session.getLong(it, 0) }, persist = { changes ->
                    val edit = session.edit()
                    changes.forEach { (key, value) -> edit.putLong(key, value) }
                    check(edit.commit())
                })
            captureSince = checkNotNull(captureWindows).allSince
            if (upgradedWhatsAppIdentity) addLog(ui(
                "WhatsApp-Erkennung aktualisiert. Gespeicherte Sendungen bleiben erhalten. Ältere sichtbare Meldungen bei Bedarf über die Warteschlange prüfen.",
                "WhatsApp identity updated. Stored sends are retained. Review older visible notifications in the outbox if needed."))
            val storage = OutboxStore(context.applicationContext)
            outbox = DurableOutbox(storage::load, storage::save)
        } catch (_: Exception) {
            outboxErrorText = UiText("Warteschlange konnte nicht geöffnet werden. Gespeicherte Nachrichten bleiben unangetastet.",
                "Could not open the outbox. Stored messages have been left untouched.")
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
            val rule = config.ruleFor(incoming.source)
            if (!rule.allows(incoming.chat, incoming.source) || incoming.timestamp < rule.enabledSince) return false
        }
        try { config.transport().validate() } catch (_: IllegalArgumentException) { return false }
        val queue = outbox ?: return false
        return try {
            when (queue.enqueue(OutboxItem(DurableOutbox.id(), config.outboxRoute(), text, title,
                preview.take(4000), incoming?.timestamp ?: System.currentTimeMillis(),
                incoming?.deduplicationFingerprint().orEmpty(), incoming?.source?.key.orEmpty(), incoming?.chat.orEmpty()),
                aliases = listOfNotNull(incoming?.legacyFingerprint))) {
                EnqueueResult.FULL -> {
                    addLog(ui("Warteschlange voll (höchstens 500 Nachrichten / 4 MiB). Nachricht nicht übernommen.", "Outbox full (maximum 500 messages / 4 MiB). Message not accepted."))
                    false
                }
                EnqueueResult.STORED -> {
                    addLog(ui("$title: Verschlüsselt vorgemerkt · $queuedCount wartend", "$title: Encrypted and queued · $queuedCount waiting"))
                    ConnectionService.current?.requestPump()
                    true
                }
                EnqueueResult.DUPLICATE -> true
            }
        } catch (_: Exception) {
            addLog(ui("Nachricht konnte nicht sicher gespeichert werden und wurde nicht übernommen.", "The message could not be safely stored and was not accepted."))
            false
        }
    }

    fun enqueueManual(text: String, title: String, origin: SharedOrigin? = null): Boolean {
        if (text.isBlank()) return false
        val queue = outbox ?: return false
        return try {
            config.transport().validate()
            val payloads = MessageParts.payloads(text, origin?.header(), ui("Teil", "Part"))
            val now = System.currentTimeMillis()
            val batch = payloads.map { payload -> OutboxItem(DurableOutbox.id(), config.outboxRoute(),
                payload, title, payload.take(4000), now) }
            when (queue.enqueueAll(batch)) {
                EnqueueResult.FULL -> {
                    addLog(ui("Warteschlange voll. Der gesamte Textentwurf bleibt erhalten.", "Outbox full. The entire text draft is retained.")); false
                }
                else -> {
                    addLog(ui("$title: ${batch.size} Nachricht(en) verschlüsselt vorgemerkt.", "$title: ${batch.size} message(s) encrypted and queued."))
                    ConnectionService.current?.requestPump()
                    true
                }
            }
        } catch (_: Exception) {
            addLog(ui("Text konnte nicht vollständig vorgemerkt werden. Der Entwurf bleibt erhalten.", "Could not queue the entire text. The draft is retained."))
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
                addLog(ui("Benachrichtigungszugriff konnte nicht verbunden werden. Bitte die Android-Freigabe prüfen.", "Could not connect notification access. Please check the Android permission."))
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
