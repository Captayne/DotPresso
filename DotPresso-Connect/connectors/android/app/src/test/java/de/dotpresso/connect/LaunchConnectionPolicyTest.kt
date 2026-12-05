// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class LaunchConnectionPolicyTest {
    @Test fun delayedStopFromAnOldActivityDoesNotHideTheNewOpening() {
        val policy = LaunchConnectionPolicy()
        val first = Any()
        val second = Any()
        policy.enterForeground(first)
        policy.pause()
        policy.enterForeground(second)
        policy.leaveForeground(changingConfiguration = false, first)
        assertTrue(policy.shouldConnect(configured = true, active = false))
        policy.pause()
        policy.leaveForeground(changingConfiguration = true, second)
        policy.enterForeground(Any())
        assertFalse(policy.shouldConnect(configured = true, active = false))
    }
    @Test fun configuredOpeningAttemptsExactlyOnce() {
        val policy = LaunchConnectionPolicy()
        policy.enterForeground()
        assertTrue(policy.shouldConnect(configured = true, active = false))
        assertFalse(policy.shouldConnect(configured = true, active = false))
    }

    @Test fun emptyConfigurationDoesNotConsumeTheOpportunityToConnectAfterSaving() {
        val policy = LaunchConnectionPolicy()
        policy.enterForeground()
        assertFalse(policy.shouldConnect(configured = false, active = false))
        assertTrue(policy.shouldConnect(configured = true, active = false))
    }

    @Test fun activeOrReconnectingServiceIsNotDuplicated() {
        val policy = LaunchConnectionPolicy()
        policy.enterForeground()
        assertFalse(policy.shouldConnect(configured = true, active = true))
    }

    @Test fun explicitPauseSurvivesRotation() {
        val policy = LaunchConnectionPolicy()
        policy.enterForeground()
        policy.pause()
        policy.leaveForeground(changingConfiguration = true)
        policy.enterForeground()
        assertFalse(policy.shouldConnect(configured = true, active = false))
    }

    @Test fun openingAgainAfterLeavingConnectsEvenAfterAnExplicitPause() {
        val policy = LaunchConnectionPolicy()
        policy.enterForeground()
        policy.pause()
        policy.leaveForeground(changingConfiguration = false)
        policy.enterForeground()
        assertTrue(policy.shouldConnect(configured = true, active = false))
    }

    @Test fun noAutomaticConnectInBackgroundAndFailuresWaitUntilNextOpening() {
        val policy = LaunchConnectionPolicy()
        assertFalse(policy.shouldConnect(configured = true, active = false))
        policy.enterForeground()
        assertTrue(policy.shouldConnect(configured = true, active = false))
        assertFalse(policy.shouldConnect(configured = true, active = false))
        policy.leaveForeground(changingConfiguration = false)
        assertFalse(policy.shouldConnect(configured = true, active = false))
        policy.enterForeground()
        assertTrue(policy.shouldConnect(configured = true, active = false))
    }
}
