package com.example.interbank.core.common.session

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages user session validity using a timestamp-based approach (no timers).
 *
 * Session is validated at:
 * 1. Protected navigation entry points (Accounts, Account Detail)
 * 2. App foreground/resume
 * 3. Meaningful protected actions (pull-to-refresh, form submission)
 *
 * NOT validated on every user interaction (typing, scrolling).
 */
@Singleton
class SessionManager @Inject constructor(
    private val clock: Clock
) {

    private var lastActivityTimestamp: Long = INVALID_TIMESTAMP

    /**
     * Starts a new session by recording the current time.
     * Called after successful login.
     */
    fun startSession() {
        lastActivityTimestamp = clock.now()
    }

    /**
     * Checks if the current session is still valid.
     * A session is valid if it was started and less than [SESSION_DURATION_MS] has elapsed
     * since the last recorded activity.
     *
     * @return true if session is valid, false otherwise.
     */
    fun isSessionValid(): Boolean {
        if (lastActivityTimestamp == INVALID_TIMESTAMP) return false
        return clock.now() - lastActivityTimestamp < SESSION_DURATION_MS
    }

    /**
     * Records a meaningful user activity, updating the session timestamp.
     * Called when the user performs a protected action (navigation, refresh, submit).
     */
    fun recordActivity() {
        lastActivityTimestamp = clock.now()
    }

    /**
     * Invalidates the current session.
     * Called on logout or when session expires.
     */
    fun clearSession() {
        lastActivityTimestamp = INVALID_TIMESTAMP
    }

    companion object {
        const val SESSION_DURATION_MS: Long = 120_000L // 2 minutes
        private const val INVALID_TIMESTAMP: Long = -1L
    }
}
