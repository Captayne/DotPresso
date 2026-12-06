# Choose Android notification sources

[Deutsch](../de/notification-sources.md) · [Android guide](android-guide.md)

**Selected Android notifications on paper.** Connect 0.6.0 forwards available
notification text from apps you explicitly select, such as messages, email
previews, calendar reminders or delivery updates. Android notification access is
the input; it does not provide complete conversations or inboxes.

## Select apps

1. In **Apps**, choose **Allow notification access**, authorize Connect in Android
   and return. This system permission is broad; Connect's saved selection limits
   which notification bodies it processes.
2. Use **Search apps …** and scroll the list. Check the desired apps. A new source
   defaults to all available text notifications when checked. App variants such
   as WhatsApp and WhatsApp Business have separate package rows.
3. Optionally tap **Filter**, uncheck **All text notifications from this app**, and
   enter exact notification titles or chat names, one per line. Matching ignores
   case and surrounding spaces. Choose **Apply filter** to update the draft.
4. Choose **Save selection** near the top. Changes also save when you choose
   **Save setup** or explicitly **Connect**. Merely editing a checkbox or applying
   a filter does not grant capture permission. **Show checked apps only** filters
   the display without changing permissions. Language changes and rotation retain
   drafts in memory; process termination may lose unsaved edits.
5. Receive a new notification, then check Connect, Windows DotPresso and your
   printer. The Windows host needs the matching connection and **On Air** to print.

New apps stay off until selected and saved. Existing Messenger/chat permissions
are retained on upgrade. Changing a source rule starts a new capture cutoff and
may hold older queue entries; see [delivery and migration](delivery.md#app-selection-upgrade).

## Which apps appear?

The list combines launchable apps, observed notification sources, saved selections
and recognized Messenger families. A missing headless or hidden app may appear
after it posts a notification and you choose **Refresh app list**. Android package
visibility and profiles can limit discovery. The list is not proof that each app
has notifications enabled or readable previews; check that app's Android settings.

This selects **apps**, not each internal Android notification channel/category.
The optional title filter is exact, not a keyword/full-text filter. The current
Connect app is excluded to avoid forwarding its own service notification.

## Available content and limits

- Incoming MessagingStyle messages retain sender/chat information where supplied.
  Other apps use BigText, InboxStyle text lines, text, or a title-only notification.
  This may be a shortened or aggregated preview, not the underlying full message.
- Ongoing status notifications and group summaries are skipped. Attachment-only
  or content-free notifications provide no printable body. No attachment download,
  app database access, OCR or provider login is performed.
- An open WhatsApp conversation may receive replies without a system notification.
  Those replies cannot be captured or recovered later from chat history. Other
  apps' behavior also depends on their notification settings and formats.
- Android may hide sensitive content, including verification codes. Connect uses
  what the system exposes and does not bypass redaction. See [Android 15 changes](https://developer.android.com/about/versions/15/behavior-changes-all).
- Unselected message bodies are not parsed or saved. The private app catalog
  remembers only package IDs and labels; selected rules and the outbox are encrypted.
- Repeated identical notification snapshots are deduplicated within the bounded
  fingerprint window. An updated preview or new timestamp may produce another
  message. There is no universal message numbering across third-party apps.

WhatsApp and Signal have user-confirmed background notification-to-print tests
from earlier Connect versions. Other apps use a generic text parser; synthetic
email/calendar/inbox fixtures validate that path, not every provider's current
behavior. WeChat can be selected when discoverable but has no individual device
test. A green **Ready** light describes the selected route, not a logged-in app
account, complete capture or a print receipt.
