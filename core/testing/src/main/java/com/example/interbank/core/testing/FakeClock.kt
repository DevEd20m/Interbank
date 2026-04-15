package com.example.interbank.core.testing

import com.example.interbank.core.common.session.Clock

/**
 * Controllable [Clock] implementation for deterministic testing.
 *
 * @param initialTimeMillis The initial time value. Defaults to 0.
 */
class FakeClock(
    initialTimeMillis: Long = 0L
) : Clock {

    var currentTimeMillis: Long = initialTimeMillis

    override fun now(): Long = currentTimeMillis

    /**
     * Advances the clock by the given amount of milliseconds.
     */
    fun advance(millis: Long) {
        currentTimeMillis += millis
    }
}
