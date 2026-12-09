# DotPresso Connect 0.7.3 Preview

WhatsApp notification histories use stable individual-message identities across
changing unread counts and notification keys. All new structured messages are
retained, including repeated text with a new timestamp. Android conversation
shortcuts and app package identities distinguish chats/accounts where available.

Recognized-messenger fallback checks also apply to general app sources. Exact
German/English WhatsApp app-status placeholders are skipped in unstructured
notifications. A genuine structured sender called WhatsApp is still accepted.
Invisible bidi markers are removed from forwarded text/headers; emoji and language
joiners remain intact. Existing queued payloads and uncertain states are preserved.

**One-time upgrade behavior:** WhatsApp's new identity scheme starts automatic
capture at its first activation. Older visible WhatsApp histories are not
automatically recaptured, avoiding a replay of already printed text whose old
hashes cannot be reconstructed reliably. Existing queued sends still drain.
Use **Outbox → Review older …** to select older approved notifications that Android
still exposes, after checking Windows for duplicates. Other apps keep their
existing capture window; subsequent restarts keep the WhatsApp baseline fixed.

Android 0.7.3 / versionCode 14, transport 0.2.0. No DP1/DPINV1, encryption or Core
change. Install over the existing app to preserve keys, setup and pending entries.

[Delivery details](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/delivery.md) ·
[Windows host and setup](https://github.com/Captayne/DotPresso/releases/latest)
