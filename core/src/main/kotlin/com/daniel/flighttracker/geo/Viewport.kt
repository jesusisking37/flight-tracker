package com.daniel.flighttracker.geo

import com.daniel.flighttracker.data.BoundingBox
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sinh
import kotlin.math.tan

data class LatLon(val lat: Double, val lon: Double)

data class TileCoord(val z: Int, val x: Int, val y: Int)

/**
 * What part of the world map is on screen: a center point, a whole-number zoom
 * level and the pixel size of the window (standard web-mercator maths).
 *
 * It is immutable: every move ([panned], [zoomedAt], ...) returns a new Viewport,
 * which keeps the maths easy to test and the UI state a single value.
 */
data class Viewport(
    val centerLat: Double = 50.0,
    val centerLon: Double = 10.0,
    val zoom: Int = 5,
    val width: Double = 800.0,
    val height: Double = 600.0
) {
    val worldSize: Double get() = TILE_SIZE * (1L shl zoom).toDouble()

    private val centerWorldX: Double get() = lonToWorldX(centerLon)
    private val centerWorldY: Double get() = latToWorldY(centerLat)

    /** World-pixel position of the left edge / top edge of the screen. */
    val viewLeft: Double get() = centerWorldX - width / 2.0
    val viewTop: Double get() = centerWorldY - height / 2.0

    fun lonToWorldX(lon: Double): Double = (lon + 180.0) / 360.0 * worldSize

    fun latToWorldY(lat: Double): Double {
        val rad = lat.coerceIn(-MAX_LAT, MAX_LAT) * PI / 180.0
        return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * worldSize
    }

    fun worldXToLon(x: Double): Double = x / worldSize * 360.0 - 180.0

    fun worldYToLat(y: Double): Double {
        val n = PI * (1.0 - 2.0 * y / worldSize)
        return Math.toDegrees(atan(sinh(n)))
    }

    /** Screen position of a map coordinate. */
    fun screenX(lon: Double): Double = lonToWorldX(lon) - viewLeft
    fun screenY(lat: Double): Double = latToWorldY(lat) - viewTop

    fun toLatLon(screenX: Double, screenY: Double): LatLon =
        LatLon(worldYToLat(viewTop + screenY), worldXToLon(viewLeft + screenX))

    fun resized(newWidth: Double, newHeight: Double): Viewport =
        if (newWidth == width && newHeight == height) this
        else copy(width = newWidth, height = newHeight)

    /** Moves the map by [dx]/[dy] screen pixels (positive = view moves right/down). */
    fun panned(dx: Double, dy: Double): Viewport = centeredOnWorld(
        clampX(centerWorldX + dx),
        clampY(centerWorldY + dy)
    )

    /** Zooms by [levels] whole levels, keeping the point under ([sx], [sy]) fixed. */
    fun zoomedAt(levels: Int, sx: Double, sy: Double): Viewport {
        val newZoom = (zoom + levels).coerceIn(MIN_ZOOM, MAX_ZOOM)
        if (newZoom == zoom) return this
        val anchorLon = worldXToLon(viewLeft + sx).coerceIn(-180.0, 180.0)
        val anchorLat = worldYToLat(viewTop + sy).coerceIn(-MAX_LAT, MAX_LAT)
        val zoomed = copy(zoom = newZoom)
        return zoomed.centeredOnWorld(
            zoomed.clampX(zoomed.lonToWorldX(anchorLon) - (sx - width / 2.0)),
            zoomed.clampY(zoomed.latToWorldY(anchorLat) - (sy - height / 2.0))
        )
    }

    fun zoomedAtCenter(levels: Int): Viewport = zoomedAt(levels, width / 2.0, height / 2.0)

    fun lookingAt(lat: Double, lon: Double, zoom: Int): Viewport =
        copy(centerLat = lat, centerLon = lon, zoom = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM))

    /** The map tiles needed to cover the screen. */
    fun visibleTiles(): List<TileCoord> {
        val left = floor(viewLeft / TILE_SIZE).toInt().coerceAtLeast(0)
        val top = floor(viewTop / TILE_SIZE).toInt().coerceAtLeast(0)
        val last = (1 shl zoom) - 1
        val right = floor((viewLeft + width) / TILE_SIZE).toInt().coerceAtMost(last)
        val bottom = floor((viewTop + height) / TILE_SIZE).toInt().coerceAtMost(last)
        val tiles = ArrayList<TileCoord>(maxOf(0, (right - left + 1) * (bottom - top + 1)))
        for (x in left..right) for (y in top..bottom) tiles.add(TileCoord(zoom, x, y))
        return tiles
    }

    /** The lat/lon rectangle that is currently on screen. */
    fun boundingBox(): BoundingBox {
        val a = toLatLon(0.0, 0.0)
        val b = toLatLon(width, height)
        return BoundingBox(
            latMax = maxOf(a.lat, b.lat),
            latMin = minOf(a.lat, b.lat),
            lonMax = maxOf(a.lon, b.lon),
            lonMin = minOf(a.lon, b.lon)
        )
    }

    private fun centeredOnWorld(x: Double, y: Double): Viewport =
        copy(centerLat = worldYToLat(y), centerLon = worldXToLon(x))

    private fun clampX(x: Double): Double = clampAxis(x, width)
    private fun clampY(y: Double): Double = clampAxis(y, height)

    /** Keeps the screen inside the world; if the world is smaller than the screen, centers it. */
    private fun clampAxis(center: Double, viewSize: Double): Double {
        val half = viewSize / 2.0
        val max = worldSize - half
        return if (max > half) center.coerceIn(half, max) else worldSize / 2.0
    }

    companion object {
        const val TILE_SIZE = 256.0
        const val MIN_ZOOM = 3
        const val MAX_ZOOM = 19
        const val MAX_LAT = 85.0511
    }
}
