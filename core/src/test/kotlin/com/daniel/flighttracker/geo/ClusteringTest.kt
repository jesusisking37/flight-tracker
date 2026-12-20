package com.daniel.flighttracker.geo

import com.daniel.flighttracker.flight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClusteringTest {
    @Test
    fun cellsShrinkAsYouZoomIn() {
        assertTrue(Clustering.cellDegrees(4) > Clustering.cellDegrees(8))
        assertTrue(Clustering.cellDegrees(3) > Clustering.cellDegrees(4) / 2)
    }

    @Test
    fun nearbyFlightsFormOneGroup() {
        val items = Clustering.cluster(
            listOf(
                flight("a", lat = 50.00, lon = 10.00),
                flight("b", lat = 50.01, lon = 10.01),
                flight("c", lat = 50.02, lon = 10.00),
                flight("far", lat = -20.0, lon = 120.0)
            ),
            zoom = 5
        )
        assertEquals(2, items.size)
        val group = items.filterIsInstance<MapItem.Group>().single()
        assertEquals(3, group.count)
        assertEquals(50.01, group.lat, 1e-9)
        assertEquals("far", items.filterIsInstance<MapItem.Plane>().single().flight.icao24)
    }

    @Test
    fun zoomingInSplitsGroups() {
        val flights = listOf(flight("a", lat = 50.00, lon = 10.00), flight("b", lat = 50.2, lon = 10.2))
        assertEquals(1, Clustering.cluster(flights, 4).size)
        assertEquals(2, Clustering.cluster(flights, 12).size)
    }

    @Test
    fun negativeCoordinatesAreNotMixedUp() {
        val items = Clustering.cluster(
            listOf(flight("a", lat = -10.0, lon = -10.0), flight("b", lat = 10.0, lon = 10.0)),
            zoom = 5
        )
        assertEquals(2, items.size)
    }

    @Test
    fun flightsWithoutPositionAreSkipped() {
        val flights = listOf(flight("a", lat = null, lon = null), flight("b"))
        assertEquals(1, Clustering.cluster(flights, 5).size)
        assertEquals(1, Clustering.singles(flights).size)
    }

    @Test
    fun hitTestUsesPixelsNotDegrees() {
        val view = Viewport(50.0, 10.0, zoom = 12, width = 1000.0, height = 800.0)
        val near = MapItem.Plane(flight("near", lat = 50.0, lon = 10.0), 50.0, 10.0)
        val other = MapItem.Plane(flight("other", lat = 50.2, lon = 10.2), 50.2, 10.2)
        val group = MapItem.Group(50.0, 10.0, 5)
        val cx = view.screenX(10.0)
        val cy = view.screenY(50.0)

        assertEquals(near, HitTest.find(listOf(other, near), view, cx + 5, cy - 5, 22.0))
        // 0.2 degrees away is thousands of pixels at zoom 12: must not select anything.
        assertEquals(null, HitTest.find(listOf(other), view, cx, cy, 22.0))
        // A plane beats a group when both are in range.
        assertEquals(near, HitTest.find(listOf(group, near), view, cx, cy, 22.0))
        assertEquals(group, HitTest.find(listOf(group), view, cx, cy, 22.0))
    }
}
