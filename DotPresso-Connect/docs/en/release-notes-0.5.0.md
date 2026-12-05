# DotPresso Connect 0.5.0 preview

- Newly captured Messenger text retains Markdown without an outer tilde/code fence.
  Source, sender/chat and original time form a protected bold header. The body
  follows on the next line without an added blank line.
- Automatically connects when opening a valid saved setup. Disconnect pauses this
  opening; rotation/language changes preserve that pause. Opening again reconnects.
- DE / EN at the top right switches the complete interface and persists the choice.
  Drafts, unsaved settings and invitation fields survive the language switch in memory.
- WhatsApp bold, strike and monospace are converted for DotPresso. Style conversion
  preserves code, links/addresses, HTML tags and paired math. Other providers keep
  the text they actually include in Android notifications.
- Text-only guards neutralize image/file resources, page directives, raw printer
  controls and unsafe metadata, including nested/code examples for older receivers.
  Existing outbox entries keep their original payload. DP1/DPINV1 are unchanged.

See [formatting and compatibility](formatting.md). Core 2.1.0 predates the new
receiver-side filter, so the Connect guard remains necessary. The transport is
unchanged at 0.2.0. Messages you send from another Messenger are not captured by
the incoming-notification bridge; manual Connect messages remain available.

Validation: 69 JVM tests, Android build/Lint without errors, 125 synthetic cases
checked against pure parsers from Core 2.0.0, 2.1.0 and the coordinated development
Core, including format/style assertions and absence of active image/page blocks.
No Core source is included, no external image is opened and no printer is used.
Isolated Android tests cover encrypted notification forwarding/recovery, compact
headers, automatic connection on opening/reopening, DE/EN switching, persisted
language choice and retention of drafts/unsaved credentials without saving them.
Both Android cases passed on the Samsung S26 Ultra. The final in-place update
preserved encrypted connection settings and the configured app connected on opening.

Apache-2.0 applies only to Connect. This remains a developer-signed debug preview.
Update in place using the same signing certificate; do not clear app data.
