<div align="center">

# DotPresso

[🇬🇧 English](README.md) · 🇩🇪 **Deutsch**

<img src="bilder/DotPresso_Banner.png" alt="DotPresso" width="420">

## Schreiben. Gestalten. Drucken. Nachrichten austauschen.

**Ein Markdown-Editor mit präziser Vorschau, schnellem ESC/P-Textdruck und einem eigenen Online-Fernschreibermodus.**

**Version 2.0** · Windows 10/11

[**⬇ DotPresso herunterladen**](../../releases/latest) · **Light kostenlos** · Pro mit erweitertem Funktionsumfang

</div>

## Von einem wiederentdeckten Nadeldrucker zu DotPresso

Es begann mit einem wiederentdeckten Nadeldrucker und einer einfachen Frage: Warum soll ein Gerät, das früher unter DOS oder am Atari ST Text erstaunlich schnell druckte, unter Windows plötzlich jeden Buchstaben mühsam als Grafik zu Papier bringen? Ich wollte zurück zum **echten Textmodus** – zu den eingebauten Schriften und der Geschwindigkeit, für die diese Drucker gebaut wurden.

Aus der Idee eines ESC/P-Textmodustreibers wurde nach und nach weit mehr: **DotPresso** ist heute ein Schreib- und Satzprogramm mit erweitertem Markdown-Dialekt, Layoutvorschau, Formular- und Etikettendruck, PDF-Ausgabe und einem verschlüsselten IRC-Chat. Mit **On Air** wird der Nadeldrucker sogar wieder zum Fernschreiber: Eine Nachricht trifft ein, und er beginnt zu rattern.

DotPresso ist also nicht einfach ein Treiber und auch kein nostalgischer Emulator. Es nutzt die besonderen Fähigkeiten echter Nadeldrucker – und gibt ihnen neue Aufgaben.

![DotPresso mit Editor und Vorschau](bilder/DotPresso1.png)

[![DotPresso in Aktion – Video auf YouTube ansehen](bilder/video_vorschau.jpg)](https://www.youtube.com/watch?v=TxHfdSMYmso)

---

## DotPresso auf einen Blick

| Bereich                    | Was DotPresso bietet                                                                                                                        |
| -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| **Schreiben & Satz**       | Markdown-Editor, zusätzliche DotPresso-Formatierungen, Live-Vorschau, Listen, Tabellen, Spalten, Rahmen und Druckerschriften                |
| **Schneller Nadeldruck**   | Direkte ESC/P-Ausgabe im Textmodus, Draft und Schönschrift (LQ), 10–20 cpi, USB ohne Druckertreiber und individuelle Papierkalibrierung     |
| **Online & Fernschreiber** | AES-verschlüsselter IRC-Chat, Einladungen und **On Air**: eingehende Nachrichten sofort auf Papier; auch als lokale Schreibmaschine nutzbar |
| **Formulare & Etiketten**  | Formulare scannen, Felder präzise platzieren, Etikettenbögen ausfüllen und Adressdaten übernehmen                                           |
| **Serien-Druck & PDF**     | Platzhalter mit Tabellen-/CSV-Daten füllen; Dokumente und ausgefüllte Formulare als PDF speichern                                           |
| **Für den Alltag**         | **Copy&Print** aus anderen Anwendungen, kleine Zettel, Endlospapier, Aufgabenlisten, dunkler Modus, deutsche und englische Oberfläche       |

**Light** ist kostenlos und druckt bis zu vier Seiten pro Auftrag. **Pro** bietet unter anderem erweiterten Satz, zusätzliche Druck- und PDF-Möglichkeiten sowie unbegrenzte Dokumentlänge. Die Unterschiede stehen in der [Vergleichstabelle](#light-und-pro).

### Direkt zum Thema

[Editor & Markdown](#editor-markdown-und-layout) · [ESC/P-Druck](#escp-textdruck-und-papier) · [Online & On Air](#online-chat-und-fernschreiber) · [Formulare](#formulare-ausfüllen) · [Etiketten & Seriendruck](#etiketten-und-serien-druck) · [PDF](#pdf-export) · [Light / Pro](#light-und-pro) · [Installation](#installation-und-erster-ausdruck)

---

## Funktionen im Detail

### Editor, Markdown und Layout

Markdown ist einfacher Text mit mitgeschriebener Formatierung: `**fett**`, `*kursiv*`, Überschriften, Aufzählungen oder Tabellen. DotPresso ergänzt diesen Ansatz um eigene Formatierungen, die auf die Fähigkeiten klassischer Drucker zugeschnitten sind. Die Befehle lassen sich eintippen oder über die Oberfläche einsetzen.

Die **zoombare, ausblendbare Vorschau** zeigt Zeilen- und Seitenumbrüche so, wie sie später auf dem Papier erscheinen. In Pro können dafür sogar die **Originalschriften des Druckers** dargestellt werden – Zeichen für Zeichen aus echten Ausdrucken reproduziert, passend zu Zeichendichte und Zeilenabstand (6 oder 8 Zeilen pro Zoll).

Zum Satz gehören insbesondere:

- **Zeichendichten von 10 bis 20 cpi**, Draft und Schönschrift (LQ), je nach Drucker auch unterschiedliche Schriftfamilien wie Courier, OCR-A, OCR-B oder Orator.
- **Ausrichtung und Spalten:** zentriert, rechtsbündig, Blocksatz sowie zwei bis sechs Zeitungsspalten mit optionaler Trennlinie (Pro).
- **Listen mit Ebenen:** beispielsweise `1.`, `a)`, `A)`, `i)`, `-` oder `*`. DotPresso zählt selbst weiter; `Tab` und `Umschalt+Tab` ändern die Einrückung.
- **Bilder:** Ausgabe als Punktgrafik, mit regelbarer Helligkeit und Punktedichte.
- **MatrixFont:** Sonderzeichen wie ★, ✓, € oder ½ auch dann, wenn der Drucker sie nicht im eigenen Zeichensatz hat.
- **Aufgabenlisten** mit `[ ]` und `[x]`, Links per Doppelklick sowie die Möglichkeit, markierten Programmcode unverändert zu drucken (`</>`).
- **Zeichnen und Rahmen (Pro):** Linien und Rahmen im Text; mit **Draw** lässt sich sogar per Cursortasten ein Grundriss zeichnen.

**Beispiel: Rahmen und Linien mit Draw.** Die Vorlage [Grundriss.md](bilder/Grundriss.md) liegt bei.

![Grundriss mit Draw gezeichnet](bilder/Grundriss.png)

Weitere kleine Alltagshilfen: `Strg+N` öffnet ein zusätzliches Fenster; **Öffnen ▾** und **Speichern ▾** bieten schnellen Zugriff auf zuletzt verwendete Dateien und Ordner. Oberfläche, Hilfe und Einstellungen sind auf Deutsch und Englisch verfügbar.

### ESC/P-Textdruck und Papier

Der eigentliche Ausgangspunkt von DotPresso ist geblieben: Statt jede Seite als großes Druckbild zu übertragen, schickt DotPresso **Text und ESC/P-Steuerbefehle direkt an den Nadeldrucker**. Dieser verwendet seine eigenen eingebauten Schriften. Gerade bei Text ist das häufig wesentlich schneller als der Grafikdruck über einen gewöhnlichen Windows-Treiber.

DotPresso kann unterstützte Geräte **direkt über USB und ohne installierten Druckertreiber** ansprechen. Pro unterstützt zusätzlich Netzwerk-Printserver über Port 9100 und das Speichern beziehungsweise Ausgeben von `.prn`-Druckdaten.

Auch das Papierformat wird ernst genommen: Ein **Kalibrationsblatt** hilft, die tatsächlich bedruckbaren Ränder pro Drucker und Papierformat zu bestimmen. Eigene Formate – beispielsweise ein 90 × 90 mm großer Zettel – lassen sich speichern. Das ist bei kleinen Formularen, Einzelblättern und Endlospapier besonders nützlich.

**So sieht ein echter Ausdruck aus:** Eine Gute-Nacht-Geschichte mit Punktgrafik, verschiedenen Ausrichtungen, Zeichendichten, Draft und LQ – gedruckt auf einem OKI Microline 6300FB-SC (24 Nadeln). Die [Markdown-Vorlage](bilder/Okto_Achti_Mopsi.md) ist enthalten.

<img src="bilder/Okto_Achti_Mopsi_PrintOut.png" alt="Eingescannter DotPresso-Ausdruck auf einem OKI Microline 6300FB-SC" width="600">

#### Warum überhaupt jetzt noch Nadeldrucker?

Weil sie ein paar Fähigkeiten besitzen, die bis heute nützlich sind: **Durchschläge auf mehrlagigen Formularen** erzeugen, **Endlospapier** kontinuierlich bedrucken, **auf einer halben Seite anhalten** und später an derselben Stelle weitermachen. Farbbanddruck benötigt weder Tintenpatronen noch Aufheizzeit. Je nach Modell lassen sich auch Umschläge, Karton, kleine Zettel oder spezielle Vordrucke verarbeiten.

Das macht Nadeldrucker unter anderem für Lieferscheine, Werkstattaufträge, Formulare und – mit dem Online-Modus von DotPresso – fortlaufende Nachrichtenprotokolle interessant. Viele der Geräte sind zudem erstaunlich langlebig. 

> ***Der Nadeldrucker ist somit nicht veraltet – er hat immer noch seine Berechtigung, und DotPresso adressiert sie <u>alle in einem einzigen Programm</u>.***

### Copy&Print – aus jeder Anwendung

Ein interessanter Absatz im Browser, ein Stück E-Mail, ein Rezept oder eine Wegbeschreibung? Text markieren und **`Strg+Alt+N`** drücken. DotPresso übernimmt die Auswahl, zeigt sie in der Vorschau und kann sie direkt drucken.

Das ist gerade für kurze Ausdrucke oft schneller als der übliche Weg über Druckdialog, Seitenlayout und Grafikdruckertreiber.

### Online, Chat und Fernschreiber

**Neu in Version 2.0:** DotPresso kann sich mit einem **IRC-Kanal** verbinden. Mehrere DotPresso-Instanzen tauschen dort Nachrichten aus; der Chat ist direkt in die Anwendung integriert. Die Nachrichteninhalte werden anhand eines gemeinsamen Gruppenpassworts **AES-verschlüsselt** übertragen. Die IRC-Infrastruktur sieht weiterhin Verbindungsdaten wie Kanal- und Benutzernamen.

Ein Teilnehmer kann **On Air** einschalten. Dann werden eintreffende Nachrichten nicht nur im Chat angezeigt, sondern **sofort auf seinem angeschlossenen Nadeldrucker ausgegeben**. Jeder Teilnehmer entscheidet selbst, ob sein Drucker mitläuft. Auf Endlospapier entsteht so ein fortlaufendes Nachrichtenprotokoll – ganz wie bei einem Fernschreiber.

Auf Wunsch kann das Papier nach dem Ausdruck zum Lesen vorfahren und bei der nächsten Nachricht wieder an die vorherige Druckposition zurückkehren. Auch **Kopfüberdruck** ist für passende Druckerkonfigurationen vorgesehen, damit das Papier in der gewünschten Leserichtung herauskommt.

![DotPresso im Online-Modus: Chat mit Anna, On Air und Vorschau](bilder/DotPresso_Online_de.png)

**So geht's los:** Unter *Einstellungen → Online → Kanal einrichten …* hilft ein Assistent bei der Einrichtung. Über *Einladung erstellen …* entsteht ein fertiger Einladungstext mit verschlüsseltem Code für die Zwischenablage; die zugehörige PIN wird getrennt, etwa telefonisch, weitergegeben. Mit **`Strg+Enter`** wird eine Nachricht gesendet.

#### Auch ohne IRC: Schreibmaschinenmodus

**On Air** funktioniert auch ohne Online-Verbindung. Text tippen, **`Strg+Enter`** drücken – und der Drucker schreibt ihn. So lässt sich DotPresso wie eine elektronische Schreibmaschine verwenden.

#### Wozu ein Fernschreiber heute?

In V2.0 ist jetzt der Online-Modus dazugekommen, bei dem sich DotPresso mit einem IRC-Kanal verbinden kann und die einlaufenden Meldungen automatisch ausdruckt. Familien können z.B. ihren älteren Mitgliedern Nachrichten wie über einen Telex-Drucker bzw. Fernschreiber schicken, ohne dass sie ein Smartphone in die Hand nehmen müssen. Einfach, indem sie in ihren registrierten Kanal posten. Nach jeder Nachricht spult DotPresso eine definierbare Länge vor, so dass die Nachricht gut lesbar außerhalb des Druckers positioniert wird. Bei der nächsten Nachricht spult DotPresso zurück und fügt sie papiersparend an die vorherige Meldung an. Damit bekommt auch das Endlospapier wieder einen Sinn. Dank der Möglichkeiten der Textformatierung kann man auch große Schrift verwenden, falls die Gegenseite **Sehschwächen** haben sollte. Wo das Handy schon längst ausgefallen ist, kann man mit DotPresso noch weiter kommen, in der Nicht-Echtzeit-Kommunikation. Die (Groß-)Eltern kommen zum Beispiel zum Drucker, sehen, was es Neues gibt und können sich vielleicht zurückmelden – explizit auch direkt mit DotPresso, denn der Eingabeprompt ist die ganze Zeit aktiv und der Fernschreibmodus lässt sich bei jedem aktivieren. Der Modus kann auch verwendet werden, um Ereignisse zu protokollieren, wenn zum Beispiel ein **Sensor** Auffälligkeiten in den Kanal schreibt. Die Ankopplung zu Home-Automation-Systemen liegt damit sehr nahe, um Ereignisse auf Papier zu loggen, das auch ohne Strom lesbar ist.

### Formulare ausfüllen

Überweisungen, Lieferscheine, Anträge oder andere Vordrucke lassen sich in DotPresso am Bildschirm ausfüllen:

1. **Formular einlesen:** Direkt scannen – auch mit geeigneten Netzwerk-Multifunktionsgeräten – oder einen vorhandenen Scan (PNG, JPEG, TIFF) in die Vorschau ziehen. Auch **FormPrinter-Dateien (`.fmpx`)** können übernommen werden.
2. **Papier und Formular ausrichten:** Papierformat wählen und den Formularrand an die sichtbaren Papierkanten anpassen.
3. **Felder platzieren:** Mit der Maus Rechtecke aufziehen; Eigenschaften wie Kästchenfelder, Zeichendichte, Ausrichtung oder Breitschrift einstellen.
4. **Eintragen und drucken:** Die Druckpositionen werden in feinen Schritten von etwa **0,14 mm** angesteuert. Die zuvor ermittelte Papierkalibrierung wird berücksichtigt.

Die Texte in den Feldern können wiederum DotPresso-Formatierungen und Druckerschriften enthalten. Das mitgelieferte Musterformular (*Neu ▾ → Beispiel: ausgefülltes Musterformular*) demonstriert die Möglichkeiten auf A5.

![DotPresso mit ausgefülltem Musterformular](bilder/DotPresso_Formular_de.png)

Ein Formular kann auch als **PDF** gespeichert werden – nur mit den ausgefüllten Texten oder mit dem gescannten Formular als Hintergrund.

| PDF: nur der eingetragene Text                                                                                              | PDF: mit Formularhintergrund                                                                                                                     |
|:---------------------------------------------------------------------------------------------------------------------------:|:------------------------------------------------------------------------------------------------------------------------------------------------:|
| [<img src="bilder/Musterformular_ohne.png" alt="PDF ohne Formularhintergrund" width="420">](bilder/Musterformular_ohne.pdf) | [<img src="bilder/Musterformular_mit_Hintergrund.png" alt="PDF mit Formularhintergrund" width="420">](bilder/Musterformular_mit_Hintergrund.pdf) |
| [PDF öffnen](bilder/Musterformular_ohne.pdf)                                                                                | [PDF öffnen](bilder/Musterformular_mit_Hintergrund.pdf)                                                                                          |

### Etiketten und Serien-Druck

DotPresso unterstützt **Etikettenbögen** (unter anderem Zweckform) und selbst definierte Etikettenraster. Bei teilweise verbrauchten Bögen kann das Startetikett per Doppelklick ausgewählt werden.

Beim **Serien-Druck** werden Platzhalter wie `{{Vorname}}` mit Daten aus einer Tabelle oder einer CSV-Datei – beispielsweise aus Excel – gefüllt. So entstehen Adressetiketten, Karten oder Serienbriefe, ohne jeden Text einzeln bearbeiten zu müssen.

In Light lässt sich der Serien-Druck in der Vorschau ausprobieren; gedruckt wird der erste Datensatz. Pro druckt die vollständige Serie.

### PDF-Export

DotPresso kann die formatierte Druckausgabe auch **als PDF speichern**. Bei Formularen lässt sich der eingescannte Vordruck wahlweise als Hintergrund ergänzen.

In **Light** erfolgt der PDF-Export mit Courier und bis zu vier Seiten. **Pro** kann die reproduzierten Druckerschriften in die PDF-Ausgabe übernehmen. Die Texte bleiben dabei kopierbar.

### Dunkler Modus

Unter *Einstellungen → Allgemein → Dunkler Modus* lässt sich die Oberfläche jederzeit umschalten: dunkle Bedienelemente, schwarzer Vorschauhintergrund und weiße Schrift. **Druck und PDF-Ausgabe ändern sich dadurch nicht.**

![DotPresso im dunklen Modus](bilder/DotPresso_Dunkel_de.png)

---

## Light und Pro

**DotPresso Light** ist kostenlos. Für kurze Texte, Zettel und erste Experimente mit einem Nadeldrucker ist der Funktionsumfang bereits groß. **DotPresso Pro** schaltet die erweiterten Satz-, Druck- und Exportfunktionen frei.

| Funktion                                                     | Light (kostenlos)          | Pro                  |
| ------------------------------------------------------------ |:--------------------------:|:--------------------:|
| Editor, Vorschau, Grundformatierungen                        | ✓                          | ✓                    |
| Eigene Bilder und Bildhelligkeit                             | ✓                          | ✓                    |
| Copy&Print (`Strg+Alt+N`)                                    | ✓                          | ✓                    |
| USB-Direktdruck ohne Treiber                                 | ✓                          | ✓                    |
| Seiten je Druckauftrag                                       | Bis 4                      | Unbegrenzt           |
| Formulare scannen/ausfüllen und Etiketten                    | ✓                          | ✓                    |
| PDF-Export                                                   | Courier, bis 4 Seiten      | Mit Druckerschriften |
| Online-Modus, On Air, Einladungen                            | Während der Testphase ✓    | ✓                    |
| Dunkler Modus                                                | ✓                          | ✓                    |
| Serien-Druck                                                 | Vorschau, erster Datensatz | Vollständig          |
| Zentrieren, rechtsbündig, Blocksatz                          | –                          | ✓                    |
| Zeichendichte, Draft/LQ und Schriften absatz- oder wortweise | –                          | ✓                    |
| Spaltensatz (2–6 Spalten)                                    | –                          | ✓                    |
| Rahmen, Tabellen zeichnen, CSV → Rahmentabelle               | –                          | ✓                    |
| Text aufräumen (Leerzeilen, Absätze)                         | –                          | ✓                    |
| Bilder aus Zwischenablage / per Ziehen                       | –                          | ✓                    |
| Netzwerkdruck über Printserver (Port 9100)                   | –                          | ✓                    |
| `.prn`-Druckdaten speichern und ausgeben                     | –                          | ✓                    |
| Original-Druckerschriften in der Vorschau                    | –                          | ✓                    |

### Pro freischalten für 29 €

Pro wird durch einen **persönlichen Lizenzschlüssel** freigeschaltet: einmal eingeben, danach ohne Konto und ohne Internetverbindung nutzen.

1. Bestellung per E-Mail an **a.keibel@systragon.de** schicken.
2. **29 €** per PayPal an **a.keibel@systragon.de** bezahlen.
3. Der persönliche Lizenzschlüssel wird per E-Mail zugeschickt.
4. Schlüssel in DotPresso eingeben – Pro ist freigeschaltet.

---

## Geeignete Drucker

DotPresso richtet sich vor allem an **24-Nadel-Drucker mit Epson-ESC/P-Befehlssatz**, zum Beispiel:

- Epson LQ-Serie
- OKI Microline/ML-Serie in Epson-Emulation
- Star LC-24
- Panasonic KX-P2xxx
- NEC Pinwriter

Bei **9-Nadel-Druckern** (etwa Epson FX oder Star LC-10) funktioniert Text häufig ebenfalls, die Bildausgabe ist aber eingeschränkt. Steht ein Drucker auf IBM-Emulation, muss er gegebenenfalls am Bedienfeld oder per DIP-Schalter auf Epson umgestellt werden.

Der Anschluss erfolgt über **USB** (auch mithilfe eines geeigneten USB-auf-Parallel-Kabels); mit Pro ist zusätzlich ein **Netzwerk-Printserver** möglich. Für den direkten ESC/P-Druck wird kein Windows-Druckertreiber benötigt.

**Dein Drucker läuft – oder gerade nicht?** Teile deine Erfahrungen in den [GitHub Issues](../../issues). So kann eine Liste tatsächlich getesteter Geräte entstehen.

## Installation und erster Ausdruck

1. Die aktuelle [`DotPresso-…-Setup.exe`](../../releases/latest) herunterladen und installieren.
2. Den Drucker anschließen und einschalten.
3. DotPresso starten und den Drucker auswählen. Geeignete Geräte erscheinen beispielsweise als `⚡ USB00x direkt – Hersteller Modell`.
4. Zunächst eine **Schriftprobe** drucken: Sie zeigt, welche eingebauten Schriften der Drucker unterstützt.
5. Die mitgelieferte **Testseite** öffnen und drucken. Bei Bedarf anschließend die Papierkalibrierung durchführen.

**Hinweis zu Windows SmartScreen:** Weil DotPresso derzeit nicht digital signiert ist, kann Windows beim ersten Start eine Schutzmeldung anzeigen. Installiere Software grundsätzlich nur aus Quellen, denen du vertraust; die aktuellen Downloads stehen auf der [GitHub-Release-Seite](../../releases/latest).

## Fragen, Fehler und Ideen

Bugreports, Funktionswünsche und Drucker-Kompatibilitätsberichte sind in den [GitHub Issues](../../issues) willkommen.

---

© 2026 Dr.-Ing. Andreas Keibel. **DotPresso ist keine Open-Source-Software.** Dieses Repository dient der Veröffentlichung und dem Austausch. Der MatrixFont enthält Glyphen aus Terminus Font und GNU Unifont (SIL Open Font License 1.1).
