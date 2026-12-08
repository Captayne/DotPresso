# Share and paste formatted text

[Deutsch](../de/sharing.md) · [Android guide](android-guide.md)

Connect 0.7.0 accepts selected text from other Android apps and copied text from
the clipboard. You review the Markdown draft before sending it to the configured
DotPresso printer connection.

## Share selected text

1. Select text in the source app and choose **Share → DotPresso Connect**. Expand
   Android's app list if Connect is not among the first suggested targets.
2. Choose **Prepare as a message**. Where Android offers text-processing actions,
   Connect is also available directly from the selection toolbar.
3. Review the text and the source label. Existing drafts offer **Append**,
   **Replace** or **Cancel**. Appending creates a mixed draft without attributing
   all its text to one source. Tap the source label to remove it if needed.
4. Choose **Send**, or **Queue** while disconnected. Nothing is sent merely by
   opening the share target, importing or pasting.

The app's supplied text MIME types are supported, including plain text, HTML and
Markdown. A source must actually supply text; sharing a PDF, image, attachment or
an inaccessible content URI is not a text-selection export.

## Copy and paste

Copy text in the source app, then use **Paste** in Connect or the editor's normal
paste action. Connect prefers supplied HTML, otherwise Android formatting spans,
otherwise plain text. **Paste as plain text** deliberately uses the plain version.
The keyboard's own clipboard tool may supply only plain text; Connect's Paste
button reads the available clipboard formats when you tap it.

The clipboard is read only after your paste action while Connect is in front.
It is not monitored in the background. Clipboard attribution says **Clipboard**;
Android does not provide a reliable source-app identity through this text interface.

## Available formatting

The independent Android implementation follows the Windows converter's text
behavior: headings, paragraphs, explicit breaks, bold, italic, underline, lists,
quotes, preformatted code and simple tables. Common inline CSS and Word-style
list paragraphs are recognized. Supported link addresses remain in Markdown so
the Windows host can apply its link-footnote/QR settings. A supplied page URL is
retained at the end when needed.

Images, scripts, stylesheets and hidden HTML content are omitted. No image, URL,
stylesheet or local file is fetched during conversion. Shared text also passes
the existing text-only resource/page/control guard. This is a text-print workflow,
not an exact web-page layout export. Missing formatting cannot be reconstructed
if the source app supplies only plain text.

## Headers and long selections

Available app/title/share-time metadata uses the existing first-line contract:

```text
**Browser · Page title · 08.12.2026 10:15**
Selected Markdown text
```

Source labels are escaped display metadata, not signatures. Title/app discovery
depends on the sharing app; otherwise the label is **Shared text · Selection**.
No credentials or saved routing settings are changed by an ordinary text share.

Input is limited to 1 Mi UTF-16 code units. Long drafts are divided in order near
line/word boundaries, with at most 11,000 UTF-8 bytes and 300 line breaks of original
body per piece. Parts are numbered and retain the same source header. Code fences
close/reopen at part boundaries; other formatting that spans a boundary may vary.
Each print message is then encrypted and fragmented by the unchanged DP1 transport.

The complete set must fit in the encrypted outbox (500 entries / 4 MiB). Batch
acceptance is atomic: on a capacity/storage failure the whole draft remains,
without silently accepting just its first parts. After acceptance, each entry has
the existing independent retry/uncertain-delivery behavior. Check Windows before
retrying uncertain entries. See [delivery limits](delivery.md).

## App icon

The launcher and Android share chooser use the owner-supplied DotPresso Connect
coffee/dot PNG. The original artwork is included unchanged; Android XML places it
inside adaptive icon masks while preserving its proportions. The status-bar icon
uses the existing monochrome printer glyph.

Android references: [clipboard formats](https://developer.android.com/develop/ui/views/touch-and-input/copy-paste),
[sharing text/HTML](https://developer.android.com/reference/android/content/Intent#ACTION_SEND).
