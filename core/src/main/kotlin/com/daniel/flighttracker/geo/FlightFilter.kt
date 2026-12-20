package com.daniel.flighttracker.geo

import com.daniel.flighttracker.data.AircraftMetadata
import com.daniel.flighttracker.data.Flight

/** Decides which flights are shown for the current search text, zoom and limits. */
object FlightFilter {

    /** Ground traffic is only drawn when zoomed in (or when searching for it). */
    private const val GROUND_MIN_ZOOM = 6

    /**
     * True when every word of [query] appears in the callsign, transponder code,
     * registration, aircraft model or operator. An empty query matches everything.
     */
    fun matches(flight: Flight, query: String, metadata: AircraftMetadata?): Boolean {
        val words = query.trim().split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return true
        val fields = arrayOf(
            flight.callsign, flight.icao24,
            metadata?.registration, metadata?.model, metadata?.operator
        )
        return words.all { word -> fields.any { it?.contains(word, ignoreCase = true) == true } }
    }

    fun visible(
        flights: List<Flight>,
        query: String,
        zoom: Int,
        showGround: Boolean,
        maxFlights: Int,
        metadataOf: (String) -> AircraftMetadata?
    ): List<Flight> {
        val searching = query.isNotBlank()
        val groundAllowed = showGround && (zoom >= GROUND_MIN_ZOOM || searching)
        val shown = flights.filter { f ->
            f.hasPosition &&
                (!f.onGround || groundAllowed) &&
                (!searching || matches(f, query, metadataOf(f.icao24)))
        }
        if (shown.size <= maxFlights) return shown
        // Too many for the limit: keep airborne aircraft first, then the fastest ones.
        return shown
            .sortedWith(compareBy<Flight> { it.onGround }.thenByDescending { it.velocity ?: 0.0 })
            .take(maxFlights)
    }
}
