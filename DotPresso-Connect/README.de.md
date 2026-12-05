# DotPresso Connect

[English](README.md) · [Schnellstart](docs/de/getting-started.md) ·
[Selbst bauen](docs/de/build.md) · [Bibliothek und API](transport-kotlin/README.md)

[Englische Anleitung mit Screenshots](docs/en/android-guide.md) ·
[Screenshots und ihre Entstehung](docs/en/screenshots.md)

**Deine Nachrichten. Echtes Papier.** Connect leitet ausgewählte Messenger-
Benachrichtigungen von Android oder Texte deiner eigenen Anwendung an einen
DotPresso-IRC-Kanal weiter. [DotPresso für Windows](https://github.com/Captayne/DotPresso)
empfängt sie und kann sie im Modus **On Air** automatisch ausdrucken.

[DotPresso-Releases](https://github.com/Captayne/DotPresso/releases) ·
[Aktuelles Windows-Setup](https://github.com/Captayne/DotPresso/releases/latest)

DotPresso Light ist kostenlos; Pro bietet zusätzliche Funktionen. **DotPresso ist ein
eigenständiges, geschlossenes Produkt.** Dieses Connect-Paket enthält keinen
DotPresso-Quellcode. Zum Bauen, Prüfen und Senden wird kein DotPresso-Quellcode benötigt.

## Bestandteile

| Bestandteil | Aufgabe |
| --- | --- |
| [Android-App](docs/de/getting-started.md) | Ausgewählte WhatsApp-, Signal-, Threema- und Telegram-Benachrichtigungen; manuelle Nachrichten; Einladungen und Ampeln |
| [Kotlin/JVM-Bibliothek](transport-kotlin/README.md) | Wiederverwendbarer TLS-IRC-Sender, DP1-Verschlüsselung, DPINV1-Import, Tests, JAR und lokale Maven-Publikation |
| [Ausführbares CLI-Beispiel](examples/kotlin-cli/README.md) | Eine UTF-8-Datei oder Standardeingabe mit Verbindungsdaten aus Umgebungsvariablen senden |
| [Unabhängige Vektorprüfung](tools/verify-vectors.py) | DP1/DPINV1 mit Python cryptography prüfen, ohne DotPresso-Quellcode |
| [Protokoll und Kryptografie](docs/de/protocol.md) | Dokumentiertes Übertragungsformat und synthetische Testvektoren |

## Loslegen

1. DotPresso auf dem Windows-Host installieren und verbinden. Für automatischen
   Druck muss der Modus On Air aktiv sein.
2. Connect bauen/installieren oder das Connect-APK aus seinem GitHub-Release nutzen.
3. Eine DotPresso-Einladung mit PIN übernehmen, eigenen Nick wählen und verbinden.
4. Unter Android den Benachrichtigungszugriff freigeben und Messenger sowie Chats
   ausdrücklich auswählen. Voreingestellt sind alle Weiterleitungen ausgeschaltet.

Die Android-Quellen haben Version **0.5.0**, die Transportbibliothek **0.2.0**.
Der erste echte WhatsApp-Empfang mit physischem Druck gelang auf dem Samsung
S26 Ultra am 4. Dezember 2026. Der Nutzer hat laut Entwicklerübergabe auch den QR-/PIN-Import aus DotPresso bestätigt.
Am 5. Dezember 2026 bestätigte der Nutzer außerdem echte Signal-Weiterleitung bis zum Druck mit Connect 0.4.0. Weitere Messenger-Formate benötigen noch ihre jeweiligen Gerätetests. [Grenzen und Sicherheit](docs/de/security.md).

Details zu [Wiederverbindung und Nachlieferung](docs/de/delivery.md).

Android 0.5.0 ergänzt gespeicherte DE/EN-Sprachwahl und automatische Verbindung
beim Öffnen der eingerichteten App. Es übernimmt [Messenger-Formatierung](docs/de/formatting.md) ohne äußeren
Codeblock, mit Textschutz für ältere Empfänger.

## Lizenz

DotPresso Connect steht unter [Apache-2.0](LICENSE). [NOTICE](NOTICE) beschreibt
Geltungsbereich und Urheberhinweis. Die Freigabe gilt ausschließlich für Connect;
DotPresso bleibt geschlossen und ist nicht enthalten. Fremdkomponenten
behalten ihre jeweiligen Lizenzen.

Öffentliche Quellen: [DotPresso-Connect](https://github.com/Captayne/DotPresso/tree/main/DotPresso-Connect).

## Kontakt

Dr.-Ing. Andreas Keibel · [info@systragon.de](mailto:info@systragon.de)
