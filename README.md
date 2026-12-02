<div align="center">

# DotPresso

🇬🇧 **English** · [🇩🇪 Deutsch](README.de.md)

<img src="bilder/DotPresso_Banner.png" alt="DotPresso" width="420">

## The universal typesetting program for text and Markdown

Layout preview, fast printing on dot matrix printers, form printing, encrypted IRC chat and logging on the printer, typewriter mode – in true text mode, with reproduced printer fonts.

**Version 2.0**

</div>

DotPresso is a writing and typesetting program for **Markdown** texts. Markdown is a simple, plain text format in which you just type the formatting along with the text, e.g. `**bold**` for **bold**. This very simplicity keeps making Markdown more popular. With DotPresso you write texts quickly, see them right away in a preview, share them, print them, export them as PDF, or fill in forms and label sheets.

DotPresso gets along especially well with **dot matrix printers**: it drives them in text mode. That way they print as fast as they used to – while on Windows they are otherwise mostly driven dot by dot in the slow and noisy graphics mode.

**New in 2.0:** the [online mode](#online-mode--dotpresso-as-a-teleprinter) turns DotPresso into a teleprinter that prints incoming chat messages right away – plus mail merge and a [dark mode](#dark-mode).

![DotPresso with editor and preview](bilder/DotPresso1.png)

[**⬇ Download DotPresso**](../../releases/latest) · Windows 10/11 · Light is free (up to 4 pages at a time)

[![DotPresso in action – watch the video on YouTube](bilder/video_vorschau.jpg)](https://www.youtube.com/watch?v=TxHfdSMYmso)

---

## What is DotPresso?

**DotPresso** is a print preparation tool for dot matrix printers with a built-in editor, and it drives the printer at full speed – whereas Windows usually prints to dot matrix printers as graphics, which takes needlessly long, especially for text. DotPresso sends the printer **text and ESC/P commands** instead. The printer then prints with its own fonts in Draft or Letter Quality (LQ) from its internal memory, which is much faster. Just like back in the days of DOS or home computers (mine was an Atari ST 1040).

Formatting is done with **Markdown**: `**bold**`, `*italic*`, headings, lists and tables. On the right, a preview shows the line breaks exactly as they will come out on paper. DotPresso adds its own formatting on top, to make better use of what the printers can do. You can type it in or use the menu buttons.

## Why a dot matrix printer?

Modern printers treat paper gently – the dot matrix printer hammers onto it. That is why it can do things no laser, inkjet or thermal printer can. Dot matrix printers are still being built and sold today.

- **Carbon copies:** it prints by impact and therefore right through multi-part forms – the original and, depending on the model, several copies in one pass. Delivery notes, waybills, workshop orders – even tattoo stencils!
- **Document-proof:** the ribbon presses the ink into the paper fibre. It doesn't fade like thermal paper, smear like fresh ink or flake off like toner.
- **Continuous paper:** hundreds of pages in one go, without changing paper.
- **Robust:** no ink that dries up, no drum, no fuser. Dust, cold and workshops hardly bother it; thanks to their simple design, many machines run for decades.
- **Cheap to run:** a ribbon costing a few euros lasts for a great many pages.
- **Almost any paper:** card, envelopes, small notes, recycled paper – some flatbed models even take passbooks.
- **Ready at once:** no warm-up, no nozzle cleaning.
- **Stop in the middle of a page** and wait for more characters.

Windows treats dot matrix printers like slow graphics printers. DotPresso speaks their direct language again – text mode with the built-in fonts, no driver, with Markdown, Copy&Print and calibration for notes and continuous paper. **DotPresso Light already does all of that** – for notes, directions, recipes or an article from the web, up to 4 pages at a time. DotPresso Pro adds many more features on top: alignment (justified, right-aligned, centred), columns, typefaces per paragraph or word, frames and tables – and prints documents of any length.

Version 2.0 adds the online mode: DotPresso connects to an IRC channel and prints the messages automatically. Families can send their older members messages as if over a telex printer or teleprinter, without them having to pick up a smartphone – simply by posting in their registered channel. After each message DotPresso feeds the paper forward by an adjustable length, so the message can be read comfortably outside the printer. With the next message DotPresso winds back and adds it right after the previous one to save paper. That gives continuous paper a purpose again. Thanks to the text formatting you can also use large print in case the other side has **poor eyesight**. Where the mobile phone has long since given up, DotPresso still gets you further in non-real-time communication. The (grand)parents come to the printer, see what's new, and may reply – explicitly with DotPresso as well, because the input prompt is active all the time and anyone can switch on teleprinter mode. The mode can also be used to log events, for example when a **sensor** writes anomalies into the channel. Hooking it up to home automation systems to log events on paper is an obvious next step.

> ***So the dot matrix printer isn't outdated – it still has its reasons to exist, and DotPresso addresses <u>all of them in a single program</u>.***

## Features

- Editor with preview, line and page breaks just like on paper – almost WYSIWYG
- Bold, italic, underline, double width, headings, lists, tables
- **Lists with levels and your own numbering:** the first marker sets the kind – `1.`, `a)`, `A)`, `i)`, `-`, `*` … DotPresso keeps counting; Tab / Shift+Tab indent and outdent
- Pitch 10–20 cpi, Draft or Letter Quality (LQ)
- Images as dithered dot graphics, with adjustable brightness / dot density
- MatrixFont: special characters such as ★ ✓ € ½ that the printer itself doesn't know
- **Copy&Print hotkey Ctrl+Alt+N:** select text in any program, press the keys – DotPresso opens with it, a quick look at the preview, and it's ready to print.
- **Printing via USB without a printer driver.** DotPresso detects suitable printers by itself.
- Open links in the text with a double-click
- **Small notes and continuous paper:** a printed *calibration sheet* shows how far the printer can reach on the paper – the margins are entered and stored per printer and paper size, and your own paper sizes (e.g. "Note (90 x 90)") are then available in the paper list.
- Print program code 1:1: select it, click `</>`
- **Columns like a newspaper** (2–6, with a thin rule) and **typefaces per paragraph or word** – Courier, OCR-B, OCR-A, Orator … whatever your printer has
- With the hotkey Ctrl+Alt+N, print a selection made in another application in the simplest way – e.g. an interesting passage from a long text in the browser, from an e-mail or a chat …
- Zoomable preview that you can fold away – with Pro also in the **original printer fonts**, scanned character by character from real printouts, in every pitch and with the real line spacing (6 or 8 lines per inch)
- **Frame around a block:** select text, pick a line style under Draw – done
- **Filling in forms** *(new in 1.5)*: scan the form or drop it in as an image, draw the fields with the mouse, type – DotPresso prints every line exactly in place, to 0.14 mm. Box fields (e.g. IBAN), right-aligned, centred, and in every field all formats and printer fonts
- **Scanning directly** *(new in 1.5)*: from within DotPresso, network multifunction devices (combined printer/scanners) too; set the form edge with the mouse
- **Labels** *(new in 1.5)*: Avery Zweckform sheets and your own grids, start position with a double-click, address lists from Excel – one label per row
- **Save as PDF** *(new in 1.5)*: exactly what the printer puts on paper – for forms optionally with the form as background
- **Online mode – the teleprinter** *(new in 2.0)*: encrypted chat over IRC right in the editor; with **On Air** everything that arrives is printed immediately. On Air on its own turns DotPresso into a typewriter
- **Invitations** *(new in 2.0)*: a ready-made invitation letter with an encrypted code goes to the clipboard – paste it into WhatsApp or an e-mail, give the PIN by phone
- **Mail merge** *(new in 1.6)*: placeholders such as `{{FirstName}}` filled from a table or a CSV file from Excel – cards, form letters, labels
- **Dark mode** *(new in 2.0)*: black paper, white text – switch it on and off at any time
- **Ctrl+N** opens another window; task lists `[ ]` / `[x]`
- **Open ▾ / Save ▾** with the last folders and files: switch your place of work with one click
- Interface, help and setup in English and German, switchable with one button

## What it looks like

**Printout on an OKI Microline (24 pins):** a bedtime story with an image as dot graphics, centred, right-aligned and justified paragraphs, different pitches, and Draft and Letter Quality on one page – all in text mode. The source text (in German) is available as [Okto_Achti_Mopsi.md](bilder/Okto_Achti_Mopsi.md). Scanned from a printout on an OKI ML 6300FB-SC:

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Scanned printout of the story Okto, Achti und die letzten Sonnenstrahlen" width="600">

**Drawing frames (Pro):** with "Draw", lines and frames are drawn right in the text using the cursor keys – the cursor pulls the line along behind it. Here a floor plan; the source is included as [Grundriss.md](bilder/Grundriss.md).

![Floor plan drawn with Draw](bilder/Grundriss.png)

## Online mode – DotPresso as a teleprinter

In online mode the editor becomes a teleprinter: the log on top, a red line, below it you type – **Ctrl+Enter** sends. Messages go through a shared IRC channel and are **encrypted** with a group password; the server and everybody else only see gibberish. With **On Air**, every incoming message is printed right away – on continuous paper, optionally upside down so the paper comes towards the reader. Ideal for anyone who would rather read paper than a phone, or for logging events from sensors and home automation.

![DotPresso in online mode: chat with Anna, On Air, preview of the log](bilder/DotPresso_Online_en.png)

Getting started: *Settings → Online → Set up channel …* creates the account and the channel; *Create invitation …* puts a complete invitation on the clipboard for the others. On Air on its own, without a connection, makes DotPresso a typewriter: type a paragraph, Ctrl+Enter – printed.

## Dark mode

*Settings → General → Dark mode*: black paper, white text, dark controls – it switches instantly, and back again. Images stay as they are; printing and PDF are not affected.

![DotPresso in dark mode with the test page](bilder/DotPresso_Dark_en.png)

## Filling in forms

Bank transfers, delivery notes, applications: scan the form, draw the fields, type, print. Every quote (`>`) in the document is one field, in order – and every field can do everything DotPresso can do elsewhere: bold, italic, wide, Draft and Letter Quality, 10 to 20 cpi, other printer fonts, even line by line. The included **sample form** (*New ▾ → Example: filled-in sample form*) shows it all on one A5 sheet:

![DotPresso with the filled-in sample form](bilder/DotPresso_Formular_en.png)

**Saved as PDF** – on the left just what the printer puts on paper, on the right with the form as background (in the scanned printer fonts, text can be copied):

| Text only | With the form |
|:---:|:---:|
| [<img src="bilder/Sample_form_text.png" alt="PDF: only the entered text" width="420">](bilder/Sample_form_text.pdf) | [<img src="bilder/Sample_form_with_background.png" alt="PDF: text with the form as background" width="420">](bilder/Sample_form_with_background.pdf) |
| [Open PDF](bilder/Sample_form_text.pdf) | [Open PDF](bilder/Sample_form_with_background.pdf) |

How it works:
1. **Get the form:** *New ▾ → Scan form …* – or drag an existing scan (PNG, JPEG, TIFF) onto the preview. FormPrinter forms (`.fmpx`) can be imported too.
2. **Set the edge:** right-click → *Set form edge to paper size* (e.g. A6 landscape for transfer slips) – or drag the corners onto the paper edges.
3. **Draw the fields:** drag a rectangle with the mouse. Right-click a field: boxes, pitch, alignment, double width.
4. **Fill in and print:** *New ▾ → Form* creates the document with all fields. It is saved in the form's folder.

The printer's paper calibration is taken into account; an inner margin of one millimetre makes sure nothing lands on the frame even if the paper isn't inserted quite exactly.

## Light and Pro

| | Light (free) | Pro |
|---|:---:|:---:|
| Editor, preview, all basic formats | ✓ | ✓ |
| Your own images, image brightness | ✓ | ✓ |
| Copy&Print hotkey | ✓ | ✓ |
| Printing via USB without a driver | ✓ | ✓ |
| Pages per print | up to 4 | any number |
| Filling in forms, scanning forms, labels | ✓ | ✓ |
| Save as PDF | ✓ Courier, up to 4 pages | ✓ printer fonts |
| Online mode, On Air, invitations | ✓ *(while in testing)* | ✓ |
| Dark mode | ✓ | ✓ |
| Mail merge | preview, prints the first record | ✓ |
| Centered, right-aligned, justified | | ✓ |
| Pitch and Draft/LQ per paragraph, Draft/LQ per word | | ✓ |
| Typeface per paragraph or word | | ✓ |
| Columns (2–6, with rule) | | ✓ |
| Drawing frames and tables, CSV → framed table, frame around a block | | ✓ |
| Tidy up: remove blank lines, compact paragraphs | | ✓ |
| Images from the clipboard and by drag & drop | | ✓ |
| Network printers (print server, port 9100) | | ✓ |
| Saving and printing print data as .prn | | ✓ |
| Original printer fonts in the preview | | ✓ |

Pro is unlocked with a personal license key – offline, without an account and without an internet connection. You enter the key once in the program.

**Buy Pro for just €29:**
1. Send your order to a.keibel@systragon.de
2. Pay €29 via PayPal to a.keibel@systragon.de
3. You will receive your license key, issued to your real name, as soon as possible.
4. Enter the key and DotPresso Pro is unlocked immediately.

## Suitable printers

Dot matrix printers with the **Epson ESC/P command set and 24 pins**, for example:

- Epson LQ series
- OKI ML series in Epson emulation
- Star LC-24
- Panasonic KX-P2xxx
- NEC Pinwriter

With 9-pin printers (Epson FX, Star LC-10 …) text usually works, but images don't. If the printer is set to IBM emulation, switch it to Epson on the control panel or with the DIP switches.

Connection via **USB**, also through a USB-to-parallel cable, or with Pro via a **network print server**. No printer driver is needed.

> Does your printer work with DotPresso – or not quite? Tell us in the [Issues](../../issues). That way a list of tested printers grows.

## Installation

1. Download [`DotPresso-…-Setup.exe`](../../releases/latest) and run it. The setup asks for the language (English or German).
2. Connect the printer via USB and switch it on.
3. Start DotPresso. The printer appears in the list as `⚡ USB00x direkt – Manufacturer Model`.
4. First click **Print font sample**: it shows which fonts the printer really has.
5. Then open the included **Test page** and print it.

On the first start, Windows may say "Windows protected your PC". That is because the program is not (yet) digitally signed. Click "More info" → "Run anyway" to continue.

## Questions and bugs

Please report bugs, wishes and printer reports in the [Issues](../../issues).

---

© 2026 Dr.-Ing. Andreas Keibel. DotPresso is not open-source software; this repository is for publication and exchange. The MatrixFont contains glyphs from Terminus Font and GNU Unifont (SIL Open Font License 1.1).
