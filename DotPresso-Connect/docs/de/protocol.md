# Protokoll und Kryptografie

[English](../en/protocol.md) · [DP1-Fragmentierung im Detail](../../transport-kotlin/docs/DP1.md)

## DP1-Nachrichten

Algorithmen und Übertragungsformat sind im veröffentlichten Kotlin-Quellcode
implementiert. Bouncy Castle liefert scrypt; Java/Android stellen AES-GCM und TLS
bereit. TLS mit Hostnamenprüfung schützt die IRC-Verbindung. Zusätzlich
verschlüsselt DP1 den UTF-8-Nachrichtentext mit dem gemeinsamen Gruppenpasswort.

1. ASCII-Kanalnamen kleinschreiben.
2. Schlüssel mit 32 Bytes per scrypt ableiten: N=16384, r=8, p=1, Salt
   `UTF8("DotPresso-Online|" + lowercaseChannel)`. Passwort unverändert als UTF-8.
3. Frische zufällige Nonce mit 12 Bytes erzeugen. Headerbyte: `0x10`.
4. AES-256-GCM mit 128-Bit-Tag und AAD `header || UTF8(lowercaseChannel)` verwenden.
5. Paket: `header || nonce || ciphertext || tag`.
6. Standard-Base64 ohne abschließende `=`. Fragmente als
   `PRIVMSG <channel> :DP1 <sechs-Hex-ID> <teil>/<gesamt> <fragment>\r\n` senden.

Teile beginnen bei 1. Die zufällige 24-Bit-ID dient dem Zusammenfügen. Maximal
999 Teile sind erlaubt; jede IRC-Zeile reserviert Platz für das Serverpräfix.
Der Sender verwendet das bereits unterstützte unkomprimierte DP1-Format. Er
übernimmt nicht das Kompressionswörterbuch von Core. Die genaue Byteberechnung
steht in der ausführlichen Spezifikation.

## DPINV1-Einladungen

Der Einladende verschlüsselt UTF-8-JSON mit `name`, `servers`, `channel`, `secret`.
`servers` enthält eine zeilenweise Liste aus Hostnamen und Ports. Android nutzt
den ersten TLS-Endpunkt. Nick und persönliche SASL-Zugangsdaten wählt der Empfänger.

- PIN zu alphanumerischen Großbuchstaben normalisieren.
- Zufälligen Salt mit 16 Bytes und Nonce mit 12 Bytes erzeugen; Schlüssel mit
  32 Bytes per scrypt N=32768, r=8, p=1 ableiten.
- JSON mit normalem zlib komprimieren, dann AES-256-GCM mit ASCII-AAD `DPINV1:`.
- Paket: `salt || nonce || ciphertext || tag`.
- URL-sicheres Base64 ohne Füllzeichen mit `DPINV1:` voranstellen.

Der Importer prüft die Authentizität und entschlüsselt. Entpacktes JSON ist
standardmäßig auf 65536 Bytes begrenzt; Android begrenzt die Einladungseingabe
auf 1 MiB. Für vertrauliche Einladungen die PIN getrennt weitergeben.

## Ohne Core prüfen

Die Bibliothek enthält feste, synthetische Kompatibilitätsvektoren. Optional
entschlüsselt `tools/verify-vectors.py` diese unabhängig mit Python cryptography.
Ein Node-/OpenSSL-Werkzeug erzeugt unabhängig DP1-Vektoren. Core-Quellen werden
weder mitgeliefert noch benötigt. Produktiv werden keine festen Test-Nonces genutzt.

Eine Senderückmeldung bestätigt das Schreiben an den Socket. Druckbestätigung
und prozessübergreifende Einmalzustellung sind nicht definiert. Der Gruppenschlüssel
bestätigt Gruppenzugehörigkeit, keine individuelle Absenderidentität.
[Sicherheit und Zustellgrenzen](security.md).
