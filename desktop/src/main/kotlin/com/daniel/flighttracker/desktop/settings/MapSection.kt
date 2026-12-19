package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.Settings
import kotlin.math.roundToInt

@Composable
internal fun MapSection(settings: Settings, onChange: (Settings) -> Unit) {
    SettingsGroup("Map & navigation") {
        SwitchRow("Latitude / longitude grid", settings.showGrid) { onChange(settings.copy(showGrid = it)) }
        SwitchRow("Cluster nearby aircraft", settings.showClusters) { onChange(settings.copy(showClusters = it)) }
        SwitchRow("Show aircraft on the ground", settings.showGround) { onChange(settings.copy(showGround = it)) }
        SwitchRow("Scroll wheel zooms", settings.scrollZoom) { onChange(settings.copy(scrollZoom = it)) }
        SwitchRow(
            "Invert scroll direction",
            settings.invertScrollZoom,
            subtitle = "On if your mouse uses natural scrolling"
        ) { onChange(settings.copy(invertScrollZoom = it)) }
        SwitchRow("Double-click zooms in", settings.doubleTapZoom) { onChange(settings.copy(doubleTapZoom = it)) }
        Gap()

        SectionHeader("Refresh interval")
        SliderSetting(
            value = settings.pollIntervalSec.toFloat(),
            onValueChange = { onChange(settings.copy(pollIntervalSec = it.roundToInt())) },
            range = Settings.POLL_INTERVAL_RANGE.first.toFloat()..Settings.POLL_INTERVAL_RANGE.last.toFloat(),
            steps = Settings.POLL_INTERVAL_RANGE.last - Settings.POLL_INTERVAL_RANGE.first - 1,
            caption = "Fetch aircraft every ${settings.pollIntervalSec}s"
        )
        Gap()

        SectionHeader("Startup view")
        HelperText(
            "The map opens here and the Home key returns to it.",
            Modifier.padding(bottom = 4.dp)
        )
        SliderSetting(
            value = settings.startLat.toFloat(),
            onValueChange = { onChange(settings.copy(startLat = it.toDouble())) },
            range = -85f..85f,
            steps = 33,
            caption = "Latitude: ${settings.startLat.roundToInt()}°"
        )
        SliderSetting(
            value = settings.startLon.toFloat(),
            onValueChange = { onChange(settings.copy(startLon = it.toDouble())) },
            range = -180f..180f,
            steps = 35,
            caption = "Longitude: ${settings.startLon.roundToInt()}°"
        )
        SliderSetting(
            value = settings.startZoom.toFloat(),
            onValueChange = { onChange(settings.copy(startZoom = it.toDouble())) },
            range = 3f..15f,
            steps = 11,
            caption = "Zoom: ${settings.startZoom.roundToInt()}"
        )
    }
}
