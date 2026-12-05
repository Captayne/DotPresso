# DotPresso Connect 0.5.0 Vorschau

- Neu erfasste Messenger-Texte erhalten Markdown ohne äußeren Tilden-/Codezaun.
  Quelle, Absender/Chat und ursprüngliche Zeit bilden eine geschützte fette Kopfzeile.
  Der Text folgt direkt in der nächsten Zeile ohne zusätzliche Leerzeile.
- Gespeicherte gültige Einrichtung beim Öffnen automatisch verbinden. Trennen
  pausiert diese Sitzung; Drehen/Sprachwechsel erhalten die Pause. Neu öffnen verbindet.
- DE / EN oben rechts schaltet die gesamte Oberfläche um und merkt sich die Wahl.
  Entwurf, ungespeicherte Einrichtung und Einladungsfelder bleiben dabei im Speicher erhalten.
- WhatsApp-Fett, Durchstreichen und Monospace werden für DotPresso umgesetzt.
  Die Stilübersetzung erhält Code, Links/Adressen, HTML-Tags und gepaarte Formeln.
  Andere Messenger behalten den tatsächlich gelieferten Benachrichtigungstext.
- Textschutz entschärft Bild-/Dateiressourcen, Seitenanweisungen, rohe Drucker-
  Steuerzeichen und unsichere Metadaten, auch in verschachtelten Codebeispielen
  für ältere Empfänger. Gespeicherte Outbox-Texte und DP1/DPINV1 bleiben erhalten.

Siehe [Formatierung und Verträglichkeit](formatting.md). Core 2.1.0 enthält den neuen
empfangsseitigen Filter noch nicht; Connect behält deshalb seinen eigenen Schutz.
Transport bleibt bei 0.2.0. Eigene aus anderen Messengern gesendete Nachrichten
werden nicht erfasst; direktes Schreiben in Connect bleibt möglich.

Geprüft: 69 JVM-Tests, Android-Build/Lint ohne Fehler sowie 125 synthetische Fälle
gegen die reinen Parser von Core 2.0.0, 2.1.0 und den abgestimmten Entwicklungsstand.
Dabei werden Formatierungen geprüft und aktive Bild-/Seitenumbruchblöcke ausgeschlossen.
Kein Core-Quellcode wird veröffentlicht; kein externes Bild und kein Drucker genutzt.
Getrennte Android-Tests prüfen verschlüsselte Weiterleitung/Nachlieferung, kompakte
Kopfzeilen, automatische Verbindung beim Öffnen/Wiederöffnen, DE/EN-Umschaltung,
gespeicherte Sprachwahl und Erhalt von Entwurf/ungespeicherten Zugangsdaten ohne Speichern.
Beide Android-Fälle wurden auf dem Samsung S26 Ultra erfolgreich geprüft. Das
abschließende Update erhielt die verschlüsselte Einrichtung; beim Öffnen wurde verbunden.

Apache-2.0 gilt ausschließlich für Connect. Das APK bleibt eine Debug-Vorschau mit
Entwicklersignatur. Mit gleicher Signatur aktualisieren und App-Daten erhalten.
