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
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import de.dotpresso.connect.transport.ConnectionState
import de.dotpresso.connect.transport.IrcClient
import de.dotpresso.connect.transport.TransportOptions

/** A user-started, visible relay session. Unexpected failures reconnect; explicit Stop does not. */
class ConnectionService : Service() {
    private var client: IrcClient? = null
    private var generation = 0
    private var active: OutboxItem? = null
    private var config = AppConfig()
    private var sentCount = 0
    private var wanted = false
    private var retry: Runnable? = null
    private val backoff = ReconnectBackoff()
    private var networkRegistered = false
    val hasActiveSend: Boolean get() = active != null
    private val networks = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            BridgeState.handler.post {
                if (wanted && retry != null) {
                    cancelRetry()
                    connect()
                }
            }
        }
        override fun onLost(network: Network) {
            BridgeState.handler.post {
                if (wanted && client != null) recover(UiText("Netzwerkverbindung unterbrochen.", "Network connection interrupted."))
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        BridgeState.initialize(this)
        current = this
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, ui("DotPresso-Verbindung", "DotPresso connection"), NotificationManager.IMPORTANCE_LOW))
        val notification = notification(ui("Verbindung wird vorbereitet …", "Preparing connection …"))
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING)
        } else startForeground(NOTIFICATION, notification)
        try {
            getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(networks)
            networkRegistered = true
        } catch (_: Exception) { /* Timed reconnect still works without network callbacks. */ }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) {
            stopExplicitly()
            return START_NOT_STICKY
        }
        if (!wanted && (intent?.action == CONNECT || sessionPreferences(this).getBoolean("wanted", false))) {
            config = pendingConfig ?: BridgeState.config
            pendingConfig = null
            try { config.transport().validate() } catch (_: IllegalArgumentException) {
                BridgeState.setError(UiText("Verbindungseinstellungen sind unvollständig oder ungültig.", "Connection settings are incomplete or invalid."))
                BridgeState.addLog(checkNotNull(BridgeState.connectionError))
                stopExplicitly()
                return START_NOT_STICKY
            }
            if (BridgeState.outbox == null) {
                BridgeState.useOutboxError()
                stopExplicitly()
                return START_NOT_STICKY
            }
            wanted = true
            sessionPreferences(this).edit().putBoolean("wanted", true).commit()
            connect()
        }
        if (!wanted) stopSelf()
        return if (wanted) START_STICKY else START_NOT_STICKY
    }

    private fun connect() {
        if (!wanted) return
        cancelRetry()
        val session = ++generation
        client?.close()
        active = null
        BridgeState.connecting = true
        BridgeState.ready = false
        BridgeState.setStatus("Verbinde mit ${config.name} …", "Connecting to ${config.name} …")
        BridgeState.changed()
        val transport = config.transport(TransportOptions(idleTimeoutMillis = 90000))
        client = IrcClient(transport,
            onState = { state -> BridgeState.handler.post {
                if (session != generation || !wanted) return@post
                if (state.state == ConnectionState.READY) {
                    BridgeState.ready = true
                    BridgeState.connecting = false
                    BridgeState.connectionError = null
                    BridgeState.setStatus("Verbunden · ${config.name}", "Connected · ${config.name}")
                    backoff.reset()
                    BridgeState.addLog(state.message)
                    MessengerNotifications.recoverVisibleNotifications()
                    requestPump()
                } else if (state.state == ConnectionState.DISCONNECTED) {
                    recover(UiText("Der IRC-Server hat die Verbindung geschlossen.", "The IRC server closed the connection."))
                }
                updateNotification()
            } },
            onSent = { receipt -> BridgeState.handler.post {
                if (session != generation || !wanted) return@post
                val done = active ?: return@post
                try { checkNotNull(BridgeState.outbox).complete(done.id) }
                catch (_: Exception) {
                    recover(UiText("Sendung geschrieben, Abschluss konnte nicht gespeichert werden. Status bleibt unklar.",
                        "Message written, but completion could not be saved. Delivery remains uncertain."))
                    return@post
                }
                active = null
                ++sentCount
                BridgeState.addHistory(HistoryItem(done.title, done.preview, System.currentTimeMillis(), receipt.id))
                BridgeState.addLog(ui("${done.title}: An IRC gesendet · ID ${receipt.id} · ${receipt.parts} Teile", "${done.title}: Sent to IRC · ID ${receipt.id} · ${receipt.parts} parts"))
                updateNotification()
                requestPump()
            } },
            onError = { error -> BridgeState.handler.post {
                if (session == generation && wanted) recover(UiText.literal(error))
            } })
        client?.connect()
        updateNotification()
    }

    private fun recover(error: UiText) {
        if (!wanted || retry != null) return
        ++generation
        client?.close()
        client = null
        active = null
        BridgeState.setError(error)
        BridgeState.ready = false
        BridgeState.connecting = true
        val delay = backoff.nextMillis()
        BridgeState.setStatus("Erneuter Versuch in ${delay / 1000} s", "Retrying in ${delay / 1000} s")
        BridgeState.addLog(ui("Verbindung unterbrochen: ${error.de} · ${BridgeState.status}",
            "Connection interrupted: ${error.en} · ${BridgeState.status}"))
        if (BridgeState.uncertainCount > 0) {
            BridgeState.addLog(ui("Sendestatus unklar: Diese Nachricht wird zur Vermeidung von Doppeldruck zurückgehalten. Warteschlange prüfen.", "Delivery uncertain: this message is held to avoid duplicate printing. Review the outbox."))
        }
        retry = Runnable { retry = null; connect() }.also { BridgeState.handler.postDelayed(it, delay) }
        updateNotification()
    }

    private fun cancelRetry() {
        retry?.let(BridgeState.handler::removeCallbacks)
        retry = null
    }

    /** One outstanding send; uncertain, changed-target and revoked entries remain held for review. */
    fun requestPump() {
        updateNotification()
        if (!wanted || !BridgeState.ready || active != null) return
        val queue = BridgeState.outbox ?: return
        val next = queue.snapshot().firstOrNull {
            it.state == DeliveryState.WAITING && it.allowedBy(config) && it.allowedBy(BridgeState.config)
        } ?: return
        active = next
        if (client?.send(next.text, beforeFinalWrite = { queue.beforeFinalWrite(next.id) }) != true) {
            active = null
            recover(UiText("Die Verbindung ist nicht mehr sendebereit. Nachricht bleibt vorgemerkt.",
                "The connection is no longer ready. The message remains queued."))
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
            .addAction(0, ui("Trennen", "Disconnect"), stop).build()
    }

    private fun updateNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION,
            notification(ui("${BridgeState.status} · ${BridgeState.queuedCount} wartend · $sentCount gesendet", "${BridgeState.status} · ${BridgeState.queuedCount} waiting · $sentCount sent")))
        BridgeState.changed()
    }

    private fun stopExplicitly() {
        BridgeState.launchConnection.pause()
        wanted = false
        sessionPreferences(this).edit().putBoolean("wanted", false).commit()
        stopSelf()
    }

    fun refreshLanguage() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, ui("DotPresso-Verbindung", "DotPresso connection"), NotificationManager.IMPORTANCE_LOW))
        updateNotification()
    }

    override fun onDestroy() {
        wanted = false
        cancelRetry()
        ++generation
        client?.close()
        client = null
        active = null
        if (networkRegistered) getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(networks)
        if (current === this) current = null
        pendingConfig = null
        BridgeState.ready = false
        BridgeState.connecting = false
        BridgeState.setStatus("Nicht verbunden", "Not connected")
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
        private fun sessionPreferences(context: Context) = context.getSharedPreferences("connect-session", Context.MODE_PRIVATE)

        fun start(context: Context, config: AppConfig) {
            check(current == null && !BridgeState.connecting) { "A connection is already active." }
            pendingConfig = config
            BridgeState.connectionError = null
            BridgeState.connecting = true
            BridgeState.setStatus("Verbinde mit ${config.name} …", "Connecting to ${config.name} …")
            BridgeState.changed()
            try {
                context.startForegroundService(Intent(context, ConnectionService::class.java).setAction(CONNECT))
            } catch (e: Exception) {
                pendingConfig = null
                BridgeState.connecting = false
                BridgeState.setStatus("Nicht verbunden", "Not connected")
                BridgeState.setError(UiText("Der Verbindungsdienst konnte nicht gestartet werden.", "Could not start the connection service."))
                BridgeState.changed()
                throw e
            }
        }

        fun stop(context: Context) {
            BridgeState.launchConnection.pause()
            sessionPreferences(context).edit().putBoolean("wanted", false).commit()
            current?.wanted = false
            context.stopService(Intent(context, ConnectionService::class.java))
            if (current == null) {
                pendingConfig = null
                BridgeState.connecting = false
                BridgeState.changed()
            }
        }
    }
}
