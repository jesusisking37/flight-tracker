package com.daniel.flighttracker.data

data class Settings(
    val altitudeUnit: AltitudeUnit = AltitudeUnit.FEET,
    val speedUnit: SpeedUnit = SpeedUnit.KNOTS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val mapStyle: MapStyle = MapStyle.STREET,
    val clientId: String = "",
    val clientSecret: String = "",
    val maxFlights: Int = 100,
    val aircraftIcon: AircraftIcon = AircraftIcon.ARROW,
    val appColor: AppColor = AppColor.BLUE,
    val customAppColor: Int = DEFAULT_ACCENT,
    val textColorMode: TextColorMode = TextColorMode.AUTO,
    val customTextColor: Int = DEFAULT_TEXT,
    val showSearchBar: Boolean = true,
    val showStatusBar: Boolean = true,
    val showLocationButton: Boolean = true,
    val showFlightCard: Boolean = true,
    val showAircraftMarkers: Boolean = true,
    val showAircraftLabels: Boolean = false,
    val markerScale: Float = 1f,
    val showNoResultsChip: Boolean = true,
    val surfaceTint: Float = 0f,
    val showGrid: Boolean = true,
    val showClusters: Boolean = true,
    val showGround: Boolean = true,
    val scrollZoom: Boolean = true,
    val invertScrollZoom: Boolean = false,
    val doubleTapZoom: Boolean = true,
    val pollIntervalSec: Int = 5,
    val startLat: Double = 50.0,
    val startLon: Double = 10.0,
    val startZoom: Double = 5.0,
    val customMarkerColors: Boolean = false,
    val airborneColor: Int = DEFAULT_ACCENT,
    val groundColor: Int = DEFAULT_GROUND,
    val cardPosition: CardPosition = CardPosition.BOTTOM_LEFT,
    val cardWidth: Int = 360,
    val cardOrder: List<CardElement> = CardElement.defaultOrder,
    val hiddenCardElements: Set<CardElement> = emptySet()
) {
    /** Card elements in display order, without the ones the user switched off. */
    val visibleCardElements: List<CardElement>
        get() = cardOrder.filter { it !in hiddenCardElements }

    companion object {
        const val DEFAULT_ACCENT: Int = 0xFF4FA3FF.toInt()
        const val DEFAULT_TEXT: Int = 0xFFE2E7F5.toInt()
        const val DEFAULT_GROUND: Int = 0xFF96A0B4.toInt()

        val MAX_FLIGHTS_RANGE = 20..300
        val POLL_INTERVAL_RANGE = 2..30
        val CARD_WIDTH_RANGE = 280..560
        const val MIN_MARKER_SCALE = 0.5f
        const val MAX_MARKER_SCALE = 2f
    }
}
