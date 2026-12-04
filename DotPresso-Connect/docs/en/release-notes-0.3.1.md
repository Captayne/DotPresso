# DotPresso Connect 0.3.1 preview

Android Messenger text to real paper through DotPresso for Windows.

- Android manual messages and explicitly selected notification forwarding.
- First real WhatsApp text-to-printer test confirmed on Samsung S26 Ultra.
- Source/chat consent rules and red/amber/green forwarding-readiness indicators.
- Conversation and scrolling multiline drafts above the software keyboard.
- DotPresso invitations by QR/PIN, paste, shared text or text file.
- DotPresso Windows host information with repository, release and setup links.
- Reusable Kotlin/JVM transport with open DP1/DPINV1 implementation, protocol
  documentation, synthetic vectors and a runnable sender example.

This is a **developer-signed debug preview**, not a production-hardened release.
Android 8/API 26+ is required. APK updates require the same signing certificate.
Google Play services are used by the QR scanner; paste/file import remains available.
Notification sources on a fresh install are off until explicitly selected and Android access granted.

The host runs separately on Windows: [DotPresso](https://github.com/Captayne/DotPresso).
It must use the same channel and group password and be **On Air** for automatic
printing. Core remains proprietary; no Core source is included in Connect.

Validation: 31 local unit tests; Android build and Lint; independent DP1/DPINV1
checks; standalone sender build. The 0.3.0 keyboard/32-line draft and real WhatsApp
path were tested on the S26. The new 0.3.1 promotion has passed build and link checks;
its physical UI check is still pending. Core QR/PIN invitation import was confirmed by the user in the maintainer handoff.
Signal, Threema and Telegram need their own real-device acceptance checks. No independent security audit or
printer acknowledgement is claimed. No automatic reconnect or resend.

Connect source is licensed under Apache-2.0; Core remains proprietary. Release
assets include the preview APK, transport JAR and sources, source archive and
SHA256SUMS. This Connect preview does not replace the Core release selected by
GitHub's `latest` redirect.
