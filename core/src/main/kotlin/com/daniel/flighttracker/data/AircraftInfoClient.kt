package com.daniel.flighttracker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request

/** airplanes.live aircraft database. */
class AircraftInfoClient : AircraftLookup {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun lookup(icao24: String): AircraftMetadata? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.airplanes.live/v2/icao/$icao24")
            .get()
            .header("User-Agent", "OpenSkyTracker/1.0")
            .build()
        parse(icao24, Http.getString(request, "Aircraft DB"))
    }

    private fun parse(icao24: String, body: String): AircraftMetadata? = try {
        val first = (json.parseToJsonElement(body).jsonObject["ac"] as? JsonArray)
            ?.firstOrNull() as? JsonObject
        first?.let {
            AircraftMetadata(
                icao24 = icao24,
                registration = it.text("r"),
                typeCode = it.text("t"),
                model = it.text("desc"),
                operator = it.text("op")
            )
        }
    } catch (e: Exception) {
        null
    }

    private fun JsonObject.text(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
}
