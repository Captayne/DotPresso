# Send one message / Eine Nachricht senden

Build with JDK 17+ / Mit JDK 17+ bauen, from this directory / in diesem Verzeichnis:

```powershell
..\..\transport-kotlin\gradlew.bat -p . installDist
```

On Linux/macOS / Unter Linux/macOS:

```sh
sh ../../transport-kotlin/gradlew -p . installDist
```

The launcher is `build/install/dotpresso-send/bin/dotpresso-send` (`.bat` on Windows).
With `DOTPRESSO_BUILD_ROOT`, use `<root>/example-cli/install/dotpresso-send/bin/`.
`--help` does not connect. `--file` accepts a UTF-8 file; otherwise stdin is read to EOF.
The default size limit is 32768 bytes. Blank or invalid UTF-8 input is rejected.

Der Starter liegt im obigen Verzeichnis. `--help` öffnet keine Verbindung.
`--file` liest eine UTF-8-Datei, sonst wird die Standardeingabe bis EOF gelesen.
Das Größenlimit beträgt 32768 Bytes. Leere oder ungültige UTF-8-Eingaben werden abgewiesen.

Set these variables in the process environment / Diese Prozess-Umgebungsvariablen setzen:

| Variable | Meaning / Bedeutung |
| --- | --- |
| `DOTPRESSO_HOST` | TLS IRC hostname, default / Standard: irc.libera.chat |
| `DOTPRESSO_PORT` | TLS port, default / Standard: 6697 |
| `DOTPRESSO_CHANNEL` | Existing channel / bestehender Kanal |
| `DOTPRESSO_NICK` | This sender's own nickname / eigener Nick dieses Senders |
| `DOTPRESSO_GROUP_PASSWORD` | Existing shared secret / vorhandenes Gruppenpasswort |
| `DOTPRESSO_ACCOUNT` | Optional SASL account / optionales SASL-Konto |
| `DOTPRESSO_ACCOUNT_PASSWORD` | Optional SASL password / optionales SASL-Passwort |

```powershell
# Set the variables above using your own connection details, then:
# Obige Variablen mit den eigenen Verbindungsdaten setzen, dann:
.\build\install\dotpresso-send\bin\dotpresso-send.bat --file message.txt
```

The example sends once after joining the channel. It never reconnects or retries.
Its receipt confirms IRC socket writes, not a physical print. The Windows host
must be running, connected to the same channel and password, and On Air for printing.

Das Beispiel sendet nach dem Kanalbeitritt einmalig und wiederholt nicht automatisch.
Die Rückmeldung bestätigt das Schreiben an IRC, keinen physischen Ausdruck. Der
Windows-Host muss mit demselben Kanal und Passwort verbunden und zum Drucken On Air sein.
