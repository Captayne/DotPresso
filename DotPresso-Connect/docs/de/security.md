# Sicherheit und Zustellgrenzen

[English](../en/security.md) · [Protokoll](protocol.md)

## Schutzumfang

TLS ist verpflichtend und prüft den Hostnamen des Serverzertifikats. DP1 schützt
den Nachrichtentext mit AES-GCM und einem per scrypt abgeleiteten Gruppenschlüssel.
Der IRC-Server sieht weiterhin Kanalnamen, Nicks, Zeitpunkte und Nachrichtengrößen.
Jeder mit Gruppenpasswort kann gültige Gruppennachrichten erzeugen. Angezeigte
Absender- und Chatnamen sind keine persönlichen digitalen Signaturen.

Android speichert Einstellungen per AES-GCM mit einem Schlüssel aus Android
Keystore. Sicherung und Geräteübertragung der Einstellungen sind ausgeschlossen.
Einladungs-PIN und Gruppenpasswort sind von optionalen IRC-/SASL-Zugangsdaten
getrennt. Die Bibliothek speichert keine Zugangsdaten auf Platte. Nachrichtenvorschau
und kurze Live-Warteschlange bleiben im Prozessspeicher. Diagnoseprotokolle
enthalten keine Passwörter oder Nachrichtentexte. Auf Papier steht Klartext.

## Benachrichtigungszugriff

Die Android-Freigabe ist weitreichend. Der Connect-Code begrenzt die Verarbeitung
auf genaue unterstützte Paketnamen und ausdrücklich gespeicherte Messenger-/Chat-
Auswahl. Standardmäßig ist alles aus. Verarbeitet wird verfügbarer
Benachrichtigungstext, keine Messenger-Datenbank oder authentifizierte Anbieter-API.
Grün bedeutet, dass die Weiterleitung bereit ist; es bestätigt weder eine
Kontoanmeldung noch einen Ausdruck.

Der QR-Scanner nutzt derzeit Google Play Services. Diese Fremdabhängigkeit gehört
nicht zur veröffentlichten Connect-Implementierung; siehe Drittanbieterhinweise.
Einfügen und Datei-Import benötigen diesen Scanner nicht.

## Grenzen der Zustellung

- Keine Offline-Speicherung, automatische Neuverbindung oder automatische Wiederholung.
- Wiederholt angezeigte Benachrichtigungsverläufe werden anhand Quelle, Unterhaltung,
  Absender, Text und Zeitstempel gefiltert. Sie ersetzen keine vollständige Chat-API.
- Das Schreiben an IRC wird nicht vom Empfänger oder Drucker quittiert. Ein nach
  einigen Fragmenten abgebrochener Transfer hat einen unklaren Zustellstatus.
  Deshalb nicht ungeprüft erneut senden.
- Mehrere unabhängige On-Air-Empfänger können dieselbe Nachricht jeweils drucken.
- Verborgene Vorschauen, App-Sperren und fehlende Benachrichtigungen begrenzen Inhalte.

KDF-Parameter und Übertragungsformat sind aus Kompatibilitätsgründen festgelegt.
Änderungen werden mit dem Core-Verantwortlichen abgestimmt. Implementierung und
Tests sind prüfbar; ein unabhängiges Sicherheitsaudit wird nicht behauptet.
