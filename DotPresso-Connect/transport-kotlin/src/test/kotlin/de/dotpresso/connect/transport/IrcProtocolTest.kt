// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class IrcProtocolTest {
    private fun config(account: String = "", password: String = "") =
        IrcConfig("irc.example.org", 6697, "DPConnect", "##familie", "gruppe", account, password)

    @Test fun registrationWaitsForOwnJoinAndAnswersPing() {
        val out = mutableListOf<String>()
        val p = IrcProtocol(config(), out::add)
        p.start()
        assertEquals(listOf("NICK DPConnect", "USER dotpresso 0 * :DotPresso Connector"), out)
        p.handle("PING :keep this token")
        assertEquals("PONG :keep this token", out.last())
        p.handle(":server 001 DPConnect :Welcome")
        assertEquals("JOIN ##familie", out.last())
        assertFalse(p.ready)
        p.handle(":somebody!u@host JOIN :##familie")
        assertFalse(p.ready)
        p.handle(":DPConnect!u@host JOIN :##anders")
        assertFalse(p.ready)
        p.handle(":DPConnect!u@host JOIN :##familie")
        assertTrue(p.ready)
    }

    @Test fun saslAuthenticationCompletesBeforeJoin() {
        val out = mutableListOf<String>()
        val p = IrcProtocol(config("konto", "pAss✓"), out::add)
        p.start()
        assertEquals("CAP REQ :sasl", out.first())
        p.handle(":server CAP DPConnect ACK :sasl")
        assertEquals("AUTHENTICATE PLAIN", out.last())
        p.handle("AUTHENTICATE +")
        val token = String(Base64.getDecoder().decode(out.last().substringAfter(' ')), Charsets.UTF_8)
        assertEquals("konto\u0000konto\u0000pAss✓", token)
        p.handle(":server 903 DPConnect :success")
        assertEquals("CAP END", out.last())
        p.handle(":server 001 DPConnect :Welcome")
        assertEquals("JOIN ##familie", out.last())
    }

    @Test(expected = IllegalStateException::class)
    fun failedSaslStopsRegistration() {
        IrcProtocol(config("konto", "wrong")) {}.handle(":server 904 DPConnect :failure")
    }

    @Test(expected = IllegalStateException::class)
    fun missingSaslConfirmationDoesNotJoin() {
        IrcProtocol(config("konto", "password")) {}.handle(":server 001 DPConnect :Welcome")
    }

    @Test fun occupiedNickUsesFallbackBeforeOwnJoin() {
        val out = mutableListOf<String>()
        val p = IrcProtocol(config(), out::add)
        p.handle(":server 433 * DPConnect :in use")
        assertEquals("NICK DPConnect_", out.last())
        p.handle(":DPConnect_!u@host JOIN :##familie")
        assertTrue(p.ready)
    }

    @Test(expected = IllegalStateException::class)
    fun channelRejectionStopsConnection() {
        IrcProtocol(config()) {}.handle(":server 473 DPConnect ##familie :invite only")
    }

    @Test fun ircTagsAndTrailingTextAreParsed() {
        val m = IrcLine.parse("@time=now :nick!user@host PRIVMSG ##familie :Hello : world")
        assertEquals("nick!user@host", m.prefix)
        assertEquals("PRIVMSG", m.command)
        assertEquals(listOf("##familie", "Hello : world"), m.args)
    }

    @Test fun inputCannotInjectIrcCommands() {
        listOf(
            IrcConfig("host\r\nQUIT", 6697, "nick", "#test", "p"),
            IrcConfig("host", 6697, "nick\nQUIT", "#test", "p"),
            IrcConfig("host", 6697, "nick", "#test JOIN #other", "p"),
            IrcConfig("host", 0, "nick", "#test", "p"),
            IrcConfig("host", 6697, "nick", "#test", "")
        ).forEach { config ->
            assertThrows(IllegalArgumentException::class.java) { config.validate() }
        }
        config().validate()
    }
}
