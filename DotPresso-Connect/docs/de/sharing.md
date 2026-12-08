# Formatierten Text teilen und einfügen

[English](../en/sharing.md) · [Schnellstart](getting-started.md)

Connect 0.7.0 übernimmt markierte Texte anderer Android-Apps und kopierten Text
aus der Zwischenablage. Den Markdown-Entwurf prüfst du vor dem Senden an die
eingerichtete DotPresso-Druckerverbindung.

## Markierten Text teilen

1. In der Quell-App Text markieren und **Teilen → DotPresso Connect** wählen.
   Androids vollständige App-Liste öffnen, falls Connect nicht unter den ersten
   vorgeschlagenen Zielen steht.
2. **Als Nachricht vorbereiten** wählen. Wo Android Textverarbeitungsaktionen
   anbietet, erscheint Connect auch direkt im Menü der Textauswahl.
3. Text und Quellenangabe prüfen. Bei vorhandenem Entwurf **Anfügen**, **Ersetzen**
   oder **Abbrechen** wählen. Anfügen erzeugt einen gemischten Entwurf ohne alleinige
   Quellenzuordnung. Antippen der Quellenangabe entfernt sie bei Bedarf.
4. **Senden** beziehungsweise offline **Vormerken** wählen. Teilen, Übernehmen
   und Einfügen allein senden nichts.

Unterstützt werden gelieferte Textformate wie Klartext, HTML und Markdown. Die
Quell-App muss tatsächlich Text übergeben; ein geteiltes PDF, Bild oder ein Anhang
ist kein Export markierten Textes.

## Kopieren und Einfügen

In der Quell-App kopieren und in Connect **Einfügen** oder die normale Einfügeaktion
des Editors verwenden. Connect bevorzugt HTML, dann Android-Textformatierungen und
sonst Klartext. **Als unformatierten Text einfügen** verwendet bewusst die reine
Textdarstellung. Die Zwischenablagefunktion einer Tastatur kann nur Klartext liefern;
Connects Einfügen-Knopf liest die verfügbaren Formate beim Antippen.

Die Zwischenablage wird nach deiner Einfügeaktion bei geöffneter App gelesen,
nicht im Hintergrund überwacht. Als Quelle steht **Zwischenablage**, weil diese
Textschnittstelle keine verlässliche Herkunfts-App liefert.

## Verfügbare Formatierung

Die eigenständige Android-Umsetzung orientiert sich am Textverhalten des Windows-
Konverters: Überschriften, Absätze, Zeilenumbrüche, Fett/Kursiv/Unterstreichen,
Listen, Zitate, Codeblöcke und einfache Tabellen. Übliche Inline-CSS-Auszeichnungen
und Word-Listenabsätze werden erkannt. Unterstützte Link-Adressen bleiben als
Markdown erhalten; Windows kann seine Link-Fußnoten-/QR-Einstellungen anwenden.
Eine mitgelieferte Seiten-URL wird bei Bedarf am Ende ergänzt.

Bilder, Skripte, Stylesheets und versteckte HTML-Inhalte entfallen. Bei der
Umwandlung werden keine Bilder, URLs oder Dateien geladen. Geteilter Text durchläuft
zusätzlich den bestehenden Schutz gegen Ressourcen-/Seitenanweisungen und rohe
Steuerzeichen. Es ist Textdruck, kein originalgetreuer Webseitenexport. Liefert die
Quell-App nur Klartext, lassen sich fehlende Formatierungen nicht rekonstruieren.

## Kopfzeile und lange Texte

Verfügbare Quell-App, Titel und Zeitpunkt des Teilens verwenden den bestehenden
Kopfzeilenvertrag:

```text
**Browser · Seitentitel · 08.12.2026 10:15**
Markierter Text als Markdown
```

Quellangaben sind maskierte Anzeigenamen, keine Signaturen. Je nach Quell-App fehlen
Angaben; dann steht **Geteilter Text · Auswahl**. Gewöhnliches Textteilen ändert keine
gespeicherten Zugangsdaten oder Druckziele.

Der Eingang ist auf 1 Mi UTF-16-Codeeinheiten begrenzt. Lange Entwürfe werden nahe
Zeilen-/Wortgrenzen geordnet geteilt: höchstens 11.000 UTF-8-Bytes und 300 Zeilenumbrüche
Originaltext je Teil. Die Teile werden nummeriert und behalten dieselbe Quellkopfzeile.
Codezäune werden an Teilgrenzen geschlossen und wieder geöffnet; andere übergreifende
Formatierungen können an der Grenze abweichen. Jede Drucknachricht wird anschließend
wie bisher per DP1 verschlüsselt und in IRC-Fragmente zerlegt.

Alle Teile müssen in die verschlüsselte Warteschlange passen (500 Einträge / 4 MiB).
Die Annahme erfolgt gemeinsam: Bei Kapazitäts-/Speicherfehler bleibt der ganze Entwurf
erhalten. Nach der Annahme gelten je Eintrag die bisherigen Regeln für Nachlieferung
und unklare Sendungen. Vor deren Wiederholung Windows prüfen. Siehe [Zustellgrenzen](delivery.md).

## App-Icon

Launcher und Android-Teilen-Dialog verwenden das bereitgestellte Kaffee-/Punkt-Logo.
Die PNG-Datei ist unverändert enthalten; Android-XML setzt sie proportional in die
adaptiven Icon-Masken. Die Statusleiste verwendet weiter das monochrome Druckersymbol.
