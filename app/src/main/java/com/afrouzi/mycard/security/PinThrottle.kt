package com.afrouzi.mycard.security

/**
 * Slows down PIN guessing. State must be persisted so killing the app does not reset it.
 *
 * Time comes from a monotonic since-boot clock, so changing the device time cannot shorten a wait.
 * After a reboot that clock restarts from zero and the current wait starts over.
 */
class PinThrottle(
    private val store: Store,
    private val elapsedMs: () -> Long,
) {
    data class State(val failures: Int = 0, val lockedAtMs: Long = 0L)

    interface Store {
        fun load(): State
        fun save(state: State)
    }

    fun remainingMs(): Long {
        val state = store.load()
        val wait = waitAfter(state.failures)
        if (wait == 0L) return 0L
        val now = elapsedMs()
        if (now < state.lockedAtMs) {
            store.save(state.copy(lockedAtMs = 0L))
            return (wait - now).coerceAtLeast(0L)
        }
        return (wait - (now - state.lockedAtMs)).coerceAtLeast(0L)
    }

    fun recordFailure() {
        store.save(State(failures = store.load().failures + 1, lockedAtMs = elapsedMs()))
    }

    fun reset() {
        if (store.load() != State()) store.save(State())
    }

    companion object {
        const val FREE_ATTEMPTS = 5
        private val WAITS_MS = longArrayOf(30_000L, 60_000L, 5 * 60_000L, 15 * 60_000L, 30 * 60_000L)

        /** The wait imposed once [failures] wrong PINs in a row have been entered. */
        fun waitAfter(failures: Int): Long =
            if (failures < FREE_ATTEMPTS) 0L
            else WAITS_MS[(failures - FREE_ATTEMPTS).coerceAtMost(WAITS_MS.lastIndex)]
    }
}
