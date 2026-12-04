# Build and verify

[Deutsch](../de/build.md)

Use **JDK 21** (tested) and the committed **Gradle 9.4.1 wrapper**. JVM bytecode
targets Java 17. First builds need internet access to obtain dependencies.
Android builds need SDK platform **35** and Build Tools **36.0.0**. Set
`ANDROID_HOME` or use an uncommitted `connectors/android/local.properties` generated
by Android Studio. No private Core files are required.

From the Connect root, on Windows:

```powershell
.\transport-kotlin\gradlew.bat -p .\transport-kotlin test jar sourcesJar publishAllPublicationsToProjectRepository
.\connectors\android\gradlew.bat -p .\connectors\android :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
.\transport-kotlin\gradlew.bat -p .\examples\kotlin-cli installDist
```

Linux/macOS equivalents:

```sh
sh transport-kotlin/gradlew -p transport-kotlin test jar sourcesJar publishAllPublicationsToProjectRepository
sh connectors/android/gradlew -p connectors/android :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
sh transport-kotlin/gradlew -p examples/kotlin-cli installDist
```

Outputs:

- Android: `connectors/android/app/build/outputs/apk/debug/app-debug.apk`.
- Library: `transport-kotlin/build/libs/` and `transport-kotlin/build/maven/`.
- CLI: `examples/kotlin-cli/build/install/dotpresso-send/bin/`.

Debug builds use a local developer signing key. Keep signing keys private and
stable for updates. Release publishing and signing are distinct from compiling
source; unsigned release outputs cannot be installed as signed APKs.

For source on a network share, set `DOTPRESSO_BUILD_ROOT` to a local directory
and pass each wrapper its own local `--project-cache-dir`. Outputs then use
`<root>/android-app`, `<root>/transport-kotlin` and `<root>/example-cli`. Run builds
sequentially when they share that output root.

## Independent interoperability check

Python 3.10+ and the pinned verification dependency are optional:

```sh
python -m pip install -r tools/requirements-verification.txt
python tools/verify-vectors.py
```

This verifies the committed synthetic DP1 and DPINV1 vectors without a Core
installation or source. Fixed vector nonces are test data; production generates
fresh random nonces. Unit tests use local TLS and synthetic data; they never
post to a live channel or operate a printer. Hardware acceptance remains a
separate check described in the Android README.
