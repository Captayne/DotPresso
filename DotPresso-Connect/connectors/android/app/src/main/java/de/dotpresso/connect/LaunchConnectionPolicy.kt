// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

/** One automatic attempt per opening. Explicit pause survives an Activity recreation. */
class LaunchConnectionPolicy {
    private val defaultOwner = Any()
    private var owner: Any? = null
    private var preserveAttempt = false
    private var attempted = false

    fun enterForeground(activity: Any = defaultOwner) {
        if (owner !== activity) {
            if (!preserveAttempt) attempted = false
            preserveAttempt = false
            owner = activity
        }
    }

    fun leaveForeground(changingConfiguration: Boolean, activity: Any = defaultOwner) {
        if (owner !== activity) return
        owner = null
        preserveAttempt = changingConfiguration
    }

    fun pause() { attempted = true }

    fun shouldConnect(configured: Boolean, active: Boolean): Boolean {
        if (owner == null || attempted || !configured || active) return false
        attempted = true
        return true
    }
}
