// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class UiLanguageTest {
    @Test fun explicitChoiceWinsAndUnknownLanguagesHaveAnEnglishFallback() {
        assertEquals(UiLanguage.EN, UiLanguage.choose("en", "de"))
        assertEquals(UiLanguage.DE, UiLanguage.choose("de", "en"))
        assertEquals(UiLanguage.DE, UiLanguage.choose(null, "de"))
        assertEquals(UiLanguage.EN, UiLanguage.choose(null, "fr"))
        assertEquals(UiLanguage.EN, UiLanguage.choose("invalid", "es"))
    }

    @Test fun existingStatusTextResolvesAgainAfterLanguageChanges() {
        val previous = UiLanguage.current
        try {
            val status = UiText("Nicht verbunden", "Not connected")
            UiLanguage.current = UiLanguage.DE
            assertEquals("Nicht verbunden", status.resolve())
            UiLanguage.current = UiLanguage.EN
            assertEquals("Not connected", status.resolve())
            assertEquals("Connect", ui("Verbinden", "Connect"))
        } finally { UiLanguage.current = previous }
    }

    @Test fun providerDiagnosticsAreEnglishWithoutChangingTheirReadiness() {
        val previous = UiLanguage.current
        try {
            UiLanguage.current = UiLanguage.EN
            val health = providerHealth(ProviderAppState.AVAILABLE, SourceRule(), true,
                LinkPhase.READY, LinkPhase.READY)
            assertEquals(StatusLight.RED, health.light)
            assertEquals("Off", health.summary)
            assertEquals("Forwarding is turned off.", health.detail)
        } finally { UiLanguage.current = previous }
    }

    @Test fun incomingTextRemainsOriginalAndGeneratedPlaceholdersFollowLanguage() {
        val previous = UiLanguage.current
        try {
            UiLanguage.current = UiLanguage.EN
            assertEquals("Hallo Kai", MessengerMarkdown.body(Messenger.SIGNAL, "Hallo Kai"))
            assertEquals("\\[Image: Foto\\]", MessengerMarkdown.body(Messenger.SIGNAL, "![Foto](file:///never.png)"))
            val literal = UiText.literal("User text stays unchanged")
            UiLanguage.current = UiLanguage.DE
            assertEquals("User text stays unchanged", literal.resolve())
        } finally { UiLanguage.current = previous }
    }
}
