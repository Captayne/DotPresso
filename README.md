<div align="center">

# DotPresso

🇬🇧 **English** · [🇩🇪 Deutsch](README.de.md)

<img src="bilder/DotPresso_Banner.png" alt="DotPresso" width="420">

## Write. Design. Print. Exchange messages.

**A Markdown editor that makes dot matrix printers fast again – and even turns them into teleprinters.** With a precise preview, direct ESC/P text printing and DotPresso Online.

**Version 2.2** · Windows 10/11



## Downloads

- **Windows 10/11:** [Download DotPresso](https://github.com/Captayne/DotPresso/releases/latest) (current version). Under “Assets”, choose the file `DotPresso-…-Setup.exe`. **Light is free** · Pro with extended features
- **Android 8 and later:** [Download DotPresso Connect 0.7.2 Preview](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.2). Under “Assets”, choose the APK.

DotPresso for Windows receives and prints. DotPresso Connect forwards selected messenger notifications from your Android phone to DotPresso – and sends selected text straight to the printer via *Share* (Share&Print).

</div>

## An old dot matrix printer. A new idea. And suddenly: DotPresso.

What started as the idea of a fast printer driver for dot matrix printers under Windows has grown into a comprehensive new tool for Windows, dedicated above all to the **things a dot matrix printer is still genuinely good for**. Simple and fast.

Print, fill in forms and even use it for graphics. Also ideal for logging on real paper with continuous forms. Just like in the good old days, but part of today's working world.

At its heart is what these machines are really good at: **genuine text mode, built-in printer fonts, ESC/P control codes – and speed.**

DotPresso has since become a surprisingly versatile writing and typesetting program: it formats Markdown, previews layouts precisely, fills in forms, prints labels and mail merges, creates PDFs – and since version 2.0 it exchanges messages over the internet. With **On Air**, an old dot matrix printer even becomes a modern teleprinter. A message arrives? Off it rattles!

**<u>DotPresso Connect</u>** runs on Android and automatically delivers selected Android notification channels to the printer: a neat way to get WhatsApp messages straight onto paper. This feature addresses accessibility and the preferences of older people.

**So DotPresso is not a nostalgia emulator. It brings back abilities that seemed long forgotten – and turns them into something new.**

No dot matrix printer yet? Maybe not even a Windows PC? Read on anyway. Chances are you'll know what to search for on eBay next. ;-)

![DotPresso with editor and preview](bilder/DotPresso1.png)

[![DotPresso 2.0 – watch the video on YouTube](bilder/video_preview_2_en.jpg)](https://www.youtube.com/watch?v=2yM430o-wwg)

---

## What's inside?

More than you might expect from a program for dot matrix printers:

| Area                                       | What DotPresso does for you                                                                                                                                                                                                              |
| ------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Print really fast**                      | Direct ESC/P text mode, Draft and Letter Quality (LQ), 10–20 cpi, USB without a Windows printer driver and precise paper calibration                                                                                                     |
| **Laser and inkjet, too**                  | Print through Windows on any printer – exactly as in the preview, optionally with Windows fonts; images in colour                                                                                                      |
| **Write and design**                       | Markdown editor with DotPresso's own formatting, live preview, lists, tables, columns, frames and printer fonts, with PDF export. Also included: recreated *dot matrix TrueType fonts* that bring the nostalgic dot matrix look to your laser printer. |
| **Chat and teleprint, WhatsApp included**  | AES-encrypted IRC chat, easy invitations and **On Air**: messages land straight on paper – or, if you like, a typewriter without any IRC at all. With **DotPresso Connect**, WhatsApp messages, for example, are printed automatically.    |
| **Forms and labels**                       | Scan pre-printed forms, fill in fields with pinpoint accuracy, use label sheets and address data                                                                                                                                        |
| **Mail merge and PDF**                     | Fill placeholders with table or CSV data; save documents and filled-in forms as PDF                                                                                                                                                      |
| **The little everyday things**             | **Copy&Print**, **Compact**, sticky notes, continuous paper, task lists, dark mode and an English or German interface                                                                                                                                |

**Just try it:** DotPresso Light is free and prints up to four pages per job. **Pro** adds extended typesetting, printing and PDF features and unlimited document length. Exactly what's included is shown in the [comparison table](#light-and-pro--your-choice).

### Jump to a topic

[Editor and Markdown](#editor-markdown-and-layout) · [ESC/P printing](#escp-text-printing-and-paper) · [Online and On Air](#online-chat-and-teleprinter) · [Forms](#filling-in-forms) · [Labels and mail merge](#labels-and-mail-merge) · [PDF](#pdf-export) · [Light and Pro](#light-and-pro--your-choice) · [Installation](#your-first-printout-in-five-steps)

---

## Features in detail

### Editor, Markdown and layout

Writing should stay simple. With Markdown you put the formatting right into the text: `**bold**`, `*italic*`, headings, lists and tables. DotPresso goes one step further: its own Markdown dialect makes deliberate use of what classic printers can do. Everything can be typed directly or inserted conveniently from the interface.

And the result? You see it immediately. The **zoomable, collapsible preview** shows line and page breaks exactly as they will appear on paper. In Pro it can even display **your printer's original fonts** – recreated character by character from real printouts, matching the pitch and 6 or 8 lines per inch.

That lets you do a surprising amount:

- **Pitches from 10 to 20 cpi**, Draft and Letter Quality (LQ), and depending on the printer Courier, OCR-A, OCR-B or Orator.
- **Align text the way you want:** centred, right-aligned, justified, and two to six newspaper columns with an optional dividing line (Pro).
- **Multi-level lists** with `1.`, `a)`, `A)`, `i)`, `-` or `*`: DotPresso keeps counting by itself; `Tab` and `Shift+Tab` change the indentation.
- **Print images as dot graphics**, with adjustable brightness and dot density. In the preview, the PDF and Windows printing, optionally as originals in colour.
- **Special characters and emoji:** ★, ✓, € or ½, Greek letters, maths and emoji 😊 – whatever the printer doesn't know, DotPresso prints as dot graphics from the Windows fonts and Noto Emoji.
- **Task lists** with `[ ]` and `[x]`, open links with a double-click (a single click in the preview and the PDF), and print selected program code unchanged (`</>`).
- **Drawings and frames (Pro):** design lines, boxes and tables. With **Draw** you can even sketch a floor plan using the cursor keys.

**Yes, really: a floor plan!** The Markdown file [Grundriss.md](bilder/Grundriss.md) (in German) is included for you to try.

![Floor plan drawn with Draw](bilder/Grundriss.png)

The everyday handholds are taken care of too: `Ctrl+N` opens another window, and **Open ▾** and **Save ▾** take you to recently used files and folders. Interface, help and settings are available in English and German.

### ESC/P text printing and paper

This is the heart of DotPresso. Instead of sending whole pages to the printer as huge graphics, the program transmits **text together with ESC/P control codes**. The printer uses its own built-in fonts – and, especially with text, becomes properly quick again.

DotPresso talks to supported devices **directly via USB, without an installed Windows printer driver**. Pro additionally handles network print servers on port 9100 and saving or sending `.prn` print data.

And because dot matrix printers know more than just A4, DotPresso takes paper formats seriously: a **calibration sheet** helps you determine the margins your printer can actually print. Custom formats – say, a 90 × 90 mm sticky note – can be saved. Ideal for small notes, pre-printed forms, single sheets and continuous paper.

**This is what it looks like on real paper:** a bedtime story with dot graphics, different alignments, pitches, Draft and LQ – printed on my 24-pin OKI Microline 6300FB-SC. The matching [Markdown source](bilder/Okto_Achti_Mopsi.md) (in German) is included as well.

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Scanned DotPresso printout on an OKI Microline 6300FB-SC" width="600">

#### Why a dot matrix printer today?

A fair question – with a surprising number of answers. **Carbon copies on multi-part forms**? It can do that. **Continuous paper without page changes**? That too. **Stop in the middle of a page and later continue exactly there**? No problem on suitable devices. And a ribbon needs neither ink cartridges nor warm-up time.

Depending on the model, there are also envelopes, card stock, small notes and special pre-printed forms. Delivery notes, workshop orders, forms or running logs are still interesting jobs for them. And many of these printers are remarkably durable.

> **The dot matrix printer can do things many modern printers no longer can. DotPresso makes sure you can use them again.**

### Copy&Print – from any application

There's a recipe in the browser. An address in an e-mail. A few lines you'd rather have on paper. Create a document first and click through the usual print dialog? No need.

**Select the text, press `Ctrl+Alt+N`, done.** DotPresso takes the selection, shows it in the preview and can print it right away. It can even save it as a PDF. For short notes, it's delightfully uncomplicated.

From the browser, text arrives **with its formatting, images and links** – icons and tracking pixels stay out, and images keep the size the page shows them at.

### Compact – the text press (Pro)

Text from the web is often airy: lots of short paragraphs, blank lines, stacked line breaks. On paper that just takes up space. The button with the **vise** squeezes the text together – a bit further with every click: first surplus line breaks, then blank lines between paragraphs, after and before headings.

With a selection it goes even further: into one paragraph, then away with double width, then with bold and italic, and finally with all formatting. **Keep pressing and you end up with a single block of plain text.** Stages with nothing to do are skipped, the selection stays, and `Ctrl+Z` undoes each click separately. Code, link addresses and placeholders are left alone.

### Online, chat and teleprinter

#### Family messages – when digital mail lands on paper

Sound familiar? You send your parents or grandparents a message – and it's only discovered hours later. The phone is lying somewhere, it's on silent, or it simply isn't checked that often. **A note, on the other hand, waits patiently on the table.** You can read it, keep it, file it or pull it out again later.

This is exactly where **DotPresso Online turns a dot matrix printer into a modern family teleprinter**. Relatives can exchange greetings, reminders, recipes and little bits of news over a shared IRC channel, even with hundreds of kilometres between them.

With **On Air** switched on, the message appears in the chat **and is printed automatically**. Nobody has to hunt for a smartphone or open an app. Suddenly the printer starts rattling – and you know: **someone has written!**

Thanks to DotPresso's extended Markdown, **large, easy-to-read fonts** are possible too. And it works both ways: anyone who wants to can reply directly in the DotPresso chat. Anyone who'd rather phone reads the message and simply calls back.

**Sometimes the best place for a digital message is a piece of paper.**

#### How DotPresso Online works

Since version 2.0, DotPresso has an IRC client built in. Several DotPresso instances can connect to the same channel and exchange messages from anywhere. The contents are **encrypted with AES and a shared group password**. The IRC server still sees connection data such as user and channel names, but not the decrypted content.

**On Air** is each participant's own decision: should the printer join in or not? With **`Ctrl+Enter`** or **Send** you send your message; with On Air active, it is also printed locally and added to the document. When DotPresso is connected to the configured IRC channel, incoming messages from other participants are printed immediately as well. On continuous paper, a real message log grows bit by bit – instead of a pile of half-empty single sheets.

#### Continuous paper and upside-down printing

A message has arrived – now what? On supported printers, DotPresso feeds the continuous paper forward a little so you can read it. When the next message comes in, the printer pulls it back and continues **directly below the last text**. That's not only practical, it also saves paper.

And then there's **180° upside-down printing**. On some printers the paper comes out upside down from the reader's point of view. On my OKI I solved this by defining my own characters rotated by 180°, loading them into the printer's memory, reversing the print order and mirroring the horizontal alignment, paper calibration included. The clever part: **the printer still stays in fast text mode.**

What looks like a harmless checkbox in the settings cost me more than a hundred pages of test paper and quite a few headaches. Left was suddenly right, front was back … But now it works!

![DotPresso in online mode: chat with Anna, On Air and preview](bilder/DotPresso_Online_en.png)

**Getting started:** Under *Settings → Online → Set up channel …* a wizard helps you with the setup. *Create invitation …* puts a ready-made invitation text with an encrypted code on the clipboard. You pass on the matching PIN separately, for example over the phone. **`Ctrl+Enter`** sends your message.

#### Without IRC, too: typewriter mode

You just want to type something and see it on paper straight away? **On Air works without any IRC connection, too.** Type your text, press **`Ctrl+Enter`** – and the dot matrix printer writes along. Almost like an electronic typewriter, only with everything DotPresso can do.

#### For everyday use (since 2.1)

**Quiet hours:** nothing is printed at night – whatever arrives waits below the red line and goes onto paper in the morning; the On Air button turns yellow meanwhile. **Start with Windows:** DotPresso connects by itself when you log in and switches On Air on. **Invitation by QR code:** just scan it with your phone.

#### New: DotPresso Connect – WhatsApp & co. on paper

The Android app **[DotPresso Connect](DotPresso-Connect/)** forwards selected messenger notifications – for example from WhatsApp or Signal – encrypted into the DotPresso channel. The family writes in their messenger as usual, and at the other end the dot matrix printer starts rattling. Connect is **open source (Apache 2.0)** and available as a preview release: [connect-v0.7.2](../../releases/tag/connect-v0.7.2).

Technical events or status messages – home automation, sensors – can be printed as a running log the same way.

### Filling in forms

There's a form in front of you. The boxes are small, the lines tight, and everything has to sit neatly in the right place? **That's exactly what DotPresso is made for, too.**

1. **Load the form:** scan it directly – also with suitable networked multifunction devices – or drag an existing scan (PNG, JPEG, TIFF) into the preview. **FormPrinter files (`.fmpx`)** can be imported as well.
2. **Align paper and form:** choose the paper format and match the form's edge with the visible paper edges.
3. **Place the fields:** drag rectangles with the mouse and set properties such as box fields, pitch, alignment or double-width characters.
4. **Fill in and print:** print positions are addressed in fine steps of about **0.14 mm**, taking the paper calibration into account.

Of course, field contents can use DotPresso formatting and printer fonts too. The included sample form (*New ▾ → Example: filled-in sample form*) shows this on A5.

![DotPresso with the filled-in sample form](bilder/DotPresso_Formular_en.png)

And if you need the result digitally: **PDF export** works too – with or without the scanned form background.

| PDF: only the entered text                                                                                          | PDF: with form background                                                                                                              |
|:-------------------------------------------------------------------------------------------------------------------:|:--------------------------------------------------------------------------------------------------------------------------------------:|
| [<img src="bilder/Sample_form_text.png" alt="PDF without form background" width="420">](bilder/Sample_form_text.pdf) | [<img src="bilder/Sample_form_with_background.png" alt="PDF with form background" width="420">](bilder/Sample_form_with_background.pdf) |
| [Open PDF](bilder/Sample_form_text.pdf)                                                                             | [Open PDF](bilder/Sample_form_with_background.pdf)                                                                                     |

### Labels and mail merge

Label sheet already half used? No reason to throw away the rest! DotPresso supports **label sheets** (Avery Zweckform among others) and custom label grids. A double-click sets the label where printing continues.

With **mail merge**, placeholders such as `{{FirstName}}` are filled with data from tables or CSV files – from Excel, for example. That gives you address labels, cards or form letters without adjusting each text by hand.

In **Light** you can step through the series in the preview and print the first record. **Pro** prints the complete series.

### PDF export

Paper is lovely. But sometimes it simply has to be a file. That's why DotPresso can also **save the formatted print output as a PDF**. For forms, the scanned original can optionally be added as a background.

**Light** exports in Courier and up to four pages. **Pro** can embed the recreated printer fonts in the PDF file. The text stays copyable, links can be clicked, and images can go in as originals.

### Laser and inkjet printers

No dot matrix printer at hand? Right-click the preview → *Print on a Windows printer …* opens the normal print dialog. What comes out is exactly what the preview shows – pages, margins and lines as on the dot matrix printer. With **Pro**, each printer font can get a fixed-width Windows font such as Consolas or Courier New, with real bold and italic.

### Dark mode

Light or dark? Under *Settings → General → Dark mode* you can switch at any time: dark controls, black preview background, light text. **Your printouts and PDFs, of course, stay unchanged.**

![DotPresso in dark mode](bilder/DotPresso_Dark_en.png)

---

## Light and Pro – your choice

**DotPresso Light is free.** It already lets you try out a great deal and print short texts, notes and documents. If you want to design even more and work without a page limit, **DotPresso Pro** offers the extended features.

| Feature                                                     | Light (free)                | Pro                  |
| ----------------------------------------------------------- |:---------------------------:|:--------------------:|
| Editor, preview, basic formatting                           | ✓                           | ✓                    |
| Your own images and image brightness                        | ✓                           | ✓                    |
| Copy&Print (`Ctrl+Alt+N`)                                   | ✓                           | ✓                    |
| USB direct printing without a driver                        | ✓                           | ✓                    |
| Pages per print job                                         | Up to 4                     | Unlimited            |
| Scanning and filling in forms, labels                       | ✓                           | ✓                    |
| PDF export                                                  | Courier, up to 4 pages      | With printer fonts   |
| Online mode, On Air, invitations                            | ✓ during the trial phase    | ✓                    |
| Dark mode                                                   | ✓                           | ✓                    |
| Special characters and emoji, clickable links               | ✓                           | ✓                    |
| Printing on Windows printers (laser, inkjet)                | Up to 4 pages               | ✓                    |
| Mail merge                                                  | Preview, first record       | Complete             |
| Centred, right-aligned, justified                           | –                           | ✓                    |
| Pitch, Draft/LQ and typefaces per paragraph or word         | –                           | ✓                    |
| Columns (2–6)                                               | –                           | ✓                    |
| Frames, drawing tables, CSV → framed table                  | –                           | ✓                    |
| Compact (line breaks, blank lines, formatting)              | –                           | ✓                    |
| Images from the clipboard or by drag and drop               | –                           | ✓                    |
| Network printing via print server (port 9100)               | –                           | ✓                    |
| Saving and sending `.prn` print data                        | –                           | ✓                    |
| Original printer fonts in the preview                       | –                           | ✓                    |
| Windows fonts instead of printer fonts (laser, inkjet)      | –                           | ✓                    |

### Unlock Pro for €29

A **personal license key** unlocks Pro once and for all. After that you need neither a user account nor an internet connection for it.

1. In DotPresso, click **★ Unlock Pro…** and choose **★ Buy Pro (PayPal)…** – or [pay via PayPal](https://www.paypal.com/ncp/payment/KR823H4YTJ3QY) directly. With your phone, use the QR code in the same window.
2. Pay **€29**. Alternatively, send your order by e-mail to **a.keibel@systragon.de**.
3. Receive your personal license key by e-mail.
4. Enter the key in DotPresso – and off you go.

---

## Which printers fit?

DotPresso is aimed mainly at **24-pin printers with the Epson ESC/P command set**, for example:

- Epson LQ series
- OKI Microline/ML series in Epson emulation
- Star LC-24
- Panasonic KX-P2xxx
- NEC Pinwriter

**9-pin printers** such as the Epson FX or Star LC-10 can often print text too; image output, however, is limited. If your printer runs in IBM emulation, you may have to switch it to Epson on the control panel or with the DIP switches.

The connection is via **USB**, if needed with a suitable USB-to-parallel cable. With Pro, a **network print server** works too. For direct ESC/P printing you don't need a Windows printer driver.

**Got a different model?** Try it and share your experience in the [GitHub Issues](../../issues). That way, a list of genuinely tested printers grows bit by bit.

## Your first printout in five steps

1. Download the current [`DotPresso-…-Setup.exe`](../../releases/latest) and install it. You choose the language (English or German) during setup – and can switch it in the program at any time without restarting. Yes, every interface text changes with a single click!
2. Connect the printer and switch it on.
3. Start DotPresso and select the printer. Suitable devices appear, for example, as `⚡ USB00x direkt – Manufacturer Model`.
4. Print a **font sample** first – then you'll see all the built-in fonts your printer has to offer.
5. Open and print the included **test page**. If necessary, run the paper calibration afterwards.

**Important for getting started:** DotPresso currently runs on **Windows 10/11** and needs a suitable printer for printing. Because the application is not yet digitally signed, Windows SmartScreen may show a security warning on first launch. Only install software from sources you trust; the current downloads are on the [GitHub release page](../../releases/latest).

**No suitable printer?** DotPresso is still worth it – thanks to PDF export (right-click on the preview), especially for filling in forms. And since version 2.2, DotPresso also prints on laser and inkjet printers – exactly as in the preview.

## Questions, bugs, ideas? Bring them on!

A printer behaves differently than expected? A feature is missing? You have an idea what else could be done with dot matrix printers? **Tell us in the [GitHub Issues](../../issues).** Experiences with further printer models in particular help the project along.

---

© 2026 Dr.-Ing. Andreas Keibel. **DotPresso for Windows is not open-source software.** This repository serves publication and exchange. Exception: **DotPresso Connect** in the folder [`DotPresso-Connect`](DotPresso-Connect/) is licensed under the Apache License 2.0. Contact: info@systragon.de. The MatrixFont contains glyphs from Terminus Font and GNU Unifont, emoji come from Noto Emoji (all SIL Open Font License 1.1).
