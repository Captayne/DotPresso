# DotPresso Connect 0.4.0 Vorschau

- Android verbindet nach unerwarteten IRC-Abbrüchen automatisch erneut.
- Verschlüsselte dauerhafte Warteschlange für freigegebene Benachrichtigungen
  und manuelle Texte, mit Nachlieferung, persistentem Duplikatfilter und Zähler.
- Prüfung unklarer letzter Schreibvorgänge; geänderte Ziele oder widerrufene
  Freigaben halten Einträge zurück. Trennen pausiert Senden und Wiederverbindung.
- Transport 0.2.0 ergänzt PINGs und einen Journal-Callback vor dem letzten Fragment.
  DP1 und DPINV1 bleiben kompatibel; Core-Quellcode ist nicht enthalten.

Siehe [Zustellverhalten](delivery.md), insbesondere Erfassung bei getrennter
Verbindung, Kapazitätsgrenzen, Wiederherstellung sichtbarer Benachrichtigungen
und unklare Sendungen. Apache-2.0 gilt ausschließlich für Connect.
Das APK bleibt eine mit Entwicklerschlüssel signierte Debug-Vorschau.
Mit gleichem Signaturzertifikat aktualisieren und App-Daten erhalten.

Geprüft: 45 JVM-Unit-Tests, Android-Build/Lint (keine Fehler), unabhängige DP1-/
DPINV1-Vektoren und CLI-Build. Eine getrennte Testlab-Installation auf dem S26 Ultra
prüft synthetische WhatsApp-/Signal-Benachrichtigungen, erneutes Öffnen verschlüsselter
Speicherung, Duplikate, nicht freigegebene Chats, Schutz älterer Verläufe beim Update,
Wiederverbindung, Mehrteilabbruch, Trennen und geprüfte unklare Sendungen gegen einen
lokalen TLS-IRC-Server. Dieser Regressionstest nutzt weder echte Messenger-Konten
noch den Drucker. Quellen und APK enthalten keinen Core-Code.
