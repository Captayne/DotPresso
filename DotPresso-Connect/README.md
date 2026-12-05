# DotPresso Connect

[Deutsch](README.de.md) · [Getting started](docs/en/getting-started.md) ·
[Build from source](docs/en/build.md) · [Developer guide](transport-kotlin/README.md)

**Your messages. Real paper.** Connect forwards selected Android Messenger text
notifications or your own application's text to a DotPresso IRC channel.
[DotPresso for Windows](https://github.com/Captayne/DotPresso) receives the messages
and can print them automatically in **On Air** mode.

[Core releases](https://github.com/Captayne/DotPresso/releases) ·
[Current Windows setup](https://github.com/Captayne/DotPresso/releases/latest)

DotPresso Light is free; Pro adds extended features. **Core is a separate,
proprietary product.** This Connect source package contains no Core source and
needs no Core source to build, test or send messages.

## What's included

| Component | Purpose |
| --- | --- |
| [Android connector](connectors/android/README.md) | Selected WhatsApp, Signal, Threema and Telegram notification forwarding; manual messages; invitations; connection lights |
| [Kotlin/JVM transport](transport-kotlin/README.md) | Reusable TLS IRC sender, DP1 encryption, DPINV1 importer, tests, JAR and local Maven publication |
| [Runnable CLI example](examples/kotlin-cli/README.md) | Send one UTF-8 file or stdin message using environment-based connection settings |
| [Independent vector checker](tools/verify-vectors.py) | Verify DP1/DPINV1 using Python cryptography without Core source |
| [Protocol and cryptography](docs/en/protocol.md) | Documented wire format and synthetic interoperability vectors |

## Start here

1. Install and configure DotPresso on your Windows host; keep it connected and
   enable On Air if messages should print automatically.
2. Build/install Connect or use the Connect APK from its GitHub release.
3. Import a DotPresso invitation with its PIN, choose your own nickname and connect.
4. On Android, grant notification access and explicitly select the Messenger and
   chats to forward. Sources are off by default.

The Android source is version **0.5.0**; the transport library is **0.2.0**.
The first actual WhatsApp notification-to-printer test succeeded on the Samsung
S26 Ultra on 4 December 2026. The user also confirmed Core QR/PIN invitation import through the maintainer
handoff. The user also confirmed real Signal-to-printer forwarding on 5 December 2026 with Connect 0.4.0. Other Messenger notification formats still need their individual device checks. See [delivery limits and security](docs/en/security.md).

Android 0.5.0 adds a persistent DE/EN interface switch and automatic connection
on opening a configured app. It preserves [Messenger formatting](docs/en/formatting.md) without an
outer code block, with text-only guards for older receivers.

## License

DotPresso Connect is licensed under [Apache-2.0](LICENSE); see [NOTICE](NOTICE)
for its scope and attribution. This applies only to the Connect package.
DotPresso Core remains proprietary and is not included. Third-party components
retain their own licenses.

Public source: [DotPresso-Connect](https://github.com/Captayne/DotPresso/tree/main/DotPresso-Connect).

See [contributing](CONTRIBUTING.md), [third-party dependencies](THIRD-PARTY-NOTICES.md)
and the [changelog](CHANGELOG.md). Android reconnects automatically and keeps an encrypted persistent outbox. See [recovery and delivery](docs/en/delivery.md).

## Contact

Dr.-Ing. Andreas Keibel · [info@systragon.de](mailto:info@systragon.de)
