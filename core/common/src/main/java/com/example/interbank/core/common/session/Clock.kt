package com.example.interbank.core.common.session

/**
 * Abstraction over system time to enable deterministic testing.
 *
 * Production code uses [SystemClock], tests use FakeClock from core:testing.
 */
interface Clock {
    fun now(): Long
}

/**
 * Production [Clock] implementation using [System.currentTimeMillis].
 */
class SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}
