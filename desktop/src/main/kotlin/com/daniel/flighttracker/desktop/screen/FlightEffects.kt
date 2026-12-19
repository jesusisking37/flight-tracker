package com.daniel.flighttracker.desktop.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.daniel.flighttracker.data.AircraftMetadataStore
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.OpenSkyClient
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.desktop.map.MapState
import com.daniel.flighttracker.desktop.map.TileProvider
import com.daniel.flighttracker.feed.FeedState
import com.daniel.flighttracker.feed.FlightFeed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CREDENTIALS_SETTLE_MS = 800L
private const val PREFETCH_MIN_ZOOM = 7
private const val PREFETCH_LIMIT = 120
private const val PREFETCH_PERIOD_MS = 4_000L
private const val TILE_CHECK_PERIOD_MS = 250L

/**
 * Starts polling OpenSky for the area on screen and returns the latest result.
 * Polling restarts when the refresh interval or the account details change.
 */
@Composable
fun rememberFeedState(settings: Settings, mapState: MapState): FeedState {
    // Wait until the user stops typing credentials before logging in with them.
    var credentials by remember { mutableStateOf(settings.clientId to settings.clientSecret) }
    LaunchedEffect(settings.clientId, settings.clientSecret) {
        delay(CREDENTIALS_SETTLE_MS)
        credentials = settings.clientId to settings.clientSecret
    }

    val source = remember(credentials) { OpenSkyClient(credentials.first, credentials.second) }
    val intervalSeconds by rememberUpdatedState(settings.pollIntervalSec)
    val feed = remember(source) {
        FlightFeed(
            source = source,
            area = { mapState.viewport.boundingBox() },
            intervalSeconds = { intervalSeconds }
        )
    }
    LaunchedEffect(feed, settings.pollIntervalSec) { feed.run() }

    val state by feed.state.collectAsState()
    return state
}

/** Keeps loading map tiles for whatever part of the map is on screen. */
@Composable
fun rememberTileLoader(mapState: MapState, tiles: TileProvider) {
    LaunchedEffect(mapState, tiles) {
        while (true) {
            for (tile in mapState.viewport.visibleTiles()) {
                if (tiles.needsLoad(tile)) launch { tiles.load(tile) }
            }
            delay(TILE_CHECK_PERIOD_MS)
        }
    }
}

/** Slowly looks up model / registration / operator for aircraft when zoomed in. */
@Composable
fun PrefetchAircraftInfo(
    store: AircraftMetadataStore,
    flights: () -> List<Flight>,
    zoom: () -> Int
) {
    val latestFlights by rememberUpdatedState(flights)
    val latestZoom by rememberUpdatedState(zoom)
    LaunchedEffect(store) {
        while (true) {
            val wanted = if (latestZoom() >= PREFETCH_MIN_ZOOM) {
                latestFlights().filter { it.hasPosition && !it.onGround }.take(PREFETCH_LIMIT)
            } else {
                emptyList()
            }
            store.prefetch(wanted)
            delay(PREFETCH_PERIOD_MS)
        }
    }
}
