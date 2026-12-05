# DotPresso Connect Transport

A reusable Kotlin/JVM library for sending text to an existing DotPresso IRC
channel. Android and other JVM connectors use the same implementation. The
library has no Android dependency, UI, Messenger account logic or printer code.

**Coordinates:** `de.dotpresso:connect-transport:0.2.0`

**Runtime:** Java 17+ or Android API 26+ with the Android Gradle toolchain

**Wire protocol:** DP1 version 1, compatible with the existing Windows receiver.

This is a local library and Maven publication; it has not been uploaded to a
public package registry. Other languages can implement the documented
[wire format](docs/DP1.md) and share the compatibility vectors.

## Use it in a connector

The Android project uses an included build:

```kotlin
// settings.gradle.kts
includeBuild("../../transport-kotlin")

// app/build.gradle.kts
dependencies {
    implementation("de.dotpresso:connect-transport:0.2.0")
}
```

For another JVM project, use `includeBuild("/path/to/transport-kotlin")` or consume
the generated Maven repository. Maven coordinates include transitive runtime
dependencies; copying the JAR alone does not include Bouncy Castle or Kotlin.

```kotlin
import de.dotpresso.connect.transport.*

val config = IrcConfig(
    host = "irc.example.org",
    port = 6697,
    nick = "MyConnector",
    channel = "##my-channel",
    groupPassword = "example-group-secret",
    // Optional registered IRC account; different from the group password:
    account = "",
    accountPassword = "",
    options = TransportOptions(sendPauseMillis = 600),
    clientName = "Example Connector"
)

lateinit var transport: IrcClient
transport = IrcClient(
    config,
    onState = { status ->
        if (status.isReady) {
            check(transport.send("Hello from a DotPresso connector!"))
        }
    },
    onSent = { receipt ->
        println("Written to IRC: id=${receipt.id}, parts=${receipt.parts}")
        transport.close()
    },
    onError = { message -> System.err.println(message) }
)
transport.connect()
```

Do not send immediately after `connect()`: registration and joining the channel
are asynchronous. Wait for `ConnectionState.READY` / `status.isReady`.

## API contract

| Parameter | Meaning |
| --- | --- |
| `host`, `port` | IRC hostname and TLS port; TLS is mandatory |
| `nick` | This connector's own nickname, distinct from other connected clients |
| `channel` | Existing DotPresso channel, starting with `#` or `##` |
| `groupPassword` | Shared DP1 encryption password; preserved as UTF-8 |
| `account`, `accountPassword` | Optional SASL PLAIN credentials, sent only over TLS |
| `clientName` | IRC real-name field identifying the connector |
| `options` | Timeouts, flood-control delay and payload limit |

`IrcConfig.validate()` checks parameters before any socket is opened. Nicknames
use 1–29 ASCII letters, digits, `_` or `-`, starting with a letter or `_`. Channel
names use one or two leading `#` characters followed by 1–60 ASCII letters,
digits, `_`, `.` or `-`. These conservative limits make byte budgeting predictable.

| `TransportOptions` field | Default |
| --- | ---: |
| `connectTimeoutMillis` | 15000 |
| `registrationTimeoutMillis` | 30000 |
| `idleTimeoutMillis` | 360000 |
| `sendPauseMillis` | 600 |
| `maxMessageBytes` | 32768 UTF-8 bytes |

The configured payload limit can be up to 262144 bytes. The independent DP1
limit of 999 fragments still applies, depending on channel length.

The send pause applies between DP1 data lines, including the boundary between two
successive messages. IRC registration and Ping/Pong responses are not delayed.

`IrcClient` is single-use: call `connect()` once, and `close()` when finished.
Create a new instance for a later connection. `send(text)` returns `false` when
disconnected, closed or already sending; rejected messages are not queued.
`onSent` reports the exact ID placed in the IRC fragments. It confirms successful
socket writes, not receipt by Windows or successful printing. `onError` reports
an error without retrying the message. An interrupted multi-part transfer may
already have written some fragments.

`send(text, beforeFinalWrite = { ... })` invokes the optional journal callback on
the sender thread before writing the last fragment. If it throws, that fragment
is not written and onError is called. Persist an uncertain state here and remove
it only in onSent; recover the uncertain state conservatively after process death.
The callback must not post asynchronously: its durable write must finish before
it returns. Android provides an example in DurableOutbox/ConnectionService.

A client PING is sent every min(30 seconds, idleTimeoutMillis / 3), with a lower
bound of 1 millisecond. The existing read timeout detects a silent dead connection;
Android chooses 90 seconds. Timeouts are not printer or receiver acknowledgements.

Callbacks execute on transport threads. Android callers must dispatch UI work to
the main thread. The library stores no credentials on disk, has no offline queue
and does not automatically reconnect. This release sends DP1 messages; it handles
incoming IRC control messages but does not expose a DP1 receive API.

`Dp1Codec` can also be used independently: `encrypt(text)` returns a binary DP1
packet, and `encode(text)` returns `EncodedMessage(id, lines)` for IRC transport.
Each packet uses a new cryptographic nonce. The fragment ID is a random 24-bit
identifier, not a global sequence number or a delivery acknowledgement.

## Read an existing DotPresso invitation

`InvitationCodec.find(text)` extracts a `DPINV1:` token from a QR scan, e-mail or
shared text. `InvitationCodec.decryptJson(text, pin)` reads the existing Windows
invitation and returns its UTF-8 JSON. This API has no Android or JSON-library
dependency. The caller parses the fields:

| Field | Existing Windows meaning |
| --- | --- |
| `name` | Human-readable connection name |
| `servers` | IRC server list, one `host:port` per line |
| `channel` | Target IRC channel |
| `secret` | Shared group password |

The caller supplies its own nickname and optional IRC account; account passwords
are not part of an invitation. PIN normalization removes non-alphanumeric
characters and uppercases the remaining characters. Generated Windows PINs use
six ASCII characters, often formatted as `ABC-234`.

DPINV1 uses a random 16-byte salt, scrypt N=32768/r=8/p=1, a 32-byte key,
12-byte nonce, AES-256-GCM with AAD `DPINV1:`, and ordinary zlib-compressed JSON.
The packet is `salt || nonce || ciphertext || tag`, encoded with URL-safe Base64
without padding. The default decompressed JSON limit is 65536 bytes. Incorrect
PINs, malformed packets and size violations are rejected. No invitation or
password is logged. A test vector is generated using the unmodified Python
`make_invite` implementation and decoded by the Kotlin tests.

## Build, test and package

From this directory, using JDK 17+:

```powershell
.\gradlew.bat test jar sourcesJar publishAllPublicationsToProjectRepository
```

On Linux/macOS, use `sh ./gradlew` with the same tasks. Outputs:

- `build/libs/connect-transport-0.2.0.jar`
- `build/libs/connect-transport-0.2.0-sources.jar`
- `build/maven/de/dotpresso/connect-transport/0.2.0/` (JAR, sources and POM)

For source files on a network share, set `DOTPRESSO_BUILD_ROOT` to a local
directory before building. The library then uses `<root>/transport-kotlin/` and
the Android application uses `<root>/android-app/` for generated files. For example:

```powershell
$env:DOTPRESSO_BUILD_ROOT = "$env:LOCALAPPDATA/Temp/DotPressoConnect-build"
.\gradlew.bat --project-cache-dir "$env:LOCALAPPDATA/Temp/DotPressoConnect-gradle" test jar
```

This changes generated output locations only; the working source directory stays
on the network share. Do not run independent builds that write to the same output
directory at the same time.

Tests include independent Node/OpenSSL encryption vectors, Unicode and fragment
limits, registration and SASL handling, and a real local TLS-IRC exchange. That
exchange checks actual transmitted messages, IDs, rejection of concurrent sends
and a later intentional send of identical text. Its TLS certificate is generated
temporarily and is never part of the production library or APK.

The shared vectors can also be checked independently with Python cryptography,
without a Core installation or its private source:

```powershell
python -m pip install -r ../tools/requirements-verification.txt
python ../tools/verify-vectors.py
```

The frozen invitation vector was originally produced by the Windows implementation;
the independent checker authenticates it and compares its JSON with synthetic expected data.

## Ownership

This library and the connectors are maintained in `Projekt/Connect`. The Windows
application and `dp_online.py` remain under their existing owner's control.
Protocol changes need coordination with that owner; extracting this library does
not change the Windows code or the existing wire format.
