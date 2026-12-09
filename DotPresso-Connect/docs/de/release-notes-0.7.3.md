# DotPresso Connect 0.7.3 Vorschau

WhatsApp-Einzelmeldungen werden trotz wechselnder Nachrichtenzähler und
Benachrichtigungsschlüssel wiedererkannt. Alle neuen strukturierten Meldungen
bleiben erhalten, auch gleicher Text mit neuem Zeitpunkt. Android-Chat-Shortcuts
und App-Paketnamen unterscheiden Chats/Konten, soweit verfügbar.

Messenger-Prüfungen greifen auch bei allgemeinen App-Quellen. Gezielt erkannte
deutsche/englische WhatsApp-Statushinweise ohne strukturierte Absender entfallen.
Echte strukturierte Absender namens WhatsApp werden weiterhin übernommen.
Unsichtbare Richtungszeichen werden aus übertragenem Text/Kopfzeilen entfernt;
Emoji- und Sprachverbindungen bleiben erhalten. Gespeicherte Sendungen und ihr
unklarer Sendestatus werden nicht umgeschrieben.

**Einmalig beim Update:** Die neue WhatsApp-Erkennung beginnt ihre automatische
Erfassung bei der ersten Aktivierung. Ältere sichtbare WhatsApp-Verläufe werden
nicht automatisch erneut übernommen, damit alte bereits gedruckte Texte nach dem
Wechsel der Fingerabdrücke nicht nochmals drucken. Gespeicherte Sendungen werden
weiter nachgeliefert. Ältere noch von Android angebotene freigegebene Meldungen
lassen sich über **Warteschlange → Ältere prüfen …** auswählen; vorher Windows auf
bereits erfolgten Empfang prüfen. Andere Apps behalten ihren Erfassungsbeginn.
Spätere Neustarts verschieben den WhatsApp-Erfassungsbeginn nicht erneut.

Android 0.7.3 / versionCode 14, Transport 0.2.0. Keine Änderung an DP1/DPINV1,
Verschlüsselung oder Core. Über die vorhandene App installieren, um Schlüssel,
Einrichtung und wartende Einträge zu erhalten.

[Zustelldetails](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/de/delivery.md) ·
[Windows-Host und Einrichtung](https://github.com/Captayne/DotPresso/releases/latest)
