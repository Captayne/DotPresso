# DP1 version 1 interoperability contract

This document describes the existing Windows Core DP1 protocol implemented by this
library. It is not a new protocol version. All strings below use UTF-8 unless
explicitly described as ASCII.

## Encryption

1. Lowercase the channel name. The library's connection configuration restricts
   channel names to ASCII, so lowercasing is locale-independent.
2. Derive a 32-byte key using scrypt with password bytes unchanged, salt
   `UTF8("DotPresso-Online|" + lowercaseChannel)`, N=16384, r=8 and p=1.
3. Use header byte `0x10`: upper nibble version 1, lower nibble flags 0.
4. Generate a fresh 12-byte random nonce for every message.
5. Encrypt UTF-8 text with AES-256-GCM and a 128-bit authentication tag. Additional
   authenticated data is `headerByte || UTF8(lowercaseChannel)`.
6. Emit `headerByte || nonce || ciphertext || tag`.

The existing protocol also supports flag bit `0x01` for raw DEFLATE using its
versioned preset dictionary. This sender deliberately emits uncompressed `0x10`
packets, which the existing Windows receiver already accepts. It therefore does
not need to duplicate or alter that compression dictionary.

## IRC framing

Encode the binary packet with standard Base64 and remove trailing `=` padding.
Split the ASCII result into fragments. Each IRC message is:

```text
PRIVMSG <channel> :DP1 <id> <part>/<total> <base64-fragment>\r\n
```

- `id` is three random bytes formatted as six lowercase hexadecimal characters.
- `part` starts at 1; `total` is at most 999.
- The packet is encrypted once, then split. Nonces and tags are not repeated for
  every fragment.
- The IRC line limit is 512 bytes including CRLF. Reserve another 100 bytes for
  the server-added `:nick!user@host ` prefix.
- Fragment capacity is `512 - UTF8Bytes("PRIVMSG " + channel + " :") - 2 - 100 -
  ASCIIBytes("DP1 xxxxxx 999/999 ")`.

The receiver assembles fragments by channel, sender nickname and message ID,
restores Base64 padding, decrypts the combined packet and interprets its header.
The current Python assembler expires incomplete messages after 120 seconds.

## Identity and delivery semantics

The ID supports fragment assembly and diagnostics. It is not a monotonically
increasing message number. A successful socket write is not a receiver or printer
acknowledgement. The existing protocol does not define delivery receipts or a
cross-process exactly-once printing guarantee. Two independent On-Air receivers
can each print the same IRC message.

No additional fields or message prefixes are inserted by this library. A
connector that needs a sender, chat name or timestamp in the printed text formats
those into the encrypted text body.

## Compatibility vectors

`src/test/resources/dp1-vectors.tsv` contains synthetic test data with columns:

```text
name passwordBase64 channelBase64 plaintextBase64 nonceHex encryptedPacketHex
```

Fields are separated by tabs. Base64 fields represent UTF-8 values. The vectors
were generated independently using Node/OpenSSL and verified with the existing
Python decoder. Production encryption never uses the fixed test nonces.
