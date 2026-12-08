# Getting started

[Deutsch](../de/getting-started.md) · [Illustrated Android guide](android-guide.md) ·
[Build](build.md) · [Security](security.md)

## Windows host

Install [DotPresso](https://github.com/Captayne/DotPresso) on Windows 10/11 and
configure its online channel. Connect needs the same TLS IRC server, channel and
shared group password, plus its own nickname. Optional personal IRC/SASL account
credentials are separate from that group password. Keep the host running and
connected. Enable **On Air** and configure its printer for automatic printing.

## Android

1. Install a Connect APK on Android 8/API 26 or newer. When updating, Android
   requires the same signing certificate; self-built APKs normally use a different
   developer certificate from downloaded APKs.
2. Select English with **DE / EN** and open **Setup**. Scan, paste or open a DPINV1 invitation and enter its PIN.
   Choose **Import invitation**, check your own nickname and **Save setup**. Alternatively
   enter the server, TLS port, channel and group password manually.
3. A valid saved setup connects automatically. If paused, choose **Connect**. Wait for the IRC light to turn green.
4. Under **Apps**, choose **Allow notification access** and authorize Connect in Android.
5. Search the scrollable list and check desired apps. Optional **Filter** limits
   exact notification titles/chat names. Choose **Save selection** near the top.
6. Receive a new notification from an approved app. New sources stay off until
   saved; existing chat permissions are retained. See [app selection](notification-sources.md).
   Available text appears in history after its IRC socket writes complete.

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

**Red** means forwarding is blocked or off. Tap the light for its reason.
**Amber** means a required connection is being established. **Green** means the
configured notification-to-IRC route is ready; it is not the Messenger account's
online-presence indicator and not a printer receipt.

WhatsApp, WhatsApp Business, Signal, Threema/Work/Libre and Telegram package
families are recognized. Real WhatsApp and Signal text forwarding have user-confirmed
physical print tests (4 and 5 December 2026 respectively). Core QR/PIN invitation import was also confirmed
by the user in the maintainer handoff. Hidden previews, muted chats, foreground chats,
app lock and provider-specific notification formats can affect available text.

The QR scanner currently delegates scanning to Google Play services; an initial
module download may be needed. Paste and text-file import remain alternatives.
The QR/PIN is a DotPresso invitation, not a WhatsApp or other Messenger login.

## Your own application

Use the [Kotlin/JVM API](../../transport-kotlin/README.md) or build the
[CLI example](../../examples/kotlin-cli/README.md). Both send through the same
transport. You can implement the [open wire format](protocol.md) in other languages.

Core versions with quiet hours can retain received messages until printing is
allowed again. Check the host's On-Air status and quiet-hours settings if Connect
shows a successful send but no immediate print appears.


## Reconnection and queued messages

Android retains selected notifications while disconnected and reconnects after
unexpected failures. **Outbox** shows pending/uncertain entries. Explicit
**Disconnect** pauses sending; disable and save an app rule to stop capture.
Manual drafts clear after durable queue acceptance, not after a printing receipt.
See [recovery, capacity and delivery limits](delivery.md).

## Messenger formatting

Newly captured messages preserve available Markdown without outer tildes. WhatsApp
emphasis is translated; code, links and math are excluded from style conversion.
See [formatting, safety and receiver compatibility](formatting.md). Messages you
send inside another Messenger are not captured by this incoming-notification bridge.

## Language and automatic connection

Use **DE / EN** at the top right to switch languages. The choice is saved separately
from connection credentials. German is selected for a German device; other device
languages default to English until you choose explicitly. Dialogs, readiness
messages and setup controls follow that choice. Incoming message text is not
translated; generated placeholders use the capture-time language. Existing
history/outbox text is retained.

The switch preserves the current message draft and unsaved setup/invitation fields.
Credential drafts are retained only in process memory, not added to saved-instance
bundles or persisted by the switch. Saving the setup remains a separate action.

A valid saved setup connects automatically when the app is opened. **Disconnect**
pauses the current opening, including across rotation or a language change.
Reopening the app attempts a new connection.

## Share or paste selected text

Select text in another app and choose **Share → DotPresso Connect**. Text is queued
and sent immediately, without a password question or another Send button. Where
available, choosing Connect in Android's text-selection toolbar also sends directly.
Disconnected routes start connecting; waiting text is forwarded when connected.

Alternatively, copy text and tap **Paste** in Connect to prepare a draft, then
choose **Send**. HTML or Android style spans become Markdown locally. Images are
omitted; supported links remain. Long texts use numbered print messages. See
[sharing and formatting](sharing.md).
