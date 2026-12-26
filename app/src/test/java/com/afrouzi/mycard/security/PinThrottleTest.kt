package com.afrouzi.mycard.security

import org.junit.Assert.assertEquals
import org.junit.Test

class PinThrottleTest {
    private var now = 100_000L
    private val store = object : PinThrottle.Store {
        var state = PinThrottle.State()
        override fun load() = state
        override fun save(state: PinThrottle.State) {
            this.state = state
        }
    }

    private fun throttle() = PinThrottle(store) { now }

    private fun fail(times: Int) = repeat(times) { throttle().recordFailure() }

    @Test
    fun firstFourMistakesAreFree() {
        fail(4)
        assertEquals(0L, throttle().remainingMs())
    }

    @Test
    fun waitsGrowAndThenStayAtTheMaximum() {
        fail(5)
        assertEquals(30_000L, throttle().remainingMs())
        now += 30_000L
        assertEquals(0L, throttle().remainingMs())
        fail(1)
        assertEquals(60_000L, throttle().remainingMs())
        fail(50)
        assertEquals(30 * 60_000L, throttle().remainingMs())
    }

    @Test
    fun rebootRestartsTheWaitInsteadOfClearingIt() {
        fail(5)
        now = 10_000L
        assertEquals(20_000L, throttle().remainingMs())
        now = 100_001L
        assertEquals(0L, throttle().remainingMs())
    }

    @Test
    fun resetClearsTheWait() {
        fail(7)
        throttle().reset()
        assertEquals(0L, throttle().remainingMs())
        fail(4)
        assertEquals(0L, throttle().remainingMs())
    }
}
