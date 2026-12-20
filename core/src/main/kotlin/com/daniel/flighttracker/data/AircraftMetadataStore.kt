package com.daniel.flighttracker.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

/**
 * Remembers aircraft details that were already looked up.
 *
 * Pass a Compose `mutableStateMapOf()` as [cache] from the UI layer if the screen
 * should redraw when a lookup finishes; the default is a plain thread-safe map.
 */
class AircraftMetadataStore(
    private val lookup: AircraftLookup,
    private val cache: MutableMap<String, AircraftMetadata> = ConcurrentHashMap(),
    private val clock: () -> Long = System::currentTimeMillis,
    private val spacingMs: Long = DEFAULT_SPACING_MS
) {
    private val failedAt = ConcurrentHashMap<String, Long>()

    fun get(icao24: String): AircraftMetadata? = cache[icao24]

    suspend fun prefetch(flights: List<Flight>, maxPerCycle: Int = 6) {
        val now = clock()
        val candidates = flights.asSequence()
            .map { it.icao24 }
            .distinct()
            .filter { it !in cache && now - (failedAt[it] ?: 0L) > COOLDOWN_MS }
            .take(maxPerCycle)
            .toList()

        for (icao in candidates) {
            try {
                val meta = lookup.lookup(icao)
                if (meta != null) cache[icao] = meta else failedAt[icao] = now
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpStatusException) {
                failedAt[icao] = now
                if (e.code == 429) {
                    // Rate limited: stop and don't retry any of this batch for a while.
                    candidates.forEach { failedAt.putIfAbsent(it, now) }
                    return
                }
            } catch (e: Exception) {
                failedAt[icao] = now
            }
            delay(spacingMs)
        }
    }

    private companion object {
        const val COOLDOWN_MS = 10 * 60_000L
        const val DEFAULT_SPACING_MS = 1_500L
    }
}
