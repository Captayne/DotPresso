# Reconnection and the Android outbox

[Deutsch](../de/delivery.md) · [Security](security.md)

## WhatsApp identities from 0.7.3

Changing German/English unread-count suffixes are removed from WhatsApp chat names.
Structured message identity includes package/account, conversation shortcut (or
normalized chat name when absent), sender, text and message timestamp. Notification
keys and unread counts do not identify a new message. All unseen structured entries
are considered; keeping only the last entry could lose several new messages.
Repeated text with a new timestamp remains a new message. Without shortcuts,
otherwise identical messages from identically named chats cannot be distinguished.
Deduplication remains bounded and is not an end-to-end exactly-once guarantee.

Legacy fingerprint aliases can be recognized without copying a stored payload or
changing an uncertain state. Completed legacy history contains hashes rather than
recoverable chat metadata. To avoid a replay when changing identity, first activation
of 0.7.3 establishes a one-time WhatsApp capture baseline. Older visible approved
WhatsApp entries require **Outbox → Review older …** selection. Existing queued
payloads, capture times for other apps and delivery behavior stay intact. Subsequent
restarts preserve the baseline and recover eligible messages arriving after it.

Recognized-messenger fallback notices require a message category. Specific German/
English WhatsApp app-brand status placeholders are ignored in unstructured notices;
structured people called WhatsApp are retained. Other apps keep general notification
capture. Invisible bidi markers are removed before forwarding; ZWJ/ZWNJ and emoji
sequences are retained. A literal question mark is not guessed to be a control mark.

Android captures text notifications allowed by the saved app/title/chat
rules even while IRC is disconnected. Manual messages also enter the outbox;
the draft clears only after durable acceptance. This does not confirm printing.

**The outbox protects captured messages, not missing Messenger notifications.**
WhatsApp may show replies directly in an open conversation without creating a
readable Android notification. Connect cannot queue or recover those replies
from the chat history. Keep WhatsApp in the background for notification forwarding.
Reading a message after Connect has queued it does not remove that queued entry.
See the [WhatsApp capture limit](../../README.md#whatsapp-forwarding-while-you-use-the-phone).

Unexpected connection failures retry after 5, 10, 20, 30 and then 60 seconds.
Successful registration resets that delay. A network-available event can retry
earlier. The transport sends periodic PINGs; Android's read timeout is 90 seconds.
An Android-restored foreground service resumes a previously active session.
No boot-start or guarantee of continuous execution during Android restrictions
is claimed; reopening/connecting may be necessary after force-stop or reboot.

Android 0.5.0 automatically attempts a connection when opening the app with a valid
saved setup. It also connects after saving an initially incomplete setup. An
existing active/reconnecting service is reused.

**Trennen (Disconnect)** cancels reconnection and pauses sending for the current
opening. Rotation and a DE/EN switch preserve that pause; reopening the app starts
a new automatic attempt. Saved Messenger
rules continue capturing locally. Disable a source and save to stop its capture.
Queued entries that no longer satisfy saved rules are held, not silently sent.
Changing a rule resets its activation time; older entries may therefore remain held.

## App selection upgrade

Android 0.6.0 reads the existing encrypted settings format (schema 1) and writes
schema 2 when saving. The same Keystore key and authenticated encryption remain
in use. Existing Messenger-family permissions and activation times remain until
the app selection is saved; then explicit per-package rules replace that fallback.
Newly discovered packages stay off. Unchanged rules, including label-only changes,
retain their activation time. Notification fingerprints for recognized Messenger
families keep their previous namespace to avoid replaying visible histories.

New queued notifications record `app:<package>` and must match that saved source's
rule, capture time and destination before sending. Legacy queue entries contain
only a Messenger-family name. If any variant's permission changes, those legacy
entries are conservatively held because their original package cannot be proven.
No payload is rewritten or silently authorized through another variant. The binary
outbox format and DP1 are unchanged. Review held entries before discarding them;
do not retry uncertain deliveries without checking Windows.

Android 0.7.4 adds the optional boolean `showChatInHeader` to encrypted schema 2.
Missing values in schema 1 or 2 default to `false` (hide the group). Saving the
header preference preserves source rules and activation times, fingerprints and
stored payloads. The same Keystore key, AAD and outbox format remain in use.
Unsaved changes survive language switches/activity recreation in RAM only.

## Storage, order and limits

The queue, previews and deduplication fingerprints are stored in one atomic
AES-GCM file, with a separate non-exportable Android Keystore key, under
`noBackupFilesDir`. No plaintext spool, cloud backup or device transfer is used.
Uninstalling or clearing app data removes pending messages and their key.

At most 500 entries and 4 MiB of serialized data are accepted, with 32 KiB of
UTF-8 body per entry. A failed/full write is logged and not marked as captured;
the manual draft remains. A notification can be recovered later only if Android
still exposes it. There is no unlimited mailbox or complete Messenger history API.

Eligible waiting entries drain in capture order, one at a time, retaining the
transport's flood-control delay. Held entries are skipped so other messages can
continue. Each entry is bound to its server, port, channel and encryption group;
changing these settings never redirects the old queue to a different destination.
Return to the matching configuration and valid rules, or discard the held entries.

The last 2048 accepted notification fingerprints survive restart, including after
sending/discarding. Repeated Android notification histories do not normally replay
those messages. This is a bounded deduplication window, not a global message number.
New timestamps and explicit identical manual sends remain distinct messages.
Currently visible notifications are rescanned after listener binding and IRC
registration, restricted by the source's activation time, the first 0.4.0 capture
start and current chat rules. That start time persists across process restarts.
Messages already removed from Android notifications cannot be recovered this way.

Versions before 0.4.0 did not persist pending messages or send receipts. To avoid
reprinting old notifications when upgrading, earlier visible messages are never
imported automatically. In **Warteschlange → Ältere prüfen**, individually select
still-visible, approved messages to recover. They may already have been printed;
check Windows first. This cannot recover a removed notification or whole chat archive.

## Interrupted transmissions

| State | Recovery |
| --- | --- |
| Stored, final fragment not attempted | Automatically retry after reconnect, with a new DP1 transfer ID |
| About to write the final fragment | Persist the uncertain marker before allowing that write |
| All socket writes completed and completion persisted | Remove from queue; show sent history/DP1 ID |
| Final write or completion interrupted | Keep as uncertain; user review required |

**Warteschlange** shows open and uncertain entries, and entries held by a changed
destination/rule. Check the Windows side before choosing **Unklare erneut
freigeben**: an uncertain message may already have arrived and another send may
print it twice. **Alle verwerfen** deletes stored entries after confirmation,
retaining deduplication fingerprints. Queue edits are blocked during an active send.

DP1 and DPINV1 are unchanged. DP1 provides neither receiver/printer acknowledgement
nor completed-message deduplication. Socket success cannot prove that Core was
online or printed anything. Multiple On-Air Core instances can each print a
message. These limits prevent a claim of guaranteed exactly-once delivery.

## Isolated device regression test

With a development Android device connected:

```powershell
.\gradlew.bat -PconnectTestApp=true :app:connectedDebugAndroidTest
```

Run in `connectors/android`; use local build/cache paths on network shares as
described in the [build guide](build.md). This creates the separate
`de.dotpresso.connect.testlab` package. The test refuses to alter a normal user
installation. It uses a local TLS IRC fixture, a newly generated short-lived test
certificate and synthetic text. No external IRC channel or printer is involved.
It covers encrypted persistence, reconnect/drain, multipart interruption,
explicit stop, and user-reviewed uncertain sends. Remove only the testlab packages
afterwards; never uninstall the user's app to update its APK.
