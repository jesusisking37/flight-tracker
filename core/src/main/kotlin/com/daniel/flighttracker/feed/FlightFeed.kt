package com.daniel.flighttracker.feed

import com.daniel.flighttracker.data.BoundingBox
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.FlightSource
import com.daniel.flighttracker.data.RateLimitedException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The latest result of polling. [flights] keeps the last good data while [error] is set. */
data class FeedState(
    val flights: List<Flight> = emptyList(),
    val remainingCredits: Int? = null,
    val error: String? = null
)

/**
 * Polls a [FlightSource] again and again and publishes the result as [state].
 * Run it from a coroutine ([run] never returns; cancel the coroutine to stop it).
 */
class FlightFeed(
    private val source: FlightSource,
    private val area: () -> BoundingBox,
    private val intervalSeconds: () -> Int
) {
    private val _state = MutableStateFlow(FeedState())
    val state: StateFlow<FeedState> = _state.asStateFlow()

    suspend fun run(): Nothing {
        while (true) {
            delay(pollOnce())
        }
    }

    /** One poll. Returns how long to wait before the next one. */
    internal suspend fun pollOnce(): Long {
        val box = area()
        val baseMs = (intervalSeconds() * 1000L).coerceAtLeast(PollPolicy.MIN_INTERVAL_MS)
        return try {
            val result = source.fetchFlights(box)
            _state.value = FeedState(result.flights, result.remainingCredits, error = null)
            PollPolicy.nextDelayMs(result.remainingCredits, PollPolicy.creditsPerPoll(box), baseMs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RateLimitedException) {
            _state.update { it.copy(error = "OpenSky rate limit hit — slowing down") }
            PollPolicy.rateLimitDelayMs(e.retryAfterSeconds)
        } catch (e: Exception) {
            _state.update { it.copy(error = e.message ?: "Could not fetch flights") }
            baseMs
        }
    }
}
