# Bauen und prüfen

[English](../en/build.md)

**JDK 21** ist geprüft; der eingecheckte **Gradle-Wrapper 9.4.1** führt den Build
aus. JVM-Bytecode hat Java 17 als Ziel. Der erste Build braucht Internetzugriff
für Abhängigkeiten. Für Android sind SDK-Plattform **35** und Build Tools
**36.0.0** nötig. `ANDROID_HOME` setzen oder Android Studio eine lokale,
nicht eingecheckte `connectors/android/local.properties` erzeugen lassen.
Private Core-Dateien werden nicht benötigt.

Im Connect-Hauptverzeichnis unter Windows:

```powershell
.\transport-kotlin\gradlew.bat -p .\transport-kotlin test jar sourcesJar publishAllPublicationsToProjectRepository
.\connectors\android\gradlew.bat -p .\connectors\android :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
.\transport-kotlin\gradlew.bat -p .\examples\kotlin-cli installDist
```

Unter Linux/macOS:

```sh
sh transport-kotlin/gradlew -p transport-kotlin test jar sourcesJar publishAllPublicationsToProjectRepository
sh connectors/android/gradlew -p connectors/android :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
sh transport-kotlin/gradlew -p examples/kotlin-cli installDist
```

Ergebnisse:

- Android: `connectors/android/app/build/outputs/apk/debug/app-debug.apk`.
- Bibliothek: `transport-kotlin/build/libs/` und `transport-kotlin/build/maven/`.
- CLI: `examples/kotlin-cli/build/install/dotpresso-send/bin/`.

Debug-Builds nutzen einen lokalen Entwicklerschlüssel. Signaturschlüssel bleiben
privat und müssen für Updates gleich bleiben. Release-Veröffentlichung und
Signierung sind eigene Schritte; unsignierte Release-Dateien sind keine direkt
installierbaren, signierten APKs.

Bei Quellen auf einem Netzlaufwerk `DOTPRESSO_BUILD_ROOT` auf ein lokales
Verzeichnis setzen und je Wrapper einen eigenen lokalen `--project-cache-dir`
angeben. Ergebnisse liegen dann in `<root>/android-app`, `<root>/transport-kotlin`
und `<root>/example-cli`. Builds mit demselben Ergebnisverzeichnis nacheinander ausführen.

## Unabhängige Kompatibilitätsprüfung

Optional mit Python ab Version 3.10 und festgelegter Prüf-Abhängigkeit:

```sh
python -m pip install -r tools/requirements-verification.txt
python tools/verify-vectors.py
```

Die Prüfung verwendet nur die synthetischen DP1-/DPINV1-Testvektoren und benötigt
weder Core-Installation noch Core-Quellen. Feste Nonces sind ausschließlich
Testdaten; produktive Verschlüsselung erzeugt frische Zufallswerte. Unit-Tests
arbeiten mit lokalem TLS und synthetischen Daten. Sie senden nichts an einen
echten Kanal und bedienen keinen Drucker. Gerätetests stehen im Android-README.
