package com.daniel.flighttracker.desktop.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.AircraftInfoClient
import com.daniel.flighttracker.data.AircraftMetadata
import com.daniel.flighttracker.data.AircraftMetadataStore
import com.daniel.flighttracker.data.CardPosition
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.desktop.map.MapCanvas
import com.daniel.flighttracker.desktop.map.MapState
import com.daniel.flighttracker.desktop.map.TileProvider
import com.daniel.flighttracker.desktop.map.mapKeyboard
import com.daniel.flighttracker.desktop.map.startViewport
import com.daniel.flighttracker.desktop.ui.FlightDetailsCard
import com.daniel.flighttracker.desktop.ui.NoResultsChip
import com.daniel.flighttracker.desktop.ui.SearchBar
import com.daniel.flighttracker.desktop.ui.SettingsButton
import com.daniel.flighttracker.desktop.ui.StatusLine
import com.daniel.flighttracker.geo.Clustering
import com.daniel.flighttracker.geo.FlightFilter
import kotlin.math.max

/** The main screen: the map with search, status line, settings button and flight card on top. */
@Composable
fun FlightMapScreen(
    settings: Settings,
    onOpenSettings: () -> Unit
) {
    val latestSettings by rememberUpdatedState(settings)
    val mapState = remember { MapState(settings.startViewport()) }
    val tiles = remember { TileProvider { latestSettings.mapStyle } }
    val metadataCache = remember { mutableStateMapOf<String, AircraftMetadata>() }
    val metadataStore = remember { AircraftMetadataStore(AircraftInfoClient(), metadataCache) }

    val feed = rememberFeedState(settings, mapState)
    rememberTileLoader(mapState, tiles)

    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Flight?>(null) }

    // Only the zoom level matters for filtering/clustering, not every pixel of panning.
    val zoom by remember { derivedStateOf(structuralEqualityPolicy()) { mapState.viewport.zoom } }

    PrefetchAircraftInfo(metadataStore, flights = { feed.flights }, zoom = { zoom })

    // Searching also matches model/operator, so re-run it when new aircraft details arrive.
    val metadataVersion = if (query.isBlank()) 0 else metadataCache.size
    val visible = remember(
        feed.flights, query, zoom, settings.showGround, settings.maxFlights, metadataVersion
    ) {
        FlightFilter.visible(feed.flights, query, zoom, settings.showGround, settings.maxFlights) {
            metadataStore.get(it)
        }
    }
    val items = remember(visible, zoom, settings.showAircraftMarkers, settings.showClusters) {
        when {
            !settings.showAircraftMarkers -> emptyList()
            settings.showClusters -> Clustering.cluster(visible, zoom)
            else -> Clustering.singles(visible)
        }
    }

    // Keep the open card up to date with each new poll.
    LaunchedEffect(feed.flights) {
        val current = selected ?: return@LaunchedEffect
        feed.flights.firstOrNull { it.icao24 == current.icao24 }?.let { selected = it }
    }
    LaunchedEffect(selected?.icao24) {
        selected?.let { metadataStore.prefetch(listOf(it), maxPerCycle = 1) }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .focusRequester(focusRequester)
            .focusable()
            .mapKeyboard(mapState) {
                val home = settings.startViewport()
                mapState.goTo(home.centerLat, home.centerLon, home.zoom)
            }
    ) {
        MapCanvas(
            mapState = mapState,
            tiles = tiles,
            items = items,
            settings = settings,
            selectedIcao = selected?.icao24,
            onSelect = { selected = it },
            onBackgroundTap = { selected = null },
            focusRequester = focusRequester,
            modifier = Modifier.fillMaxSize()
        )

        if (settings.showSearchBar) {
            SearchBar(
                query = query,
                onQueryChange = { query = it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 560.dp)
                    .padding(start = 16.dp, end = 64.dp, top = 8.dp)
            )
        }

        if (settings.showNoResultsChip && query.isNotBlank() && visible.isEmpty()) {
            NoResultsChip(
                query = query,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp)
            )
        }

        SettingsButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 8.dp)
        )

        if (settings.showStatusBar) {
            StatusLine(
                count = visible.size,
                error = feed.error,
                remainingCredits = feed.remainingCredits,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 520.dp)
                    .padding(start = 16.dp, end = 16.dp, bottom = 40.dp)
            )
        }

        val card = selected
        if (settings.showFlightCard && card != null) {
            FlightDetailsCard(
                flight = card,
                metadata = metadataStore.get(card.icao24),
                settings = settings,
                onClose = { selected = null },
                modifier = Modifier
                    .align(
                        if (settings.cardPosition == CardPosition.BOTTOM_RIGHT) Alignment.BottomEnd
                        else Alignment.BottomStart
                    )
                    .padding(16.dp)
                    .width(settings.cardWidth.dp)
            )
        }
    }
}
