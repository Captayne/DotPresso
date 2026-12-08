# DotPresso Connect 0.7.0 Preview

Share selected text with **Share → DotPresso Connect**, or copy and use **Paste**.
Available HTML/Android styles become Markdown locally, with headings, emphasis,
lists, quotes, code, simple tables and supported links. HTML images are omitted;
conversion never fetches resources. Review the draft before sending. Existing
drafts can be kept, appended to or replaced. Source/title/time retain the agreed
protected header format; no DP1/DPINV1 change is required.

Long text is split into numbered, ordered print messages and accepted as one
atomic outbox batch. The existing transport then encrypts/fragments each entry.
The original draft remains if the complete batch cannot be stored. Existing
uncertain-send review and delivery limits still apply.

The owner-supplied DotPresso Connect artwork is now the adaptive launcher/share
icon. Android 8+. Install over the existing app with the same signing certificate;
uninstalling removes local keys and pending messages. Transport remains 0.2.0.
Only Connect is open source; proprietary DotPresso Core is not included.

[Sharing guide](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/sharing.md) ·
[Windows host and setup](https://github.com/Captayne/DotPresso/releases/latest)
