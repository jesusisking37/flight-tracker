package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.AircraftIcon
import com.daniel.flighttracker.data.AppColor
import com.daniel.flighttracker.data.CardPosition
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.data.TextColorMode
import com.daniel.flighttracker.desktop.theme.tonesFor
import kotlin.math.roundToInt

@Composable
internal fun CustomizationSection(settings: Settings, onChange: (Settings) -> Unit) {
    SettingsGroup("Customization") {
        ColorSettings(settings, onChange)
        Gap()
        MarkerSettings(settings, onChange)
        Gap()
        InterfaceSettings(settings, onChange)
        Gap()
        FlightCardSettings(settings, onChange)
    }
}

@Composable
private fun ColorSettings(settings: Settings, onChange: (Settings) -> Unit) {
    SectionHeader("App color")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppColor.entries.forEach { color ->
            ColorSwatch(
                color = if (color == AppColor.CUSTOM) Color(settings.customAppColor)
                else tonesFor(color, dark = false).primary,
                label = color.label,
                selected = settings.appColor == color,
                onClick = { onChange(settings.copy(appColor = color)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
    if (settings.appColor == AppColor.CUSTOM) {
        Gap(8.dp)
        HsvColorPicker(Color(settings.customAppColor), "Accent color") {
            onChange(settings.copy(customAppColor = it.toArgb()))
        }
    }
    Gap()

    OptionGroup("Text color", TextColorMode.entries, settings.textColorMode) {
        onChange(settings.copy(textColorMode = it))
    }
    if (settings.textColorMode == TextColorMode.CUSTOM) {
        Gap(8.dp)
        HsvColorPicker(Color(settings.customTextColor), "Text color") {
            onChange(settings.copy(customTextColor = it.toArgb()))
        }
    }
    Gap()

    SectionHeader("App tint")
    HelperText(
        "Color the whole app (backgrounds, bars, cards) with your accent.",
        Modifier.padding(bottom = 8.dp)
    )
    SliderSetting(
        value = settings.surfaceTint,
        onValueChange = { onChange(settings.copy(surfaceTint = it)) },
        range = 0f..0.5f,
        steps = 9,
        caption = "${(settings.surfaceTint * 100).roundToInt()}% tinted"
    )
}

@Composable
private fun MarkerSettings(settings: Settings, onChange: (Settings) -> Unit) {
    SectionHeader("Aircraft icon")
    HelperText("Pick the marker shape used for each plane.", Modifier.padding(bottom = 8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AircraftIcon.entries.forEach { icon ->
            IconOptionCard(
                icon = icon,
                selected = settings.aircraftIcon == icon,
                onClick = { onChange(settings.copy(aircraftIcon = icon)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
    Gap()

    SectionHeader("Marker size")
    SliderSetting(
        value = settings.markerScale,
        onValueChange = { onChange(settings.copy(markerScale = it)) },
        range = 0.6f..1.6f,
        steps = 9,
        caption = "${(settings.markerScale * 10).roundToInt() / 10f}×"
    )
    Gap()

    SectionHeader("Marker colors")
    SwitchRow("Custom marker colors", settings.customMarkerColors) {
        onChange(settings.copy(customMarkerColors = it))
    }
    if (settings.customMarkerColors) {
        Gap(8.dp)
        HsvColorPicker(Color(settings.airborneColor), "Airborne color") {
            onChange(settings.copy(airborneColor = it.toArgb()))
        }
        Gap(8.dp)
        HsvColorPicker(Color(settings.groundColor), "Ground color") {
            onChange(settings.copy(groundColor = it.toArgb()))
        }
    }
}

@Composable
private fun InterfaceSettings(settings: Settings, onChange: (Settings) -> Unit) {
    SectionHeader("Interface")
    SwitchRow("Search bar", settings.showSearchBar) { onChange(settings.copy(showSearchBar = it)) }
    SwitchRow("Status pill", settings.showStatusBar) { onChange(settings.copy(showStatusBar = it)) }
    SwitchRow("Aircraft markers", settings.showAircraftMarkers) { onChange(settings.copy(showAircraftMarkers = it)) }
    SwitchRow("Aircraft labels", settings.showAircraftLabels) { onChange(settings.copy(showAircraftLabels = it)) }
    SwitchRow("Flight card", settings.showFlightCard) { onChange(settings.copy(showFlightCard = it)) }
    SwitchRow("No-results message", settings.showNoResultsChip) { onChange(settings.copy(showNoResultsChip = it)) }
}

@Composable
private fun FlightCardSettings(settings: Settings, onChange: (Settings) -> Unit) {
    SectionHeader("Flight card")
    HelperText(
        "Toggle what the plane card shows. Hold and drag the handle to reorder.",
        Modifier.padding(bottom = 8.dp)
    )
    CardOrderEditor(settings, onChange)
    Gap()

    OptionGroup("Card position", CardPosition.entries, settings.cardPosition) {
        onChange(settings.copy(cardPosition = it))
    }
    Gap()

    SectionHeader("Card width")
    SliderSetting(
        value = settings.cardWidth.toFloat(),
        onValueChange = { onChange(settings.copy(cardWidth = it.roundToInt())) },
        range = Settings.CARD_WIDTH_RANGE.first.toFloat()..Settings.CARD_WIDTH_RANGE.last.toFloat(),
        steps = 27,
        caption = "${settings.cardWidth} px"
    )
}
