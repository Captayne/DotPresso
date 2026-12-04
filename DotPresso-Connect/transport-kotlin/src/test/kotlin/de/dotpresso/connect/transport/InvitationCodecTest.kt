// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class InvitationCodecTest {
    private fun vector(): List<String> = checkNotNull(javaClass.getResourceAsStream("/invite-vector.tsv"))
        .bufferedReader(Charsets.UTF_8).use { it.readText().trim().split('\t') }

    @Test fun decryptsAnInvitationGeneratedByTheUnmodifiedPythonImplementation() {
        val v = vector()
        val expected = String(Base64.getDecoder().decode(v[2]), Charsets.UTF_8)
        assertEquals(v[0], InvitationCodec.find("E-mail invitation:\n${v[0]}\nEnd of message."))
        assertEquals(expected, InvitationCodec.decryptJson("Invitation:\n${v[0]}", v[1].lowercase()))
    }

    @Test fun rejectsWrongPinsAndBoundsTheDecompressedJson() {
        val v = vector()
        assertThrows(IllegalArgumentException::class.java) { InvitationCodec.decryptJson(v[0], "WRONG1") }
        assertThrows(IllegalArgumentException::class.java) { InvitationCodec.decryptJson(v[0], v[1], 8) }
    }
}
