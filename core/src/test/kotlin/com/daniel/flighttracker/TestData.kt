package com.daniel.flighttracker

import com.daniel.flighttracker.data.Flight

fun flight(
    icao: String = "abc123",
    callsign: String? = "TEST1",
    lat: Double? = 50.0,
    lon: Double? = 10.0,
    onGround: Boolean = false,
    velocity: Double? = 200.0
) = Flight(
    icao24 = icao, callsign = callsign, originCountry = "Testland",
    longitude = lon, latitude = lat, baroAltitude = 10_000.0, onGround = onGround,
    velocity = velocity, heading = 90.0, verticalRate = 0.0, geoAltitude = 10_100.0
)
