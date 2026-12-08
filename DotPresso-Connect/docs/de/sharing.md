# Formatierten Text teilen und einfügen

[English](../en/sharing.md) · [Schnellstart](getting-started.md)

Wähle **Teilen → DotPresso Connect**, um markierten Text sofort an die eingerichtete
DotPresso-Druckerverbindung zu senden. Ab Connect 0.7.1 ist danach keine weitere
Auswahl und kein Senden-Knopf nötig.

## Markierten Text teilen

1. In der Quell-App Text markieren und **Teilen → DotPresso Connect** wählen.
   Androids vollständige App-Liste öffnen, falls Connect nicht unter den ersten
   vorgeschlagenen Zielen steht.
2. Connect wandelt verfügbare Formatierung um und übernimmt den vollständigen Text
   sofort in die verschlüsselte Warteschlange. Der Versand läuft über die gespeicherte
   Verbindung; falls getrennt, verbindet sich Connect und liefert den Text nach.

Wo Android Connect als Aktion bei der Textauswahl anbietet, sendet auch diese sofort.
Der Sendestatus steht in Warteschlangenanzeige und Verlauf. Ein vorhandener Editorentwurf
bleibt bei erfolgreichem Teilen unverändert. Neues Teilen ist ein ausdrücklicher
Sendeauftrag und setzt auch eine zuvor pausierte Verbindung fort.

Geteilter Text wird immer als Nachricht behandelt. DotPresso-Einladungen ausdrücklich
unter **Einrichtung** importieren; Gruppenpasswörter in ihr Einrichtungsfeld einfügen.

Bei fehlender Einrichtung oder fehlgeschlagener vollständiger Übernahme meldet
Connect den Fehler und erhält den geteilten Text im Editor. Ein vorhandener Entwurf
bleibt erhalten, der fehlgeschlagene Text wird angefügt. Einrichtung vervollständigen
oder Platz in der Warteschlange schaffen, dann den erhaltenen Entwurf senden.
Es gibt keine Passwort-, Vorschau- oder Anfügen-/Ersetzen-Rückfrage.

Unterstützt werden gelieferte Textformate wie Klartext, HTML und Markdown. Die
Quell-App muss tatsächlich Text übergeben; ein geteiltes PDF, Bild oder ein Anhang
ist kein Export markierten Textes.

## Kopieren und Einfügen

In der Quell-App kopieren und in Connect **Einfügen** oder die normale Einfügeaktion
des Editors verwenden. Connect bevorzugt HTML, dann Android-Textformatierungen und
sonst Klartext. **Als unformatierten Text einfügen** verwendet bewusst die reine
Textdarstellung. Die Zwischenablagefunktion einer Tastatur kann nur Klartext liefern;
Connects Einfügen-Knopf liest die verfügbaren Formate beim Antippen.

Einfügen bereitet einen bearbeitbaren Entwurf vor: prüfen und **Senden** wählen.
Einfügen allein sendet nichts. Antippen einer Quellenangabe entfernt sie bei Bedarf.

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
