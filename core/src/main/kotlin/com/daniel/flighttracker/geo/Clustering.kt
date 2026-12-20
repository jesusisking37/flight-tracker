package com.daniel.flighttracker.geo

import com.daniel.flighttracker.data.Flight
import kotlin.math.hypot
import kotlin.math.pow

/** One thing to draw on the map: a single aircraft, or a group of nearby ones. */
sealed interface MapItem {
    val lat: Double
    val lon: Double

    data class Plane(val flight: Flight, override val lat: Double, override val lon: Double) : MapItem
    data class Group(override val lat: Double, override val lon: Double, val count: Int) : MapItem
}

object Clustering {

    /** Size of one clustering cell in degrees: roughly a fixed number of screen pixels. */
    fun cellDegrees(zoom: Int): Double {
        val px = when {
            zoom <= 3 -> 140.0
            zoom <= 6 -> 90.0
            else -> 64.0
        }
        return px * 360.0 / (256.0 * 2.0.pow(zoom))
    }

    /** Every flight as its own marker (clustering switched off). */
    fun singles(flights: List<Flight>): List<MapItem> =
        flights.mapNotNull { f ->
            val lat = f.latitude ?: return@mapNotNull null
            val lon = f.longitude ?: return@mapNotNull null
            MapItem.Plane(f, lat, lon)
        }

    /** Groups flights that fall in the same grid cell; lone flights stay as planes. */
    fun cluster(flights: List<Flight>, zoom: Int): List<MapItem> {
        val cell = cellDegrees(zoom)
        val cells = LinkedHashMap<Long, Acc>()
        for (f in flights) {
            val lat = f.latitude ?: continue
            val lon = f.longitude ?: continue
            cells.getOrPut(cellKey(lat, lon, cell)) { Acc(f) }.add(lat, lon)
        }
        return cells.values.map { acc ->
            if (acc.count == 1) {
                MapItem.Plane(acc.first, acc.latSum, acc.lonSum)
            } else {
                MapItem.Group(acc.latSum / acc.count, acc.lonSum / acc.count, acc.count)
            }
        }
    }

    private fun cellKey(lat: Double, lon: Double, cell: Double): Long {
        val row = Math.round(lat / cell)
        val col = Math.round(lon / cell)
        return (row shl 32) xor (col and 0xFFFFFFFFL)
    }

    private class Acc(val first: Flight) {
        var count = 0
        var latSum = 0.0
        var lonSum = 0.0

        fun add(lat: Double, lon: Double) {
            count++
            latSum += lat
            lonSum += lon
        }
    }
}

object HitTest {
    /**
     * The marker under a click at ([x], [y]) screen pixels: the nearest aircraft within
     * [radiusPx], otherwise the nearest group within [radiusPx], otherwise null.
     */
    fun find(items: List<MapItem>, viewport: Viewport, x: Double, y: Double, radiusPx: Double): MapItem? {
        var bestPlane: MapItem.Plane? = null
        var bestPlaneDist = radiusPx
        var bestGroup: MapItem.Group? = null
        var bestGroupDist = radiusPx
        for (item in items) {
            val d = hypot(viewport.screenX(item.lon) - x, viewport.screenY(item.lat) - y)
            when (item) {
                is MapItem.Plane -> if (d <= bestPlaneDist) { bestPlane = item; bestPlaneDist = d }
                is MapItem.Group -> if (d <= bestGroupDist) { bestGroup = item; bestGroupDist = d }
            }
        }
        return bestPlane ?: bestGroup
    }
}
