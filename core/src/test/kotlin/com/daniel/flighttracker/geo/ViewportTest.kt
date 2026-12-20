package com.daniel.flighttracker.geo

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ViewportTest {
    private fun assertNear(expected: Double, actual: Double, eps: Double = 1e-6) =
        assertTrue(abs(expected - actual) < eps, "expected $expected but was $actual")

    private val view = Viewport(centerLat = 48.0, centerLon = 11.0, zoom = 7, width = 1000.0, height = 700.0)

    @Test
    fun centerIsInTheMiddleOfTheScreen() {
        assertNear(500.0, view.screenX(11.0))
        assertNear(350.0, view.screenY(48.0))
    }

    @Test
    fun screenAndLatLonConvertBothWays() {
        val p = view.toLatLon(123.0, 456.0)
        assertNear(123.0, view.screenX(p.lon), 1e-4)
        assertNear(456.0, view.screenY(p.lat), 1e-4)
    }

    @Test
    fun panMovesTheCenterTheRightWay() {
        val east = view.panned(100.0, 0.0)
        assertTrue(east.centerLon > view.centerLon)
        val south = view.panned(0.0, 100.0)
        assertTrue(south.centerLat < view.centerLat)
        assertNear(0.0, view.panned(0.0, 0.0).centerLon - view.centerLon)
    }

    @Test
    fun panCannotLeaveTheWorld() {
        val far = view.panned(1e9, -1e9)
        assertTrue(far.centerLon <= 180.0 && far.centerLat <= 85.1)
        val box = far.boundingBox()
        assertTrue(box.latMax <= 85.1 && box.lonMax <= 180.0 + 1e-6)
    }

    @Test
    fun zoomKeepsThePointUnderTheCursorFixed() {
        val before = view.toLatLon(800.0, 200.0)
        val zoomed = view.zoomedAt(1, 800.0, 200.0)
        assertEquals(8, zoomed.zoom)
        val after = zoomed.toLatLon(800.0, 200.0)
        assertNear(before.lat, after.lat, 1e-6)
        assertNear(before.lon, after.lon, 1e-6)
    }

    @Test
    fun zoomIsLimited() {
        assertEquals(Viewport.MAX_ZOOM, view.copy(zoom = 19).zoomedAtCenter(1).zoom)
        val atMin = view.copy(zoom = Viewport.MIN_ZOOM)
        assertTrue(atMin.zoomedAtCenter(-1) === atMin)
        assertEquals(Viewport.MAX_ZOOM, view.lookingAt(0.0, 0.0, 99).zoom)
    }

    @Test
    fun visibleTilesCoverTheScreenExactly() {
        val tiles = view.visibleTiles()
        assertTrue(tiles.isNotEmpty())
        assertTrue(tiles.all { it.z == 7 && it.x in 0 until 128 && it.y in 0 until 128 })
        val xs = tiles.map { it.x }.distinct().sorted()
        // Screen is 1000px wide, tiles are 256px: needs 4 or 5 columns.
        assertTrue(xs.size in 4..5, "columns: ${xs.size}")
        assertEquals(xs.size * tiles.map { it.y }.distinct().size, tiles.size)
        // The tile that contains the center must be included.
        val cx = (view.lonToWorldX(11.0) / 256.0).toInt()
        val cy = (view.latToWorldY(48.0) / 256.0).toInt()
        assertTrue(TileCoord(7, cx, cy) in tiles)
    }

    @Test
    fun boundingBoxIsOrdered() {
        val b = view.boundingBox()
        assertTrue(b.latMax > b.latMin && b.lonMax > b.lonMin)
        assertTrue(48.0 in b.latMin..b.latMax && 11.0 in b.lonMin..b.lonMax)
    }

    @Test
    fun resizeOnlyChangesTheWindowSize() {
        val r = view.resized(500.0, 400.0)
        assertEquals(500.0, r.width)
        assertEquals(view.centerLat, r.centerLat)
        assertTrue(view.resized(view.width, view.height) === view)
    }

    @Test
    fun poleLatitudesDoNotProduceNaN() {
        assertTrue(!view.latToWorldY(90.0).isNaN())
        assertTrue(!view.latToWorldY(-90.0).isNaN())
    }
}
