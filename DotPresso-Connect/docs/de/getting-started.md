# Schnellstart

[English](../en/getting-started.md) · [Bauen](build.md) · [Sicherheit](security.md)

## Windows-Host

[DotPresso](https://github.com/Captayne/DotPresso) unter Windows 10/11 installieren
und den Online-Kanal einrichten. Connect braucht denselben TLS-IRC-Server, Kanal
und dasselbe Gruppenpasswort sowie einen eigenen Nick. Persönliche IRC-/SASL-
Zugangsdaten sind vom Gruppenpasswort getrennt. Der Host muss laufen und verbunden
sein. Für automatischen Druck den Drucker einrichten und **On Air** einschalten.

## Android

1. Connect-APK auf Android 8/API 26 oder neuer installieren. Android verlangt für
   Updates dasselbe Signaturzertifikat. Selbst gebaute APKs verwenden normalerweise
   ein anderes Entwicklerzertifikat als heruntergeladene APKs.
2. **Einrichtung** öffnen. DPINV1-Einladung scannen, einfügen oder als Textdatei
   öffnen und die PIN eingeben. **Einladung übernehmen**, eigenen Nick prüfen und
   speichern. Alternativ Server, TLS-Port, Kanal und Gruppenpasswort eintragen.
3. **Verbinden** wählen und auf die grüne IRC-Ampel warten.
4. Unter **Apps → Benachrichtigungszugriff freigeben** die Android-Freigabe erteilen.
5. Die scrollbare Liste durchsuchen, Apps anhaken und optional mit **Filter** auf
   genaue Titel oder Chatnamen begrenzen. Oben **Auswahl speichern** wählen.
6. Eine neue Benachrichtigung einer freigegebenen App empfangen. Neue Quellen
   bleiben bis zur Freigabe aus; vorhandene Chatfilter bleiben erhalten. Siehe
   [App-Auswahl](notification-sources.md). Nach erfolgreichem Schreiben an IRC
   erscheint der verfügbare Text im Connect-Verlauf.

**Für WhatsApp-Weiterleitung den betreffenden Chat im Hintergrund lassen.**
Connect übernimmt nur lesbare Android-Benachrichtigungen aus freigegebenen Chats.
Wird eine Antwort direkt im geöffneten WhatsApp-Chat angezeigt und erzeugt
WhatsApp dafür keine Systembenachrichtigung, bekommt Connect sie nicht mit:
Sie wird weder vorgemerkt noch an DotPresso zum Drucken weitergeleitet.

Wechsle zu Connect oder zum Startbildschirm, damit WhatsApp im Hintergrund läuft.
Neue verfügbare Benachrichtigungen können dann wieder übernommen werden.
Während des offenen Chats verpasste Nachrichten kann Connect nicht nachträglich
aus dem Chatverlauf abrufen. Eine grüne Ampel bestätigt die Bereitschaft des
Übertragungswegs, keinen vollständigen Mitschnitt des Gesprächs.

Entscheidend ist die bereitgestellte Benachrichtigung, kein eigener Filter auf
„ungelesen“. Bereits von Connect übernommene Nachrichten bleiben in der
Warteschlange, auch wenn sie anschließend auf dem Handy gelesen werden.

**Rot** heißt ausgeschaltet oder blockiert; Antippen zeigt den Grund. **Gelb**
steht für laufenden Verbindungsaufbau. **Grün** zeigt die Bereitschaft der
Benachrichtigungsweiterleitung. Es ist weder der Kontostatus des Messengers noch
eine Druckbestätigung.

Erkannt werden WhatsApp/Business, Signal, Threema/Work/Libre und Telegram. Echte
WhatsApp- und Signal-Textweiterleitung bis zum physischen Ausdruck wurden vom Nutzer
am 4. bzw. 5. Dezember 2026 bestätigt.
Auch QR-/PIN-Import aus Core wurde vom Nutzer in der Entwicklerübergabe bestätigt.
Verborgene Vorschauen, stumme oder geöffnete Chats, App-Sperren und unterschiedliche
Benachrichtigungsformate können den verfügbaren Text einschränken.

Der QR-Scanner nutzt derzeit Google Play Services; anfangs kann ein Moduldownload
nötig sein. Einfügen und Textdatei-Import bleiben Alternativen. QR-Code und PIN
gehören zur DotPresso-Einladung und nicht zur Anmeldung eines Messenger-Kontos.

## Eigene Anwendung

Die [Kotlin/JVM-API](../../transport-kotlin/README.md) und das
[CLI-Beispiel](../../examples/kotlin-cli/README.md) nutzen dieselbe Transportbibliothek.
Andere Sprachen können das [offene Übertragungsformat](protocol.md) implementieren.

Core-Versionen mit Ruhezeiten können empfangene Nachrichten bis zum nächsten
Druckzeitraum zurückhalten. Wenn Connect erfolgreich gesendet hat, aber kein
sofortiger Ausdruck erscheint, On-Air-Status und Ruhezeiten am Host prüfen.


## Wiederverbindung und vorgemerkte Nachrichten

Android sammelt freigegebene Benachrichtigungen auch ohne IRC-Verbindung und
verbindet nach unerwarteten Abbrüchen erneut. **Warteschlange** zeigt offene und
unklare Sendungen. **Trennen** pausiert das Senden; zum Beenden der Erfassung die
Messenger-Weiterleitung ausschalten und speichern. Manuelle Entwürfe werden nach
sicherer Aufnahme in die Warteschlange geleert, nicht nach einer Druckbestätigung.
Siehe [Nachlieferung, Kapazität und Grenzen](delivery.md).

## Messenger-Formatierung

Neu übernommene Nachrichten erhalten vorhandenes Markdown ohne äußere Tilden.
WhatsApp-Auszeichnungen werden umgesetzt; Code, Links und Formeln bleiben von der
Stilübersetzung ausgenommen. Siehe [Formatierung und Verträglichkeit](formatting.md).
Eigene aus anderen Messengern gesendete Nachrichten erfasst diese Empfangsbrücke nicht.

## Sprache und automatische Verbindung

**DE / EN** oben rechts schaltet die Sprache um. Die Wahl wird getrennt von den
Zugangsdaten gespeichert. Auf deutschen Geräten ist Deutsch voreingestellt, sonst
Englisch, bis du ausdrücklich wählst. Dialoge, Ampeltexte und Einrichtung folgen
der Wahl. Eingehende Nachrichtentexte werden nicht übersetzt; erzeugte Platzhalter
verwenden die Sprache bei der Erfassung. Vorhandener Verlauf/Outbox-Inhalt bleibt erhalten.

Beim Wechsel bleiben Nachrichtenentwurf und ungespeicherte Einrichtungs-/
Einladungsfelder erhalten. Zugangsdatenentwürfe bleiben ausschließlich im
Prozessspeicher, ohne Aufnahme in Saved-Instance-Bundles und ohne Speichern durch
den Sprachwechsel. Einrichtung speichern bleibt eine eigene Aktion.

Eine gültige gespeicherte Einrichtung wird beim Öffnen automatisch verbunden.
**Trennen** pausiert die aktuelle Sitzung auch über Drehen oder Sprachwechsel
hinweg. Erneutes Öffnen startet einen neuen Verbindungsversuch.

## Direkte Eingabe verlassen

Ab 0.6.1 schließt **‹ Zurück** beim Schreiben die Tastatur und zeigt die Navigation
wieder an. Ein ungesendeter Entwurf bleibt erhalten. Nach sicherem Vormerken einer
manuellen Nachricht wird die Tastatur automatisch geschlossen; bei fehlgeschlagenem
Vormerken bleiben Text und Eingabefokus erhalten. Eine externe Tastatur ohne
Platzbedarf am unteren Bildschirmrand blendet die Reiter nicht aus.

## Markierten Text teilen oder einfügen

Text in einer anderen App markieren und **Teilen → DotPresso Connect** wählen.
Der Text wird sofort vorgemerkt und gesendet, ohne Passwortfrage oder weiteren
Senden-Knopf. Wo verfügbar, sendet auch Connects Aktion bei der Textauswahl direkt.
Bei getrennter Verbindung startet Connect den Verbindungsaufbau und liefert nach.

Alternativ kopieren und in Connect **Einfügen** wählen, um einen Entwurf vorzubereiten;
anschließend **Senden** wählen. HTML oder Android-Textformatierungen werden lokal
in Markdown umgesetzt. Bilder entfallen; unterstützte Links bleiben. Lange Texte
werden nummeriert übertragen. Siehe [Teilen und Formatierung](sharing.md).
