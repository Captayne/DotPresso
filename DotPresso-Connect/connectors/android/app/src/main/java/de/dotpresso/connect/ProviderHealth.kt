// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

enum class LinkPhase { OFFLINE, CONNECTING, READY }
enum class StatusLight { RED, AMBER, GREEN }
enum class ProviderAppState { MISSING, DISABLED, AVAILABLE }
data class LinkHealth(val light: StatusLight, val summary: String, val detail: String)

fun ircHealth(phase: LinkPhase, error: String? = null): LinkHealth = when (phase) {
    LinkPhase.OFFLINE -> if (error == null)
        LinkHealth(StatusLight.RED, "Offline", "Keine Verbindung zum DotPresso-IRC-Kanal.")
    else LinkHealth(StatusLight.RED, "Fehler", error)
    LinkPhase.CONNECTING -> LinkHealth(StatusLight.AMBER, "Verbinde …", "Die Verbindung zum DotPresso-IRC-Kanal wird aufgebaut.")
    LinkPhase.READY -> LinkHealth(StatusLight.GREEN, "Online", "Mit dem DotPresso-IRC-Kanal verbunden.")
}

/** Readiness of the notification-to-IRC route, not a Messenger account-presence API. */
fun providerHealth(app: ProviderAppState, rule: SourceRule, accessGranted: Boolean,
                   listener: LinkPhase, irc: LinkPhase): LinkHealth = when {
    app == ProviderAppState.MISSING -> LinkHealth(StatusLight.RED, "App fehlt", "Die Messenger-App ist nicht installiert.")
    app == ProviderAppState.DISABLED -> LinkHealth(StatusLight.RED, "App öffnen", "Android meldet die Messenger-App als deaktiviert. Bitte die App öffnen und ihren Anmeldestatus prüfen.")
    !rule.enabled -> LinkHealth(StatusLight.RED, "Aus", "Die Weiterleitung ist ausgeschaltet.")
    !rule.allChats && rule.chats.none { it.isNotBlank() } ->
        LinkHealth(StatusLight.RED, "Chat fehlt", "Es ist noch kein Chat freigegeben.")
    !accessGranted -> LinkHealth(StatusLight.RED, "Zugriff fehlt", "Bitte den Benachrichtigungszugriff für DotPresso Connect freigeben.")
    irc == LinkPhase.OFFLINE -> LinkHealth(StatusLight.RED, "IRC pausiert", "Zum Nachliefern mit dem DotPresso-IRC-Kanal verbinden. Freigegebene Benachrichtigungen werden lokal vorgemerkt.")
    listener == LinkPhase.OFFLINE -> LinkHealth(StatusLight.RED, "Zugriff getrennt", "Der Android-Benachrichtigungsdienst ist nicht verbunden. Den Zugriff prüfen und die App erneut öffnen.")
    listener == LinkPhase.CONNECTING || irc == LinkPhase.CONNECTING ->
        LinkHealth(StatusLight.AMBER, "Verbinde …", "Die Verbindung wird aufgebaut oder erneut versucht. Freigegebene Benachrichtigungen werden verschlüsselt vorgemerkt.")
    else -> LinkHealth(StatusLight.GREEN, "Online", "Die Weiterleitung ist bereit für neue Text-Benachrichtigungen aus freigegebenen Chats. Den Kontostatus zeigt die Messenger-App selbst.")
}
