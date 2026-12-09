# DotPresso Connect for Android

[Illustrated English user guide](../../docs/en/android-guide.md) ·
[English screenshot sources](../../docs/en/screenshots.md) · [Connect overview](../../README.md)

Version 0.7.4 uses the shared [Kotlin/JVM transport library](../../transport-kotlin/README.md)
to forward selected text notifications or manually shared text to a DotPresso IRC
channel. An online Windows receiver with On Air enabled can print those messages.

The original Samsung S26 Ultra → encrypted IRC → Windows → printer path was
verified on a real device with version 0.1.0. Two On-Air Windows instances caused
the observed duplicate prints; a single receiver produced one print. Version
0.2.0 adds the interface and notification bridge described below.

## Interface

**DE / EN** at the top right switches the interface and remembers the selection.
Language changes retain current drafts and unsaved setup/invitation fields in
process memory. The app attempts to connect automatically with a valid saved
setup when opened; explicit Disconnect pauses that opening and survives rotation
or language recreation. Reopening connects again.

The header's **DotPresso für Windows entdecken** link opens the host product
information and its public GitHub repository, releases and Windows setup download.
The same information is available from Setup. It explains the Windows host and
On-Air workflow and introduces the free Light edition and optional Pro features.
The promotion is hidden while typing. The setup button opens the latest Core
release page. Connect releases are previews and must never be marked latest,
so this link follows future Windows host updates. Public product links live in
`DotPressoHost.kt`. Core versions supporting quiet hours may delay printing until
the configured period ends, even after Connect has forwarded a message.

- **Nachrichten (Messages):** in-memory history and a text composer anchored above
  the software keyboard. The optional connection log shows timestamps and DP1 IDs.
- **Apps:** searchable, scrollable app checkboxes and optional exact title/chat filters.
- **Einrichtung (Setup):** manual connection settings and Windows invitation import.

While editing, **‹ Back / ‹ Zurück** closes the keyboard and restores navigation without discarding the draft. Successful queue acceptance clears the sent draft and leaves editing mode; failed acceptance retains it. Remote/hardware IMEs with no bottom occlusion keep navigation visible.

With the keyboard open in Messages, the title, provider overview, tab buttons and
log toggle temporarily hide to leave room for the conversation. The IRC row stays
visible in portrait; in landscape the entire header hides. Dismiss the keyboard
to show these controls again. Both history and log use a viewport above the
composer and keyboard. Long drafts grow within the available height and then
scroll internally; moving the cursor keeps its line accessible above the keyboard.
The latest history entries remain at the bottom when the viewport resizes.
Input fields request an inline keyboard rather than the IME's fullscreen extract
editor, keeping the application's composer and Send button available.

## Connection lights

The header shows a light for IRC and up to four selected app lights plus the selection count. Tap
an indicator for its reason. The Apps page shows every source and its saved state.

| Light | Forwarding state |
| --- | --- |
| Red | Unavailable or off: app missing/disabled, source or chats not selected, notification access missing/disconnected, or IRC offline |
| Amber | Required access is present and the notification listener or IRC session is actually connecting |
| Green | Selected notification forwarding is ready: app available, chats selected, notification access granted and listener connected, IRC joined |

The labels and accessibility descriptions explain the state independently of the
color. Indicators use the saved selection; editing checkboxes becomes effective
with **Auswahl speichern**. Permission revocation overrides a previously connected
listener. A pending notification-service bind times out after 15 seconds rather
than remaining amber indefinitely. IRC failures retain their reason until the
next connection attempt.

These are **Connect forwarding states**. Android notification access does not
expose whether a WhatsApp, Signal, Threema or Telegram account is logged in or
connected to its provider. The Messenger app itself remains authoritative for
that account status; a green light does not promise a notification or a print.

The connection belongs to a visible foreground messaging service, so changing
tabs, rotating the screen or leaving the activity does not close it. Use
**Trennen (Disconnect)** in the app or ongoing notification to stop it.

Credentials and the persistent outbox use AES-GCM and separate Android Keystore
keys. Backups and device transfers are excluded. Sent history stays in memory;
pending bodies/previews and duplicate fingerprints are encrypted on disk.
Diagnostic logs do not include passwords or message bodies.

## Connect to DotPresso

Enter the same TLS IRC server, channel and group password used by the Windows
receiver. Choose a separate nickname for the phone. Optional SASL account
credentials are distinct from the shared group password.

Alternatively, import the existing **DPINV1** invitation produced by Windows:

1. Scan a QR code containing the DPINV1 token, paste the invitation/e-mail text,
   or open a text invitation file.
2. Enter the invitation PIN, such as ABC-234, and choose **Einladung übernehmen**.
3. Check your own nickname, save the setup and connect.

The importer reads the existing name, server list, channel and group secret. The
first server entry is selected; the Android transport always uses TLS. Invitations
do not contain the recipient's personal IRC account password. A copied group
password can also be pasted directly into its setup field.

The QR scanner uses Google Play services' code scanner. Its scanner module may
need an initial download. Paste and text-file import remain available when the
scanner is unavailable. These are **DotPresso invitation codes**, not Messenger
account-login QR codes.

Sharing text to DotPresso Connect sends immediately through the saved route.
There is no password or preview choice. Import invitations explicitly in Setup;
paste group passwords directly into the setup field.

## Select notification sources

Open **Apps → Allow notification access**, authorize Connect in Android, search
the scrollable list and check desired apps. New sources start off; checking an
app with no prior rule selects all available text notifications. Optional **Filter**
limits exact notification titles/chat names. **Save selection** applies the draft.
The list does not enumerate every internal Android notification channel; permissions
are per package with optional title rules. See the [source guide](../../docs/en/notification-sources.md).

`AppCatalog` combines launchable apps (scoped launcher query), observed source
package/label metadata and saved selections. No QUERY_ALL_PACKAGES permission is
used. Hidden/headless sources may appear only after a notification and Refresh.
The current app is excluded to avoid feedback loops. Non-selected bodies are not
parsed or stored. The bounded catalog stores only package IDs and labels privately.

`NotificationText` reads incoming MessagingStyle messages, otherwise BigText,
InboxStyle text lines, text, or a title-only notification. Group summaries and
ongoing status notifications are skipped, as are own MessagingStyle replies.
Generic parsing is a best-effort notification snapshot, not an app-history API.
Individual app formats need validation; generic email/calendar/inbox fixtures are
synthetic. WhatsApp/Business, Signal, Threema/Work/Libre and Telegram package
families retain their existing specialized interpretation and style handling.

Every message retains its own protected bold source/sender/time header. Android
0.7.4 compacts source separators to `App·Sender`; the chat/group name is hidden
by default. Enable **Show chat/group name in the header** in **Setup** and save
to include it as `App·Sender·Chat`. The spaced date delimiter stays compatible. New payloads
have no outer fence or header/body blank line. The existing text guard applies
to every app. No DP1/DPINV1 or Core change is required. Existing outbox payloads
are not rewritten. See [formatting](../../docs/en/formatting.md) and
[migration and outbox consent](../../docs/en/delivery.md#app-selection-upgrade).

### WhatsApp foreground limitation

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

On 6 December 2026, the user confirmed this on a Samsung S26 Ultra: incoming
WhatsApp text printed while WhatsApp was in the background, replies stopped
printing in the open conversation, and new replies printed again after leaving
the conversation. This foreground check was for WhatsApp; no corresponding
Signal foreground test is claimed. Other apps now require explicit per-package
selection and remain subject to the same notification availability limit.

## Delivery behavior

- Selected notifications since source-rule activation are captured even while IRC is offline.
- Repeated histories are filtered using persisted fingerprints (source, conversation,
  sender, text and timestamp). Identical text with a new timestamp is allowed.
- A bounded, encrypted persistent queue serializes notifications and manual messages.
  Unexpected failures reconnect after 5, 10, 20, 30 and then 60 seconds; network
  availability can trigger an earlier retry. Android uses a 90-second read timeout
  and the shared transport sends client PINGs.
- Explicit Disconnect cancels retries; capture continues for saved Messenger rules.
  Connect again to drain the queue, or disable/save a source to stop its capture.
- Uncertain final writes require review in **Warteschlange**. Changed destinations
  and revoked Messenger rules hold queued messages. See [delivery details](../../docs/en/delivery.md).
- An IRC send receipt confirms socket writes, not printing. Multiple independent
  On-Air receivers can each print the same message.

Only use one On-Air Windows instance for a single intended print on a shared
printer.

## Build and tests

Use JDK 17+ with Android SDK 35 and Build Tools 36.0.0:

~~~powershell
.\gradlew.bat :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
~~~

APK: app/build/outputs/apk/debug/app-debug.apk. The transport is included as a
composite build; no private Windows source is packaged into the app.

A debug update must use the same developer keystore as the installed APK. A
different Windows build account can select a different default debug keystore,
which Android rejects as an incompatible update.

For source files on a network share, use local generated outputs:

~~~powershell
$env:DOTPRESSO_BUILD_ROOT = "$env:LOCALAPPDATA/Temp/DotPressoConnect-build-local"
.\gradlew.bat --project-cache-dir "$env:LOCALAPPDATA/Temp/DotPressoConnect-cache-local" :connect-transport:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
~~~

The APK is then under the selected root's android-app/outputs/apk/debug directory.
Source files stay in the original working directory.

Tests cover independent DP1 vectors and the Python decoder, a real local TLS-IRC
exchange, existing Python-generated DPINV1 invitations, source/conversation
consent rules, repeated histories, activation windows, Messenger formatting and
connection-light behavior when access is revoked or a required link is missing.
The Android Lint task checks the application and manifest. These checks do not
replace a hardware test of the keyboard, scanner, Android permissions and each
Messenger's real notification payload.

### Device checks completed on 4 December 2026

Version 0.2.1 was installed on the Samsung S26 Ultra (SM-S948B). With the Samsung
keyboard open, the composer and Send button remained visible in both portrait
and landscape. A synthetic, unsent draft survived rotation and was then cleared.
The original automatic-rotation settings were restored after the test. Local
screenshots are saved in Connect/Testordner and are excluded from Git.

The device's earlier 0.1.0 APK and legacy preferences were backed up before
replacing the differently signed test installation. The existing host, port,
nickname, channel and optional account settings were restored byte-for-byte;
that version did not persist passwords. Subsequent 0.2.0 to 0.2.1 installation
worked as an ordinary in-place update.

Core QR/PIN invitation import was confirmed by the user in the maintainer handoff.
The remaining Messenger providers still require their acceptance checks below. All sources are disabled on a fresh
installation until explicitly selected.

Version 0.3.0 was also checked on the S26: the provider overview displayed the
actual blocking reason and opened its explanation when tapped. Android reported
Threema and Telegram as disabled-until-used, which is shown as **App öffnen** rather
than incorrectly saying they are not installed. No provider apps were enabled by
the test. A 32-line unsent draft kept its entire text across rotation; its first
and last lines were reachable above the Samsung keyboard in portrait and
landscape. The composer, Send button and history viewport stayed above the
keyboard. Test text was cleared and rotation settings restored afterwards.

**First real WhatsApp forwarding and print confirmed:** at 20:46 on 4 December
2026, incoming WhatsApp text on the S26 Ultra was forwarded by Connect 0.3.0 over
encrypted IRC to Windows Core in On-Air mode and printed on the dot-matrix
printer. The user's photo in the local Testordner shows the sender, timestamp
and message body on paper. This verifies the actual WhatsApp notification path
in addition to the earlier manual-send test. Private message text and the photo
are not included in the repository documentation.

## Device acceptance checklist

1. Install the APK and open Messages. Open the keyboard in portrait and landscape;
   the active composer and Send button must remain above it.
2. Import a real Windows invitation by paste, text file and QR code. Check that
   the recipient chooses their own nickname; verify a wrong PIN is rejected.
3. Connect and send a manual text. Confirm one Windows protocol entry and one
   physical print with one On-Air receiver.
4. For each installed Messenger, grant notification access, select one chat and
   receive a new text in it. Receive another text in an unselected chat; it must
   not be forwarded.
5. Receive consecutive messages while the activity is in the background. Repeated
   notification histories must not replay old entries.
6. Interrupt IRC, receive selected notifications, and restore the network. They
   must drain once. Explicitly disconnect: retries must stop and new selected
   notifications remain queued until connecting again. Review uncertain writes
   and test a changed destination without forwarding its older queue.

No Windows application source is modified by this connector. Protocol changes
remain coordinated with the Windows owner through the existing IRC and
invitation contracts.

## References

- [Android notification listeners](https://developer.android.com/reference/android/service/notification/NotificationListenerService)
- [Software keyboard insets](https://developer.android.com/develop/ui/views/layout/sw-keyboard)
- [Keyboard fullscreen options](https://developer.android.com/reference/android/view/inputmethod/EditorInfo#IME_FLAG_NO_FULLSCREEN)
- [Remote messaging foreground services](https://developer.android.com/develop/background-work/services/fgs/service-types#remote-messaging)
- [Google code scanner](https://developers.google.com/ml-kit/vision/barcode-scanning/code-scanner)

## Shared text and app artwork (0.7.4)

`ShareActivity` is the exported `ACTION_SEND text/*` and `ACTION_PROCESS_TEXT`
entry point. A fresh entry captures available caller metadata, then routes to the
main screen for immediate atomic outbox acceptance and sending. The share intent
is consumed before submission so Activity recreation cannot replay it. A new share
resumes a paused connection. `SharedTextReader` accepts only supplied text/HTML/style spans;
it never resolves an attachment URI. `HtmlMarkdown` uses jsoup locally and has no
resource-fetch path. The message editor's Paste action uses the same conversion.

Shared source/title/time use the existing protected header contract. Attribution
is display metadata, not an authenticated app identity. Successful shares leave
editor drafts unchanged. If acceptance fails, retain the shared text in the editor,
appending to an existing draft without a dialog. Mixed drafts lose single-source
attribution. Pasting still prepares an editable draft for manual sending.
`MessageParts` keeps UTF-8 code points intact and closes/reopens fenced code across
pieces. `DurableOutbox.enqueueAll` accepts a complete logical batch atomically.
DP1 still fragments and reassembles each print message with unchanged crypto.

The owner-supplied PNG is stored unchanged in `drawable-nodpi`; Android XML scales
it inside the adaptive icon safe area. The status-bar small icon remains a simple
monochrome glyph. jsoup and NIO desugaring licenses are bundled under assets/licenses.

## WhatsApp notification identity (0.7.3)

WhatsApp counters and bidi marks are normalized before chat matching and identity.
Structured messages use conversation shortcuts where available; normalized chat name
is the fallback. Account package, sender, text and timestamp distinguish messages.
All unseen MessagingStyle entries are considered. Exact app-brand DE/EN status
placeholders are skipped only in the unstructured fallback. Recognized-messenger
category checks use source.messenger, including AppSource instances.

New message identities live in the existing encrypted outbox. Legacy aliases can
be learned without changing queued payloads/states; storage version stays 1. A fixed
one-time WhatsApp capture baseline prevents legacy visible history replay on upgrade.
Older approved visible notices require Outbox review; pending sends remain intact.
See [upgrade behavior and limits](../../docs/en/delivery.md).
