# DotPresso Connect 0.5.0 preview

- Newly captured Messenger text retains Markdown without an outer tilde/code fence.
  Source, sender/chat and original time form a protected bold header.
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

Validation: 58 JVM tests, Android build/Lint without errors, 125 synthetic cases
checked against pure parsers from Core 2.0.0, 2.1.0 and the coordinated development
Core, including format/style assertions and absence of active image/page blocks.
No Core source is included, no external image is opened and no printer is used.
The updated isolated Android regression test is provided; a new 0.5.0 device run
is pending because the S26 was not available over ADB during this build.

Apache-2.0 applies only to Connect. This remains a developer-signed debug preview.
Update in place using the same signing certificate; do not clear app data.
