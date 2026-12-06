# DotPresso Connect 0.6.0 Preview

Selected Android notifications on paper: the **Apps** tab now offers a searchable,
scrollable list with per-app checkboxes, readiness lights and optional exact
notification-title/chat filters. Email previews, calendar reminders, delivery
updates and other available text can use the same encrypted IRC path as messages.
New sources stay off until explicitly selected and saved.

Existing Messenger/chat permissions, capture cutoffs and duplicate fingerprints
are retained. The encrypted settings migrate on saving; existing outbox payloads
are not rewritten. Rule changes may hold older queued entries. Generic parsing
skips ongoing status notifications and group summaries. Android decides the
available text; an open WhatsApp chat may produce no notification. This is not a
complete conversation/mailbox archive or a way around Android content redaction.

English/German documentation and synthetic English screenshots describe the new
workflow. Password fields retain masking, and language changes retain message
drafts even before an activity saved-instance callback.

Android 8+. This is a debug-signed development preview: updates require the same
certificate. Install over the existing app; uninstalling removes local keys and
pending messages. Transport library remains **0.2.0**; DP1/DPINV1 unchanged.
DotPresso Core is proprietary and is not included in the published source.

[Android guide](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/android-guide.md) ·
[App selection and limits](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/notification-sources.md) ·
[Windows host and setup](https://github.com/Captayne/DotPresso/releases/latest)
