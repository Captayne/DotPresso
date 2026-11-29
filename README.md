# DotPresso

🇬🇧 **English** · [🇩🇪 Deutsch](README.de.md)

**Markdown and text on your dot matrix printer – in true text mode, with the printer's built-in fonts.**

Faster than any Windows graphics printout, crisp in Letter Quality, and with the sound of 1990.

![DotPresso with editor and preview](bilder/DotPresso1.png)

[**⬇ Download DotPresso**](../../releases/latest) · Windows 10/11 · Light is free (up to 4 pages at a time)

[![DotPresso in action – watch the video on YouTube](bilder/video_vorschau.jpg)](https://www.youtube.com/watch?v=TxHfdSMYmso)

---

## What is DotPresso?

Windows usually prints to dot matrix printers as graphics: slow, loud and fuzzy. DotPresso sends the printer **text and ESC/P commands** instead. The printer then uses its own fonts in Draft or Letter Quality (LQ), just like back in the DOS days.

Formatting is done with **Markdown**: `**bold**`, `*italic*`, headings, lists and tables. On the right, a preview shows the line breaks exactly as they will come out on paper.

## Why a dot matrix printer?

Modern printers are afraid of the paper – the dot matrix printer hammers onto it. That is why it can do things no laser, inkjet or thermal printer can. Dot matrix printers are still being built and sold today.

- **Carbon copies:** it prints by impact and therefore right through multi-part forms – the original and, depending on the model, several copies in one pass. Delivery notes, waybills, workshop orders.
- **Document-proof:** the ribbon presses the ink into the paper fibre. It doesn't fade like thermal paper, smear like fresh ink or flake off like toner.
- **Continuous paper:** thousands of pages in one go, without changing paper.
- **Robust:** no ink that dries up, no drum, no fuser. Dust, cold and workshops hardly bother it; many machines run for decades.
- **Cheap to run:** a ribbon costing a few euros lasts for a great many pages.
- **Almost any paper:** thick card, envelopes, small notes, recycled paper – flatbed models even take passbooks.
- **Ready at once:** no warm-up, no nozzle cleaning.

Its weakness was never the printer but the way to it: Windows treats it like a slow graphics printer. DotPresso speaks its language again – text mode with the built-in fonts, no driver, with Markdown, Copy&Print and calibration for notes and continuous paper. **DotPresso Light already does all of that** – for notes, directions, recipes or an article from the web, up to 4 pages at a time. Pro adds the fine typesetting on top: alignment, columns, typefaces per paragraph or word, frames and tables – and prints documents of any length.

> The dot matrix printer isn't outdated – it was just being addressed the wrong way.

## Features

- Editor with preview, line and page breaks just like on paper
- Bold, italic, underline, double width, headings, lists, tables
- **Lists with levels and your own numbering:** the first marker sets the kind – `1.`, `a)`, `A)`, `i)`, `-`, `*` … DotPresso keeps counting; Tab / Shift+Tab indent and outdent
- Pitch 10–20 cpi, Draft or Letter Quality (LQ)
- Images as dot graphics, with adjustable brightness
- MatrixFont: special characters such as ★ ✓ € ½ that the printer itself doesn't know
- **Copy&Print hotkey Ctrl+Alt+N:** select text in any program, press the keys – DotPresso opens with it
- **Printing via USB without a printer driver.** DotPresso detects suitable printers by itself.
- Open links in the text with a double-click
- **Small notes and continuous paper:** a *calibration sheet* finds out what your printer can really reach – margins are stored per printer and paper size, and you can save your own paper sizes (e.g. "Note (90 x 90)")
- Print program code 1:1: select it, click `</>`
- **Columns like a newspaper** (2–6, with a thin rule) and **typefaces per paragraph or word** – Courier, OCR-B, OCR-A, Orator … whatever your printer has
- Print just a selection, e.g. one page of a long text
- Zoomable preview that you can fold away – with Pro also in the **original printer fonts**, scanned character by character from real printouts, in every pitch and with the real line spacing (6 or 8 lines per inch)
- **Frame around a block:** select text, pick a line style under Draw – done
- **Filling in forms** *(new in 1.5)*: scan the form or drop it in as an image, draw the fields with the mouse, type – DotPresso prints every line exactly in place, to 0.14 mm. Box fields (e.g. IBAN), right-aligned, centred, and in every field all formats and printer fonts
- **Scanning directly** *(new in 1.5)*: from within DotPresso, network multifunction devices too; one click sets the form edge to the paper size
- **Labels** *(new in 1.5)*: Avery Zweckform sheets and your own grids, start position with a double-click, address lists from Excel – one label per row
- **Save as PDF** *(new in 1.5)*: exactly what the printer puts on paper – for forms optionally with the form as background
- **Open ▾ / Save ▾** with the last folders and files: switch your place of work with one click
- Interface, help and setup in English and German, switchable with one button

## What it looks like

**Printout on an OKI Microline (24 pins):** a bedtime story with an image as dot graphics, centered, right-aligned and justified paragraphs, different pitches, and Draft and Letter Quality on one page – all in text mode. The source text (in German) is available as [Okto_Achti_Mopsi.md](bilder/Okto_Achti_Mopsi.md).

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Scanned printout of the story Okto, Achti und die letzten Sonnenstrahlen" width="600">

**Drawing frames (Pro):** with "Draw", lines and frames are created right in the text – here a floor plan. The source is included as [Grundriss.md](bilder/Grundriss.md).

![Floor plan drawn with Draw](bilder/Grundriss.png)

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
