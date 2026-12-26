package com.afrouzi.mycard.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoLockGateTest {
    private var now = 1_000L
    private val gate = AutoLockGate { now }

    @Test
    fun locksImmediatelyByDefault() {
        assertTrue(gate.onStop())
        assertFalse(gate.onStart())
    }

    @Test
    fun cancelledShareSheetDoesNotSkipTheNextLock() {
        gate.expectExternalTrip()
        gate.onResume()
        assertTrue(gate.onStop())
    }

    @Test
    fun externalTripIsAllowedOnlyWithinTheGracePeriod() {
        gate.expectExternalTrip()
        assertFalse(gate.onStop())
        now += AutoLockGate.EXTERNAL_TRIP_GRACE_MS - 1
        assertFalse(gate.onStart())
        gate.onResume()

        gate.expectExternalTrip()
        assertFalse(gate.onStop())
        now += AutoLockGate.EXTERNAL_TRIP_GRACE_MS
        assertTrue(gate.onStart())
    }

    @Test
    fun externalTripAllowanceIsUsedOnce() {
        gate.expectExternalTrip()
        assertFalse(gate.onStop())
        assertFalse(gate.onStart())
        assertTrue(gate.onStop())
    }

    @Test
    fun timedAutoLockWaitsForTheConfiguredDelay() {
        gate.autoLockMinutes = 5
        assertFalse(gate.onStop())
        now += 5 * 60_000L - 1
        assertFalse(gate.onStart())
        assertFalse(gate.onStop())
        now += 5 * 60_000L
        assertTrue(gate.onStart())
    }

    @Test
    fun externalTripNeverShortensALongerDelay() {
        gate.autoLockMinutes = 5
        gate.expectExternalTrip()
        assertFalse(gate.onStop())
        now += 4 * 60_000L
        assertFalse(gate.onStart())
    }
}
