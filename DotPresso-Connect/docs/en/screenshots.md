# English app screenshots

[Connect README](../../README.md) · [Illustrated Android guide](android-guide.md)

These images document the English **DotPresso Connect 0.6.0** interface on a
Samsung S26 Ultra. They are captured from native app views in the separate
`de.dotpresso.connect.testlab` installation. Names, messages, connection details
and connection/permission states are synthetic documentation examples.

The fixture does not connect to IRC, grant notification access, inspect another
app, or send messages to a printer. It does not open or modify the normal Connect
installation. The invalid example hostname prevents it from representing a usable
printer setup. The images illustrate controls and layout, not live delivery evidence.

App-window captures exclude Android status/navigation bars, notifications and
keyboard suggestions. The native outbox dialog is captured separately. No image
retouching or replacement of private text is needed.

| Image | Contents |
| --- | --- |
| [01-messages.png](../images/en/01-messages.png) | Message history, connection lights and composer |
| [02-invitation.png](../images/en/02-invitation.png) | DotPresso invitation import and PIN |
| [03-connection-details.png](../images/en/03-connection-details.png) | Manual IRC configuration with example settings |
| [04-notification-access.png](../images/en/04-notification-access.png) | Notification-access explanation and button |
| [05-chat-selection.png](../images/en/05-chat-selection.png) | Searchable app checkboxes, package IDs and filters |
| [06-outbox.png](../images/en/06-outbox.png) | Waiting and uncertain delivery summary |

## Reproduce the images

Use an Android 12/API 31 or newer development device with USB or wireless
ADB authorized. The app itself supports Android 8; the fixture uses newer
window-inspection and shell-stream APIs. Follow the [build guide](build.md) for JDK and SDK setup.
The fixture keeps an already unlocked screen awake only while its activity is open.
If the phone is locked, it renders its own laid-out native views into images;
it does not unlock the phone or capture the lock screen.

Run from the Connect root in PowerShell. Use a fresh local pull directory if you
want to preserve earlier captures. Quote the Gradle properties as shown.

```powershell
$env:DOTPRESSO_BUILD_ROOT = "$env:LOCALAPPDATA/Temp/DotPressoConnect-build-testlab"
.\connectors\android\gradlew.bat -p .\connectors\android `
  --project-cache-dir "$env:LOCALAPPDATA/Temp/DotPressoConnect-cache-testlab" `
  '-PconnectTestApp=true' `
  '-Pandroid.testInstrumentationRunnerArguments.class=de.dotpresso.connect.DocumentationScreenshots' `
  '-Pandroid.testInstrumentationRunnerArguments.documentationScreenshots=true' `
  :app:connectedDebugAndroidTest
adb pull /data/local/tmp/dotpresso-connect-documentation ./documentation-captures
```

With several devices connected, set `ANDROID_SERIAL` before Gradle and use
`adb -s <device> pull` for the same device. The fixture is skipped unless both
the isolated application ID and explicit screenshot argument are present. It
does not run as part of ordinary device regression tests. No production source
or runtime screenshot/demo mode is added.

The fixture checks that no connection service starts. It uses PixelCopy when the
app window has a surface, otherwise native view drawing; the native dialog is
captured through its view. Only its synthetic PNGs are streamed into
`/data/local/tmp/dotpresso-connect-documentation` and verified by SHA-256, where they survive
Gradle removing the disposable test app. Pull the six expected files, inspect
them, then copy the reviewed images into `docs/images/en/`.

Layout and font scale depend on the device. Inspect all captures for clipped
controls, legible labels and consistent English before publishing. Do not copy
screenshots from the private `Testordner` into this folder.

App screenshots are part of the Apache-2.0 Connect documentation. Messenger names
identify compatible sources; their trademarks remain with their respective owners.
