# Wiederverbindung und Android-Warteschlange

[English](../en/delivery.md) · [Sicherheit](security.md)

## WhatsApp-Erkennung ab 0.7.3

Wechselnde deutsche/englische Nachrichtenzähler entfallen im WhatsApp-Chatnamen.
Die Identität strukturierter Einzelmeldungen enthält App-Paket/Konto, Android-
Chat-Shortcut (ersatzweise bereinigter Chatname), Absender, Text und Zeitpunkt.
Benachrichtigungsschlüssel und Zähler erzeugen keine neue Nachricht. Alle unbekannten
Einzelmeldungen werden geprüft; nur die letzte Zeile zu übernehmen könnte neue
Texte verlieren. Gleicher Text mit neuem Zeitpunkt bleibt eine neue Nachricht.
Ohne Shortcuts lassen sich sonst identische Meldungen aus gleichnamigen Chats nicht
unterscheiden. Die begrenzte Duplikaterkennung garantiert keine Einmalzustellung.

Alte Fingerabdrücke können als Alias erkannt werden, ohne gespeicherte Inhalte oder
unklare Zustände umzuschreiben. Bereits abgeschlossene alte Meldungen hinterlassen
jedoch nur Hashes. Deshalb setzt die erste Aktivierung von 0.7.3 einmalig einen
WhatsApp-Erfassungsbeginn. Ältere noch sichtbare freigegebene WhatsApp-Meldungen
erfordern Auswahl unter **Warteschlange → Ältere prüfen …**, damit alte Ausdrucke
nicht automatisch wiederholt werden. Gespeicherte Sendungen bleiben unverändert,
andere Apps behalten ihren Erfassungsbeginn. Spätere Neustarts erhalten diesen
Zeitpunkt und liefern danach eingegangene erfasste Meldungen wie bisher nach.

Die Text-Fallbacks erkannter Messenger verlangen eine Nachrichtenkategorie. Bestimmte
deutsche/englische WhatsApp-App-Statushinweise ohne strukturierte Absender entfallen;
echte strukturierte Personen namens WhatsApp bleiben erhalten. Allgemeine andere
Apps werden weiter ausgewertet. Unsichtbare Richtungsmarken entfallen vor Übertragung;
ZWJ/ZWNJ und Emoji-Verbindungen bleiben bestehen. Ein echtes Fragezeichen wird nicht
auf Verdacht entfernt.

Android 0.4.0 übernimmt Text-Benachrichtigungen gemäß gespeicherter Messenger-/Chat-
Auswahl auch ohne IRC-Verbindung. Manuelle Nachrichten werden ebenfalls vorgemerkt;
der Entwurf wird erst nach sicherer Speicherung geleert. Das bestätigt keinen Druck.

**Die Warteschlange schützt erfasste Nachrichten, nicht fehlende Messenger-Benachrichtigungen.**
WhatsApp kann Antworten direkt im offenen Chat anzeigen, ohne eine lesbare
Android-Benachrichtigung zu erzeugen. Connect kann solche Antworten weder vormerken
noch später aus dem Chatverlauf abrufen. Für die Weiterleitung WhatsApp im
Hintergrund lassen. Nachträgliches Lesen einer bereits vorgemerkten Nachricht
entfernt ihren Eintrag nicht aus der Warteschlange. Siehe die
[WhatsApp-Erfassungsgrenze](../../README.de.md#whatsapp-weiterleitung-beim-benutzen-des-handys).

Nach unerwarteten Verbindungsfehlern folgen Versuche nach 5, 10, 20, 30 und danach
jeweils 60 Sekunden. Eine erfolgreiche Anmeldung setzt den Abstand zurück.
Ein verfügbares Netzwerk kann früher einen Versuch auslösen. Der Transport sendet
regelmäßig PING; Android verwendet 90 Sekunden Lesezeitlimit. Ein von Android
wiederhergestellter Vordergrunddienst setzt eine zuvor aktive Sitzung fort.
Kein automatischer Start nach dem Booten und keine uneingeschränkte Ausführung
trotz Android-Beschränkungen wird zugesichert. Nach erzwungenem Beenden oder
Neustart kann erneutes Öffnen/Verbinden nötig sein.

Android 0.5.0 versucht beim Öffnen mit gültiger gespeicherter Einrichtung sofort
eine Verbindung. Auch nach Speichern einer zunächst unvollständigen Einrichtung
wird verbunden. Ein aktiver oder erneut verbindender Dienst wird weiterverwendet.

**Trennen** beendet Wiederverbindungsversuche und pausiert das Senden für die aktuelle
geöffnete Sitzung. Drehen und DE/EN-Wechsel erhalten die Pause; erneutes Öffnen
startet einen neuen automatischen Versuch. Gespeicherte
Messenger-Freigaben sammeln weiter lokal. Zum Beenden der Erfassung den jeweiligen
Messenger ausschalten und speichern. Nicht mehr freigegebene Einträge bleiben
zurückgehalten. Regeländerungen setzen den Aktivierungszeitpunkt neu; dadurch
können ältere Einträge ebenfalls zurückgehalten bleiben.

## Umstieg auf App-Auswahl

Android 0.6.0 liest vorhandene verschlüsselte Einstellungen (Schema 1) und schreibt
beim Speichern Schema 2 mit demselben Keystore-Schlüssel. Bisherige Messenger-
Freigaben und Erfassungszeiten gelten bis zum Speichern der App-Auswahl weiter;
danach gelten genaue Paketregeln. Neue Paketvarianten bleiben aus. Unveränderte
Regeln, auch bei geändertem Anzeigenamen, behalten ihren Erfassungsbeginn.
Bekannte Messenger behalten den bisherigen Fingerabdruck-Namensraum, damit alte
sichtbare Benachrichtigungen beim Umstieg nicht erneut übernommen werden.

Neue Warteschlangeneinträge enthalten `app:<Paketname>` und müssen zur gespeicherten
App-Regel, Erfassungszeit und zum Ziel passen. Alte Einträge kennen nur die
Messenger-Familie. Wird die Freigabe einer Paketvariante geändert, bleiben solche
alten Einträge vorsichtshalber zurückgehalten: Ihr ursprüngliches Paket ist nicht
mehr belegbar. Kein Text wird umgeschrieben oder durch eine andere Variante
freigegeben. Binäres Outbox-Format und DP1 bleiben gleich. Zurückgehaltene Einträge
vor dem Verwerfen prüfen; unklare Sendungen erst nach Prüfung unter Windows wiederholen.

Android 0.7.4 ergänzt das optionale Boolean-Feld `showChatInHeader` im
verschlüsselten Schema 2. Fehlt es in Schema 1 oder 2, gilt `false` (Gruppe aus).
Speichern der Anzeigeoption erhält Regeln, Erfassungszeiten, Fingerabdrücke und
gespeicherte Sendungen. Keystore-Schlüssel, AAD und Outbox-Format bleiben gleich.
Ungespeicherte Änderungen überstehen Sprachwechsel/Activity-Neuerstellung nur im RAM.

## Speicherung, Reihenfolge und Grenzen

Warteschlange, Vorschauen und Duplikatfingerabdrücke liegen atomar per AES-GCM
verschlüsselt in `noBackupFilesDir`, mit eigenem nicht exportierbarem Android-
Keystore-Schlüssel. Kein Klartext-Spool, Cloud-Backup oder Geräteübertragung.
Deinstallation und Löschen der App-Daten entfernen offene Nachrichten und Schlüssel.

Maximal 500 Einträge und 4 MiB serialisierte Daten werden angenommen, pro Nachricht
höchstens 32 KiB UTF-8-Text. Volle oder fehlgeschlagene Speicherung wird protokolliert
und nicht als übernommen markiert; manuelle Entwürfe bleiben erhalten. Spätere
Erholung einer Benachrichtigung ist nur möglich, solange Android sie noch bereitstellt.
Es gibt keinen unbegrenzten Posteingang und keinen vollständigen Messenger-Archivzugriff.

Freigegebene wartende Einträge werden einzeln in Erfassungsreihenfolge nachgeliefert,
unter Beibehaltung der Sendepausen. Zurückgehaltene Einträge werden übersprungen.
Jeder Eintrag ist an Server, Port, Kanal und Verschlüsselungsgruppe gebunden.
Änderungen leiten alte Nachrichten niemals an ein anderes Ziel um. Passende
Konfiguration und gültige Freigaben wiederherstellen oder Einträge verwerfen.

Die letzten 2048 übernommenen Benachrichtigungsfingerabdrücke bleiben über Neustarts,
Versenden und Verwerfen erhalten. Wiederholte Android-Verläufe werden in diesem
begrenzten Fenster nicht erneut übernommen. Das ist keine globale Nachrichtennummer.
Neue Zeitstempel und ausdrücklich erneut gesendete manuelle Texte sind eigenständig.
Nach Verbindung des Benachrichtigungsdienstes und IRC-Anmeldung werden noch sichtbare
Benachrichtigungen erneut geprüft, begrenzt durch Aktivierungszeit, den ersten
Erfassungsstart mit 0.4.0 und aktuelle Chat-Auswahl. Der Erfassungsstart bleibt über
Prozessneustarts erhalten. Entfernte Benachrichtigungen lassen sich nicht zurückholen.

Versionen vor 0.4.0 speicherten weder offene Nachrichten noch Sendebelege dauerhaft.
Damit das Update alte Nachrichten nicht erneut druckt, werden frühere sichtbare
Benachrichtigungen niemals automatisch übernommen. Unter **Warteschlange → Ältere
prüfen** noch sichtbare und freigegebene Nachrichten einzeln auswählen. Sie könnten
bereits gedruckt worden sein; zuerst Windows prüfen. Entfernte Benachrichtigungen
und vollständige Chat-Archive sind darüber nicht wiederherstellbar.

## Abgebrochene Sendungen

| Zustand | Verhalten |
| --- | --- |
| Gespeichert, letztes Fragment noch nicht versucht | Nach Wiederverbindung automatisch erneut senden, mit neuer DP1-Transfer-ID |
| Letztes Fragment steht bevor | Zuerst unklaren Zustand dauerhaft speichern, dann schreiben |
| Alle Socket-Schreibvorgänge und Abschluss gespeichert | Aus Warteschlange entfernen, Verlauf und DP1-ID anzeigen |
| Letzter Schreibvorgang oder Abschluss unterbrochen | Als unklar behalten; Nutzerprüfung erforderlich |

**Warteschlange** zeigt offene und unklare Einträge sowie wegen Ziel-/Regeländerung
zurückgehaltene Nachrichten. Vor **Unklare erneut freigeben** auf der Windows-Seite
prüfen: Die Nachricht könnte schon angekommen sein und erneut doppelt drucken.
**Alle verwerfen** löscht nach Bestätigung gespeicherte Einträge, behält aber die
Fingerabdrücke gegen sofortige erneute Übernahme. Während einer laufenden Sendung
sind Änderungen an der Warteschlange gesperrt.

DP1 und DPINV1 bleiben unverändert. DP1 bietet weder Empfangs-/Druckbestätigung
noch Duplikaterkennung für fertig empfangene Nachrichten. Socket-Erfolg beweist
nicht, dass Core online war oder gedruckt hat. Mehrere On-Air-Core-Instanzen
können dieselbe Nachricht jeweils drucken. Garantierte Einmalzustellung ist daher
nicht zugesichert.

## Getrennter Gerätetest

Im Verzeichnis `connectors/android` mit angeschlossenem Entwicklungsgerät:

```powershell
.\gradlew.bat -PconnectTestApp=true :app:connectedDebugAndroidTest
```

Bei Netzwerkpfaden lokale Build-/Cache-Pfade gemäß [Bauanleitung](build.md) nutzen.
Der Test verwendet das getrennte Paket `de.dotpresso.connect.testlab` und verändert
keine normale Installation. Lokaler TLS-IRC-Server, frisch erzeugtes kurzlebiges
Testzertifikat und synthetische Texte prüfen Speicherung, Nachlieferung,
Mehrteilabbruch, explizites Trennen und Freigabe unklarer Sendungen.
Kein externer IRC-Kanal oder Drucker ist beteiligt. Danach nur Testlab-Pakete
entfernen; zum APK-Update niemals die normale Nutzer-App deinstallieren.
