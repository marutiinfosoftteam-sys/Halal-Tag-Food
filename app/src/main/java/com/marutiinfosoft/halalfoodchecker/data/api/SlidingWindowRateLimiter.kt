package com.marutiinfosoft.halalfoodchecker.data.api

import java.util.ArrayDeque

/**
 * Allows at most [maxCalls] calls in any [windowMillis] period (sliding window).
 * Open Food Facts asks apps to stay under 15 product requests per minute; the app uses 12.
 */
class SlidingWindowRateLimiter(
    private val maxCalls: Int = 12,
    private val windowMillis: Long = 60_000,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val calls = ArrayDeque<Long>()

    /** Records a call and returns true if it is allowed now; returns false (and records nothing) otherwise. */
    @Synchronized
    fun tryAcquire(): Boolean {
        val now = clock()
        while (calls.isNotEmpty() && now - calls.peekFirst()!! >= windowMillis) calls.removeFirst()
        if (calls.size >= maxCalls) return false
        calls.addLast(now)
        return true
    }

    /** Milliseconds until the next call would be allowed (0 if allowed now). */
    @Synchronized
    fun millisUntilNextPermit(): Long {
        val now = clock()
        while (calls.isNotEmpty() && now - calls.peekFirst()!! >= windowMillis) calls.removeFirst()
        return if (calls.size < maxCalls) 0 else (calls.peekFirst()!! + windowMillis - now).coerceAtLeast(0)
    }
}
