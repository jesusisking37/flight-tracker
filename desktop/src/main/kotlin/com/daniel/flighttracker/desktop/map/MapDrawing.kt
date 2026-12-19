package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.geo.MapItem
import com.daniel.flighttracker.geo.TileCoord
import com.daniel.flighttracker.geo.Viewport
import kotlin.math.floor
import kotlin.math.roundToInt

private const val TILE_PX = 256
private const val OFFSCREEN_MARGIN = 40f
private const val MAX_LABELS = 120
private const val LABEL_MIN_ZOOM = 7
private const val HIGHLIGHT_RADIUS = 18f

/** The colors used for markers, worked out once per frame instead of once per aircraft. */
internal class MarkerColors(
    val airborne: Color,
    val ground: Color,
    val groupFill: Color,
    val groupText: Color
)

/** Draws the map tiles: blurry stand-ins first (for tiles still loading), sharp tiles on top. */
internal fun DrawScope.drawTiles(viewport: Viewport, tiles: TileProvider, placeholder: Color) {
    val left = viewport.viewLeft
    val top = viewport.viewTop
    val visible = viewport.visibleTiles()

    val drawnAncestors = HashSet<TileCoord>()
    for (tile in visible) {
        if (tiles.cached(tile.z, tile.x, tile.y) != null) continue
        val standIn = tiles.nearestCachedAncestor(tile)
        if (standIn == null) {
            drawRect(
                color = placeholder,
                topLeft = Offset(
                    (tile.x * Viewport.TILE_SIZE - left).toFloat(),
                    (tile.y * Viewport.TILE_SIZE - top).toFloat()
                ),
                size = Size(TILE_PX.toFloat(), TILE_PX.toFloat())
            )
            continue
        }
        val (ancestor, bitmap) = standIn
        if (!drawnAncestors.add(ancestor)) continue
        val span = Viewport.TILE_SIZE * (1 shl (tile.z - ancestor.z))
        drawImage(
            image = bitmap,
            dstOffset = IntOffset(
                (ancestor.x * span - left).roundToInt(),
                (ancestor.y * span - top).roundToInt()
            ),
            dstSize = IntSize(span.roundToInt() + 1, span.roundToInt() + 1)
        )
    }

    for (tile in visible) {
        val bitmap = tiles.cached(tile.z, tile.x, tile.y) ?: continue
        drawImage(
            image = bitmap,
            dstOffset = IntOffset(
                (tile.x * Viewport.TILE_SIZE - left).roundToInt(),
                (tile.y * Viewport.TILE_SIZE - top).roundToInt()
            ),
            // One extra pixel hides hairline gaps between neighbouring tiles.
            dstSize = IntSize(TILE_PX + 1, TILE_PX + 1)
        )
    }
}

/** Latitude / longitude lines, spaced wider the further out you are zoomed. */
internal fun DrawScope.drawGrid(viewport: Viewport, color: Color) {
    val step = when {
        viewport.zoom >= 10 -> 1.0
        viewport.zoom >= 8 -> 2.0
        viewport.zoom >= 6 -> 5.0
        viewport.zoom >= 4 -> 10.0
        else -> 20.0
    }
    val lonEnd = viewport.worldXToLon(viewport.viewLeft + viewport.width)
    var lon = floor(viewport.worldXToLon(viewport.viewLeft) / step) * step
    while (lon <= lonEnd) {
        val x = viewport.screenX(lon).toFloat()
        drawLine(color, Offset(x, 0f), Offset(x, size.height), 1f)
        lon += step
    }
    val latTop = viewport.worldYToLat(viewport.viewTop)
    var lat = floor(viewport.worldYToLat(viewport.viewTop + viewport.height) / step) * step
    while (lat <= latTop) {
        val y = viewport.screenY(lat).toFloat()
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1f)
        lat += step
    }
}

/** Draws every aircraft and group marker that is on (or just off) the screen. */
internal fun DrawScope.drawMapItems(
    viewport: Viewport,
    items: List<MapItem>,
    settings: Settings,
    selectedIcao: String?,
    colors: MarkerColors,
    measurer: TextMeasurer
) {
    val scale = settings.markerScale.coerceIn(Settings.MIN_MARKER_SCALE, Settings.MAX_MARKER_SCALE)
    for (item in items) {
        val x = viewport.screenX(item.lon).toFloat()
        val y = viewport.screenY(item.lat).toFloat()
        if (x < -OFFSCREEN_MARGIN || x > size.width + OFFSCREEN_MARGIN) continue
        if (y < -OFFSCREEN_MARGIN || y > size.height + OFFSCREEN_MARGIN) continue
        when (item) {
            is MapItem.Plane -> drawPlane(item.flight, Offset(x, y), scale, settings, item.flight.icao24 == selectedIcao, colors)
            is MapItem.Group -> drawGroup(item.count, Offset(x, y), scale, colors, measurer)
        }
    }
}

private fun DrawScope.drawPlane(
    flight: Flight,
    at: Offset,
    scale: Float,
    settings: Settings,
    selected: Boolean,
    colors: MarkerColors
) {
    val fill = if (flight.onGround) colors.ground else colors.airborne
    if (selected) {
        val radius = HIGHLIGHT_RADIUS * scale
        drawCircle(color = fill.copy(alpha = 0.25f), radius = radius, center = at)
        drawCircle(color = fill, radius = radius, center = at, style = Stroke(2f))
    }
    drawMarker(
        icon = settings.aircraftIcon,
        at = at,
        sizePx = (if (selected) 30f else 22f) * scale,
        headingDeg = (flight.heading ?: 0.0).toFloat(),
        fill = fill,
        outline = Color.Black.copy(alpha = 0.6f)
    )
}

private fun DrawScope.drawGroup(count: Int, at: Offset, scale: Float, colors: MarkerColors, measurer: TextMeasurer) {
    val radius = 17f * scale
    drawCircle(color = colors.groupFill, radius = radius, center = at)
    drawCircle(color = colors.groupText, radius = radius, center = at, style = Stroke(2f))
    val label = if (count > 999) "999+" else count.toString()
    val layout = measurer.measure(
        label,
        TextStyle(color = colors.groupText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    )
    drawText(
        textLayoutResult = layout,
        color = colors.groupText,
        topLeft = Offset(at.x - layout.size.width / 2f, at.y - layout.size.height / 2f)
    )
}

/** Callsign tags under the aircraft; they fade in as you zoom in past [LABEL_MIN_ZOOM]. */
internal fun DrawScope.drawAircraftLabels(viewport: Viewport, items: List<MapItem>, measurer: TextMeasurer) {
    if (viewport.zoom < LABEL_MIN_ZOOM) return
    val alpha = ((viewport.zoom - LABEL_MIN_ZOOM) / 2f).coerceIn(0f, 1f)
    if (alpha <= 0f) return
    val style = TextStyle(color = Color.White.copy(alpha = alpha), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    var drawn = 0
    for (item in items) {
        if (drawn >= MAX_LABELS) break
        if (item !is MapItem.Plane || item.flight.onGround) continue
        val callsign = item.flight.callsign?.trim()
        if (callsign.isNullOrBlank()) continue
        val x = viewport.screenX(item.lon).toFloat()
        val y = viewport.screenY(item.lat).toFloat()
        if (x < -60f || x > size.width + 60f || y < -20f || y > size.height + 60f) continue

        val layout = measurer.measure(callsign, style)
        val boxW = layout.size.width + 12f
        val boxH = layout.size.height + 6f
        val boxX = x - boxW / 2f
        val boxY = y + 20f
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.55f * alpha),
            topLeft = Offset(boxX, boxY),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawText(textLayoutResult = layout, color = Color.White.copy(alpha = alpha), topLeft = Offset(boxX + 6f, boxY + 3f))
        drawn++
    }
}

/** The callsign tag next to the selected aircraft. */
internal fun DrawScope.drawSelectionLabel(
    viewport: Viewport,
    items: List<MapItem>,
    selectedIcao: String?,
    measurer: TextMeasurer
) {
    if (selectedIcao == null) return
    val plane = items.firstOrNull { it is MapItem.Plane && it.flight.icao24 == selectedIcao } as? MapItem.Plane
        ?: return
    val x = viewport.screenX(plane.lon).toFloat()
    val y = viewport.screenY(plane.lat).toFloat()
    val text = plane.flight.callsign?.takeIf { it.isNotBlank() } ?: plane.flight.icao24.uppercase()
    val layout = measurer.measure(
        text,
        TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    )
    drawRoundRect(
        color = Color(0xCC000000),
        topLeft = Offset(x + 12f, y - 14f),
        size = Size(layout.size.width + 16f, layout.size.height + 10f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawText(textLayoutResult = layout, color = Color.White, topLeft = Offset(x + 20f, y - 10f))
}
