# DotPresso Connect 0.3.1 Vorschau

Android-Messenger-Texte über DotPresso für Windows auf echtes Papier bringen.

- Manuelle Nachrichten und ausdrücklich ausgewählte Benachrichtigungsweiterleitung.
- Erste echte WhatsApp bis zum Drucker auf dem Samsung S26 Ultra bestätigt.
- Messenger-/Chat-Auswahl und rote, gelbe, grüne Ampeln für die Weiterleitung.
- Chat und scrollbar mehrzeilige Eingabe oberhalb der Bildschirmtastatur.
- DotPresso-Einladungen per QR/PIN, Einfügen, Teilen oder Textdatei.
- Hinweise auf den Windows-Host DotPresso samt Repository, Releases und Setup.
- Wiederverwendbare Kotlin/JVM-Bibliothek mit offener DP1-/DPINV1-Implementierung,
  Protokolldokumentation, synthetischen Testvektoren und ausführbarem Sendebeispiel.

Dies ist eine **mit Entwicklerschlüssel signierte Debug-Vorschau**, kein gehärtetes
Produktiv-Release. Nötig ist Android 8/API 26 oder neuer. APK-Updates benötigen
dasselbe Signaturzertifikat. Der QR-Scanner nutzt Google Play Services;
Einfügen und Datei-Import bleiben verfügbar. Auf einer frischen Installation sind
alle Quellen aus, bis Auswahl und Android-Freigabe ausdrücklich erteilt wurden.

Der Windows-Host läuft separat: [DotPresso](https://github.com/Captayne/DotPresso).
Kanal und Gruppenpasswort müssen übereinstimmen; zum automatischen Drucken muss
**On Air** aktiv sein. Core bleibt geschlossen; seine Quellen sind nicht enthalten.

Geprüft sind 31 lokale Unit-Tests, Android-Build und Lint, unabhängige DP1-/DPINV1-
Prüfungen und der eigenständige Sender-Build. Tastatur, 32-zeiliger Entwurf und echte
WhatsApp wurden mit 0.3.0 am S26 geprüft. Die neuen 0.3.1-Produkthinweise sind gebaut
und ihre Links geprüft; der Gerätetest steht noch aus. QR-/PIN-Import aus Core wurde vom Nutzer in der Entwicklerübergabe bestätigt.
Signal, Threema und Telegram benötigen eigene Gerätetests. Ein unabhängiges Sicherheitsaudit oder
eine Druckquittung werden nicht behauptet. Keine automatische Neuverbindung oder Wiederholung.

Die Connect-Quellen stehen unter Apache-2.0; Core bleibt geschlossen. Zum Release
gehören Vorschau-APK, Transport-JAR und Quellen, Quellarchiv und SHA256SUMS. Die
Connect-Vorschau ersetzt den Core-Download unter GitHubs `latest` nicht.
