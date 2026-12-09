# Messenger-Texte und Formatierung

[English](../en/formatting.md) · [Sicherheit](security.md) · [Nachlieferung](delivery.md)

Ab Android 0.5.0 werden neu übernommene Messenger-Texte als Markdown gesendet,
mit fetter Kopfzeile aus Quelle, Absender und Zeit (Chat optional). Der Nachrichtentext folgt
direkt in der nächsten Zeile ohne zusätzliche Leerzeile. Connect setzt keinen
äußeren `~~~`-Codeblock mehr darum. Vorhandener Windows-Verlauf und bereits
gespeicherte Outbox-Einträge behalten ihren ursprünglichen Inhalt. Sie werden
durch das Update weder umgeschrieben noch erneut gesendet.

## Kompakte, eigenständige Kopfzeilen (0.7.4)

Jede Benachrichtigung behält ihre eigene fette Herkunft mit App, Absender und
ursprünglicher Zeit, auch wenn andere Geräte oder Quellen dazwischen posten.
Der Chat-/Gruppenname ist standardmäßig ausgeblendet. Unter **Einrichtung** die
Option **Chat-/Gruppenname in der Kopfzeile anzeigen** aktivieren und
**Einrichtung speichern** wählen, um ihn einzuschließen. Ohne gesonderten
Absender bleibt der Benachrichtigungstitel die verfügbare Absender-/Titelangabe.

Synthetischer Markdown-Inhalt:

```markdown
**WhatsApp·Alex Example · 09.12.2026 17:20**
Erste Nachricht
```

Mit aktivierter Option: `**WhatsApp·Alex Example·Projektgruppe · 09.12.2026 17:20**`.
Die Punkte innerhalb der Herkunft haben keine umgebenden Leerzeichen. Der
Trenner vor dem vollständigen Datum behält seine Leerzeichen für die vorhandene
generische Kopfzeilenerkennung des Empfängers. `**` bewirkt Fettdruck; es sind
Markdown-Zeichen, keine gedruckten Sternchen. Es gibt keinen gemeinsamen
Abschnittskontext und keine zusätzliche Leerzeile vor dem Text.

Die Option gilt für neu übernommene oder ausdrücklich nachgeholte Nachrichten.
Bereits gespeicherte Sendungen werden weder umgeschrieben noch erneut gesendet.
Chatfilter, Fingerabdrücke und Erfassungsbeginn verwenden weiterhin die volle
interne Chatidentität. Core, DP1/DPINV1, Kryptografie und Transportbibliothek
benötigen keine Änderung.

## Verfügbare Formatierung

| Benachrichtigungstext | Weitergeleiteter Text |
| --- | --- |
| WhatsApp `*fett*` | `**fett**` |
| WhatsApp `_kursiv_` | `_kursiv_` |
| WhatsApp `~durch~` | `~~durch~~` |
| WhatsApp-Monospace mit drei Backticks, einzeilig | Inline-Code mit einem Backtick |
| Mehrzeiliges WhatsApp-Monospace | Mehrzeiliger Codeblock |
| Vorhandene Markdown-Listen, Zitate, Überschriften, Tabellen und Layoutblöcke | Bleiben erhalten |
| Signal-, Threema- und Telegram-Text | Bleibt bis auf die Schutzmaßnahmen erhalten |

Die WhatsApp-Stilumsetzung überspringt Code, Links/Adressen, HTML-Tags und gepaarte
Formel-Begrenzer. Vorhandene doppelte Auszeichnungszeichen bleiben erhalten.
`*Hallo*` wird beispielsweise `**Hallo**`; ein Stern in Inline-Code bleibt wörtlich.
Dollarzeichen, normale Backslashes, Unterstriche, `x^2^`, `<sup>` und `<sub>` werden
durchgereicht. Die Darstellung hängt von der Core-Version ab. Siehe die
[WhatsApp-Formatierungsreferenz](https://faq.whatsapp.com/539178204879377/).

Android-Benachrichtigungen können Stilinformationen weglassen. Nicht mitgelieferte
Formatierung kann Connect nicht rekonstruieren. Der ursprüngliche Zeitstempel
bleibt in der Kopfzeile erhalten.

## Textschutz für ältere Core-Versionen

Der Schutz wird vor dem Speichern in der Warteschlange angewendet. Er öffnet
keine Links, lädt keine Anhänge und liest keine referenzierten Dateien.

- Bildsyntax wird zu einem maskierten Textplatzhalter wie `[Bild: Foto]`.
  Datei-, UNC-, HTTP- und Data-Ziele werden entfernt; unvollständige oder
  referenzierte Bildöffner maskiert. Normale Textlinks werden niemals aufgerufen.
- Backslash-Seitenkommandos werden entschärft; erkannte HTML-/Kommentar-
  Seitenumbrüche werden zu `[Seitenumbruch entfernt]`.
- Datei-/Formular-/Datenanweisungen werden maskiert; normale Layoutblöcke wie
  `::: center cpi=17` bleiben möglich.
- Rohe Steuerzeichen einschließlich ESC, FF, NUL und DEL/C1 werden entfernt.
  CR/CRLF werden zu LF; Tab und LF bleiben erhalten.
- Metadaten werden separat maskiert, damit Kontakt-/Chatnamen keine
  Formatierungsanweisung, ein Bild oder eine zusätzliche Kopfzeile einschleusen.

Diese gezielten Schutzänderungen gelten auch innerhalb von Codebeispielen und
verschachtelten Blöcken. Die Stilübersetzung lässt Code unverändert; der Schutz
entschärft darin trotzdem Ressourcen-/Seitenanweisungen. Damit hängt die
Behandlung nicht von fehlerhaften oder unterschiedlich interpretierten Codeblöcken
älterer Empfänger ab.

Die bestehende Grenze von 32 KiB UTF-8 umfasst Kopfzeile und Schutzänderungen.
Zu große Benachrichtigungen werden nicht vorgemerkt und allgemein protokolliert.
Dieser Schutz ist keine globale Begrenzung von Papiermenge oder Senderate.

## Verträglichkeit und Umfang

| Empfänger | Verhalten mit Connect 0.6.0 |
| --- | --- |
| Core 2.0.x | Bisherige Markdown-Funktionen; neue Stile benötigen Empfänger-Unterstützung |
| Core 2.1.0 | Zusätzlich durch-/hoch-/tiefgestellt; Connect liefert eigenen Textschutz |
| Core 2.1.1 und neuer mit Online-Eingangsfilter | Auch andere IRC-Absender werden empfangsseitig geprüft; DP1/DPINV1 unverändert |

Core 2.1.0 enthält den neuen empfangsseitigen Eingangsfilter noch nicht. Connects
Schutz wird gegen die Parser von 2.0.0, 2.1.0 und den abgestimmten Entwicklungsstand
geprüft. Er betrifft Nachrichten aus dieser Benachrichtigungsbrücke, nicht andere
Kanalteilnehmer, die rohe Transportbibliothek oder das CLI. Den Empfänger aktuell halten. Derselbe Schutz gilt jetzt auch für ausgewählte allgemeine App-Benachrichtigungen und Appnamen in Kopfzeilen.

Direkt in Connect eingegebene Nachrichten sind bewusst verfasstes Markdown und
behalten das bisherige manuelle Sendeverhalten. Eigene aus einem anderen Messenger
gesendete Nachrichten werden dadurch nicht erfasst: Die Brücke liest eingehende
Android-Benachrichtigungen, kein vollständiges Gesprächsarchiv oder Gesendet-API.

Tests prüfen Messenger-Umsetzung, Code/Formeln/Links, verschachtelte Ressourcen-/
Seitenfälle, Steuerzeichen, Metadaten und lange Eingaben. Eine private, nur lesende
Core-Verträglichkeitsprüfung ergänzt Parser-Tests. Kein Core-Code ist im öffentlichen
Paket enthalten. Die Tests verwenden weder Drucker noch externe Bildressourcen.
