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
on disk. Message previews and the short live queue remain in process memory.
Diagnostic logs omit passwords and bodies. Printed paper contains plaintext.

## Notification access

Android's notification-access permission is broad. Connect's code filters exact
supported packages and explicitly saved source/chat rules. All sources default
to off. It reads available notification text, not Messenger account databases or
an authenticated provider API. A green provider light means the configured
forwarding route is ready, not that an account is logged in or a message printed.

The current QR scanner is delegated to Google Play services. This dependency is
not part of the published Connect implementation; see third-party notices.
Paste and file import do not require that scanner.

## What delivery does not guarantee

- No offline storage, automatic reconnect or resend.
- Repeated notification histories are filtered using source, conversation,
  sender, text and timestamp. Notifications are not a complete chat history API.
- IRC writes are not acknowledged by a receiver or printer. A transfer interrupted
  after some fragments leaves delivery uncertain. Do not retry blindly.
- Multiple independent On-Air receivers can each print the same message.
- Hidden previews, app lock and missing notifications limit available content.

KDF parameters and the wire format are fixed for compatibility. Protocol changes
require coordination with the Core maintainer. The implementation and tests are
open to review; no independent security audit is claimed.
