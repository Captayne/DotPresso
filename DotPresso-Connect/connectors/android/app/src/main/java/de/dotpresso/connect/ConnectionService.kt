// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import de.dotpresso.connect.transport.ConnectionState
import de.dotpresso.connect.transport.IrcClient

/** A user-started, visible messaging session. The queue exists only while connected. */
class ConnectionService : Service() {
    private data class Request(val token: Long, val text: String, val title: String, val preview: String)
    private var client: IrcClient? = null
    private var generation = 0
    private val pending = ArrayDeque<Request>()
    private var active: Request? = null
    private var config = AppConfig()
    private var sentCount = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        BridgeState.initialize(this)
        current = this
        val channel = NotificationChannel(CHANNEL, "DotPresso-Verbindung", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val notification = notification("Verbindung wird vorbereitet …")
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING)
        } else startForeground(NOTIFICATION, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == CONNECT && client == null) {
            config = pendingConfig ?: BridgeState.config
            pendingConfig = null
            connect()
        }
        return START_NOT_STICKY
    }

    private fun connect() {
        val session = ++generation
        try { config.transport().validate() } catch (_: IllegalArgumentException) {
            BridgeState.connectionError = "Verbindungseinstellungen sind unvollständig oder ungültig."
            BridgeState.addLog(checkNotNull(BridgeState.connectionError))
            stopSelf()
            return
        }
        BridgeState.connecting = true
        BridgeState.ready = false
        BridgeState.liveSince = Long.MAX_VALUE
        BridgeState.status = "Verbinde mit ${config.name} …"
        BridgeState.changed()
        client = IrcClient(config.transport(),
            onState = { state -> BridgeState.handler.post {
                if (session != generation) return@post
                BridgeState.ready = state.isReady
                BridgeState.connecting = state.state == ConnectionState.CONNECTING
                BridgeState.status = when (state.state) {
                    ConnectionState.CONNECTING -> "Verbinde mit ${config.name} …"
                    ConnectionState.READY -> "Verbunden · ${config.name}"
                    ConnectionState.DISCONNECTED -> "Nicht verbunden"
                }
                if (state.isReady) BridgeState.liveSince = System.currentTimeMillis()
                BridgeState.addLog(state.message)
                updateNotification()
                if (state.state == ConnectionState.DISCONNECTED) stopSelf()
            } },
            onSent = { receipt -> BridgeState.handler.post {
                if (session != generation) return@post
                val done = active ?: return@post
                active = null
                ++sentCount
                BridgeState.addHistory(HistoryItem(done.title, done.preview, System.currentTimeMillis(), receipt.id))
                BridgeState.addLog("${done.title}: An IRC gesendet · ID ${receipt.id} · ${receipt.parts} Teile")
                BridgeState.finishSend(done.token, true)
                updateNotification()
                pump()
            } },
            onError = { error -> BridgeState.handler.post {
                if (session != generation) return@post
                BridgeState.connectionError = error
                BridgeState.ready = false
                BridgeState.connecting = false
                BridgeState.liveSince = Long.MAX_VALUE
                BridgeState.status = "Nicht verbunden"
                BridgeState.addLog("Verbindungsfehler: $error")
                stopSelf()
            } })
        client?.connect()
    }

    fun submit(token: Long, text: String, title: String, preview: String = text): Boolean {
        if (!BridgeState.ready || pending.size >= 100 || text.isBlank() ||
            text.toByteArray(Charsets.UTF_8).size > config.transport().options.maxMessageBytes) return false
        pending.addLast(Request(token, text, title, preview))
        pump()
        return true
    }

    private fun pump() {
        if (active != null || !BridgeState.ready || pending.isEmpty()) return
        val next = pending.removeFirst()
        active = next
        if (client?.send(next.text) != true) {
            active = null
            BridgeState.finishSend(next.token, false)
            BridgeState.connectionError = "Senden war nicht möglich. Die Nachricht wird nicht automatisch wiederholt."
            BridgeState.ready = false
            BridgeState.connecting = false
            BridgeState.liveSince = Long.MAX_VALUE
            BridgeState.status = "Nicht verbunden"
            BridgeState.addLog(checkNotNull(BridgeState.connectionError))
            stopSelf()
        }
    }

    private fun notification(text: String): android.app.Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 1, Intent(this, ConnectionService::class.java).setAction(STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return NotificationCompat.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_connect)
            .setContentTitle("DotPresso Connect").setContentText(text).setContentIntent(open)
            .setOngoing(true).setOnlyAlertOnce(true).setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .addAction(0, "Trennen", stop).build()
    }

    private fun updateNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION,
            notification("${BridgeState.status} · $sentCount gesendet"))
    }

    override fun onDestroy() {
        ++generation
        client?.close()
        client = null
        (listOfNotNull(active) + pending.toList()).forEach {
            BridgeState.finishSend(it.token, false)
        }
        pending.clear()
        active = null
        if (current === this) current = null
        pendingConfig = null
        BridgeState.ready = false
        BridgeState.connecting = false
        BridgeState.liveSince = Long.MAX_VALUE
        BridgeState.status = "Nicht verbunden"
        BridgeState.changed()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "dotpresso-connection"
        private const val NOTIFICATION = 41
        private const val CONNECT = "de.dotpresso.connect.CONNECT"
        private const val STOP = "de.dotpresso.connect.STOP"
        private var pendingConfig: AppConfig? = null
        var current: ConnectionService? = null
            private set
        fun start(context: Context, config: AppConfig) {
            check(current == null && !BridgeState.connecting) { "A connection is already active." }
            pendingConfig = config
            BridgeState.connectionError = null
            BridgeState.connecting = true
            BridgeState.status = "Verbinde mit ${config.name} …"
            BridgeState.changed()
            try {
                context.startForegroundService(Intent(context, ConnectionService::class.java).setAction(CONNECT))
            } catch (e: Exception) {
                pendingConfig = null
                BridgeState.connecting = false
                BridgeState.status = "Nicht verbunden"
                BridgeState.connectionError = "Der Verbindungsdienst konnte nicht gestartet werden."
                BridgeState.changed()
                throw e
            }
        }
        fun stop(context: Context) {
            context.stopService(Intent(context, ConnectionService::class.java))
            if (current == null) {
                pendingConfig = null
                BridgeState.connecting = false
                BridgeState.changed()
            }
        }
    }
}
