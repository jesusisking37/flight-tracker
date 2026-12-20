package com.daniel.flighttracker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import okhttp3.FormBody
import okhttp3.Request
import java.io.IOException

/** Gets (and caches) the OAuth token for a free OpenSky account. */
internal class OpenSkyAuth(
    private val clientId: String,
    private val clientSecret: String
) {
    private val mutex = Mutex()
    private var accessToken: String? = null
    private var expiresAtMillis = 0L

    val enabled: Boolean get() = clientId.isNotEmpty() && clientSecret.isNotEmpty()

    /** Returns a valid token, or null when running anonymously. */
    suspend fun token(): String? {
        if (!enabled) return null
        return mutex.withLock {
            val now = System.currentTimeMillis()
            val cached = accessToken
            if (cached != null && now < expiresAtMillis - EXPIRY_MARGIN_MS) return@withLock cached
            withContext(Dispatchers.IO) { login(now) }
        }
    }

    private fun login(now: Long): String? {
        val form = FormBody.Builder()
            .add("grant_type", "client_credentials")
            .add("client_id", clientId)
            .add("client_secret", clientSecret)
            .build()
        val request = Request.Builder().url(AUTH_URL).post(form).build()
        val body = try {
            Http.getString(request, "OpenSky login")
        } catch (e: HttpStatusException) {
            throw IOException("OpenSky login failed: HTTP ${e.code}", e)
        }
        val root = Json.parseToJsonElement(body).jsonObject
        val token = root["access_token"].asPrimitive()?.contentOrNull
        val expiresIn = root["expires_in"].asPrimitive()?.intOrNull ?: DEFAULT_EXPIRES_IN_S
        accessToken = token
        expiresAtMillis = now + expiresIn * 1000L
        return token
    }

    private companion object {
        const val AUTH_URL =
            "https://auth.opensky-network.org/auth/realms/opensky-network/protocol/openid-connect/token"
        const val EXPIRY_MARGIN_MS = 60_000L
        const val DEFAULT_EXPIRES_IN_S = 1800
    }
}

/** Turns the raw OpenSky `/states/all` JSON into [Flight]s. */
internal object OpenSkyParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(body: String): List<Flight> {
        val states = json.parseToJsonElement(body).jsonObject["states"] as? JsonArray
            ?: return emptyList()
        return states.mapNotNull { (it as? JsonArray)?.let(::parseRow) }
    }

    private fun parseRow(row: JsonArray): Flight? {
        val lat = row.number(LAT) ?: return null
        val lon = row.number(LON) ?: return null
        if (lat.isNaN() || lon.isNaN()) return null
        val icao = row.text(ICAO24) ?: return null
        return Flight(
            icao24 = icao,
            callsign = row.text(CALLSIGN),
            originCountry = row.text(COUNTRY),
            longitude = lon,
            latitude = lat,
            baroAltitude = row.number(BARO_ALT),
            onGround = row.text(ON_GROUND)?.toBooleanStrictOrNull() ?: false,
            velocity = row.number(VELOCITY),
            heading = row.number(HEADING),
            verticalRate = row.number(VERTICAL_RATE),
            geoAltitude = row.number(GEO_ALT)
        )
    }

    private fun JsonArray.number(i: Int): Double? = getOrNull(i).asPrimitive()?.doubleOrNull
    private fun JsonArray.text(i: Int): String? =
        getOrNull(i).asPrimitive()?.contentOrNull?.takeIf { it.isNotBlank() }

    // Column positions in an OpenSky state vector.
    private const val ICAO24 = 0
    private const val CALLSIGN = 1
    private const val COUNTRY = 2
    private const val LON = 5
    private const val LAT = 6
    private const val BARO_ALT = 7
    private const val ON_GROUND = 8
    private const val VELOCITY = 9
    private const val HEADING = 10
    private const val VERTICAL_RATE = 11
    private const val GEO_ALT = 13
}

/** A primitive JSON value, or null for missing / `null` / non-primitive elements. */
private fun JsonElement?.asPrimitive(): JsonPrimitive? =
    (this as? JsonPrimitive)?.takeUnless { it is JsonNull }

class OpenSkyClient(
    clientId: String = "",
    clientSecret: String = ""
) : FlightSource {
    private val auth = OpenSkyAuth(clientId, clientSecret)

    override suspend fun fetchFlights(bbox: BoundingBox?): PollResult {
        val token = auth.token()
        return withContext(Dispatchers.IO) {
            val request = Request.Builder().url(statesUrl(bbox)).get().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()

            Http.client.newCall(request).execute().use { response ->
                if (response.code == 429) {
                    throw RateLimitedException(
                        response.header("X-Rate-Limit-Retry-After-Seconds")?.toIntOrNull()
                    )
                }
                if (!response.isSuccessful) throw IOException("OpenSky HTTP ${response.code}")
                val remaining = response.header("X-Rate-Limit-Remaining")?.toIntOrNull()
                val body = response.body?.string() ?: throw IOException("Empty response")
                val flights = try {
                    OpenSkyParser.parse(body)
                } catch (e: Exception) {
                    throw IOException("Failed to parse OpenSky response", e)
                }
                PollResult(flights, remaining, null)
            }
        }
    }

    /** Logs in and fetches a tiny area, returning a message for the Settings screen. */
    suspend fun testConnection(): String {
        if (!auth.enabled) return "Enter both Client ID and Client Secret first."
        return try {
            auth.token() ?: return "Login failed: no token received."
            val result = fetchFlights(TEST_AREA)
            "Connected — ${result.remainingCredits ?: "?"} credits left today"
        } catch (e: RateLimitedException) {
            "Connected, but currently rate limited (wait ${e.retryAfterSeconds ?: "a bit"}s)"
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            "Login failed: ${e.message ?: "unknown error"}"
        }
    }

    private fun statesUrl(bbox: BoundingBox?): String = buildString {
        append(BASE_URL).append("/states/all")
        if (bbox != null) {
            append("?lamin=").append(bbox.latMin)
            append("&lomin=").append(bbox.lonMin)
            append("&lamax=").append(bbox.latMax)
            append("&lomax=").append(bbox.lonMax)
        }
    }

    private companion object {
        const val BASE_URL = "https://opensky-network.org/api"
        val TEST_AREA = BoundingBox(latMax = 52.51, latMin = 52.49, lonMax = 13.41, lonMin = 13.39)
    }
}
