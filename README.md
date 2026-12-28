<div align="center">

# DotPresso

🇬🇧 **English** · [🇩🇪 Deutsch](README.de.md)

<img src="bilder/DotPresso_Banner.png" alt="DotPresso" width="420">

## Write. Design. Print. Exchange messages.

**A Markdown editor with preview and PDF export, communication program, teleprinter, dot matrix printer booster.** With a precise preview, direct ESC/P text printing and DotPresso Online.

**Version 2.16** · Windows 10/11 · Android · **new: small programs in the text, drawings in millimetres, charts side by side and points you set with the mouse**



## Downloads

- **Windows 10/11:** [Download DotPresso](https://github.com/Captayne/DotPresso/releases/latest) (current version). Under “Assets”, choose the file `DotPresso-…-Setup.exe`. **Light is free** · Pro with extended features
- **Android 7 and later:** [Download DotPresso for Android 1.0](https://github.com/Captayne/DotPresso/releases/tag/android-v1.0.0) – Markdown editor and reader with the same preview (interface in German for now). Under “Assets”, choose the APK. **Free** · one Pro key for PC and Android
- **Android 8 and later:** [Download **DotPresso Connect** 0.7.4 Preview](https://github.com/Captayne/DotPresso/releases/tag/connect-v0.7.4). Under “Assets”, choose the APK.

**DotPresso** for Windows receives and prints. **DotPresso for Android** writes, reads and shows the printout right on your phone. **DotPresso Connect** forwards selected messenger notifications from your Android phone to DotPresso – and sends selected text straight to the printer via *Share* (Share&Print).

</div>

## It started with a dot matrix printer.

At first there was one clear goal: a really fast printer driver for dot matrix printers under Windows. Mission accomplished. DotPresso prints in genuine text mode with the printer's built-in fonts, as swiftly as in the old days.

But it didn't stop there. **DotPresso has since developed entirely new strengths that don't need a dot matrix printer at all** – and that we haven't seen in this form in any other program:

- **Personal cards for all your friends:** one picture, one text, your list of friends. Everyone gets their own card with their name on it, as a PDF and as an image for the messenger. [Here's how ↓](#personal-cards-for-everyone-who-matters-to-you)
- **Real dot matrix fonts:** scanned from paper, with all their little irregularities. Looks as if you had typed it yourself, in PDFs and on a laser printer, too (Pro).
- **Documents that calculate:** write a formula into your text, put `=` after it, and there is the result. With units, tables and charts. [More ↓](#calculations-formulas-and-charts)
- **Fill in forms:** scan the form, draw the fields, place your text with pinpoint accuracy. [More ↓](#filling-in-forms-placing-text-on-templates)
- **Write without distraction:** Markdown editor with preview, hyphenation and PDF export. [More ↓](#editor-markdown-and-layout)

**And if there is a dot matrix printer in your basement after all:** bring it up. It can do more than you think. For example, put WhatsApp messages from your phone on paper automatically, ideal for anyone who prefers reading on paper.

## Personal cards for everyone who matters to you

A greeting sent to everyone is quickly sent and quickly forgotten. A card that says **“Dear Uncle Paul”** isn't.

Pick a picture, write your text and make a list of your friends once: name, salutation, closing. DotPresso turns it into a separate card for each of them, as a PDF and as a JPG:

`Card-01-Grandma.jpg` · `Card-02-Uncle Paul.jpg` · `Card-03-Team.jpg`

You still have to send them yourself. But then, that's the personal part.

![Three Christmas cards from one series, each with its own greeting and signature](bilder/Card_series_en.jpg)

**And the lettering? It's the real thing.** DotPresso comes with fonts made from scanned printouts of a real dot matrix printer, with all their little irregularities. Your card doesn't look like it came from a computer, but as if you had typed it yourself. Courier in **Light** on the left, the printer font in **Pro** on the right:

![The same card in two fonts: Courier (Light) on the left, the recreated dot matrix printer font (Pro) on the right](bilder/Font_comparison_en.jpg)

**The next occasion is even quicker:** you already have the list. Drag in a new picture, change two sentences, and the invitation to your birthday, wedding or club party is ready.

![The same card for Christmas and Easter: new picture, new text, same fields](bilder/Christmas_Easter_en.jpg)

**Try it right away:** *New ▾ → Christmas card* opens the raccoon card. *Save ▾ → Save as new form …* turns it into your own. Five cards per series are free, with **Pro** it's as many as you like.

Your list of friends stays on your own computer.

## An old dot matrix printer. A new idea. And suddenly: DotPresso.

Print, fill in forms and even use it for graphics. Also ideal for logging on real paper with continuous forms. Just like in the good old days, but part of today's working world.

At its heart:
1. A powerful Markdown editor with special extensions to get the best out of dot matrix printers: **genuine text mode, built-in printer fonts, ESC/P control codes – and speed**; in the Pro version also justified text and much more.
2. A precise layout preview, filling in forms, printing labels and mail merges, creating PDFs.
3. Exchanging messages over the internet with other DotPresso instances or DotPresso Connect. With **On Air**, an old dot matrix printer even becomes a modern teleprinter. A message arrives? Off it rattles!

**<u>DotPresso Connect</u>** runs on Android and automatically delivers selected Android notification channels to the printer: a neat way to get WhatsApp messages and others straight onto paper. This feature addresses accessibility and the preferences of older people who would rather read things on paper.

**DotPresso is not a nostalgia emulator. It brings back abilities that seemed long forgotten – and turns them into something new by connecting them with a modern working environment for everyday needs.**

No dot matrix printer yet? Maybe not even a Windows PC? Read on anyway. Chances are you'll know what to search for on eBay next. ;-)

![DotPresso with editor and preview](bilder/DotPresso1.png)

[![DotPresso 2.0 – watch the video on YouTube](bilder/video_preview_2_en.jpg)](https://www.youtube.com/watch?v=2yM430o-wwg)

---

## What's inside?

More than you might expect from a program for dot matrix printers:

| Area                                       | What DotPresso does for you                                                                                                                                                                                                              |
| ------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Calculate in your text** | `[$ E = 3 kW * 2 h in kWh = $]` prints E = 3 kW · 2 h = 6 kWh. Plus textbook-style formulas, tables that calculate, and charts, in **Light** too. [Here's how ↓](#calculations-formulas-and-charts) |
| **Program in your text (Pro)** | A small Lua program in the document evaluates CSV files, writes tables, draws and hands the results back to the text. [Here's how ↓](#programs-in-the-text-pro) |
| **Add QR codes** | One line is all it takes: `![QR\|25mm](text or address)`. In documents, form fields, on labels and in mail merges, in **Light** too. [Here's how ↓](#qr-codes) |
| **Send personal cards** | One picture, one text, your list of friends: everyone gets their own card or invitation, as a PDF and as a JPG for the messenger |
| **Print really fast**                      | Direct ESC/P text mode, Draft and Letter Quality (LQ), 10–20 cpi, USB without a Windows printer driver and precise paper calibration                                                                                                     |
| **Laser and inkjet, too**                  | Print through Windows on any printer – exactly as in the preview, optionally with Windows fonts; images in colour                                                                                                      |
| **Write and design**                       | Markdown editor with DotPresso's own formatting, live preview, hyphenation, lists, tables, columns, frames and printer fonts, with **PDF export**. Also included: recreated *dot matrix TrueType fonts* that bring the nostalgic dot matrix look to your laser printer. |
| **Chat and teleprint, WhatsApp included**  | **AES-encrypted IRC chat**, easy invitations and **On Air**: messages land straight on paper – or, if you like, a typewriter without any IRC at all. With **DotPresso Connect**, WhatsApp messages, for example, are printed automatically.    |
| **Read and print web pages**               | Enter an address, read the page as clean text, follow links in the next window – a small, fast text browser that can print, too |
| **Forms and labels**                       | Scan pre-printed forms, fill in fields with pinpoint accuracy, use label sheets and address data                                                                                                                                        |
| **Mail merge and PDF**                     | Fill placeholders with table or CSV data: form letters, invoices, address labels – one file per recipient if you like; save documents and filled-in forms as PDF                                                                                                                                                      |
| **The little everyday things**             | **Copy&Print**, **Compact**, sticky notes, continuous paper, task lists, dark mode and an English or German interface at a click.                                                                                                                               |

**Just try it:** DotPresso Light is free and prints up to four pages per job. **Pro** adds extended typesetting, printing and PDF features and unlimited document length. Exactly what's included is shown in the [comparison table](#light-and-pro--your-choice).

### Jump to a topic

[Personal cards](#personal-cards-for-everyone-who-matters-to-you) · [Editor and Markdown](#editor-markdown-and-layout) · [Calculations and charts](#calculations-formulas-and-charts) · [Programs in the text](#programs-in-the-text-pro) · [ESC/P printing](#escp-text-printing-and-paper) · [Reading web pages](#reading-web-pages--the-little-text-browser) · [Online and On Air](#online-chat-and-teleprinter-windows-version) · [Forms](#filling-in-forms-placing-text-on-templates) · [QR codes](#qr-codes) · [Labels and mail merge](#labels-and-mail-merge) · [PDF](#pdf-export) · [Light and Pro](#light-and-pro--your-choice) · [Installation](#your-first-printout-in-five-steps)

---

## Features in detail

### Editor, Markdown and layout

Writing should stay simple. With Markdown you put the formatting right into the text: `**bold**`, `*italic*`, headings, lists and tables. DotPresso goes one step further: its own Markdown dialect makes deliberate use of what classic printers can do. Everything can be typed directly or inserted conveniently from the interface.

And the result? You see it immediately. The **zoomable, collapsible preview** shows line and page breaks exactly as they will appear on paper. In Pro it can even display **your printer's original fonts** – recreated character by character from real printouts, matching the pitch and 6 or 8 lines per inch.

That lets you do a surprising amount:

- **Pitches from 10 to 20 cpi**, Draft and Letter Quality (LQ), and depending on the printer Courier, OCR-A, OCR-B or Orator.
- **Align text the way you want:** centred, right-aligned, justified, and two to six newspaper columns with an optional dividing line (Pro).
- **Multi-level lists** with `1.`, `a)`, `A)`, `i)`, `-` or `*`: DotPresso keeps counting by itself; `Tab` and `Shift+Tab` change the indentation.
- **Hyphenation for German and English:** DotPresso detects the language of each paragraph by itself, entirely offline. You can add your own hyphenations. Switch it on under *Settings → Document*.
- **Clean page breaks:** headings never stand alone at the bottom of a page, and long tables repeat their header on the next one.
- **Tidy tables:** *H ▾ → Align table* lines up all the vertical bars in the editor. Long column headings wrap, so narrow columns stay narrow.
- **Quick editing:** `Ctrl+Shift+Down arrow` duplicates the line, `Alt`+mouse selects a block, and whatever you type then goes into all lines at once.
- **Long texts under control:** collapse chapters and blocks you have named yourself with a click in the editor. They are still printed. On small screens the toolbars can be collapsed, too.
- **Table of contents at a click:** DotPresso collects the headings and adds dots and page numbers. You choose how many levels go in and whether your chapters are numbered: 1. / 1.1 / 1.1.1. Changed the text? Just choose it again, and page and chapter numbers are right again.
- **Page header on every page:** the file name on the left, for example, and the date and page number on the right. The whole line is underlined, so text and rule together take up just **a single printed line**. The header is saved with the document.
- **Print images as dot graphics**, with adjustable brightness and dot density. In the preview, the PDF and Windows printing, optionally as originals in colour. Small images can also sit in the middle of a sentence or in a table.
- **Special characters and emoji:** ★, ✓, € or ½, Greek letters, maths and emoji 😊 – whatever the printer doesn't know, DotPresso prints as dot graphics from the Windows fonts and Noto Emoji.
- **Task lists** with `[ ]` and `[x]`, open links with a double-click (a single click in the preview and the PDF), and print selected program code unchanged (`</>`).
- **Drawings and frames (Pro):** design lines, boxes and tables. With **Draw** you can even sketch a floor plan using the cursor keys.

![Columns (Pro): three columns with a rule, set by DotPresso](bilder/Columns_en.png)

**Simple right-angled line drawings with the cursor keys, e.g. a floor plan!** The Markdown file [Grundriss.md](bilder/Grundriss.md) (in German) is included for you to try.

![Floor plan drawn with Draw](bilder/Grundriss.png)

Everyday needs are taken care of too: **`Ctrl+N`** starts another instance of DotPresso, and **Open ▾** and **Save ▾** take you to recently used files and folders. Interface, help and settings are available in English and German.

**The complete help as PDF (version 2.16) – typeset with DotPresso itself:** [standard](hilfe/DotPresso_Help.pdf) · [with original fonts](hilfe/DotPresso_Help_Original_fonts.pdf) (as the dot matrix printer prints them) · [original fonts, draft and raster graphics](hilfe/DotPresso_Help_Draft_Raster.pdf)

### Calculations, formulas and charts

**Change a number at the top, and everything below is right again.** Put a formula between square brackets with dollar signs and an `=` at the end, and DotPresso works it out. No detour through a spreadsheet, no copying results by hand.

| You write | What gets printed |
|---|---|
| `[$ E = 3 kW * 2 h in kWh = $]` | E = 3 kW · 2 h = 6 kWh |
| `[$ = 100 € * 119% :2 $]` | 119.00 € |
| `[$ = 3/4 l * 1.5 in ml $]` | 1125 ml |

Tables calculate in the same way. Here is the cash box from the summer party: the text on the left, the finished printout on the right.

![The typed text with a table and formulas on the left, the printout with a calculated column, total and pie chart on the right](bilder/Calculating_en.png)

- **Units are part of the calculation and are checked:** `23 GW + 500 MW` gives 23.5 GW. `23 GW + 5 GWh` doesn't fit together, and DotPresso tells you so.
- **Your own functions:** with `P(t) = 44 GW * sin(180° * t / 24 h)`, the document knows the function P from here on, and `P(6 h) =` works it out.
- **Charts from a single line:** `plot` draws curves and surfaces, `bar`, `stack` and `pie` turn table columns into bars and pies. Several on one line stand side by side.
- **Charts you can click:** hold down Shift to set a point in the chart, right in the preview. Its values then stand in the text as variables, ready for further calculations.
- **Textbook-style formulas:** fraction bars, roots, sums, integrals and matrices, in LaTeX notation too. Formulas from an AI chat or Wikipedia are converted when you paste them.
- **Sharp on paper, too:** in Letter Quality, 24-pin printers print formulas and charts at 360 dpi.
- **The right total for everyone:** in a mail merge, DotPresso calculates with each recipient's own data, for example with `[$ b = {{Amount}} €; $]`.
- **No guesswork:** whatever can't be calculated is printed as typed. Click the status line to see the reason and the place.

![Formulas with fraction bar, root and integral and two curves on the left, a surface and stacked bars from a table on the right](bilder/Formulas_charts_en.png)

The quick way is `Ctrl+M`, which sets the brackets for you. Numbers are written with a decimal point, as in `2.5`, in tables and mail merge data as well. Everything else is on the **formula cheat sheet** in the help: typed on the left, printed on the right.

Calculations are available in the Windows version, in **Light** too. **Pro** also calculates with vectors and matrices: rotate points, solve systems of equations, find determinants.

### Programs in the text (Pro)

**When a formula isn't enough, a small program helps.** It stands between `::: lua` and `:::` right in the document, fetches values from the text and hands its results back. Only the outcome is printed:

```
[$ K = 20000 €; $]
::: lua
local rest, years = get("K", "€"), 0
while rest > 1000 do
  rest, years = rest * 0.6, years + 1
end
set("n", years)
:::
After [$ = n $] years less than 1000 € is left.
```

This becomes: *After 6 years less than 1000 € is left.* Change the amount at the top, and the sentence is right again.

![Calculated and drawn with Lua: temperature curve with a filled area, ring in 3D, flange with dimensions, trees and a 3D maze](bilder/Lua_en.png)

- **Evaluate:** read CSV files with thousands of rows and turn them into tables or charts.
- **Draw:** at a scale of 1:1 in millimetres, with dimensions or in 3D.
- **Your own functions in a sentence:** whatever a program defines as a `function` can be used anywhere below it, for example `[$ = light(95) $]`.
- **Move and play:** with `loop(50ms)`, a program keeps running at the press of a button. Snake and a 3D maze are included as examples.
- **Shielded:** programs cannot reach the internet and only read CSV files next to the document.

Six examples are included to learn from, from a first two-liner to drawings and games.

### ESC/P text printing and paper

This is the heart of DotPresso – and where it all began. Instead of sending whole (text) pages to the printer as huge graphics, the program transmits **text together with ESC/P control codes**. The printer uses its own built-in fonts – becomes properly quick again, especially with text, and even gives one or two of today's inkjets a run for their money.

DotPresso talks to supported devices **directly via USB, without an installed Windows printer driver**. Pro additionally handles network print servers on port 9100 and saving or sending `.prn` print data.

And because dot matrix printers know more than just A4, DotPresso takes paper formats seriously: a **calibration sheet** helps you determine the margins your printer can actually print. Many sizes are built in, from A3 down to small A7 slips, and custom formats – say, a 90 × 90 mm sticky note – can be saved. Ideal for small notes, pre-printed forms, single sheets and **continuous paper.**

**This is what it looks like on real paper:** a bedtime story with dot graphics, different alignments, pitches, Draft and LQ – printed on my 24-pin OKI Microline 6300FB-SC. The matching [Markdown source](bilder/Okto_Achti_Mopsi.md) (in German) is included as well.

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Scanned DotPresso printout on an OKI Microline 6300FB-SC" width="600">

#### Why a dot matrix printer today?

A fair question – with a surprising number of answers. **Carbon copies on multi-part forms**? It can do that. **Continuous paper without page changes**? That too. **Stop in the middle of a page and later continue exactly there**? No problem on suitable devices. And a ribbon doesn't dry out like ink cartridges and needs no warm-up time.

Depending on the model, there are also envelopes, card stock, small notes and special pre-printed forms. Delivery notes, workshop orders, forms or running logs are still interesting jobs for them. And many of these printers are remarkably durable.

> **The dot matrix printer can do things many modern printers no longer can. DotPresso makes sure you can use them again.** What impressed me about my machine: it is ready to print the moment it is switched on and simply works, without any fuss. Anyone who has spent half an hour with dried-up cartridges knows what I mean.

### Copy&Print – from any application

There's a recipe in the browser. An address in an e-mail. A few lines you'd rather have on paper. Create a document first and click through the usual print dialog? No need.

**Select the text, press <u>Ctrl+Alt+N</u>, done.** DotPresso takes the selection, shows it in the preview and can print it right away. It can even save it as a PDF. For short notes, it's delightfully uncomplicated.

From the browser, text arrives **with its formatting, images and links** – icons and tracking pixels stay out, and images keep the size the page shows them at.

### Compact – the text press (Pro)

Text from the web is often airy: lots of short paragraphs, multiple blank lines, stacked line breaks. On paper that takes up a lot of space. The button with the **vise** squeezes the text together – a bit further with every click: first surplus line breaks, then blank lines between paragraphs, after and before headings.

With a selection it goes even further: into one paragraph, then away with double width, then with bold and italic, and finally with all formatting. **Press often enough and you end up with a single block of plain, compacted text.** The selection stays, and `Ctrl+Z` undoes each click separately. Code, link addresses and placeholders are left alone. *A feature nobody else offers.*

### Online, chat and teleprinter (Windows version)

#### Family messages – when digital mail lands on paper

Some parents or grandparents print everything out and read it on paper. They don't trust the phone, and what's on it is fleeting. **What's on paper, you have.**
Or the phone is lying somewhere, on silent, and simply isn't checked that often.

This is exactly where **DotPresso Online turns a dot matrix printer into a modern family teleprinter**. Relatives can exchange greetings, reminders, recipes and little bits of news over a shared IRC channel, even with hundreds of kilometres between them.

With **On Air** switched on, the message appears in the chat **and is printed automatically**. Nobody has to hunt for a smartphone or open an app. Suddenly the printer starts rattling – and you know: **someone has written!**

Thanks to DotPresso's extended Markdown, **large, easy-to-read fonts** are possible too. And it works both ways: anyone who wants to can reply directly in the DotPresso chat. Anyone who'd rather phone reads the message and simply calls back.

**Sometimes the best place for a digital message is a piece of paper.**

#### How DotPresso Online works

Since version 2.0, DotPresso has an IRC client built in. Several DotPresso instances can connect to the same channel and exchange messages from anywhere. The contents are **encrypted with AES and a shared group password**. The IRC server still sees connection data such as user and channel names, but not the decrypted content.

**On Air** is each participant's own decision: should the printer join in or not? With **`Ctrl+Enter`** or **Send** you send your message; with On Air active, it is also printed locally and added to the document. When DotPresso is connected to the configured IRC channel, incoming messages from other participants are printed immediately as well. On continuous paper, a real message log grows bit by bit – instead of a pile of half-empty single sheets.
This is exactly where the dot matrix printer plays to its strength: printing text line by line like a typewriter, without wasting paper.

#### Continuous paper and upside-down printing

A message has arrived – now what? On supported printers, DotPresso can feed the continuous paper forward by an adjustable amount so you can read it. When the next message comes in, the printer pulls it back and continues **directly below the last text**. That's not only practical, it also saves paper.

And then there's **180° upside-down printing**. On some printers the paper comes out upside down from the reader's point of view. On my OKI I solved this by defining my own characters rotated by 180°, loading them into the printer's memory, reversing the print order and mirroring the horizontal alignment, paper calibration included. The clever part: **the printer still stays in fast text mode.**

What looks like a harmless checkbox in the settings cost me a stack of test paper and quite a few headaches. Left was suddenly right, front was back … But now it works, and it's a great feature nobody else offers.

![DotPresso in online mode: chat with Anna, On Air and preview](bilder/DotPresso_Online_en.png)

**Getting started:** Under *Settings → Online → Set up channel …* a wizard helps you with the setup. *Create invitation …* puts a ready-made invitation text with an encrypted code on the clipboard. You pass on the matching PIN separately, for example over the phone. **`Ctrl+Enter`** sends your message.

#### Without IRC, too: typewriter mode

You just want to type something and see it on paper straight away? **On Air works without any IRC connection, too.** Type your text, press **`Ctrl+Enter`** – and the dot matrix printer writes along. Almost like an electronic typewriter, only with everything DotPresso can do.

#### For everyday use (since 2.1)

**Quiet hours:** nothing is printed at night – whatever arrives waits below the red line and goes onto paper in the morning; the On Air button turns yellow meanwhile. **Start with Windows:** DotPresso connects by itself when you log in and switches On Air on. **Invitation by QR code:** just scan it with your phone.

#### New: DotPresso Connect – WhatsApp & co. on paper (Android)

The Android app **[DotPresso Connect](DotPresso-Connect/)** forwards selected messenger notifications – for example from WhatsApp or Signal – encrypted into the DotPresso channel. The family writes in their messenger as usual, and at the other end DotPresso prints them on the dot matrix printer in Online/On Air mode. DP-Connect is **open source (Apache 2.0)** and available as a preview release: [connect-v0.7.4](../../releases/tag/connect-v0.7.4).

Technical events or status messages – home automation, sensors – can be printed as a running log the same way. Other apps can call DP-Connect to send messages, AES-encrypted, into the configured channel.

### Filling in forms, placing text on templates

There's a form in front of you. The boxes are small, the lines tight, and everything has to sit neatly in the right place? **That's exactly what DotPresso is made for, too.**

1. **Load the form:** scan it directly – also with suitable networked multifunction devices – or drag an existing scan (PNG, JPEG, TIFF) into the preview. **FormPrinter files (`.fmpx`)** can be imported as well.
2. **Align paper and form:** choose the paper format and match the form's edge with the visible paper edges.
3. **Place the fields:** drag rectangles with the mouse and set properties such as box fields, pitch, alignment or double-width characters.
4. **Fill in and print:** print positions are addressed in fine steps of about **0.14 mm**, taking the paper calibration into account.

Of course, field contents can use DotPresso formatting and printer fonts too. The included sample form (*New ▾ → Example: filled-in sample form*) shows this on A5.

![DotPresso with the filled-in sample form](bilder/DotPresso_Formular_en.png)

And if you need the result digitally: **PDF export** works too – with or without the scanned form background, in full colour if you like.

**Fancy a different picture?** Just drag it into the open form: the fields stay, and DotPresso fits the picture to the form – or the other way round.

| PDF: only the entered text                                                                                          | PDF: with form background                                                                                                              |
|:-------------------------------------------------------------------------------------------------------------------:|:--------------------------------------------------------------------------------------------------------------------------------------:|
| [<img src="bilder/Sample_form_text.png" alt="PDF without form background" width="420">](bilder/Sample_form_text.pdf) | [<img src="bilder/Sample_form_with_background.png" alt="PDF with form background" width="420">](bilder/Sample_form_with_background.pdf) |
| [Open PDF](bilder/Sample_form_text.pdf)                                                                             | [Open PDF](bilder/Sample_form_with_background.pdf)                                                                                     |

### QR codes

In DotPresso, a QR code is one line of text, written just like an image:

```markdown
![QR|25mm](https://github.com/Captayne/DotPresso)
![QR|25mm](Greetings from the raccoon!)
![QR|50mm](WIFI:T:WPA;S:Garden party;P:Barbecue;;)
```

![A Christmas card with a QR code on the left, a notice with the Wi-Fi for the garden party on the right](bilder/QR_codes_en.jpg)

Anything can go in the brackets: a web address, a greeting, the Wi-Fi for your guests, a phone number (`tel:…`) or a place (`geo:47.5,9.7`). Both codes in the picture are real, try them!

- **The quick way:** click **QR** in the formatting bar and enter the text. A web address you have just copied is already filled in.
- **Everywhere:** in documents, in form fields (`> ![QR|25mm](…)`) and on labels. In a document, the code sits on its own line, in the middle of the text or in a table.
- **One for each person:** with `![QR|25mm]({{Link}})`, every recipient in a mail merge gets their own code.
- **Size:** e.g. `25mm`, `3cm` or `30%`. Without a size, DotPresso picks one that is easy to read. If there isn't enough room, it tells you how many millimetres are needed.
- **On any background:** the white margin phones need for reading is always included.
- **In a PDF**, tapping the code opens the address. **In a JPG**, many phones recognise it when you press and hold.

QR codes are available in the Windows version, in **Light** too.

### Labels and mail merge

Label sheet already half used? No reason to throw away the rest! DotPresso supports **label sheets** (Avery Zweckform among others) and custom label grids. A double-click sets the label where printing continues.

With **mail merge**, placeholders such as `{{FirstName}}` are filled with data from tables or CSV files – from Excel, for example. That gives you address labels, cards or form letters without adjusting each text by hand.

**Adjust numbers from Excel first:** if DotPresso is to calculate with the values, they need a decimal point and no thousands separators, as in `1234.56`. If your Excel writes numbers differently, go to *File → Options → Advanced* and clear “Use system separators”, enter the point as the decimal separator (and, for example, the comma as the thousands separator), format the column without thousands separators and then save as CSV.

**Christmas cards and invitations** for all your friends, each with their own name: see [Personal cards](#personal-cards-for-everyone-who-matters-to-you).

### PDF export

Paper is lovely. But sometimes it simply has to be a file. That's why DotPresso can also **save the formatted print output as a PDF**. For forms, the scanned original can optionally be added as a background. The finished PDF opens by itself after saving (can be switched off).

**Light** exports in Courier and up to four pages. **Pro** can embed the recreated printer fonts in the PDF file. The text stays copyable, links can be clicked, and images can go in as originals.

### Screen – the Markdown reader

Below the preview, **Page | Screen** switches the view: *Page* shows the sheets as printed, *Screen* is for reading – the text fills the whole width, without margins and page breaks, and rewraps as you zoom. Columns stay side by side as long as each is at least 30 characters wide – otherwise one fewer, finally stacked; wide tables are set a little smaller so words stay whole. That makes DotPresso a comfortable reader for **any Markdown file** – READMEs, notes, documentation. Printing always follows *Page*.

### Reading web pages – the little text browser

An article, a recipe, a how-to – surrounded by menus, ads and moving pictures. With *Open ▾ → Open address …*, DotPresso fetches the page as **clean text**: headings, lists, tables and links stay, most menus and page footers are dropped. Saved HTML files can be opened the same way or dragged into the window.

**And then simply read on:** `Shift`+double-click a link in the editor – or `Shift`+click it in the preview – and it opens in another DotPresso window, without any images. Together with the *Screen* view, that makes a small, fast text browser. It also works with links to your own `.md`, `.txt` and `.html` files. DotPresso remembers the pages you read last under *Websites*.

Whatever you like, you can edit right away, save as Markdown or PDF – or print. The internet on continuous paper, so to speak.

Some pages only load their text in the browser or require a login. DotPresso then offers to open them in the browser; from there, **Copy&Print** takes over.

### Laser and inkjet printers

No dot matrix printer at hand? Right-click the preview → *Print on a Windows printer …* opens the normal print dialog. What comes out is exactly what the preview shows – pages, margins and lines as on the dot matrix printer. With **Pro**, each printer font can get a fixed-width Windows font such as Consolas or Courier New, with real bold and italic.

### Dark mode

Light or dark? Under *Settings → General → Dark mode* you can switch at any time: dark controls, black preview background, light text. **Your printouts and PDFs, of course, stay unchanged.**

![DotPresso in dark mode](bilder/DotPresso_Dark_en.png)

---

## DotPresso for Android – a small ecosystem

Since December 2026, DotPresso is on your phone too: **the same core, the same preview**. Write Markdown, read in *Screen* with pinch zoom, see *Page* as printed, share as PDF in the paper size you choose. The app opens `.md` files straight from the file manager or e-mail. It needs no permissions at all – not even internet.

Together with the other two, that makes a small ecosystem:

| | What it does | Price |
|---|---|---|
| **DotPresso for Windows** | writes, designs and prints – on the dot matrix printer without a driver and on any other printer | Light free, Pro €29 |
| **DotPresso for Android** | writes, designs and reads Markdown with print preview; ☰ → *Print via DotPresso Connect* sends the text to the printer at home | free, Pro with the same key |
| **DotPresso Connect** | forwards WhatsApp, Signal & Co. encrypted to DotPresso; Share&Print prints selected text from **any** Android app | free, open source |

**One Pro key for PC and Android** – buy once, design everywhere.

### How it all fits together

![Data flow: phone, DotPresso Connect, IRC channel, DotPresso on the PC, dot matrix printer](bilder/DataFlow1.png)

1. Contacts or services send messages.
2. Your own phone receives them, e.g. in WhatsApp.
3. **DotPresso Connect** reads the notifications through the Android service – only those from senders you have chosen.
4. Connect sends them to your own **IRC channel, encrypted with a private key**. Only those with the key can read along – like a secret group chat.
5. **DotPresso on the PC** fetches the messages in online mode, decrypts them and adds them below the red line.
6. With **On Air** they go straight to the dot matrix printer – the red line moves below the printed messages.

**i.** Other DotPresso installations can join the channel too: share the password and it becomes a **group chat on paper – no phone needed**. If the password falls into the wrong hands, simply set a new one or a new channel in the settings.

### The Android interface

![DotPresso on Android: menu, editor, divider, preview, keyboard](bilder/Android_Oberflaeche_de.png)

1. Menu bar – tap it to open the settings and formatting options.
2. Editor – edit the text with its formatting marks.
3. Divider between editor and preview.
4. Preview with zoom – wraps to the screen width or to the chosen paper size.
5. Android keyboard.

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
| Reading web pages and HTML files                            | ✓                           | ✓                    |
| Table of contents, chapter numbers and page header          | ✓                           | ✓                    |
| Hyphenation, repeated table header                          | ✓                           | ✓                    |
| Calculating with units and tables, formulas, charts         | ✓                           | ✓                    |
| Dark mode                                                   | ✓                           | ✓                    |
| Special characters and emoji, clickable links               | ✓                           | ✓                    |
| Printing on Windows printers (laser, inkjet)                | Up to 4 pages               | ✓                    |
| Mail merge and PDF series (one file per recipient)          | Up to 5 per series          | Unlimited            |
| Centred, right-aligned, justified                           | –                           | ✓                    |
| Pitch, Draft/LQ and typefaces per paragraph or word         | –                           | ✓                    |
| Calculating with vectors and matrices                       | –                           | ✓                    |
| Programs in the text (Lua), drawings, animations            | –                           | ✓                    |
| Columns (2–6)                                               | –                           | ✓                    |
| Frames, drawing tables, CSV → framed table                  | –                           | ✓                    |
| Compact (line breaks, blank lines, formatting)              | –                           | ✓                    |
| Images from the clipboard or by drag and drop               | –                           | ✓                    |
| Network printing via print server (port 9100)               | –                           | ✓                    |
| Saving and sending `.prn` print data                        | –                           | ✓                    |
| Original printer fonts in the preview                       | –                           | ✓                    |
| Windows fonts instead of printer fonts (laser, inkjet)      | –                           | ✓                    |

### Unlock Pro for €29

A **personal license key** unlocks Pro once and for all, valid for PC and Android. After that you need neither a user account nor an internet connection for it.

1. In DotPresso, click **★ Unlock Pro…** and choose **★ Buy Pro (PayPal)…** – or [pay via PayPal](https://www.paypal.com/ncp/payment/KR823H4YTJ3QY) directly. With your phone, use the QR code in the same window.
2. Pay **€29**. Alternatively, send your order by e-mail to **info@systragon.de**.
3. Receive your personal license key by e-mail.
4. Enter the key in DotPresso – and off you go. The same key also unlocks **DotPresso for Android** (☰ → *Pro license…*).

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

**Important for getting started:** DotPresso currently runs on **Windows 10/11** and needs a suitable printer for printing – but none for PDFs. Because the application is not yet digitally signed, Windows SmartScreen may show a security warning on first launch. Only install software from sources you trust; the current downloads are on the [GitHub release page](../../releases/latest).

**No suitable printer?** DotPresso is still worth it – thanks to PDF export (right-click on the preview), especially for forms, cards and form letters. And since version 2.2, DotPresso also prints on laser and inkjet printers – exactly as in the preview.

## Questions, bugs, ideas? Bring them on!

A printer behaves differently than expected? A feature is missing? You have an idea what else could be done with dot matrix printers? **Tell us in the [GitHub Issues](../../issues).** Experiences with further printer models in particular help the project along.

---

© 2026 Dr.-Ing. Andreas Keibel. **DotPresso for Windows is not open-source software.** This repository serves publication and exchange. Exception: **DotPresso Connect** in the folder [`DotPresso-Connect`](DotPresso-Connect/) is licensed under the Apache License 2.0. Contact: info@systragon.de. The MatrixFont contains glyphs from Terminus Font and GNU Unifont, emoji come from Noto Emoji (all SIL Open Font License 1.1).
