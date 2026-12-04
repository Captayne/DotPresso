// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class ProviderHealthTest {
    private val selected = SourceRule(enabled = true, chats = setOf("Test chat"))
    private fun health(app: ProviderAppState = ProviderAppState.AVAILABLE, rule: SourceRule = selected, access: Boolean = true,
                       listener: LinkPhase = LinkPhase.READY, irc: LinkPhase = LinkPhase.READY) =
        providerHealth(app, rule, access, listener, irc)

    @Test fun greenRequiresAnEntireReadyForwardingRoute() {
        assertEquals(StatusLight.GREEN, health().light)
        listOf(health(app = ProviderAppState.MISSING), health(app = ProviderAppState.DISABLED),
            health(rule = SourceRule()), health(rule = selected.copy(chats = emptySet())),
            health(access = false), health(listener = LinkPhase.OFFLINE), health(irc = LinkPhase.OFFLINE))
            .forEach { assertEquals(StatusLight.RED, it.light) }
    }

    @Test fun revokedAccessOverridesACachedReadyListener() {
        assertEquals(StatusLight.GREEN, health().light)
        assertEquals(StatusLight.RED, health(access = false).light)
        assertEquals(StatusLight.RED, health(rule = selected.copy(enabled = false)).light)
    }

    @Test fun amberIsOnlyUsedForAnActualPendingConnection() {
        assertEquals(StatusLight.AMBER, health(irc = LinkPhase.CONNECTING).light)
        assertEquals(StatusLight.AMBER, health(listener = LinkPhase.CONNECTING).light)
        assertEquals(StatusLight.RED, health(access = false, irc = LinkPhase.CONNECTING).light)
    }

    @Test fun ircFailureRemainsRedWithItsReasonUntilAnotherAttempt() {
        val failed = ircHealth(LinkPhase.OFFLINE, "TLS connection failed")
        assertEquals(StatusLight.RED, failed.light)
        assertEquals("TLS connection failed", failed.detail)
        assertEquals(StatusLight.AMBER, ircHealth(LinkPhase.CONNECTING).light)
        assertEquals(StatusLight.GREEN, ircHealth(LinkPhase.READY).light)
    }
}
