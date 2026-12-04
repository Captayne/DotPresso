# Veröffentlichung vorbereiten

[English](../en/publication.md)

Öffentliches Ziel ist `Captayne/DotPresso/DotPresso-Connect/`. Dorthin gehören nur
ausgewählte Connect-Dateien. Core ist geschlossen und sein Quellcode darf niemals
veröffentlicht werden. Die interne Entwicklungs-Git-Historie darf nicht in das
öffentliche Repository gepusht werden.

`tools/export-source.py` liest nur im Connect-Verzeichnis versionierte bzw.
gestagte Dateipfade. Es erlaubt festgelegte Quellordner und Veröffentlichungsdateien,
schließt interne Referenzwerkzeuge, lokale Konfigurationen, private Schlüssel,
Testfotos und Git-Metadaten aus und weist erkannte Token-/Privatschlüsselmuster ab.
Es erzeugt ein neues/leeres Zielverzeichnis mit SHA-256-Dateiliste. Vor dem Upload
genau diesen Stand und die Liste prüfen. Die Liste enthält keinen Hash ihrer selbst.

```sh
python tools/export-source.py --output .publication/release/DotPresso-Connect
```

Der Eigentümer hat Apache-2.0 ausschließlich für Connect gewählt. Ein normaler
Export erfordert `LICENSE`; optional bleibt `--draft` für lokale Vorbereitungen.
Exportieren veröffentlicht nichts:
Das Werkzeug öffnet keine Netzwerkverbindung und erstellt keine Remote-Branches
oder Releases.

`tools/github-workflows/connect-ci.yml` wird im öffentlichen Repository neben dem
Connect-Ordner unter `.github/workflows/connect-ci.yml` abgelegt. GitHub erkennt
keine darin verschachtelten Workflows. Der Workflow baut nur Connect und greift
auf keine privaten Core-Quellen zu.

Connect erhält eigene Tags wie `connect-v0.3.1`, APK-Dateinamen wie
`DotPresso-Connect-0.3.1.apk` und SHA-256-Prüfsummen. Ein Connect-Release darf den
Core-Download unter GitHubs `/releases/latest` nicht verdrängen. Der Setup-Link in
der App folgt deshalb der aktuellen Windows-Core-Release-Seite.

Das derzeit gebaute APK ist ein mit Entwicklerschlüssel signierter Debug-Build.
Eine Veröffentlichung als Vorschau muss das in den Release-Hinweisen benennen.
Für Produktiv-Releases sind Signaturschlüssel und Update-Verfahren festzulegen;
private Signaturschlüssel gehören nie in Quellpaket oder Release-Dateien. Lokale
Prüfungen sind ausgeführt. GitHub Actions zeigt das separate CI-Ergebnis der
veröffentlichten Quellen.
