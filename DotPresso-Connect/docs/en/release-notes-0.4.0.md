# DotPresso Connect 0.4.0 preview

- Android automatically reconnects after unexpected IRC failures.
- Encrypted persistent outbox for selected notifications and manual text,
  with catch-up, persisted duplicate filtering and pending counts.
- Queue review for uncertain final writes; changed targets and revoked source
  rules hold messages. Explicit Disconnect pauses sending and retries.
- Transport 0.2.0 adds heartbeats and a final-write journal callback. DP1 and
  DPINV1 remain compatible with existing Core. No Core source is included.

See [delivery behavior](delivery.md), especially capture while disconnected,
capacity limits, visible-notification recovery and uncertain delivery.
Apache-2.0 applies only to Connect. The APK remains a developer-signed debug
preview; update using the same signing certificate and retain app data.

Validation: 45 JVM unit tests, Android build/Lint (zero errors), independent DP1/
DPINV1 vectors and CLI build. A separate testlab installation on the Samsung S26
Ultra checks synthetic WhatsApp/Signal notifications, encrypted storage reopening,
duplicate histories, rejected unselected chats, pre-upgrade history protection,
reconnect/drain, partial multipart retry, explicit stop and reviewed uncertain sends
against a local TLS IRC server. No real Messenger account or printer is used by
that regression test. Source and APK do not contain Core code.
