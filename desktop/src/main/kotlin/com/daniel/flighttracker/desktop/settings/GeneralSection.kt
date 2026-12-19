package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.AltitudeUnit
import com.daniel.flighttracker.data.MapStyle
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.data.SpeedUnit
import com.daniel.flighttracker.data.ThemeMode
import kotlin.math.roundToInt

@Composable
internal fun GeneralSection(settings: Settings, onChange: (Settings) -> Unit) {
    SettingsGroup("General") {
        OptionGroup("Altitude units", AltitudeUnit.entries, settings.altitudeUnit) {
            onChange(settings.copy(altitudeUnit = it))
        }
        Gap()
        OptionGroup("Speed units", SpeedUnit.entries, settings.speedUnit) {
            onChange(settings.copy(speedUnit = it))
        }
        Gap()
        OptionGroup("Theme", ThemeMode.entries, settings.themeMode) {
            onChange(settings.copy(themeMode = it))
        }
        Gap()
        OptionGroup("Map style", MapStyle.entries, settings.mapStyle) {
            onChange(settings.copy(mapStyle = it))
        }
        Gap()

        SectionHeader("Max aircraft on map")
        Text(
            text = "${settings.maxFlights} aircraft",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        SliderSetting(
            value = settings.maxFlights.toFloat(),
            onValueChange = { onChange(settings.copy(maxFlights = it.roundToInt())) },
            range = Settings.MAX_FLIGHTS_RANGE.first.toFloat()..Settings.MAX_FLIGHTS_RANGE.last.toFloat(),
            caption = "Airborne aircraft are shown first, fastest first, when the limit is reached."
        )
    }
}
