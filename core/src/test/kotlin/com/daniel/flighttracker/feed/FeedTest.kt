package com.daniel.flighttracker.feed

import com.daniel.flighttracker.data.AircraftLookup
import com.daniel.flighttracker.data.AircraftMetadata
import com.daniel.flighttracker.data.AircraftMetadataStore
import com.daniel.flighttracker.data.BoundingBox
import com.daniel.flighttracker.data.FlightSource
import com.daniel.flighttracker.data.HttpStatusException
import com.daniel.flighttracker.data.PollResult
import com.daniel.flighttracker.data.RateLimitedException
import com.daniel.flighttracker.flight
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PollPolicyTest {
    private fun box(lat: Double, lon: Double) = BoundingBox(lat, 0.0, lon, 0.0)

    @Test
    fun biggerAreasCostMoreCredits() {
        assertEquals(1, PollPolicy.creditsPerPoll(box(5.0, 5.0)))
        assertEquals(2, PollPolicy.creditsPerPoll(box(10.0, 10.0)))
        assertEquals(3, PollPolicy.creditsPerPoll(box(20.0, 20.0)))
        assertEquals(4, PollPolicy.creditsPerPoll(box(60.0, 60.0)))
    }

    @Test
    fun slowsDownWhenCreditsRunLow() {
        assertEquals(10_000L, PollPolicy.nextDelayMs(null, 2, 5_000))
        assertEquals(10_000L, PollPolicy.nextDelayMs(500, 2, 5_000))
        assertEquals(15_000L, PollPolicy.nextDelayMs(39, 1, 5_000))
        assertEquals(30_000L, PollPolicy.nextDelayMs(14, 1, 5_000))
        assertEquals(60_000L, PollPolicy.nextDelayMs(4, 1, 5_000))
    }

    @Test
    fun rateLimitWaitsAtLeastAMinute() {
        assertEquals(60_000L, PollPolicy.rateLimitDelayMs(null))
        assertEquals(60_000L, PollPolicy.rateLimitDelayMs(5))
        assertEquals(120_000L, PollPolicy.rateLimitDelayMs(120))
    }
}

class FlightFeedTest {
    private val area = BoundingBox(51.0, 50.0, 11.0, 10.0)

    @Test
    fun publishesFlightsAndCredits() = runBlocking {
        val feed = FlightFeed({ PollResult(listOf(flight("a")), 123, null) }, { area }, { 5 })
        val wait = feed.pollOnce()
        assertEquals(listOf("a"), feed.state.value.flights.map { it.icao24 })
        assertEquals(123, feed.state.value.remainingCredits)
        assertNull(feed.state.value.error)
        assertEquals(5_000L, wait)
    }

    @Test
    fun keepsOldFlightsWhenARequestFails() = runBlocking {
        var fail = false
        val feed = FlightFeed(
            {
                if (fail) throw IOException("offline")
                PollResult(listOf(flight("a")), 100, null)
            },
            { area }, { 5 }
        )
        feed.pollOnce()
        fail = true
        val wait = feed.pollOnce()
        assertEquals("offline", feed.state.value.error)
        assertEquals(1, feed.state.value.flights.size)
        assertEquals(5_000L, wait)
    }

    @Test
    fun rateLimitBacksOff() = runBlocking {
        val feed = FlightFeed({ throw RateLimitedException(90) }, { area }, { 5 })
        val wait = feed.pollOnce()
        assertNotNull(feed.state.value.error)
        assertEquals(90_000L, wait)
    }

    @Test
    fun neverPollsFasterThanTheMinimum() = runBlocking {
        val feed = FlightFeed({ throw IOException("x") }, { area }, { 0 })
        assertEquals(PollPolicy.MIN_INTERVAL_MS, feed.pollOnce())
    }
}

class AircraftMetadataStoreTest {
    private fun meta(id: String) = AircraftMetadata(id, "REG-$id", "A320", "Airbus", "Op")

    @Test
    fun looksEachAircraftUpOnlyOnce() = runBlocking {
        val calls = mutableListOf<String>()
        val store = AircraftMetadataStore(
            AircraftLookup { calls.add(it); meta(it) }, spacingMs = 0
        )
        val flights = listOf(flight("a"), flight("a"), flight("b"))
        store.prefetch(flights)
        store.prefetch(flights)
        assertEquals(listOf("a", "b"), calls)
        assertEquals("REG-a", store.get("a")?.registration)
    }

    @Test
    fun respectsTheBatchLimit() = runBlocking {
        val calls = mutableListOf<String>()
        val store = AircraftMetadataStore(AircraftLookup { calls.add(it); meta(it) }, spacingMs = 0)
        store.prefetch((1..10).map { flight("id$it") }, maxPerCycle = 3)
        assertEquals(3, calls.size)
    }

    @Test
    fun unknownAircraftAreNotRetriedImmediately() = runBlocking {
        var calls = 0
        var now = 1_000_000L
        val store = AircraftMetadataStore(
            AircraftLookup { calls++; null }, clock = { now }, spacingMs = 0
        )
        store.prefetch(listOf(flight("a")))
        store.prefetch(listOf(flight("a")))
        assertEquals(1, calls)
        now += 11 * 60_000L
        store.prefetch(listOf(flight("a")))
        assertEquals(2, calls)
    }

    @Test
    fun rateLimitStopsTheWholeBatch() = runBlocking {
        var calls = 0
        val store = AircraftMetadataStore(
            AircraftLookup { calls++; throw HttpStatusException(429, "Aircraft DB HTTP 429") },
            spacingMs = 0
        )
        store.prefetch(listOf(flight("a"), flight("b"), flight("c")))
        assertEquals(1, calls)
        store.prefetch(listOf(flight("b")))
        assertEquals(1, calls)
        assertNull(store.get("a"))
    }
}
