package com.daniel.flighttracker.data

import java.io.IOException

/** Anything that can deliver a list of flights for an area. */
fun interface FlightSource {
    suspend fun fetchFlights(bbox: BoundingBox?): PollResult
}

/** Looks up what kind of aircraft a transponder code belongs to. */
fun interface AircraftLookup {
    suspend fun lookup(icao24: String): AircraftMetadata?
}

/** A non-2xx answer from a web service. */
open class HttpStatusException(val code: Int, message: String) : IOException(message)

/** Thrown when OpenSky answers 429. */
class RateLimitedException(val retryAfterSeconds: Int?) : IOException("OpenSky rate limited")
