// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

import java.util.Base64

class IrcConfig(
    val host: String, val port: Int, val nick: String, val channel: String,
    val groupPassword: String, val account: String = "", val accountPassword: String = "",
    val options: TransportOptions = TransportOptions(), val clientName: String = "DotPresso Connector"
) {
    fun validate() {
        require(host.isNotBlank() && host.none { it.isWhitespace() || it == '/' }) { "Enter an IRC hostname without a port or URL scheme." }
        require(port in 1..65535) { "The port must be between 1 and 65535." }
        require(nick.matches(Regex("[A-Za-z_][A-Za-z0-9_-]{0,28}"))) { "Use a nickname of 1–29 ASCII letters, digits, _ or -, starting with a letter or _." }
        require(channel.matches(Regex("#{1,2}[A-Za-z0-9_.-]{1,60}"))) { "Start the channel with # or ##; use ASCII letters, digits, _, . or -." }
        require(groupPassword.isNotEmpty()) { "The group password is required." }
        require(account.none { it.isWhitespace() || it == '\u0000' }) { "Invalid SASL account name." }
        require('\u0000' !in accountPassword) { "Invalid SASL account password." }
        require(accountPassword.isEmpty() || account.isNotBlank()) { "The SASL account name is required when using an account password." }
        require(account.isEmpty() || accountPassword.isNotEmpty()) { "The SASL account password is required when using an account name." }
        require(clientName.isNotBlank() && '\r' !in clientName && '\n' !in clientName && clientName.toByteArray().size <= 100) { "Invalid IRC client name." }
        options.validate()
    }
}

internal data class IrcLine(val prefix: String, val command: String, val args: List<String>) {
    companion object {
        fun parse(input: String): IrcLine {
            var rest = input
            if (rest.startsWith("@")) rest = rest.substringAfter(' ', "")
            var prefix = ""
            if (rest.startsWith(":")) {
                prefix = rest.substringBefore(' ').drop(1)
                rest = rest.substringAfter(' ', "")
            }
            val trailing = rest.indexOf(" :")
            val args = if (trailing >= 0)
                rest.substring(0, trailing).split(' ').filter(String::isNotEmpty) +
                    rest.substring(trailing + 2)
            else rest.split(' ').filter(String::isNotEmpty)
            return IrcLine(prefix, args.firstOrNull().orEmpty(), args.drop(1))
        }
    }
}

/** IRC registration state machine. It never contains or logs the group password. */
internal class IrcProtocol(private val config: IrcConfig, private val write: (String) -> Unit) {
    var nick = config.nick
        private set
    var ready = false
        private set
    private var authenticated = false
    private var collisions = 0

    fun start() {
        if (config.accountPassword.isNotEmpty()) write("CAP REQ :sasl")
        write("NICK $nick")
        write("USER dotpresso 0 * :${config.clientName}")
    }

    fun handle(input: String) {
        val m = IrcLine.parse(input)
        when (m.command) {
            "PING" -> write("PONG :${m.args.firstOrNull().orEmpty()}")
            "CAP" -> {
                if (m.args.getOrNull(1) == "ACK" &&
                    "sasl" in m.args.last().split(' ')) write("AUTHENTICATE PLAIN")
                else if (m.args.getOrNull(1) == "NAK")
                    error("The IRC server does not support the requested SASL login.")
            }
            "AUTHENTICATE" -> if (m.args.firstOrNull() == "+") {
                val token = "${config.account}\u0000${config.account}\u0000${config.accountPassword}"
                val data = Base64.getEncoder().encodeToString(token.toByteArray(Charsets.UTF_8))
                data.chunked(400).forEach { write("AUTHENTICATE $it") }
                if (data.length % 400 == 0) write("AUTHENTICATE +")
            }
            "903" -> { authenticated = true; write("CAP END") }
            "902", "904", "905", "906", "907", "908" -> error("SASL authentication failed.")
            "433" -> {
                check(++collisions <= 5) { "The IRC nickname is already in use; choose another nickname." }
                nick += "_"
                write("NICK $nick")
            }
            "001" -> {
                check(config.accountPassword.isEmpty() || authenticated) { "SASL authentication was not confirmed." }
                write("JOIN ${config.channel}")
            }
            "JOIN" -> if (m.prefix.substringBefore('!') == nick &&
                m.args.firstOrNull().equals(config.channel, ignoreCase = true)) ready = true
            "KICK" -> if (m.args.firstOrNull().equals(config.channel, true) &&
                m.args.getOrNull(1) == nick) error("The client was removed from the IRC channel.")
            "ERROR" -> error("The IRC server closed the connection.")
            "403", "405", "471", "473", "474", "475", "476", "477" -> error("Cannot join the IRC channel (code ${m.command}).")
            "432", "464", "465" -> error("IRC registration was rejected (code ${m.command}).")
        }
    }
}
