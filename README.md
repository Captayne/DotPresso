<div align="center">

# DotPresso

🇬🇧 **English** · [🇩🇪 Deutsch](README.de.md)

<img src="bilder/DotPresso_Banner.png" alt="DotPresso" width="420">

## Write. Typeset. Print. Exchange messages.

**A Markdown editor with a precise preview, fast ESC/P text printing and its own online teleprinter mode.**

**Version 2.0** · Windows 10/11

[**⬇ Download DotPresso**](../../releases/latest) · **Light is free** · Pro with extended features

</div>

## From a rediscovered dot matrix printer to DotPresso

It started with a rediscovered dot matrix printer and a simple question: why should a device that printed text astonishingly fast under DOS or on the Atari ST suddenly have to put every single letter on paper as graphics under Windows? I wanted to get back to **true text mode** – to the built-in fonts and the speed these printers were built for.

What began as the idea of an ESC/P text-mode driver gradually became much more: today **DotPresso** is a writing and typesetting program with an extended Markdown dialect, layout preview, form and label printing, PDF output and an encrypted IRC chat. With **On Air** the dot matrix printer even becomes a teleprinter again: a message arrives, and it starts to rattle.

So DotPresso is neither just a driver nor a nostalgic emulator. It uses the special abilities of real dot matrix printers – and gives them new jobs.

![DotPresso with editor and preview](bilder/DotPresso1.png)

[![DotPresso in action – watch the video on YouTube](bilder/video_vorschau.jpg)](https://www.youtube.com/watch?v=TxHfdSMYmso)

---

## DotPresso at a glance

| Area                          | What DotPresso offers                                                                                                                   |
| ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| **Writing & typesetting**     | Markdown editor, additional DotPresso formatting, live preview, lists, tables, columns, frames and printer fonts                         |
| **Fast dot matrix printing**  | Direct ESC/P output in text mode, Draft and Letter Quality (LQ), 10–20 cpi, USB without a printer driver and individual paper calibration |
| **Online & teleprinter**      | AES-encrypted IRC chat, invitations and **On Air**: incoming messages go straight onto paper; also usable as a local typewriter          |
| **Forms & labels**            | Scan forms, place fields precisely, fill in label sheets and take over address data                                                     |
| **Mail merge & PDF**          | Fill placeholders with table/CSV data; save documents and filled-in forms as PDF                                                         |
| **For everyday use**          | **Copy&Print** from other applications, small notes, continuous paper, task lists, dark mode, English and German interface              |

**Light** is free and prints up to four pages per job. **Pro** offers, among other things, extended typesetting, additional printing and PDF options and unlimited document length. The differences are listed in the [comparison table](#light-and-pro).

### Jump to a topic

[Editor & Markdown](#editor-markdown-and-layout) · [ESC/P printing](#escp-text-printing-and-paper) · [Online & On Air](#online-chat-and-teleprinter) · [Forms](#filling-in-forms) · [Labels & mail merge](#labels-and-mail-merge) · [PDF](#pdf-export) · [Light / Pro](#light-and-pro) · [Installation](#installation-and-first-printout)

---

## Features in detail

### Editor, Markdown and layout

Markdown is plain text with the formatting typed along with it: `**bold**`, `*italic*`, headings, bullet lists or tables. DotPresso extends this approach with its own formatting, tailored to what classic printers can do. The commands can be typed in or inserted via the interface.

The **zoomable preview, which you can fold away,** shows line and page breaks exactly as they will appear on paper. With Pro it can even show the **printer's original fonts** – reproduced character by character from real printouts, matching the pitch and line spacing (6 or 8 lines per inch).

Typesetting includes in particular:

- **Pitches from 10 to 20 cpi**, Draft and Letter Quality (LQ), and depending on the printer different typefaces such as Courier, OCR-A, OCR-B or Orator.
- **Alignment and columns:** centred, right-aligned, justified, and two to six newspaper columns with an optional rule (Pro).
- **Lists with levels:** for example `1.`, `a)`, `A)`, `i)`, `-` or `*`. DotPresso keeps counting by itself; `Tab` and `Shift+Tab` change the indentation.
- **Images:** printed as dot graphics, with adjustable brightness and dot density.
- **MatrixFont:** special characters such as ★, ✓, € or ½ even when the printer doesn't have them in its own character set.
- **Task lists** with `[ ]` and `[x]`, links opened with a double-click, and printing selected program code unchanged (`</>`).
- **Drawing and frames (Pro):** lines and frames in the text; with **Draw** you can even draw a floor plan using the cursor keys.

**Example: frames and lines with Draw.** The source [Grundriss.md](bilder/Grundriss.md) is included.

![Floor plan drawn with Draw](bilder/Grundriss.png)

More small everyday helpers: `Ctrl+N` opens an additional window; **Open ▾** and **Save ▾** give quick access to recently used files and folders. Interface, help and settings are available in English and German.

### ESC/P text printing and paper

DotPresso's original starting point is still there: instead of sending each page as one big print image, DotPresso sends **text and ESC/P control codes directly to the dot matrix printer**. The printer uses its own built-in fonts. Especially for text, this is often much faster than graphics printing through an ordinary Windows driver.

DotPresso can address supported devices **directly via USB, without an installed printer driver**. Pro additionally supports network print servers on port 9100 and saving or sending `.prn` print data.

Paper size is taken seriously too: a **calibration sheet** helps to determine the margins that can actually be printed, per printer and paper size. Your own sizes – for example a 90 × 90 mm note – can be saved. This is particularly useful for small forms, single sheets and continuous paper.

**What a real printout looks like:** a bedtime story with dot graphics, different alignments, pitches, Draft and LQ – printed on an OKI Microline 6300FB-SC (24 pins). The [Markdown source](bilder/Okto_Achti_Mopsi.md) (in German) is included.

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Scanned DotPresso printout on an OKI Microline 6300FB-SC" width="600">

#### Why dot matrix printers at all, these days?

Because they have a few abilities that are still useful today: producing **carbon copies on multi-part forms**, printing **continuous paper** without a break, **stopping halfway down a page** and carrying on later at exactly the same spot. Ribbon printing needs neither ink cartridges nor warm-up time. Depending on the model they also handle envelopes, card, small notes or special pre-printed stationery.

That makes dot matrix printers interesting for delivery notes, workshop orders and forms, among other things – and, with DotPresso's online mode, for continuous message logs. Many of these machines are also astonishingly long-lived.

> ***So the dot matrix printer isn't outdated – it still has its reasons to exist, and DotPresso addresses <u>all of them in a single program</u>.***

### Copy&Print – from any application

An interesting paragraph in the browser, part of an e-mail, a recipe or directions? Select the text and press **`Ctrl+Alt+N`**. DotPresso takes over the selection, shows it in the preview and can print it right away.

For short printouts this is often faster than the usual way through the print dialog, page layout and a graphics printer driver.

### Online, chat and teleprinter

**New in version 2.0:** DotPresso can connect to an **IRC channel**. Several DotPresso instances exchange messages there; the chat is built right into the application. Message contents are transmitted **AES-encrypted** with a shared group password. The IRC infrastructure still sees connection data such as channel and user names.

A participant can switch on **On Air**. Then incoming messages are not only shown in the chat but **printed right away on their connected dot matrix printer**. Every participant decides for themselves whether their printer runs along. On continuous paper this creates an ongoing message log – just like a teleprinter.

If you like, the paper can advance for reading after printing and return to the previous print position with the next message. **Upside-down printing** is also available for suitable printer setups, so the paper comes out in the desired reading direction.

![DotPresso in online mode: chat with Anna, On Air and preview](bilder/DotPresso_Online_en.png)

**Getting started:** under *Settings → Online → Set up channel …* an assistant helps with the setup. *Create invitation …* produces a ready-made invitation text with an encrypted code on the clipboard; the matching PIN is passed on separately, for example by phone. **`Ctrl+Enter`** sends a message.

#### Without IRC too: typewriter mode

**On Air** also works without an online connection. Type text, press **`Ctrl+Enter`** – and the printer types it. That way DotPresso can be used like an electronic typewriter.

#### Why a teleprinter today?

Version 2.0 adds the online mode, in which DotPresso connects to an IRC channel and prints incoming messages automatically. Families can, for example, send their older members messages as if over a telex printer or teleprinter, without them having to pick up a smartphone – simply by posting in their registered channel. After each message DotPresso feeds the paper forward by an adjustable length, so the message can be read comfortably outside the printer. With the next message DotPresso winds back and adds it right after the previous one to save paper. That gives continuous paper a purpose again. Thanks to the text formatting you can also use large print in case the other side has **poor eyesight**. Where the mobile phone has long since given up, DotPresso still gets you further in non-real-time communication. The (grand)parents, for example, come to the printer, see what's new and may reply – explicitly with DotPresso as well, because the input prompt is active all the time and anyone can switch on teleprinter mode. The mode can also be used to log events, for example when a **sensor** writes anomalies into the channel. Hooking it up to home automation systems is an obvious next step, to log events on paper that can be read even without power.

### Filling in forms

Bank transfers, delivery notes, applications or other pre-printed forms can be filled in on screen with DotPresso:

1. **Read in the form:** scan it directly – network multifunction devices work too – or drag an existing scan (PNG, JPEG, TIFF) into the preview. **FormPrinter files (`.fmpx`)** can be imported as well.
2. **Align paper and form:** choose the paper size and fit the form edge to the visible paper edges.
3. **Place the fields:** drag rectangles with the mouse; set properties such as box fields, pitch, alignment or double width.
4. **Fill in and print:** print positions are addressed in fine steps of about **0.14 mm**. The paper calibration determined beforehand is taken into account.

The text in the fields can again contain DotPresso formatting and printer fonts. The included sample form (*New ▾ → Example: filled-in sample form*) shows the possibilities on A5.

![DotPresso with the filled-in sample form](bilder/DotPresso_Formular_en.png)

A form can also be saved as **PDF** – with just the filled-in text or with the scanned form as background.

| PDF: only the entered text | PDF: with the form as background |
|:---:|:---:|
| [<img src="bilder/Sample_form_text.png" alt="PDF without form background" width="420">](bilder/Sample_form_text.pdf) | [<img src="bilder/Sample_form_with_background.png" alt="PDF with form background" width="420">](bilder/Sample_form_with_background.pdf) |
| [Open PDF](bilder/Sample_form_text.pdf) | [Open PDF](bilder/Sample_form_with_background.pdf) |

### Labels and mail merge

DotPresso supports **label sheets** (Avery Zweckform among others) and label grids you define yourself. For partly used sheets, the starting label can be chosen with a double-click.

With **mail merge**, placeholders such as `{{FirstName}}` are filled with data from a table or a CSV file – from Excel, for example. That way you get address labels, cards or form letters without editing every text individually.

In Light you can try out mail merge in the preview; the first record is printed. Pro prints the complete series.

### PDF export

DotPresso can also **save the formatted print output as PDF**. For forms, the scanned pre-print can optionally be added as background.

In **Light** the PDF export uses Courier and up to four pages. **Pro** can carry the reproduced printer fonts over into the PDF. The text stays copyable.

### Dark mode

Under *Settings → General → Dark mode* the interface can be switched at any time: dark controls, black preview background and white text. **Printing and PDF output are not affected.**

![DotPresso in dark mode](bilder/DotPresso_Dark_en.png)

---

## Light and Pro

**DotPresso Light** is free. For short texts, notes and first experiments with a dot matrix printer it already offers a lot. **DotPresso Pro** unlocks the extended typesetting, printing and export features.

| Feature                                                     | Light (free)                | Pro                  |
| ----------------------------------------------------------- |:---------------------------:|:--------------------:|
| Editor, preview, basic formatting                           | ✓                           | ✓                    |
| Your own images and image brightness                        | ✓                           | ✓                    |
| Copy&Print (`Ctrl+Alt+N`)                                   | ✓                           | ✓                    |
| USB direct printing without a driver                        | ✓                           | ✓                    |
| Pages per print job                                         | Up to 4                     | Unlimited            |
| Scanning/filling in forms and labels                        | ✓                           | ✓                    |
| PDF export                                                  | Courier, up to 4 pages      | With printer fonts   |
| Online mode, On Air, invitations                            | ✓ while in testing          | ✓                    |
| Dark mode                                                   | ✓                           | ✓                    |
| Mail merge                                                  | Preview, first record       | Complete             |
| Centred, right-aligned, justified                           | –                           | ✓                    |
| Pitch, Draft/LQ and typefaces per paragraph or word         | –                           | ✓                    |
| Columns (2–6)                                               | –                           | ✓                    |
| Frames, drawing tables, CSV → framed table                  | –                           | ✓                    |
| Tidy up text (blank lines, paragraphs)                      | –                           | ✓                    |
| Images from the clipboard / by drag & drop                  | –                           | ✓                    |
| Network printing via print server (port 9100)               | –                           | ✓                    |
| Saving and sending `.prn` print data                        | –                           | ✓                    |
| Original printer fonts in the preview                       | –                           | ✓                    |

### Unlock Pro for €29

Pro is unlocked with a **personal license key**: enter it once, then use it without an account and without an internet connection.

1. Send your order by e-mail to **a.keibel@systragon.de**.
2. Pay **€29** via PayPal to **a.keibel@systragon.de**.
3. Your personal license key is sent to you by e-mail.
4. Enter the key in DotPresso – Pro is unlocked.

---

## Suitable printers

DotPresso is aimed mainly at **24-pin printers with the Epson ESC/P command set**, for example:

- Epson LQ series
- OKI Microline/ML series in Epson emulation
- Star LC-24
- Panasonic KX-P2xxx
- NEC Pinwriter

With **9-pin printers** (such as Epson FX or Star LC-10) text often works as well, but image output is limited. If a printer is set to IBM emulation, it may have to be switched to Epson on the control panel or with the DIP switches.

The connection is via **USB** (also with a suitable USB-to-parallel cable); with Pro a **network print server** is possible too. No Windows printer driver is needed for direct ESC/P printing.

**Does your printer work – or not quite?** Share your experience in the [GitHub Issues](../../issues). That way a list of actually tested devices can grow.

## Installation and first printout

1. Download the current [`DotPresso-…-Setup.exe`](../../releases/latest) and install it. The setup asks for the language (English or German).
2. Connect the printer and switch it on.
3. Start DotPresso and select the printer. Suitable devices appear, for example, as `⚡ USB00x direkt – Manufacturer Model`.
4. First print a **font sample**: it shows which built-in fonts the printer supports.
5. Open the included **test page** and print it. If needed, do the paper calibration afterwards.

**Note on Windows SmartScreen:** because DotPresso is not digitally signed at the moment, Windows may show a protection message on the first start. Only install software from sources you trust; the current downloads are on the [GitHub release page](../../releases/latest).

## Questions, bugs and ideas

Bug reports, feature requests and printer compatibility reports are welcome in the [GitHub Issues](../../issues).

---

© 2026 Dr.-Ing. Andreas Keibel. **DotPresso is not open-source software.** This repository is for publication and exchange. The MatrixFont contains glyphs from Terminus Font and GNU Unifont (SIL Open Font License 1.1).
