# DotPresso Connect 0.6.0 Vorschau

Ausgewählte Android-Benachrichtigungen auf Papier: Unter **Apps** gibt es jetzt
eine durchsuchbare, scrollbare Liste mit Häkchen je App, Bereitschaftsampeln und
optionalem genauem Titel-/Chatfilter. Auch E-Mail-Vorschauen, Kalendererinnerungen,
Liefermeldungen und andere verfügbare Texte können den verschlüsselten IRC-Weg
nutzen. Neue Quellen bleiben bis zur ausdrücklich gespeicherten Auswahl aus.

Bestehende Messenger-/Chatfreigaben, Erfassungsbeginn und Duplikatfingerabdrücke
bleiben erhalten. Die verschlüsselten Einstellungen werden beim Speichern migriert;
vorhandene Outbox-Texte werden nicht umgeschrieben. Regeländerungen können ältere
Einträge zurückhalten. Dauerhafte Statusmeldungen und Gruppenübersichten werden
ausgelassen. Android bestimmt den verfügbaren Text; ein offener WhatsApp-Chat
kann ohne Benachrichtigung bleiben. Kein vollständiges Chat-/Postfacharchiv und
keine Umgehung von Androids Inhaltsschutz.

Deutsche/englische Dokumentation und synthetische englische Screenshots erklären
die Bedienung. Passwortfelder bleiben maskiert; Sprachwechsel erhalten Textentwürfe
auch vor dem nächsten Activity-Speicherereignis.

Android 8+. Mit Entwicklerschlüssel signierte Vorschau: Updates benötigen dasselbe
Zertifikat. Über die vorhandene App installieren; Deinstallation entfernt lokale
Schlüssel und wartende Nachrichten. Transport bleibt **0.2.0**, DP1/DPINV1 unverändert.
Der proprietäre DotPresso Core ist nicht im veröffentlichten Quellcode enthalten.

[App-Auswahl und Grenzen](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/de/notification-sources.md) ·
[Windows-Host und Setup](https://github.com/Captayne/DotPresso/releases/latest)
