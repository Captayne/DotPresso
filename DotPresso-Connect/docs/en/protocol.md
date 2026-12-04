# Protocol and cryptography

[Deutsch](../de/protocol.md) · [Detailed DP1 framing](../../transport-kotlin/docs/DP1.md)

## DP1 messages

All algorithms and framing are implemented in the published Kotlin source;
Bouncy Castle supplies scrypt and Java/Android supplies AES-GCM and TLS.
TLS with hostname verification protects IRC transport. DP1 additionally encrypts
the UTF-8 message body with a shared group password.

1. Lowercase the ASCII channel name.
2. Derive a 32-byte key with scrypt: N=16384, r=8, p=1, salt
   `UTF8("DotPresso-Online|" + lowercaseChannel)`. Password bytes are UTF-8 unchanged.
3. Generate a fresh random 12-byte nonce. The header is byte `0x10`.
4. Encrypt using AES-256-GCM, 128-bit tag, AAD `header || UTF8(lowercaseChannel)`.
5. Packet: `header || nonce || ciphertext || tag`.
6. Standard Base64 without trailing `=`; send fragments as
   `PRIVMSG <channel> :DP1 <six-hex-id> <part>/<total> <fragment>\r\n`.

Part numbers start at 1. The ID is random 24-bit assembly metadata. Up to 999
parts are allowed; each IRC line reserves room for the server prefix. The sender
uses the already supported uncompressed DP1 flag. It does not duplicate Core's
compression dictionary. See the detailed contract for byte budgeting.

## DPINV1 invitations

The inviter encrypts UTF-8 JSON with fields `name`, `servers`, `channel`, `secret`.
`servers` is a newline-separated hostname/port list. Android selects the first TLS
endpoint. Nicknames and personal SASL account credentials belong to the recipient.

- Normalize the PIN to uppercase alphanumeric characters.
- Generate random salt16 and nonce12; derive key32 using scrypt N=32768, r=8, p=1.
- Compress JSON using ordinary zlib, then AES-256-GCM with AAD ASCII `DPINV1:`.
- Packet: `salt || nonce || ciphertext || tag`.
- Prefix URL-safe, unpadded Base64 with `DPINV1:`.

The importer authenticates and decrypts, then bounds expanded JSON to 65536 bytes
by default. The Android importer limits invitation input to 1 MiB. Share the PIN
separately when invitation confidentiality matters.

## Verify without Core

The library tests include frozen, synthetic compatibility vectors. The optional
`tools/verify-vectors.py` independently decodes them using Python cryptography;
the Node/OpenSSL generator independently produces DP1 vectors. Core source is
neither distributed nor required. Production never uses fixed test nonces.

A send receipt is a socket-write receipt. There is no printer ACK or cross-process
exactly-once guarantee. The shared group key authenticates membership, not an
individual sender identity. See [security and delivery limits](security.md).
