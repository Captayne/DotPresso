// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect.transport

/** Limits are per connection. No messages are persisted or retried. */
data class TransportOptions(
    val connectTimeoutMillis: Int = 15000,
    val registrationTimeoutMillis: Int = 30000,
    val idleTimeoutMillis: Int = 360000,
    val sendPauseMillis: Long = 600,
    val maxMessageBytes: Int = 32768
) {
    fun validate() {
        require(connectTimeoutMillis > 0 && registrationTimeoutMillis > 0 && idleTimeoutMillis > 0) {
            "Connection timeouts must be positive."
        }
        require(sendPauseMillis >= 0) { "The send pause cannot be negative." }
        require(maxMessageBytes in 1..262144) { "The payload limit must be between 1 and 262144 bytes." }
    }
}
