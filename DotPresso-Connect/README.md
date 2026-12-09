# DotPresso Connect

**Selected Android notifications. Real paper.**

Choose the apps whose Android notification text you want on paper: messages,
email previews, calendar reminders, delivery updates and more. DotPresso Connect
forwards the available text to **DotPresso for Windows**, which prints it when
configured. You can also write directly or build your own connector with the
included Kotlin/JVM library.

[Download Android APK](https://github.com/Captayne/DotPresso/releases/download/connect-v0.7.4/DotPresso-Connect-0.7.4-preview.apk) ·
[Illustrated Android guide](docs/en/android-guide.md) · [Deutsch](README.de.md) ·
[Build from source](docs/en/build.md)

| Messages | Choose your apps | Set up your printer connection |
| :---: | :---: | :---: |
| <img src="docs/images/en/01-messages.png" width="250" alt="English Messages screen with example WhatsApp and mail notifications and a manual draft"> | <img src="docs/images/en/05-chat-selection.png" width="250" alt="English searchable app selection with explicitly approved example sources"> | <img src="docs/images/en/02-invitation.png" width="250" alt="English Setup screen with DotPresso invitation import options"> |

Screenshots show Connect **0.6.0** on a Samsung S26 Ultra, in English. Names,
messages, connection details and connection/permission states are synthetic
documentation examples. They do not show a live chat or print receipt.
[All screenshots and reproduction instructions](docs/en/screenshots.md).

## How it works

```text
Selected Android text notifications / your own message
                         ↓
                DotPresso Connect
                         ↓
              encrypted DP1 over TLS IRC
                         ↓
              DotPresso for Windows
                         ↓
              printer, when On Air
```

Your Messenger apps stay signed in on your phone. You choose which apps and
chats Connect may forward. Connect uses Android notification access; it does
not need your Messenger passwords or sign in as a linked Messenger device.

**DotPresso Core is a separate, proprietary product.** This open-source package
contains no Core source. To receive and print messages, install the
[Windows host and setup](https://github.com/Captayne/DotPresso/releases/latest).
Keep the host running, connected to the same channel, and **On Air** for automatic
printing. Configure its printer and any printing schedule on Windows.

## Get started

1. Install and configure [DotPresso for Windows](https://github.com/Captayne/DotPresso).
   Create an invitation for your printer connection, or have the matching IRC
   server, TLS port, channel and group password ready.
2. Install the [Connect 0.7.4 preview APK](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.4)
   on **Android 8 or newer**. For updates, install over the existing app using
   an APK with the same signing certificate; uninstalling removes local settings
   and pending messages.
3. Use **DE / EN** at the top right to choose English. Open **Setup**, scan or paste
   your DotPresso invitation, enter its PIN, and choose **Import invitation**.
   Check your phone's own nickname and choose **Save setup**.
4. A valid saved setup connects automatically. Wait for the IRC light to turn
   green. Type a short message under **Messages** and choose **Send**. Check the
   Windows host and printer.
5. Open **Apps → Allow notification access** and authorize Connect in Android.
   Search the scrollable app list and check the apps you want. Optional **Filter**
   limits an app to exact notification titles or chat names. Choose **Save selection**
   near the top. New sources start disabled; existing chat permissions are retained.
6. Receive a new notification from an approved app. For WhatsApp, leave the
   relevant chat in the background. Check Connect, Windows and the printer.

The invitation QR code connects **Connect to DotPresso**. It is not a WhatsApp,
Signal, Threema or Telegram login code. For each screen and its controls, see the
[illustrated Android guide](docs/en/android-guide.md).

## WhatsApp: forwarding while you use the phone

**Keep the relevant WhatsApp chat in the background for forwarding.**
Connect captures only readable Android notifications from approved chats.
If a reply appears directly in the open WhatsApp conversation and WhatsApp
does not create a system notification, Connect does not receive it:
it is neither queued nor forwarded to DotPresso for printing.

Switch to Connect or the home screen so WhatsApp runs in the background.
New available notifications can then be captured again. Connect cannot fetch
messages missed during the open conversation from the chat history afterwards.
A green light confirms route readiness, not a complete conversation transcript.

Capture depends on the notification provided, not a separate unread-message
filter. Messages already captured by Connect remain in the outbox even if
they are subsequently read on the phone.

## Features

- **Select what reaches paper:** search a scrollable app list, check individual
  apps and optionally restrict exact notification titles or chats.
- **See what is ready:** IRC and per-app lights explain blocked, connecting
  and ready states. Tap a light for its reason.
- **Send selected text:** choose **Share → DotPresso Connect** in another Android
  app to send immediately. You can also write or paste into Connect's editor.
- **Recover after connection loss:** reconnect automatically and forward waiting
  entries from the encrypted persistent outbox.
- **Keep available formatting:** forward a bold source/sender/time header,
  preserve available Markdown, and convert WhatsApp text emphasis. New messages
  have no extra blank line between their header and body. Group names are hidden
  by default; enable **Show chat/group name in the header** in **Setup** and save
  to include them. Each message keeps its own bold source and timestamp.
- **Use either language:** switch between German and English without losing your
  draft or unsaved setup fields. The composer resizes above the keyboard.
- **Build other connectors:** reuse the documented transport and cryptography
  without access to proprietary Core code.

## Connection lights and delivery

| Light | Meaning |
| --- | --- |
| Red | Forwarding is off or blocked. Tap for the actual reason. |
| Amber | A required connection is being established or retried. |
| Green | The configured route is ready for available approved notifications. |

A green light describes forwarding readiness. A successful send confirms IRC
socket writes; check Windows for receipt and printing. Use one intended On-Air
receiver per printer to avoid multiple instances printing the same message.

Unexpected connection loss triggers retries. **Disconnect** pauses sending and
retries for the current app session; reopening a configured app attempts to connect
again. Approved notifications continue to be captured locally while disconnected.
Disable a source and save to stop its capture.

The **Outbox** explains waiting, held and uncertain entries. An uncertain message
may already have arrived: check Windows before retrying it to avoid a duplicate
print. The queue is bounded to 500 entries / 4 MiB, with up to 32 KiB of UTF-8
body per entry. See [reconnection and delivery](docs/en/delivery.md).

## Supported sources and current limits

| Source | Recognized Android apps | Practical validation |
| --- | --- | --- |
| WhatsApp | WhatsApp, WhatsApp Business | Real WhatsApp notification-to-printer forwarding confirmed |
| Signal | Signal | Real Signal notification-to-printer forwarding confirmed |
| Threema | Threema, Work, Libre | Package support implemented; individual device checks still needed |
| Telegram | Telegram, direct APK package | Package support implemented; individual device checks still needed |

Connect captures **incoming text exposed in Android notifications**. Hidden
previews, muted chats, foreground conversations or app-specific notification
behavior can leave no text to capture. Your own messages sent inside another
Messenger, full chat histories and attachments are not captured by this bridge.
Other apps, including WeChat, may work through the generic notification-text
parser when explicitly selected; their individual formats are not all device-tested.
The named Messenger families above retain specialized message/style handling.

The app list includes launchable apps, observed notification sources and saved
selections. Missing sources can appear after posting a notification and choosing
**Refresh app list**. Android decides which notifications and text are available;
this is not a full chat, mailbox or attachment archive. Ongoing status notifications
and group summaries are skipped. Android may redact sensitive content, including
verification codes. See [app selection and capture limits](docs/en/notification-sources.md).

Settings and pending messages are encrypted locally with Android Keystore keys;
DP1 encrypts message bodies before they enter IRC. IRC routing metadata remains
visible to the server. Members with the shared group password can decrypt group
messages. Read the [security and privacy details](docs/en/security.md).

## Documentation and developer tools

| Resource | Purpose |
| --- | --- |
| [Illustrated Android guide](docs/en/android-guide.md) | Installation, invitations, apps, messages, lights, outbox and troubleshooting |
| [Getting started](docs/en/getting-started.md) | Concise setup reference for Android and other applications |
| [Android implementation](connectors/android/README.md) | Recognized packages, architecture and device acceptance checks |
| [Kotlin/JVM transport](transport-kotlin/README.md) | Reusable TLS IRC sender, DP1 encryption, DPINV1 importer, JAR and API examples |
| [Runnable CLI example](examples/kotlin-cli/README.md) | Send a UTF-8 file or stdin using environment-based connection settings |
| [Protocol and cryptography](docs/en/protocol.md) | Open wire format and synthetic interoperability vectors |
| [Build and verification](docs/en/build.md) | Android, library, CLI and independent vector checks |
| [Message formatting](docs/en/formatting.md) | Markdown conversion, text guards and receiver compatibility |
| [Delivery and recovery](docs/en/delivery.md) | Reconnection, queue limits and interrupted sends |
| [Screenshot sources](docs/en/screenshots.md) | Image provenance and reproducible, isolated capture instructions |

Android app: **0.7.4** · transport library: **0.2.0** ·
[Release notes](docs/en/release-notes-0.7.4.md) · [Changelog](CHANGELOG.md)

## License and contact

DotPresso Connect is licensed under [Apache-2.0](LICENSE). See [NOTICE](NOTICE),
[third-party notices](THIRD-PARTY-NOTICES.md), [contributing](CONTRIBUTING.md) and
[security reporting](SECURITY.md). This license applies to the Connect package;
DotPresso Core remains proprietary. Third-party components retain their licenses.

Dr.-Ing. Andreas Keibel · [info@systragon.de](mailto:info@systragon.de)

[Public Connect source](https://github.com/Captayne/DotPresso/tree/main/DotPresso-Connect) ·
[Windows information](https://github.com/Captayne/DotPresso) ·
[Windows setup](https://github.com/Captayne/DotPresso/releases/latest)
