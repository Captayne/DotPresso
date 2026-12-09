# DotPresso Connect 0.7.4 Vorschau

- Kompakte Herkunft: `App·Absender`, ohne Leerzeichen um die Herkunftstrenner.
- Chat-/Gruppenname standardmäßig aus. Unter **Einrichtung** die Option
  **Chat-/Gruppenname in der Kopfzeile anzeigen** aktivieren und speichern,
  um ihn als `App·Absender·Chat` einzuschließen.
- Fettdruck bleibt. Jede Nachricht behält eigene Herkunft und Zeit, auch wenn
  verschiedene Geräte und Quellen abwechselnd in den Kanal posten.
- Gilt nur für neu übernommene/nachgeholte Texte. Gespeicherte Sendungen,
  Duplikaterkennung, Chatfilter und Erfassungsbeginn bleiben erhalten.
- Ältere verschlüsselte Einstellungen in Schema 1/2 lesen: neue Option fehlt = aus.
  Speichern ergänzt `showChatInHeader` in Schema 2 mit demselben Schlüssel/AAD.

Android 0.7.4 / versionCode 15, Transport 0.2.0. Keine Änderung an Core, DP1/DPINV1
oder Kryptografie. Fette Kopfzeile und Datumstrenner bleiben mit vorhandenen
Empfängern kompatibel. Siehe [Formatierung](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/de/formatting.md).
