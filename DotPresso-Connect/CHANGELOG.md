# Changelog / Änderungen

## Android 0.7.4 / transport unchanged at 0.2.0

- Compact `App·Sender` source labels; hide chat/group names by default with a
  bilingual Setup checkbox to include them. Keep bold headers and per-message time.
- Retain generic receiver header recognition and each message's independent origin.
  Existing payloads, fingerprints, filters and capture windows stay unchanged.
- Kompakte Herkunft, Gruppenname optional; Fettdruck und eigene Herkunft/Zeit je
  Nachricht bleiben. Keine Core- oder Protokolländerung.

## Android 0.7.3 / transport unchanged at 0.2.0

- Stable WhatsApp message identities across changing unread counters and notification
  keys. Preserve every new structured message, repeated text at a new time and distinct shortcuts/accounts.
- Restore recognized-messenger fallback category checks for general app sources and
  skip narrowly identified German/English WhatsApp status notices.
- Remove invisible bidi markers from forwarded names/text while preserving emoji and
  language joiners. Keep existing queued payloads and uncertain-send states unchanged.
- One-time WhatsApp capture baseline prevents legacy visible history replay after
  identity migration; older still-visible approved messages remain selectable in Outbox.
- WhatsApp-Duplikate/Statusmeldungen gezielt behandeln; Richtungszeichen bereinigen,
  Emoji-Verbindungen erhalten. Ältere sichtbare WhatsApp-Meldungen nach Update nur nach Auswahl.

## Android 0.7.2 / transport unchanged at 0.2.0

- Remove success toasts from shared and manually sent text. No queued/sending popup;
  use the existing outbox indicator and sent history. Keep failure feedback and drafts.
- Erfolgs-Popups beim Teilen und manuellen Senden entfernt; Fehlerhinweise bleiben.

## Android 0.7.1 / transport unchanged at 0.2.0

- Android sharing and selection actions send immediately, with no group-password,
  preview or draft-choice dialog. Keep successful shares independent of editor drafts.
- Start the saved connection for explicit sharing, including after a pause. Preserve
  failed shared text alongside existing drafts; consume intents to avoid replay.
- Add native automatic-share, failed-acceptance, recreation and real TLS/DP1 checks.
- Update English/German guides; clipboard pasting still prepares an editable draft.

## Android 0.7.0 / transport unchanged at 0.2.0

- Share target for text MIME types and selected-text processing; HTML/style-span
  clipboard import, local Markdown conversion, source/title/time header and draft review.
- Ordered, numbered long-message batches accepted atomically into the encrypted outbox;
  existing DP1 fragmentation, reconnect and uncertain-delivery rules remain unchanged.
- Owner-supplied coffee/dot artwork as adaptive launcher/share icon; no raster redesign.
- Teilen/Einfügen mit verfügbarer Formatierung, geschützte Quellkopfzeile, Entwurfsschutz,
  lange Texte in geordneten Teilen und das neue bereitgestellte Android-Logo.

## Android 0.6.1 / transport unchanged at 0.2.0

- Reachable Back control while editing; close the keyboard and restore navigation
  after successful manual queue acceptance. Keep failed/unsent drafts intact.
- Remote/hardware keyboards that report IME visibility without bottom occlusion
  keep the main tabs visible. Composer sizing includes the Back control.
- Erreichbares Zurück beim Schreiben, Navigation nach sicherem Vormerken wieder
  sichtbar. Entwürfe bleiben bei Abbruch/Fehler erhalten. Smartphone-Link ohne
  eingeblendete Bildschirmtastatur versteckt die Reiter nicht mehr.

## Android 0.6.0 / transport unchanged at 0.2.0

- Selected Android notifications on paper: searchable, scrollable per-app checkboxes,
  optional exact title/chat filters, observed-source discovery and per-app readiness.
- Generic BigText, InboxStyle, text and title-only handling; ongoing status and
  group summaries skipped. New sources off; existing consent, timestamps, queue
  and fingerprints migrated. No complete chat capture or Core/protocol changes.
- Scrollbare, durchsuchbare App-Auswahl mit Häkchen und optionalem Titel-/Chatfilter.
  Allgemeine Android-Benachrichtigungstexte statt Vollständigkeitsversprechen;
  neue Quellen aus, bisherige Freigaben erhalten. Dokumentation auf Deutsch/Englisch.
- Password fields retain masking after single-line setup; language recreation
  retains message drafts even before the next saved-instance callback.

## Android 0.5.0 / transport unchanged at 0.2.0

- Compact header/body with no added blank line; automatic connection on opening a
  valid saved setup. Explicit pause survives rotation and language recreation.
- DE/EN switch at the top right, persisted choice, localized setup/dialogs/status
  and in-memory retention of current drafts/unsaved settings across a switch.
- Kompakte Kopfzeile ohne zusätzliche Leerzeile, automatische Verbindung beim
  Öffnen, DE/EN-Umschaltung und Erhalt ungespeicherter Eingaben beim Sprachwechsel.

- Preserves available Messenger Markdown with a protected bold header and no outer
  tilde fence. Converts WhatsApp emphasis/monospace while retaining code, links and
  math during style conversion.
- Text-only compatibility guard for images/resources, page directives, printer
  control characters and metadata. Applies to new captures; stored outbox entries
  retain their original payload. DP1/DPINV1 and Core source unchanged.
- Vorhandene Messenger-Formatierung ohne äußeren Tildenrahmen; WhatsApp-Auszeichnungen
  passend umsetzen. Gezielter Textschutz für ältere Core-Versionen. Bereits
  vorgemerkte Texte bleiben erhalten.

## Android 0.4.0 / transport 0.2.0

- Automatic reconnect with bounded backoff and network-change detection; encrypted,
  atomic persistent outbox for notifications and manual messages. Visible Android
  notifications can be recovered; persisted fingerprints prevent history replays.
  Explicit Disconnect pauses sending; source rules control capture.
- Final-fragment journal callback and IRC heartbeat in the reusable transport.
  Uncertain writes require review; changed destinations and revoked rules are held.
  DP1/DPINV1 and the proprietary Windows Core remain unchanged.
- Automatische Wiederverbindung, verschlüsselte dauerhafte Warteschlange,
  Nachlieferung und wiederanlauffester Duplikatfilter. Unklare Sendungen benötigen
  Prüfung. Trennen pausiert das Senden; Messenger-Auswahl steuert die Erfassung.

## Android 0.3.1

- DotPresso Windows host information, product promotion and public repository,
  releases and the latest Core Windows setup; hidden while typing. Connect preview
  releases do not replace the latest Core release.
- Windows-Host vorstellen, Produkthinweis und Links zu Repository, Releases und
  dem aktuellen Core-Setup; beim Tippen ausgeblendet. Connect-Vorschauen verdrängen
  nicht das aktuelle Core-Release.

## Android 0.3.0

- Provider and IRC readiness lights with reasons; keyboard-sized conversation
  viewport and internally scrolling long drafts. First real WhatsApp text printed
  through the complete chain on Samsung S26 Ultra, 4 December 2026 at 20:46.
- Ampeln für Provider und IRC mit Ursachen; Chat über der Tastatur, lange Entwürfe
  intern scrollbar. Erste echte WhatsApp über die ganze Kette am 4. Dezember 2026
  um 20:46 auf dem S26 Ultra empfangen und physisch gedruckt.

## Android 0.2.x / transport 0.1.1

- Notification forwarding, source/chat selection, invitations, Keystore settings,
  foreground messaging service and Samsung landscape keyboard handling.
- Benachrichtigungsweiterleitung, Messenger-/Chat-Auswahl, Einladungen,
  Keystore-Einstellungen, Vordergrunddienst und Samsung-Querformat-Tastatur.

## Transport 0.1.0 / original Android prototype

- Reusable TLS IRC/DP1 library extracted from the Android prototype. Manual
  Android-to-IRC-to-Core-to-printer path verified. Compatibility vectors and tests.
- Wiederverwendbare TLS-IRC-/DP1-Bibliothek aus dem Android-Prototyp ausgelagert.
  Manueller Weg Android → IRC → Core → Drucker geprüft; Testvektoren und Tests.
