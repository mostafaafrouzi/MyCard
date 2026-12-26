package com.afrouzi.mycard.security

/**
 * Decides when leaving the app should lock it.
 *
 * Trips the app itself starts (share sheet, file picker, browser) get a short grace period instead
 * of an immediate lock, so the user can come back to what they were doing. The allowance covers
 * one trip only and never outlives the return to the app.
 */
class AutoLockGate(private val elapsedMs: () -> Long) {
    var autoLockMinutes: Int = 0

    private var externalTrip = false
    private var lockAtMs: Long? = null

    /** Call right before opening another app or a system picker. */
    fun expectExternalTrip() {
        externalTrip = true
    }

    /** Returns true when the app must lock now. */
    fun onStop(): Boolean {
        val normalWait = autoLockMinutes.coerceAtLeast(0) * 60_000L
        val wait = if (externalTrip) maxOf(normalWait, EXTERNAL_TRIP_GRACE_MS) else normalWait
        externalTrip = false
        lockAtMs = if (wait > 0L) elapsedMs() + wait else null
        return wait == 0L
    }

    /** Returns true when the app was away long enough that it must lock now. */
    fun onStart(): Boolean {
        val deadline = lockAtMs
        lockAtMs = null
        return deadline != null && elapsedMs() >= deadline
    }

    /** A cancelled share sheet only pauses the app, so the unused allowance is dropped here. */
    fun onResume() {
        externalTrip = false
    }

    companion object {
        const val EXTERNAL_TRIP_GRACE_MS = 2 * 60_000L
    }
}
