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
getrennt. Die Bibliothek speichert keine Zugangsdaten auf Platte. Android 0.4.0
speichert Warteschlange, Nachrichtentexte, Vorschauen und Benachrichtigungsfingerabdrücke
atomar per AES-GCM unter noBackupFilesDir mit eigenem Android-Keystore-Schlüssel.
Gesendeter Verlauf bleibt im Prozessspeicher. Sicherung und Geräteübertragung sind
ausgeschlossen. Deinstallation oder Löschen der App-Daten entfernt Warteschlange
und Schlüssel. Diagnoseprotokolle
enthalten keine Passwörter oder Nachrichtentexte. Auf Papier steht Klartext.

## Benachrichtigungszugriff

Die Android-Freigabe ist weitreichend. Der Connect-Code begrenzt die Verarbeitung
auf ausdrücklich gespeicherte App-Pakete und optionale genaue Titel-/Chatfilter. Standardmäßig ist alles aus. Verarbeitet wird verfügbarer
Benachrichtigungstext, keine Messenger-Datenbank oder authentifizierte Anbieter-API.
Grün bedeutet, dass die Weiterleitung bereit ist; es bestätigt weder eine
Kontoanmeldung noch einen Ausdruck.

Der App-Katalog speichert nur beobachtete Paketnamen und Anzeigenamen in privaten,
von Backups ausgeschlossenen Einstellungen, auch für nicht ausgewählte Quellen.
Deren Nachrichtentexte werden nicht gespeichert. Freigaberegeln bleiben in den
verschlüsselten Einstellungen. Android kann vertrauliche Inhalte ausblenden;
Connect umgeht diesen Schutz nicht. Siehe [Erfassungsgrenzen](notification-sources.md).

Der QR-Scanner nutzt derzeit Google Play Services. Diese Fremdabhängigkeit gehört
nicht zur veröffentlichten Connect-Implementierung; siehe Drittanbieterhinweise.
Einfügen und Datei-Import benötigen diesen Scanner nicht.

## Formatierter Benachrichtigungstext

Android 0.5.0 erhält verfügbares Markdown und entschärft Bild-/Ressourcen-/
Seitenanweisungen sowie rohe Drucker-Steuerzeichen vor dem Vormerken. Der Schutz
gilt für ältere Parser auch in verschachtelten Blöcken und Codebeispielen.
Metadaten werden separat maskiert. Siehe [Umfang und Grenzen](formatting.md).
Andere IRC-Absender, rohe Bibliothek/CLI und bewusst verfasste manuelle Nachrichten
brauchen Schutz am Empfänger. Core 2.1.0 hat den neuen Online-Filter noch nicht.
Vorhandene Outbox-Texte werden nicht umgeschrieben.

## Grenzen der Zustellung

- Android verbindet erneut und leert seine verschlüsselte dauerhafte Warteschlange;
  siehe [Nachlieferung](delivery.md). Bibliothek und CLI bleiben Einzelverbindungen.
- Wiederholt angezeigte Benachrichtigungsverläufe werden anhand Quelle, Unterhaltung,
  Absender, Text und Zeitstempel gefiltert. Sie ersetzen keine vollständige Chat-API.
- IRC-Schreibvorgänge werden weder vom Empfänger noch vom Drucker quittiert.
  Vor dem letzten Fragment abgebrochene Sendungen werden automatisch wiederholt.
  Vor dessen Schreibversuch wird der unklare Zustand dauerhaft gespeichert.
  Nur der erfolgreiche Schreib-Callback entfernt den Eintrag. Bleibt sein Status
  unklar, ist vor Wiederholung eine Nutzerprüfung nötig. Ein erfolgreicher
  Socket-Schreibvorgang beweist weiterhin keinen Empfang und keinen Ausdruck.
- Mehrere unabhängige On-Air-Empfänger können dieselbe Nachricht jeweils drucken.
- Verborgene Vorschauen, App-Sperren und fehlende Benachrichtigungen begrenzen Inhalte.

KDF-Parameter und Übertragungsformat sind aus Kompatibilitätsgründen festgelegt.
Änderungen werden mit dem Core-Verantwortlichen abgestimmt. Implementierung und
Tests sind prüfbar; ein unabhängiges Sicherheitsaudit wird nicht behauptet.
