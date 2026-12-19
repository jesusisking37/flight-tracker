package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.key
import com.daniel.flighttracker.data.Http
import com.daniel.flighttracker.data.MapStyle
import com.daniel.flighttracker.geo.TileCoord
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Request

private const val MAX_PARALLEL_DOWNLOADS = 4
private const val MAX_CACHED_TILES = 384          // ~100 MB of decoded images at most
private const val RETRY_DELAY_MS = 30_000L
private const val LOWEST_FALLBACK_ZOOM = 2
private const val USER_AGENT =
    "FlightTrackerDesktop/1.0 (flight tracker hobby app; https://github.com/jesusisking37/flight-tracker)"
private const val REFERER = "https://github.com/jesusisking37/flight-tracker"

/** Downloads map tiles (street or satellite) and keeps the most recent ones in memory. */
class TileProvider(private val style: () -> MapStyle) {
    private data class TileKey(val style: MapStyle, val z: Int, val x: Int, val y: Int)

    private val cache = mutableStateMapOf<TileKey, ImageBitmap>()
    private val loadOrder = ArrayDeque<TileKey>()          // oldest first; only touched by the UI thread
    private val inFlight = ConcurrentHashMap.newKeySet<TileKey>()
    private val failedAt = ConcurrentHashMap<TileKey, Long>()
    private val downloadLimit = Semaphore(MAX_PARALLEL_DOWNLOADS)

    private fun key(z: Int, x: Int, y: Int) = TileKey(style(), z, x, y)

    fun cached(z: Int, x: Int, y: Int): ImageBitmap? = cache[key(z, x, y)]

    /** A blurry stand-in: the closest zoomed-out tile we already have, with its coordinates. */
    fun nearestCachedAncestor(tile: TileCoord): Pair<TileCoord, ImageBitmap>? {
        var z = tile.z
        var x = tile.x
        var y = tile.y
        while (z > LOWEST_FALLBACK_ZOOM) {
            z--
            x = x shr 1
            y = y shr 1
            cached(z, x, y)?.let { return TileCoord(z, x, y) to it }
        }
        return null
    }

    fun needsLoad(tile: TileCoord): Boolean {
        val k = key(tile.z, tile.x, tile.y)
        if (cache.containsKey(k) || k in inFlight) return false
        val failed = failedAt[k] ?: return true
        return System.currentTimeMillis() - failed >= RETRY_DELAY_MS
    }

    suspend fun load(tile: TileCoord) {
        val k = key(tile.z, tile.x, tile.y)
        if (!inFlight.add(k)) return
        try {
            val bitmap = downloadLimit.withPermit { withContext(Dispatchers.IO) { fetch(k) } }
            if (bitmap != null) {
                store(k, bitmap)
            } else {
                failedAt[k] = System.currentTimeMillis()
            }
        } finally {
            inFlight.remove(k)
        }
    }

    private fun store(k: TileKey, bitmap: ImageBitmap) {
        cache[k] = bitmap
        loadOrder.addLast(k)
        while (loadOrder.size > MAX_CACHED_TILES) cache.remove(loadOrder.removeFirst())
    }

    private fun fetch(k: TileKey): ImageBitmap? {
        val url = when (k.style) {
            MapStyle.STREET -> "https://tile.openstreetmap.org/${k.z}/${k.x}/${k.y}.png"
            MapStyle.SATELLITE ->
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/${k.z}/${k.y}/${k.x}"
        }
        val request = Request.Builder()
            .url(url)
            .get()
            .header("User-Agent", USER_AGENT)
            .header("Referer", REFERER)
            .build()
        return try {
            Http.client.newCall(request).execute().use { response ->
                val bytes = if (response.isSuccessful) response.body?.bytes() else null
                bytes?.let { ImageIO.read(ByteArrayInputStream(it))?.toComposeImageBitmap() }
            }
        } catch (e: IOException) {
            null
        }
    }
}
