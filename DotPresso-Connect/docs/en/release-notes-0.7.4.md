# DotPresso Connect 0.7.4 Preview

- Compact source labels: `App·Sender`, with no spaces around source separators.
- Hide chat/group names by default. Enable **Show chat/group name in the header**
  in **Setup** and save to include them as `App·Sender·Chat`.
- Keep bold formatting and a complete source/time header on every message.
  Interleaved messages from other devices need no shared section context.
- Apply this preference only to newly captured/recovered text. Preserve queued
  payloads, deduplication identities, chat filters and capture activation times.
- Read older encrypted schema 1/2 settings with the new option defaulting to off;
  save the optional `showChatInHeader` boolean in schema 2 with the same key/AAD.

Android 0.7.4 / versionCode 15, transport 0.2.0. No Core, DP1/DPINV1 or encryption
change. Existing receivers recognize the same bold header and spaced date delimiter.
See [formatting](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/formatting.md).
