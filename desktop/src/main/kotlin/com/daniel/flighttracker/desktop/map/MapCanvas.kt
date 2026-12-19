package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.rememberTextMeasurer
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.geo.HitTest
import com.daniel.flighttracker.geo.MapItem
import kotlin.math.abs

private const val HIT_RADIUS_PX = 24.0
private const val SCROLL_ZOOM_COOLDOWN_MS = 150L
private const val SCROLL_PAN_FRACTION = 0.03

/**
 * The map itself: tiles, grid, aircraft and labels drawn on one canvas, plus mouse handling.
 *
 * [items] is already filtered and clustered, so drawing only has to project and paint.
 */
@Composable
fun MapCanvas(
    mapState: MapState,
    tiles: TileProvider,
    items: List<MapItem>,
    settings: Settings,
    selectedIcao: String?,
    onSelect: (Flight) -> Unit,
    onBackgroundTap: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val placeholder = if (scheme.surface.luminance() < 0.5f) Color(0xFF1E222A) else Color(0xFFDDE1E7)
    val gridColor = scheme.primary.copy(alpha = 0.16f)
    val colors = remember(
        scheme.primary, scheme.onPrimary, scheme.onSurfaceVariant,
        settings.customMarkerColors, settings.airborneColor, settings.groundColor
    ) {
        MarkerColors(
            airborne = if (settings.customMarkerColors) Color(settings.airborneColor) else scheme.primary,
            ground = if (settings.customMarkerColors) Color(settings.groundColor) else scheme.onSurfaceVariant,
            groupFill = scheme.primary,
            groupText = scheme.onPrimary
        )
    }

    val latestItems by rememberUpdatedState(items)
    val latestSettings by rememberUpdatedState(settings)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestOnBackgroundTap by rememberUpdatedState(onBackgroundTap)

    val listener = remember(mapState, focusRequester) {
        object : MapGestureListener {
            private var lastScrollZoomAt = 0L

            override fun onPress() {
                focusRequester.requestFocus()
            }

            override fun onPan(dx: Double, dy: Double) {
                mapState.pan(dx, dy)
            }

            override fun onTap(x: Double, y: Double, isDoubleClick: Boolean) {
                if (isDoubleClick && latestSettings.doubleTapZoom) {
                    mapState.zoomAt(1, x, y)
                    return
                }
                val radius = HIT_RADIUS_PX * latestSettings.markerScale.coerceAtLeast(1f)
                when (val hit = HitTest.find(latestItems, mapState.viewport, x, y, radius)) {
                    is MapItem.Plane -> latestOnSelect(hit.flight)
                    is MapItem.Group -> mapState.zoomAt(1, x, y)
                    null -> latestOnBackgroundTap()
                }
            }

            override fun onScroll(deltaX: Float, deltaY: Float, x: Float, y: Float) {
                if (!latestSettings.scrollZoom) return
                val direction = if (latestSettings.invertScrollZoom) -1 else 1
                if (abs(deltaX) > abs(deltaY)) {
                    mapState.pan(-deltaX * direction * mapState.viewport.width * SCROLL_PAN_FRACTION, 0.0)
                    return
                }
                // A touchpad sends many small scroll events; zoom one level per short interval.
                val now = System.currentTimeMillis()
                if (now - lastScrollZoomAt < SCROLL_ZOOM_COOLDOWN_MS) return
                lastScrollZoomAt = now
                mapState.zoomAt(direction * (if (deltaY > 0) 1 else -1), x.toDouble(), y.toDouble())
            }
        }
    }

    Canvas(
        modifier = modifier
            .onSizeChanged { mapState.resize(it.width.toDouble(), it.height.toDouble()) }
            .mapGestures(listener)
    ) {
        val viewport = mapState.viewport
        drawTiles(viewport, tiles, placeholder)
        if (settings.showGrid) drawGrid(viewport, gridColor)
        drawMapItems(viewport, items, settings, selectedIcao, colors, measurer)
        if (settings.showAircraftLabels) drawAircraftLabels(viewport, items, measurer)
        drawSelectionLabel(viewport, items, selectedIcao, measurer)
    }
}
