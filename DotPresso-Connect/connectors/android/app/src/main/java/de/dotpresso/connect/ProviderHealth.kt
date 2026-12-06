// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

enum class LinkPhase { OFFLINE, CONNECTING, READY }
enum class StatusLight { RED, AMBER, GREEN }
enum class ProviderAppState { MISSING, DISABLED, AVAILABLE, UNKNOWN }
data class LinkHealth(val light: StatusLight, val summary: String, val detail: String)

fun ircHealth(phase: LinkPhase, error: String? = null): LinkHealth = when (phase) {
    LinkPhase.OFFLINE -> if (error == null)
        LinkHealth(StatusLight.RED, "Offline", ui("Keine Verbindung zum DotPresso-IRC-Kanal.", "No connection to the DotPresso IRC channel."))
    else LinkHealth(StatusLight.RED, ui("Fehler", "Error"), error)
    LinkPhase.CONNECTING -> LinkHealth(StatusLight.AMBER, ui("Verbinde …", "Connecting …"), ui("Die Verbindung zum DotPresso-IRC-Kanal wird aufgebaut.", "Connecting to the DotPresso IRC channel."))
    LinkPhase.READY -> LinkHealth(StatusLight.GREEN, "Online", ui("Mit dem DotPresso-IRC-Kanal verbunden.", "Connected to the DotPresso IRC channel."))
}

/** Readiness of the notification-to-IRC route, not a Messenger account-presence API. */
fun providerHealth(app: ProviderAppState, rule: SourceRule, accessGranted: Boolean,
                   listener: LinkPhase, irc: LinkPhase): LinkHealth = when {
    app == ProviderAppState.MISSING -> LinkHealth(StatusLight.RED, ui("App fehlt", "App missing"), ui("Die App ist nicht installiert.", "The app is not installed."))
    app == ProviderAppState.DISABLED -> LinkHealth(StatusLight.RED, ui("App öffnen", "Open app"), ui("Android meldet die App als deaktiviert. Bitte die App öffnen und ihre Benachrichtigungseinstellungen prüfen.", "Android reports that the app is disabled. Open it and check its notification settings."))
    !rule.enabled -> LinkHealth(StatusLight.RED, ui("Aus", "Off"), ui("Die Weiterleitung ist ausgeschaltet.", "Forwarding is turned off."))
    !rule.allChats && rule.chats.none { it.isNotBlank() } ->
        LinkHealth(StatusLight.RED, ui("Chat fehlt", "No chat selected"), ui("Es ist noch kein Chat freigegeben.", "No chat has been approved yet."))
    !accessGranted -> LinkHealth(StatusLight.RED, ui("Zugriff fehlt", "Access missing"), ui("Bitte den Benachrichtigungszugriff für DotPresso Connect freigeben.", "Allow notification access for DotPresso Connect."))
    irc == LinkPhase.OFFLINE -> LinkHealth(StatusLight.RED, ui("IRC pausiert", "IRC paused"), ui("Zum Nachliefern mit dem DotPresso-IRC-Kanal verbinden. Freigegebene Benachrichtigungen werden lokal vorgemerkt.", "Connect to the DotPresso IRC channel to forward queued messages. Approved notifications are captured locally."))
    listener == LinkPhase.OFFLINE -> LinkHealth(StatusLight.RED, ui("Zugriff getrennt", "Access disconnected"), ui("Der Android-Benachrichtigungsdienst ist nicht verbunden. Den Zugriff prüfen und die App erneut öffnen.", "The Android notification service is disconnected. Check access and reopen the app."))
    listener == LinkPhase.CONNECTING || irc == LinkPhase.CONNECTING ->
        LinkHealth(StatusLight.AMBER, ui("Verbinde …", "Connecting …"), ui("Die Verbindung wird aufgebaut oder erneut versucht. Freigegebene Benachrichtigungen werden verschlüsselt vorgemerkt.", "Connecting or retrying. Approved notifications are queued with encryption."))
    else -> LinkHealth(StatusLight.GREEN, ui("Bereit", "Ready"), ui("Der Übertragungsweg ist bereit für neue verfügbare Text-Benachrichtigungen gemäß gespeicherter App-/Titelauswahl. Das ist keine Garantie für vollständige Inhalte oder den Kontostatus der App.", "The route is ready for new available text notifications allowed by the saved app/title selection. This does not guarantee complete content or the app's account status."))
}
