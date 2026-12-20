package com.daniel.flighttracker.data

/**
 * Converts [Settings] to and from plain text key/value pairs.
 *
 * Both apps store settings as text (a properties file on desktop, SharedPreferences
 * on Android), so the format, defaults and sanity limits live here once.
 * Unknown, missing or corrupt values quietly fall back to the defaults.
 */
object SettingsCodec {

    fun encode(s: Settings): Map<String, String> = linkedMapOf(
        Keys.ALT to s.altitudeUnit.name,
        Keys.SPEED to s.speedUnit.name,
        Keys.THEME to s.themeMode.name,
        Keys.MAP_STYLE to s.mapStyle.name,
        Keys.CLIENT_ID to s.clientId,
        Keys.CLIENT_SECRET to s.clientSecret,
        Keys.MAX_FLIGHTS to s.maxFlights.toString(),
        Keys.AIRCRAFT_ICON to s.aircraftIcon.name,
        Keys.APP_COLOR to s.appColor.name,
        Keys.CUSTOM_APP_COLOR to colorToText(s.customAppColor),
        Keys.TEXT_COLOR_MODE to s.textColorMode.name,
        Keys.CUSTOM_TEXT_COLOR to colorToText(s.customTextColor),
        Keys.SHOW_SEARCH to s.showSearchBar.toString(),
        Keys.SHOW_STATUS to s.showStatusBar.toString(),
        Keys.SHOW_LOCATION to s.showLocationButton.toString(),
        Keys.SHOW_FLIGHT_CARD to s.showFlightCard.toString(),
        Keys.SHOW_MARKERS to s.showAircraftMarkers.toString(),
        Keys.SHOW_LABELS to s.showAircraftLabels.toString(),
        Keys.MARKER_SCALE to s.markerScale.toString(),
        Keys.SHOW_NO_RESULTS to s.showNoResultsChip.toString(),
        Keys.SURFACE_TINT to s.surfaceTint.toString(),
        Keys.SHOW_GRID to s.showGrid.toString(),
        Keys.SHOW_CLUSTERS to s.showClusters.toString(),
        Keys.SHOW_GROUND to s.showGround.toString(),
        Keys.SCROLL_ZOOM to s.scrollZoom.toString(),
        Keys.INVERT_SCROLL_ZOOM to s.invertScrollZoom.toString(),
        Keys.DOUBLE_TAP_ZOOM to s.doubleTapZoom.toString(),
        Keys.POLL_INTERVAL to s.pollIntervalSec.toString(),
        Keys.START_LAT to s.startLat.toString(),
        Keys.START_LON to s.startLon.toString(),
        Keys.START_ZOOM to s.startZoom.toString(),
        Keys.CUSTOM_MARKER_COLORS to s.customMarkerColors.toString(),
        Keys.AIRBORNE_COLOR to colorToText(s.airborneColor),
        Keys.GROUND_COLOR to colorToText(s.groundColor),
        Keys.CARD_POSITION to s.cardPosition.name,
        Keys.CARD_WIDTH to s.cardWidth.toString(),
        Keys.CARD_ORDER to s.cardOrder.joinToString(",") { it.name },
        Keys.HIDDEN_CARD to s.hiddenCardElements.joinToString(",") { it.name }
    )

    fun decode(raw: Map<String, String>): Settings {
        val d = Settings()
        val r = Reader(raw)
        return Settings(
            altitudeUnit = r.choice(Keys.ALT, d.altitudeUnit),
            speedUnit = r.choice(Keys.SPEED, d.speedUnit),
            themeMode = r.choice(Keys.THEME, d.themeMode),
            mapStyle = r.choice(Keys.MAP_STYLE, d.mapStyle),
            clientId = r.text(Keys.CLIENT_ID, d.clientId),
            clientSecret = r.text(Keys.CLIENT_SECRET, d.clientSecret),
            maxFlights = r.int(Keys.MAX_FLIGHTS, d.maxFlights, Settings.MAX_FLIGHTS_RANGE),
            aircraftIcon = r.choice(Keys.AIRCRAFT_ICON, d.aircraftIcon),
            appColor = r.choice(Keys.APP_COLOR, d.appColor),
            customAppColor = r.color(Keys.CUSTOM_APP_COLOR, d.customAppColor),
            textColorMode = r.choice(Keys.TEXT_COLOR_MODE, d.textColorMode),
            customTextColor = r.color(Keys.CUSTOM_TEXT_COLOR, d.customTextColor),
            showSearchBar = r.bool(Keys.SHOW_SEARCH, d.showSearchBar),
            showStatusBar = r.bool(Keys.SHOW_STATUS, d.showStatusBar),
            showLocationButton = r.bool(Keys.SHOW_LOCATION, d.showLocationButton),
            showFlightCard = r.bool(Keys.SHOW_FLIGHT_CARD, d.showFlightCard),
            showAircraftMarkers = r.bool(Keys.SHOW_MARKERS, d.showAircraftMarkers),
            showAircraftLabels = r.bool(Keys.SHOW_LABELS, d.showAircraftLabels),
            markerScale = r.float(
                Keys.MARKER_SCALE, d.markerScale,
                Settings.MIN_MARKER_SCALE, Settings.MAX_MARKER_SCALE
            ),
            showNoResultsChip = r.bool(Keys.SHOW_NO_RESULTS, d.showNoResultsChip),
            surfaceTint = r.float(Keys.SURFACE_TINT, d.surfaceTint, 0f, 1f),
            showGrid = r.bool(Keys.SHOW_GRID, d.showGrid),
            showClusters = r.bool(Keys.SHOW_CLUSTERS, d.showClusters),
            showGround = r.bool(Keys.SHOW_GROUND, d.showGround),
            scrollZoom = r.bool(Keys.SCROLL_ZOOM, d.scrollZoom),
            invertScrollZoom = r.bool(Keys.INVERT_SCROLL_ZOOM, d.invertScrollZoom),
            doubleTapZoom = r.bool(Keys.DOUBLE_TAP_ZOOM, d.doubleTapZoom),
            pollIntervalSec = r.int(Keys.POLL_INTERVAL, d.pollIntervalSec, Settings.POLL_INTERVAL_RANGE),
            startLat = r.double(Keys.START_LAT, d.startLat, -85.0, 85.0),
            startLon = r.double(Keys.START_LON, d.startLon, -180.0, 180.0),
            startZoom = r.double(Keys.START_ZOOM, d.startZoom, 3.0, 19.0),
            customMarkerColors = r.bool(Keys.CUSTOM_MARKER_COLORS, d.customMarkerColors),
            airborneColor = r.color(Keys.AIRBORNE_COLOR, d.airborneColor),
            groundColor = r.color(Keys.GROUND_COLOR, d.groundColor),
            cardPosition = r.choice(Keys.CARD_POSITION, d.cardPosition),
            cardWidth = r.int(Keys.CARD_WIDTH, d.cardWidth, Settings.CARD_WIDTH_RANGE),
            cardOrder = decodeCardOrder(raw[Keys.CARD_ORDER]),
            hiddenCardElements = decodeCardElements(raw[Keys.HIDDEN_CARD]).toSet()
        )
    }

    /** Known elements in the saved order, with any missing ones added at the end. */
    private fun decodeCardOrder(text: String?): List<CardElement> {
        val saved = decodeCardElements(text).distinct()
        return saved + CardElement.defaultOrder.filter { it !in saved }
    }

    private fun decodeCardElements(text: String?): List<CardElement> =
        text.orEmpty().split(",")
            .mapNotNull { name -> CardElement.entries.firstOrNull { it.name == name.trim() } }

    /** Colors are saved as `0xAARRGGBB`. */
    fun colorToText(argb: Int): String = "0x" + String.format("%08X", argb)

    /** Accepts `0xAARRGGBB`, `#RRGGBB`, `#AARRGGBB` or a plain (possibly negative) integer. */
    fun parseColor(text: String?): Int? {
        val t = text?.trim().orEmpty()
        if (t.isEmpty()) return null
        return try {
            when {
                t.startsWith("0x", ignoreCase = true) -> t.substring(2).toLong(16).toInt()
                t.startsWith("#") -> {
                    val value = t.substring(1).toLong(16)
                    (if (t.length <= 7) value or 0xFF000000L else value).toInt()
                }
                else -> t.toLong().toInt()
            }
        } catch (e: NumberFormatException) {
            null
        }
    }

    private class Reader(private val raw: Map<String, String>) {
        inline fun <reified E : Enum<E>> choice(key: String, default: E): E {
            val name = raw[key]?.trim()
            return enumValues<E>().firstOrNull { it.name == name } ?: default
        }

        fun text(key: String, default: String): String = raw[key] ?: default

        fun bool(key: String, default: Boolean): Boolean =
            raw[key]?.trim()?.toBooleanStrictOrNull() ?: default

        fun int(key: String, default: Int, range: IntRange): Int =
            (raw[key]?.trim()?.toIntOrNull() ?: default).coerceIn(range)

        fun float(key: String, default: Float, min: Float, max: Float): Float {
            val v = raw[key]?.trim()?.toFloatOrNull()?.takeIf { it.isFinite() } ?: default
            return v.coerceIn(min, max)
        }

        fun double(key: String, default: Double, min: Double, max: Double): Double {
            val v = raw[key]?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() } ?: default
            return v.coerceIn(min, max)
        }

        fun color(key: String, default: Int): Int = parseColor(raw[key]) ?: default
    }

    private object Keys {
        const val ALT = "altitude_unit"
        const val SPEED = "speed_unit"
        const val THEME = "theme_mode"
        const val MAP_STYLE = "map_style"
        const val CLIENT_ID = "opensky_client_id"
        const val CLIENT_SECRET = "opensky_client_secret"
        const val MAX_FLIGHTS = "max_flights"
        const val AIRCRAFT_ICON = "aircraft_icon"
        const val APP_COLOR = "app_color"
        const val CUSTOM_APP_COLOR = "custom_app_color"
        const val TEXT_COLOR_MODE = "text_color_mode"
        const val CUSTOM_TEXT_COLOR = "custom_text_color"
        const val SHOW_SEARCH = "show_search_bar"
        const val SHOW_STATUS = "show_status_bar"
        const val SHOW_LOCATION = "show_location_button"
        const val SHOW_FLIGHT_CARD = "show_flight_card"
        const val SHOW_MARKERS = "show_aircraft_markers"
        const val SHOW_LABELS = "show_aircraft_labels"
        const val MARKER_SCALE = "marker_scale"
        const val SHOW_NO_RESULTS = "show_no_results_chip"
        const val SURFACE_TINT = "surface_tint"
        const val SHOW_GRID = "show_grid"
        const val SHOW_CLUSTERS = "show_clusters"
        const val SHOW_GROUND = "show_ground"
        const val SCROLL_ZOOM = "scroll_zoom"
        const val INVERT_SCROLL_ZOOM = "invert_scroll_zoom"
        const val DOUBLE_TAP_ZOOM = "double_tap_zoom"
        const val POLL_INTERVAL = "poll_interval_sec"
        const val START_LAT = "start_lat"
        const val START_LON = "start_lon"
        const val START_ZOOM = "start_zoom"
        const val CUSTOM_MARKER_COLORS = "custom_marker_colors"
        const val AIRBORNE_COLOR = "airborne_color"
        const val GROUND_COLOR = "ground_color"
        const val CARD_POSITION = "card_position"
        const val CARD_WIDTH = "card_width"
        const val CARD_ORDER = "card_order"
        const val HIDDEN_CARD = "hidden_card_elements"
    }
}
