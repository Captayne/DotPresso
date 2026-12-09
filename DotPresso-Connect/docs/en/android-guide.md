# DotPresso Connect for Android

[Connect README](../../README.md) · [Deutsch](../../README.de.md) ·
[Download APK](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.4)

Send selected Android notification text or a message you write yourself to a
printer controlled by DotPresso for Windows.

This guide describes **Connect 0.7.4**. Screenshots show the real English 0.6.0 app
interface on a Samsung S26 Ultra using an isolated documentation fixture. Names,
messages and settings are examples; connection and permission states are
simulated. No live chat or printing is shown. [Screenshot sources](screenshots.md).

## Before you start

You need Android 8 or newer, an internet connection and a Windows computer running
[DotPresso](https://github.com/Captayne/DotPresso/releases/latest). Set up its
printer and online channel. Keep Windows DotPresso connected; enable **On Air**
when incoming messages should print automatically. Check quiet-hours or
sender-printing settings available in your Core version if printing is delayed.

For Messenger forwarding, keep the corresponding Messenger app installed and
signed in on the same Android phone. Connect does not ask for its account password.

## 1. Install Connect and choose English

Download `DotPresso-Connect-0.7.4-preview.apk` from the
[Connect release](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.4).
Open it on your phone and allow installation from the app you used to download
it when Android requests that permission.

For updates, install over the existing app with an APK signed by the same key.
Uninstalling or clearing app data removes your stored settings, encryption keys
and pending messages. A self-built debug APK may use a different signing key.

Open Connect and tap **DE / EN** at the top right to select English. The app saves
your choice. Switching languages keeps your current message draft and unsaved
setup fields. Message content itself is not translated.

## 2. Import your DotPresso invitation

Open **Setup**. A DotPresso invitation contains the connection details for the
Windows printer host. The invitation PIN unlocks that invitation.

<img src="../images/en/02-invitation.png" width="360" alt="English Setup screen with scan, file and clipboard invitation import controls and a PIN field">

Choose one import route:

- **Scan DotPresso invitation:** scan the QR code displayed by the Windows host.
- **Open invitation file:** choose the invitation text file you received.
- **Paste invitation from clipboard:** paste a DPINV1 token or email containing it.
  You can also paste directly into the invitation field.

Enter the **Invitation PIN** and tap **Import invitation**. Check the imported
details below, choose a distinct nickname for this phone, and scroll down to
**Save setup**. A valid saved setup connects automatically.

These are DotPresso invitation codes. Messenger login QR codes cannot be imported
here. The QR scanner uses Google Play services and may need an initial module
download; file and paste import are alternatives.

## 3. Or enter the connection details manually

Scroll down within **Setup** to the direct connection fields.

<img src="../images/en/03-connection-details.png" width="360" alt="Manual connection fields showing a synthetic IRC host, TLS port, phone nickname, channel and demo group password">

| Field | What to enter |
| --- | --- |
| Connection name | A descriptive name for your printer connection |
| IRC server | The same server used by Windows DotPresso |
| TLS port | The server's TLS port, commonly 6697 |
| Your own nickname for this phone | A distinct nickname, different from the Windows host's nickname |
| Channel (# or ##) | Exactly the channel configured on Windows, including its prefix |
| Group password | The same shared group password used by Windows DotPresso |
| IRC account name / password | Optional personal SASL account credentials, if used by your IRC setup |

The group password protects DotPresso messages. It is separate from the optional
personal IRC account password. `irc.example.invalid`, `PaperPhone` and
`#dotpresso-demo` in the screenshot are examples, not a working public service.

Choose **Save setup**. Wait for the IRC light to turn green. If you have paused
the connection with **Disconnect**, choose **Connect** to resume it. Opening the
app again also attempts a connection using a valid saved setup.

For compact headers, group names are hidden by default. In **Setup**, enable
**Show chat/group name in the header** and choose **Save setup** to include them.
Every message keeps its own bold source and time; see [formatting](formatting.md).

## 4. Authorize notification access

Open **Apps** and tap **Allow notification access**. In Android's settings,
authorize DotPresso Connect, then return to the app. Android's system settings
use the phone's system language and may look different from Connect.

<img src="../images/en/04-notification-access.png" width="360" alt="English Apps screen explaining approved notifications and showing the Allow notification access button">

If Android blocks the notification-access switch for an APK installed outside an
app store, open Android's app information for Connect and look for **Allow
restricted settings** in its menu. Menu names and availability vary by Android
version. Return to notification access afterwards. See
[Android's restricted-settings help](https://support.google.com/android/answer/12623953?hl=en).

The saved rules control which apps and notification titles Connect accepts.
All sources are disabled on a fresh installation; newly discovered apps stay off.

## 5. Choose apps and optional title/chat filters

Use **Search apps …** in the scrollable **Apps** list, then check the desired apps.
**Show checked apps only** narrows the view without changing permissions. Each
row shows the app label, exact Android package, saved readiness light and **Filter**.

<img src="../images/en/05-chat-selection.png" width="360" alt="Searchable app list showing checked synthetic example sources, package names, readiness lights and Filter buttons">

A newly checked app defaults to **All text notifications**. To restrict it, tap
**Filter**, uncheck **All text notifications from this app**, enter exact notification
titles or chat/contact names one per line, then **Apply filter**. Matching ignores
case and surrounding spaces. A contact rule matches the conversation title, not
all groups containing that person. Finally choose **Save selection** near the top.
The lights show saved rules; unsaved edits do not authorize capture.

The list includes launchable apps, observed notification sources and saved rules.
If an app is missing, let it post a notification and choose **Refresh app list**.
Existing Messenger chat filters are retained when upgrading. Newly installed app
variants require separate selection after saving the new app list.

To test, receive a new notification from an approved app and check Connect, Windows
and the printer. For WhatsApp, leave the relevant conversation in the background.
WhatsApp and Signal have user-confirmed physical-print tests from earlier versions.
Generic email/calendar/inbox text is tested with isolated synthetic notifications;
individual third-party apps and formats still need device checks. WeChat can use
the generic path when selected, but no WeChat device test is claimed.

This is notification text, not a complete conversation or mailbox. Hidden previews,
muted chats, foreground conversations, app locks and Android redaction can prevent
usable text. Attachments and outgoing messages typed inside another app are not
retrieved. Ongoing status notifications and group summaries are skipped.
See [source selection and capture limits](notification-sources.md).

### WhatsApp: replies in an open chat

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

## 6. Write or share a message

Open **Messages**, type your text in **Message to DotPresso …**, and choose **Send**.
When disconnected the button says **Queue**. The draft clears after the message
has been safely accepted into the local outbox.

<img src="../images/en/01-messages.png" width="360" alt="Messages screen with simulated green IRC and Messenger lights, synthetic WhatsApp and mail notifications and an unsent manual draft">

The composer and Send button stay above the keyboard; longer drafts scroll within
the input field. Connect reduces the header while you type to leave room for the
conversation. The screenshot shows the expanded layout with the keyboard closed. From 0.6.1, **‹ Back** leaves editing and shows navigation again while retaining an unsent draft. Accepted manual sends close the keyboard automatically. A failed queue acceptance retains the draft and editing focus. Remote keyboard input that occupies no bottom space keeps the tabs visible.

Select text in another app and choose **Share → DotPresso Connect**. Sharing sends
immediately through the saved route, without a password question or a second Send
button. Supported apps can also offer Connect in the selection toolbar; this sends
directly too. A disconnected route starts connecting and forwards the queued text.
Successful sharing leaves an existing editor draft unchanged.

**Paste** imports copied HTML/style spans into an editable Markdown draft; **Paste
as plain text** uses the plain representation. Review pasted text and choose **Send**.
See [sharing and clipboard formats](sharing.md).

Sent history is kept in memory. It is not a persistent chat archive. A successful
send records the IRC socket write, not a Windows receipt or a completed print.

## 7. Read the connection lights

| State | What it means | What to do |
| --- | --- | --- |
| Red | Off, missing permission/app, no approved chat, paused IRC or another blocking condition | Tap the relevant light and follow its explanation |
| Amber | Notification access or IRC is connecting/reconnecting | Wait; check the network if it persists |
| Green | The selected notification-to-IRC route is ready | Receive a new notification in an approved chat |

The IRC light describes the channel connection. An app light describes its
forwarding route, not the Messenger account's online presence. Neither confirms
that the printer has printed. Check Windows when a send has no paper output.

## 8. Recover queued messages

Unexpected IRC failures trigger reconnection attempts after 5, 10, 20, 30 and
then 60 seconds. Eligible waiting messages are forwarded after reconnecting.
Approved notification text can be queued while IRC is offline, subject to Android
actually delivering it to the notification listener.

Tap **Outbox** on the Messages tab to inspect its summary.

<img src="../images/en/06-outbox.png" width="360" alt="Encrypted outbox dialog with two synthetic stored messages, one uncertain delivery and controls to close, retry uncertain messages or discard all">

- **Waiting:** will be forwarded automatically when its connection and saved rules
  permit it.
- **Uncertain delivery:** the last transmission may already have arrived. Check
  Windows before choosing **Retry uncertain messages**; retrying may print twice.
- **Held:** the saved destination or app rules no longer match. Restore the
  matching setup/rules or discard entries you no longer want.
- **Review older …:** offered when there are no uncertain entries. Recover
  individually selected older notifications that Android still exposes, not a full
  chat history. They may already have been printed.
- **Discard all …:** deletes queued entries after confirmation.

**Disconnect** pauses sending/retries for the current app session. Approved sources
continue capturing locally. Disable forwarding for a source and **Save selection**
to stop its capture. Force-stop, reboot and Android background restrictions may
require opening Connect again; continuous background execution is not guaranteed.

The encrypted outbox accepts up to 500 entries / 4 MiB, with a 32 KiB UTF-8 body
limit per message. See [delivery details](delivery.md) for storage, ordering and
recovery limits.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| IRC stays red | Tap the IRC status; check server, TLS port, nickname, channel, group password and network |
| App is red | Tap its light; check installation/sign-in, notification access, saved source selection and exact chat title |
| App says Ready but no text appears | Leave the WhatsApp conversation and keep WhatsApp in the background; test a new incoming text with notification previews enabled |
| Connect reports a send but nothing prints | Check Windows is running, connected to the same channel/group and On Air; check its printer, quiet hours and sender settings |
| A message prints twice | Check for multiple On-Air Windows instances, or an uncertain message that was manually retried |
| QR scan is unavailable | Paste the DPINV1 invitation or open its text file; check Google Play services |
| Your own Signal/WhatsApp messages are absent | Incoming notification capture does not provide the other app's outgoing messages |
| Update installation is rejected | Check signing-certificate compatibility; preserve pending data before considering a reinstall |

[Security and privacy](security.md) · [Formatting](formatting.md) ·
[Delivery and recovery](delivery.md) · [Build from source](build.md) ·
[Transport API](../../transport-kotlin/README.md) ·
[CLI example](../../examples/kotlin-cli/README.md)
