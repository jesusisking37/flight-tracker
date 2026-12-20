package com.daniel.flighttracker.feed

import com.daniel.flighttracker.data.BoundingBox
import kotlin.math.abs

/** How often to ask OpenSky for flights without burning through the daily credits. */
object PollPolicy {
    const val MIN_INTERVAL_MS = 2_000L
    private const val RATE_LIMIT_MIN_WAIT_MS = 60_000L

    /** Bigger areas cost more OpenSky credits per request. */
    fun creditsPerPoll(bbox: BoundingBox): Int {
        val area = abs(bbox.latMax - bbox.latMin) * abs(bbox.lonMax - bbox.lonMin)
        return when {
            area <= 25 -> 1
            area <= 100 -> 2
            area <= 400 -> 3
            else -> 4
        }
    }

    /** Waits longer when the user's own interval would be expensive or credits are running low. */
    fun nextDelayMs(remainingCredits: Int?, creditsPerPoll: Int, baseIntervalMs: Long): Long {
        val base = baseIntervalMs * creditsPerPoll
        return when {
            remainingCredits == null -> base
            remainingCredits < 5 -> 60_000L
            remainingCredits < 15 -> 30_000L
            remainingCredits < 40 -> 15_000L
            else -> base
        }
    }

    fun rateLimitDelayMs(retryAfterSeconds: Int?): Long =
        ((retryAfterSeconds ?: 60) * 1000L).coerceAtLeast(RATE_LIMIT_MIN_WAIT_MS)
}
