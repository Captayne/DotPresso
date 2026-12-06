# Android-Benachrichtigungsquellen auswählen

[English](../en/notification-sources.md) · [Schnellstart](getting-started.md)

**Ausgewählte Android-Benachrichtigungen auf Papier.** Connect 0.6.0 leitet
verfügbare Benachrichtigungstexte ausdrücklich ausgewählter Apps weiter: etwa
Nachrichten, E-Mail-Vorschauen, Kalendererinnerungen oder Liefermeldungen.
Der Android-Benachrichtigungszugriff liefert keine vollständigen Chats oder Postfächer.

## Apps freigeben

1. Unter **Apps → Benachrichtigungszugriff freigeben** die Android-Berechtigung
   erteilen und zurückkehren. Diese Systemberechtigung ist weitreichend; die
   gespeicherte Connect-Auswahl begrenzt die verarbeiteten Nachrichtentexte.
2. Mit **App suchen …** die scrollbare Liste durchsuchen und Apps anhaken.
   Neue Quellen geben beim Anhaken zunächst alle verfügbaren Text-Benachrichtigungen
   frei. App-Varianten wie WhatsApp und WhatsApp Business haben eigene Paketzeilen.
3. Optional **Filter** öffnen, **Alle Text-Benachrichtigungen dieser App** abwählen
   und genaue Titel oder Chatnamen zeilenweise eingeben. Groß-/Kleinschreibung und
   umgebende Leerzeichen werden ignoriert. **Filter übernehmen** ändert den Entwurf.
4. Oben **Auswahl speichern** wählen. Auch **Einrichtung speichern** oder ausdrücklich
   **Verbinden** speichert die Änderungen. Ein Häkchen oder übernommener Filter
   allein erteilt noch keine Erfassungsfreigabe. **Nur angehakte Apps anzeigen**
   begrenzt lediglich die Anzeige. Drehen und Sprachwechsel erhalten Entwürfe im
   Speicher; nach Prozessende können ungespeicherte Eingaben verloren sein.
5. Eine neue Benachrichtigung empfangen und Connect, Windows und Drucker prüfen.
   Windows-DotPresso braucht dieselbe Verbindung und **On Air** für automatischen Druck.

Neue Apps bleiben bis zur gespeicherten Freigabe aus. Bestehende Messenger-/Chat-
Freigaben werden beim Update übernommen. Regeländerungen setzen einen neuen
Erfassungsbeginn und können ältere Warteschlangeneinträge zurückhalten; siehe
[Nachlieferung und Migration](delivery.md#umstieg-auf-app-auswahl).

## Welche Apps erscheinen?

Die Liste verbindet startbare Apps, beobachtete Benachrichtigungsquellen,
gespeicherte Auswahlen und bekannte Messenger-Familien. Fehlt eine App ohne
Startsymbol, kann sie nach einer Benachrichtigung und **App-Liste aktualisieren**
erscheinen. Androids Paketsichtbarkeit und Profile können die Erkennung begrenzen.
Ein Listeneintrag bestätigt keine aktivierten Benachrichtigungen oder lesbaren
Vorschauen; dafür die Android-Einstellungen der betreffenden App prüfen.

Ausgewählt werden **Apps**, keine einzelnen internen Android-Benachrichtigungskanäle.
Der optionale Titelfilter vergleicht exakt, nicht nach Stichwörtern im Text.
Die aktuelle Connect-App ist ausgeschlossen, damit keine Rückkopplung entsteht.

## Inhalte und Grenzen

- Eingehende MessagingStyle-Nachrichten enthalten Absender und Chat, soweit von
  der App geliefert. Andere Meldungen verwenden BigText, InboxStyle-Textzeilen,
  Text oder allein den Titel. Das kann eine gekürzte oder zusammengefasste Vorschau sein.
- Dauerhafte Statusmeldungen und Gruppenübersichten werden ausgelassen.
  Inhaltslose Meldungen oder reine Anhänge liefern keinen druckbaren Text.
  Kein Anhangdownload, Datenbankzugriff, OCR oder Anbieter-Login.
- Ein offener WhatsApp-Chat kann Antworten ohne Systembenachrichtigung empfangen.
  Diese sind nicht erfassbar und später nicht aus dem Chatverlauf nachladbar.
  Auch bei anderen Apps bestimmen Format und Einstellungen den verfügbaren Inhalt.
- Android kann vertrauliche Inhalte einschließlich Bestätigungscodes ausblenden.
  Connect umgeht diesen Schutz nicht. Siehe [Android-15-Änderungen](https://developer.android.com/about/versions/15/behavior-changes-all).
- Texte nicht ausgewählter Quellen werden nicht ausgewertet oder gespeichert.
  Der private App-Katalog merkt sich nur Paket- und Anzeigenamen; Freigaberegeln
  und Warteschlange werden verschlüsselt gespeichert.
- Gleiche Benachrichtigungsschnappschüsse werden im begrenzten Fingerabdruckfenster
  dedupliziert. Geänderte Vorschauen oder neue Zeitstempel können weitere Meldungen
  erzeugen. Eine allgemeine Nachrichtennummerierung über fremde Apps gibt es nicht.

WhatsApp und Signal haben bestätigte Hintergrund-Weiterleitungen bis zum Druck
mit früheren Connect-Versionen. Allgemeine E-Mail-/Kalender-/Inbox-Beispiele sind
synthetisch geprüft; das bestätigt nicht jedes aktuelle Anbieterformat. WeChat
kann bei Erkennung ausgewählt werden, ist aber nicht einzeln auf dem Gerät geprüft.
Grünes **Bereit** beschreibt den Übertragungsweg, keine Kontoanmeldung, vollständige
Erfassung oder Druckbestätigung.
