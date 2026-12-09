# DotPresso Connect

**Ausgewählte Android-Benachrichtigungen. Echtes Papier.**

Wähle die Apps, deren Android-Benachrichtigungstexte du auf Papier haben möchtest:
Nachrichten, E-Mail-Vorschauen, Kalendererinnerungen, Liefermeldungen und mehr.
DotPresso Connect leitet verfügbare Texte an **DotPresso für Windows** weiter,
das sie nach deiner Konfiguration ausdruckt. Du kannst auch direkt schreiben
oder eigene Connectoren mit der enthaltenen Kotlin/JVM-Bibliothek entwickeln.

[Android-APK herunterladen](https://github.com/Captayne/DotPresso/releases/download/connect-v0.7.4/DotPresso-Connect-0.7.4-preview.apk) ·
[Bebilderte Android-Anleitung (Englisch)](docs/en/android-guide.md) ·
[English](README.md) · [Selbst aus dem Quellcode bauen](docs/de/build.md)

| Nachrichten | Apps auswählen | Verbindung zum Drucker einrichten |
| :---: | :---: | :---: |
| <img src="docs/images/en/01-messages.png" width="250" alt="Englische Nachrichtenansicht mit WhatsApp- und E-Mail-Beispielmeldungen und einem eigenen Entwurf"> | <img src="docs/images/en/05-chat-selection.png" width="250" alt="Englische durchsuchbare App-Auswahl mit ausdrücklich freigegebenen Beispielquellen"> | <img src="docs/images/en/02-invitation.png" width="250" alt="Englische Einrichtungsansicht mit den Importmöglichkeiten für DotPresso-Einladungen"> |

Die Screenshots zeigen Connect **0.6.0** auf einem Samsung S26 Ultra mit
englischer Oberfläche. Namen, Nachrichten und Verbindungsdaten sind erfundene
Dokumentationsbeispiele; Verbindungs- und Berechtigungszustände sind simuliert.
Die Bilder zeigen keinen echten Chat und bestätigen keinen Druck.
[Alle Screenshots und Anleitung zum Erstellen (Englisch)](docs/en/screenshots.md).

## So funktioniert es

~~~text
Ausgewählte Android-Textbenachrichtigungen / eigene Nachricht
                         ↓
                DotPresso Connect
                         ↓
          DP1-verschlüsselt über IRC mit TLS
                         ↓
              DotPresso für Windows
                         ↓
             Drucker, wenn „On Air“
~~~

Deine Messenger-Apps bleiben wie gewohnt auf dem Smartphone angemeldet. Du
entscheidest, welche Apps und Chats Connect weiterleiten darf. Connect nutzt
den Android-Benachrichtigungszugriff. Es benötigt keine Messenger-Passwörter
und meldet sich nicht als gekoppeltes Messenger-Gerät an.

**DotPresso für Windows ist ein eigenständiges, proprietäres Produkt.** Dieses
quelloffene Connect-Paket enthält keinen Quellcode der Windows-Anwendung.
Zum Empfangen und Drucken installierst du
[DotPresso für Windows](https://github.com/Captayne/DotPresso/releases/latest).
Lass die Windows-Anwendung laufen und mit demselben Kanal verbunden:
**Online + On Air** ermöglicht den automatischen Druck. Drucker und etwaige
Druckzeiten richtest du unter Windows ein.

DotPresso Light ist kostenlos; Pro bietet zusätzliche Funktionen.

## Loslegen

1. Installiere und konfiguriere [DotPresso für Windows](https://github.com/Captayne/DotPresso).
   Erstelle eine Einladung für deine Druckerverbindung oder halte den passenden
   IRC-Server, TLS-Port, Kanal und das Gruppenpasswort bereit.
2. Installiere die [Connect-0.7.4-Vorschau-APK](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.4)
   auf **Android 8 oder neuer**. Installiere Updates über die vorhandene App mit
   einer APK, die mit demselben Zertifikat signiert wurde. Eine Deinstallation
   entfernt lokale Einstellungen und noch wartende Nachrichten.
3. Wähle oben rechts mit **DE / EN** die deutsche Oberfläche. Öffne
   **Einrichtung**, scanne deine DotPresso-Einladung oder füge sie ein, gib ihre
   PIN ein und wähle **Einladung übernehmen**. Prüfe den eigenen Nicknamen
   deines Smartphones und wähle **Einrichtung speichern**.
4. Eine gültige gespeicherte Einrichtung verbindet sich automatisch. Warte,
   bis die IRC-Ampel grün ist. Schreibe unter **Nachrichten** einen kurzen Text
   und wähle **Senden**. Prüfe den Empfang unter Windows und den Drucker.
5. Öffne **Apps → Benachrichtigungszugriff freigeben** und erteile Connect die
   Android-Berechtigung. Durchsuche die scrollbare Liste und hake gewünschte Apps
   an. **Filter** begrenzt optional auf genaue Titel oder Chatnamen. Wähle oben
   **Auswahl speichern**. Neue Quellen sind aus; vorhandene Chat-Freigaben bleiben erhalten.
6. Empfange eine neue Benachrichtigung einer freigegebenen App. Lass bei WhatsApp
   den betreffenden Chat im Hintergrund. Prüfe Connect, Windows und den Drucker.

Der Einladungs-QR-Code verbindet **Connect mit DotPresso**. Er ist kein
Anmeldecode für WhatsApp, Signal, Threema oder Telegram. Die einzelnen Ansichten
und Bedienelemente erklärt die
[bebilderte Android-Anleitung auf Englisch](docs/en/android-guide.md).

## WhatsApp: Weiterleitung beim Benutzen des Handys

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

## Funktionen

- **Auswählen, was auf Papier landet:** Durchsuche die scrollbare App-Liste,
  hake Apps an und begrenze optional auf genaue Benachrichtigungstitel oder Chats.
- **Verbindungsbereitschaft erkennen:** Die IRC-Ampel und die Ampeln je App
  zeigen blockierte, verbindende und bereite Zustände. Tippe auf eine Ampel,
  um den Grund zu erfahren.
- **Markierten Text senden:** Wähle in einer anderen Android-App **Teilen →
  DotPresso Connect**, um sofort zu senden. Du kannst auch direkt in Connect
  schreiben oder Text in den Editor einfügen.
- **Nach Verbindungsabbrüchen nachliefern:** Connect verbindet sich automatisch
  erneut und sendet wartende Einträge aus der dauerhaft gespeicherten,
  verschlüsselten Warteschlange.
- **Verfügbare Formatierung erhalten:** Nachrichten erhalten eine fette
  Kopfzeile mit Quelle, Absender und Zeit. Verfügbares Markdown bleibt erhalten,
  WhatsApp-Hervorhebungen werden umgesetzt. Bei neuen Nachrichten gibt es keine
  zusätzliche Leerzeile zwischen Kopfzeile und Text.
- **Beide Sprachen nutzen:** Wechsle zwischen Deutsch und Englisch, ohne deinen
  Entwurf oder ungespeicherte Einrichtungsfelder zu verlieren. Die Eingabezeile
  passt sich dem Platz über der Tastatur an.
- **Weitere Connectoren entwickeln:** Nutze die dokumentierte Übertragung und
  Kryptografie, ohne Zugriff auf den proprietären Windows-Quellcode zu benötigen.

Chat-/Gruppennamen sind ab 0.7.4 standardmäßig ausgeblendet. Unter **Einrichtung**
**Chat-/Gruppenname in der Kopfzeile anzeigen** aktivieren und speichern, um sie
einzuschließen. Jede Nachricht behält ihre eigene fette Herkunft und Zeit.
Siehe [Formatierung](docs/de/formatting.md).

## Verbindungsampeln und Zustellung

| Ampel | Bedeutung |
| --- | --- |
| Rot | Die Weiterleitung ist ausgeschaltet oder blockiert. Antippen zeigt den konkreten Grund. |
| Gelb | Eine erforderliche Verbindung wird aufgebaut oder erneut versucht. |
| Grün | Der eingerichtete Übertragungsweg ist für verfügbare, freigegebene Benachrichtigungen bereit. |

Eine grüne Ampel beschreibt die Bereitschaft zur Weiterleitung. Eine erfolgreiche
Sendung bestätigt die Schreibvorgänge am IRC-Socket. Prüfe Empfang und Druck
unter Windows. Verwende pro Drucker eine vorgesehene On-Air-Empfangsinstanz,
damit nicht mehrere Instanzen dieselbe Nachricht ausdrucken.

Nach einem unerwarteten Verbindungsabbruch versucht Connect die Verbindung
erneut aufzubauen. **Trennen** pausiert Senden und Wiederverbindung für die
aktuelle App-Sitzung. Beim erneuten Öffnen versucht die eingerichtete App wieder,
sich zu verbinden. Freigegebene Benachrichtigungen werden auch bei getrennter
Verbindung weiter lokal erfasst. Um die Erfassung zu beenden, schalte die
betreffende Quelle aus und speichere die Auswahl.

Die **Warteschlange** erklärt wartende, zurückgehaltene und unklare Einträge.
Eine Nachricht mit unklarem Sendestatus könnte bereits angekommen sein:
Prüfe Windows vor einem erneuten Senden, um einen doppelten Druck zu vermeiden.
Die Warteschlange ist auf 500 Einträge beziehungsweise 4 MiB begrenzt; pro
Nachricht sind bis zu 32 KiB UTF-8-Text möglich. Siehe
[Wiederverbindung und Nachlieferung](docs/de/delivery.md).

## Unterstützte Quellen und aktuelle Grenzen

| Quelle | Erkannte Android-Apps | Praktische Prüfung |
| --- | --- | --- |
| WhatsApp | WhatsApp, WhatsApp Business | Echte WhatsApp-Weiterleitung von der Benachrichtigung bis zum Druck bestätigt |
| Signal | Signal | Echte Signal-Weiterleitung von der Benachrichtigung bis zum Druck bestätigt |
| Threema | Threema, Work, Libre | Unterstützung der Pakete implementiert; einzelne Gerätetests stehen noch aus |
| Telegram | Telegram, Paket der direkten APK | Unterstützung der Pakete implementiert; einzelne Gerätetests stehen noch aus |

Connect erfasst **eingehenden Text, den Android in Benachrichtigungen bereitstellt**.
Versteckte Vorschauen, stummgeschaltete Chats, im Vordergrund geöffnete Gespräche
oder das Benachrichtigungsverhalten der jeweiligen App können dazu führen,
dass kein Text erfasst werden kann. Eigene Nachrichten, die du innerhalb eines
anderen Messengers sendest, vollständige Chatverläufe und Anhänge werden von
dieser Weiterleitung nicht erfasst. Weitere Apps einschließlich WeChat können
nach ausdrücklicher Auswahl über die allgemeine Textauswertung funktionieren;
ihre einzelnen Formate sind nicht alle auf Geräten geprüft. Die oben genannten
Messenger behalten ihre besondere Nachrichten-/Formatierungsauswertung.

Die Liste enthält startbare Apps, beobachtete Benachrichtigungsquellen und
gespeicherte Auswahlen. Fehlende Quellen können nach einer Benachrichtigung und
**App-Liste aktualisieren** erscheinen. Android bestimmt die verfügbaren Inhalte.
Dauerhafte Statusmeldungen und Gruppenübersichten werden ausgelassen; vertrauliche
Inhalte, etwa Bestätigungscodes, kann Android ausblenden. Siehe
[App-Auswahl und Erfassungsgrenzen](docs/de/notification-sources.md).

Einstellungen und wartende Nachrichten werden lokal mit Schlüsseln aus dem
Android Keystore verschlüsselt. DP1 verschlüsselt den Nachrichtentext, bevor er
an IRC übergeben wird. IRC-Routing-Metadaten bleiben für den Server sichtbar.
Mitglieder mit dem gemeinsamen Gruppenpasswort können Gruppennachrichten
entschlüsseln. Lies die [Details zu Sicherheit und Datenschutz](docs/de/security.md).

## Dokumentation und Entwicklerwerkzeuge

| Dokument oder Werkzeug | Inhalt |
| --- | --- |
| [Bebilderte Android-Anleitung (Englisch)](docs/en/android-guide.md) | Installation, Einladungen, Chats, Nachrichten, Ampeln, Warteschlange und Fehlerhilfe |
| [Schnellstart](docs/de/getting-started.md) | Kompakte Einrichtungshilfe für Android und andere Anwendungen |
| [Android-Implementierung (Englisch)](connectors/android/README.md) | Erkannte Pakete, Architektur und praktische Gerätetests |
| [Kotlin/JVM-Bibliothek (Englisch)](transport-kotlin/README.md) | Wiederverwendbarer TLS-IRC-Sender, DP1-Verschlüsselung, DPINV1-Import, JAR und API-Beispiele |
| [Ausführbares CLI-Beispiel (Englisch)](examples/kotlin-cli/README.md) | Eine UTF-8-Datei oder Standardeingabe mit Verbindungsdaten aus Umgebungsvariablen senden |
| [Protokoll und Kryptografie](docs/de/protocol.md) | Offenes Übertragungsformat und synthetische Testvektoren zur Kompatibilitätsprüfung |
| [Bauen und Prüfen](docs/de/build.md) | Android-App, Bibliothek, CLI und unabhängige Vektorprüfung |
| [Nachrichtenformatierung](docs/de/formatting.md) | Markdown-Umsetzung, Textschutz und Empfängerkompatibilität |
| [Zustellung und Wiederherstellung](docs/de/delivery.md) | Wiederverbindung, Grenzen der Warteschlange und unterbrochene Sendungen |
| [Screenshot-Herkunft (Englisch)](docs/en/screenshots.md) | Herkunft der Bilder und nachvollziehbare Aufnahme in einer getrennten Testinstallation |

Android-App: **0.7.4** · Transportbibliothek: **0.2.0** ·
[Versionshinweise](docs/de/release-notes-0.7.4.md) · [Änderungsprotokoll](CHANGELOG.md)

## Lizenz und Kontakt

DotPresso Connect steht unter [Apache-2.0](LICENSE). Siehe [NOTICE](NOTICE),
[Hinweise zu Fremdkomponenten](THIRD-PARTY-NOTICES.md),
[Mitwirken (Englisch)](CONTRIBUTING.md) und
[Sicherheitsmeldungen (Englisch)](SECURITY.md). Diese Lizenz gilt für das
Connect-Paket. DotPresso für Windows bleibt proprietär. Fremdkomponenten
behalten ihre jeweiligen Lizenzen.

Dr.-Ing. Andreas Keibel · [info@systragon.de](mailto:info@systragon.de)

[Öffentlicher Connect-Quellcode](https://github.com/Captayne/DotPresso/tree/main/DotPresso-Connect) ·
[Informationen zu DotPresso für Windows](https://github.com/Captayne/DotPresso) ·
[Windows-Setup](https://github.com/Captayne/DotPresso/releases/latest)
