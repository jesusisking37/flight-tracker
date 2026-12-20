package com.daniel.flighttracker.data

data class BoundingBox(
    val latMax: Double,
    val latMin: Double,
    val lonMax: Double,
    val lonMin: Double
)

data class Flight(
    val icao24: String,
    val callsign: String?,
    val originCountry: String?,
    val longitude: Double?,
    val latitude: Double?,
    val baroAltitude: Double?,
    val onGround: Boolean,
    val velocity: Double?,
    val heading: Double?,
    val verticalRate: Double?,
    val geoAltitude: Double?
) {
    val hasPosition: Boolean get() = latitude != null && longitude != null
}

data class AircraftMetadata(
    val icao24: String,
    val registration: String?,
    val typeCode: String?,
    val model: String?,
    val operator: String?
) {
    val modelLabel: String
        get() = listOfNotNull(model?.trim(), typeCode?.trim())
            .firstOrNull { it.isNotBlank() } ?: "Unknown aircraft"
}

data class PollResult(
    val flights: List<Flight>,
    val remainingCredits: Int?,
    val retryAfterSeconds: Int?
)
