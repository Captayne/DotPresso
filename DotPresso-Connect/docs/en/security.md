# Security and delivery limits

[Deutsch](../de/security.md) · [Protocol](protocol.md)

## What is protected

TLS is mandatory and verifies the server certificate's hostname. DP1 authenticates
and encrypts the message body with AES-GCM and a scrypt-derived shared key. The
IRC server still sees channel names, nicknames, traffic timing and message sizes.
Anyone holding the group password can create valid group messages; displayed
sender/chat labels are not individual digital signatures.

Android stores settings with AES-GCM using an Android Keystore key. Backups and
device transfers of preferences are excluded. Invitation PINs and group passwords
are separate from optional IRC/SASL credentials. The library stores no credentials
on disk. Android 0.4.0 stores its outbox, including message bodies/previews and
notification fingerprints, in an atomic AES-GCM file under noBackupFilesDir, with
a separate Android Keystore key. Sent previews/history remain in process memory.
The outbox is excluded from backup and device transfer. Uninstalling or clearing
app data deletes the queue and its key.
Diagnostic logs omit passwords and bodies. Printed paper contains plaintext.

## Notification access

Android's notification-access permission is broad. Connect's code filters exact
per-package selections and explicitly saved title/chat rules. All sources default
to off. It reads available notification text, not Messenger account databases or
an authenticated provider API. A green provider light means the configured
forwarding route is ready, not that an account is logged in or a message printed.

The app catalog stores only observed package IDs and display labels in private,
backup-excluded preferences, including unselected sources. It never stores their
message bodies. Selected rules remain in encrypted settings. Android can redact
sensitive content; Connect does not bypass that protection. See [source limits](notification-sources.md).

The current QR scanner is delegated to Google Play services. This dependency is
not part of the published Connect implementation; see third-party notices.
Paste and file import do not require that scanner.

## Formatted notification text

Android 0.5.0 preserves available Markdown and neutralizes image/resource/page
directives plus raw printer controls before queueing notification text. The guard
applies even in nested/code examples for compatibility with older parsers.
Metadata is escaped independently. See [formatting scope and limits](formatting.md).
Other IRC participants, the raw library/CLI and deliberately authored manual
messages require receiver-side protection; Core 2.1.0 predates the new online filter.
Existing outbox entries are not rewritten.

## What delivery does not guarantee

- Android reconnects and drains its encrypted persistent outbox; see [delivery](delivery.md).
  The transport library and CLI remain single-session building blocks.
- Repeated notification histories are filtered using source, conversation,
  sender, text and timestamp. Notifications are not a complete chat history API.
- IRC writes are not acknowledged by a receiver or printer. Interrupted transfers
  before the final fragment can be retried automatically. Before attempting the
  final fragment, Android durably marks the entry as uncertain; only a successful
  write callback removes it. An uncertain entry requires user review before retrying.
  A successful socket write still does not prove reception or printing.
- Multiple independent On-Air receivers can each print the same message.
- Hidden previews, app lock and missing notifications limit available content.

KDF parameters and the wire format are fixed for compatibility. Protocol changes
require coordination with the Core maintainer. The implementation and tests are
open to review; no independent security audit is claimed.
