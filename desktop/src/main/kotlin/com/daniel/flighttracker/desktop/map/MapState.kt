package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.geo.Viewport
import kotlin.math.roundToInt

/** The map position as Compose state; every change is a new immutable [Viewport]. */
class MapState(initial: Viewport) {
    var viewport by mutableStateOf(initial)
        private set

    fun resize(width: Double, height: Double) { viewport = viewport.resized(width, height) }
    fun pan(dx: Double, dy: Double) { viewport = viewport.panned(dx, dy) }
    fun zoomAt(levels: Int, x: Double, y: Double) { viewport = viewport.zoomedAt(levels, x, y) }
    fun zoomAtCenter(levels: Int) { viewport = viewport.zoomedAtCenter(levels) }
    fun goTo(lat: Double, lon: Double, zoom: Int) { viewport = viewport.lookingAt(lat, lon, zoom) }
}

/** Where the map opens, and where the Home key returns to. */
fun Settings.startViewport(): Viewport = Viewport(
    centerLat = startLat,
    centerLon = startLon,
    zoom = startZoom.roundToInt().coerceIn(Viewport.MIN_ZOOM, Viewport.MAX_ZOOM)
)
