package com.daniel.flighttracker.geo

import com.daniel.flighttracker.data.AircraftMetadata
import com.daniel.flighttracker.flight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FlightFilterTest {
    private val meta = AircraftMetadata("abc123", "D-AIAB", "A320", "Airbus A320", "Lufthansa")

    @Test
    fun searchLooksAtAllFieldsAndIgnoresCase() {
        val f = flight("abc123", callsign = "DLH123")
        assertTrue(FlightFilter.matches(f, "dlh", meta))
        assertTrue(FlightFilter.matches(f, "ABC1", meta))
        assertTrue(FlightFilter.matches(f, "d-aiab", meta))
        assertTrue(FlightFilter.matches(f, "lufthansa", meta))
        assertFalse(FlightFilter.matches(f, "ryanair", meta))
        assertTrue(FlightFilter.matches(f, "   ", null))
    }

    @Test
    fun everyWordMustMatchSomewhere() {
        val f = flight("abc123", callsign = "DLH123")
        assertTrue(FlightFilter.matches(f, "dlh airbus", meta))
        assertFalse(FlightFilter.matches(f, "dlh boeing", meta))
    }

    @Test
    fun groundTrafficNeedsZoomOrSearch() {
        val air = flight("air", onGround = false)
        val gnd = flight("gnd", onGround = true, callsign = "TAXI1")
        val all = listOf(air, gnd)
        fun ids(zoom: Int, q: String = "", ground: Boolean = true) =
            FlightFilter.visible(all, q, zoom, ground, 100) { null }.map { it.icao24 }

        assertEquals(listOf("air"), ids(zoom = 5))
        assertEquals(listOf("air", "gnd"), ids(zoom = 6))
        assertEquals(listOf("gnd"), ids(zoom = 5, q = "taxi"))
        assertEquals(listOf("air"), ids(zoom = 9, ground = false))
    }

    @Test
    fun flightsWithoutPositionAreNeverShown() {
        val none = flight("x", lat = null, lon = null)
        assertTrue(FlightFilter.visible(listOf(none), "", 9, true, 100) { null }.isEmpty())
    }

    @Test
    fun limitKeepsAirborneFirstThenFastest() {
        val flights = listOf(
            flight("ground-fast", onGround = true, velocity = 300.0),
            flight("slow", velocity = 50.0),
            flight("fast", velocity = 250.0),
            flight("medium", velocity = 150.0)
        )
        val shown = FlightFilter.visible(flights, "", zoom = 8, showGround = true, maxFlights = 2) { null }
        assertEquals(listOf("fast", "medium"), shown.map { it.icao24 })
    }
}
