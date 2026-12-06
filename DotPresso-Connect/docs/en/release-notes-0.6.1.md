# DotPresso Connect 0.6.1 Preview

Fixes navigation after writing directly in Connect. **‹ Back** closes the editor's
keyboard and restores navigation without discarding an unsent draft. A manual
message safely accepted into the encrypted outbox clears the draft and closes
the keyboard automatically. Failed acceptance keeps the text and editing focus.

Remote/hardware keyboards, including Phone Link cases that report IME visibility
without occupying bottom space, keep the main tabs visible. The composer accounts
for the Back control when resizing above an on-screen keyboard.

Android 8+. Install this development-preview APK over the existing installation
with the same certificate; uninstalling removes local keys and pending messages.
App/source permissions, outbox, notification capture and DP1/DPINV1 are unchanged.
Transport remains 0.2.0. DotPresso Core remains proprietary and is not included.

[Android guide](https://github.com/Captayne/DotPresso/blob/main/DotPresso-Connect/docs/en/android-guide.md) ·
[Windows host and setup](https://github.com/Captayne/DotPresso/releases/latest)
