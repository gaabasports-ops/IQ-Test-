package com.gaabasports.reasoningtest.data

/**
 * Source of wall-clock time, injected so tests control the clock and production uses the system
 * clock.
 *
 * Wall-clock time (rather than a monotonic clock) is deliberate: the session timestamps are
 * persisted and have to survive process death, which an elapsed-realtime value cannot.
 */
fun interface Clock {

    /** Current time in milliseconds since the epoch. */
    fun nowMillis(): Long

    companion object {
        /** The real system clock. */
        val SYSTEM: Clock = Clock { System.currentTimeMillis() }
    }
}
