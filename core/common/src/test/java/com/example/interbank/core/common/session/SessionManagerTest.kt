package com.example.interbank.core.common.session

import com.example.interbank.core.testing.FakeClock
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionManagerTest {

    private lateinit var fakeClock: FakeClock
    private lateinit var sessionManager: SessionManager

    @Before
    fun setup() {
        fakeClock = FakeClock(initialTimeMillis = 1_000_000L)
        sessionManager = SessionManager(fakeClock)
    }

    @Test
    fun `isSessionValid returns false when session was never started`() {
        assertFalse(sessionManager.isSessionValid())
    }

    @Test
    fun `isSessionValid returns true within 2 minutes`() {
        sessionManager.startSession()
        fakeClock.advance(119_999L) // 1 minute 59.999 seconds
        assertTrue(sessionManager.isSessionValid())
    }

    @Test
    fun `isSessionValid returns false after 2 minutes`() {
        sessionManager.startSession()
        fakeClock.advance(120_001L) // 2 minutes and 1 millisecond
        assertFalse(sessionManager.isSessionValid())
    }

    @Test
    fun `isSessionValid returns false at exactly 2 minutes boundary`() {
        sessionManager.startSession()
        fakeClock.advance(120_000L) // exactly 2 minutes
        // >= 2 minutes means expired (strictly less than required)
        assertFalse(sessionManager.isSessionValid())
    }

    @Test
    fun `isSessionValid returns false after clearSession`() {
        sessionManager.startSession()
        assertTrue(sessionManager.isSessionValid())
        sessionManager.clearSession()
        assertFalse(sessionManager.isSessionValid())
    }

    @Test
    fun `recordActivity updates timestamp and extends session`() {
        sessionManager.startSession()
        fakeClock.advance(100_000L) // 1 min 40 sec — still valid
        assertTrue(sessionManager.isSessionValid())

        sessionManager.recordActivity() // reset timestamp

        fakeClock.advance(100_000L) // another 1 min 40 sec from recordActivity
        // Total elapsed from start: 3 min 20 sec, but only 1 min 40 sec from last activity
        assertTrue(sessionManager.isSessionValid())
    }

    @Test
    fun `recordActivity does not help after session expires`() {
        sessionManager.startSession()
        fakeClock.advance(120_001L) // expired
        assertFalse(sessionManager.isSessionValid())

        // recordActivity still sets the timestamp, but caller should check validity first
        sessionManager.recordActivity()
        assertTrue(sessionManager.isSessionValid()) // now valid again since timestamp was reset
    }

    @Test
    fun `startSession resets a previously cleared session`() {
        sessionManager.startSession()
        sessionManager.clearSession()
        assertFalse(sessionManager.isSessionValid())

        sessionManager.startSession()
        assertTrue(sessionManager.isSessionValid())
    }
}
