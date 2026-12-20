package com.daniel.flighttracker.data

/** Something with a human-readable name for menus and settings. */
interface HasLabel {
    val label: String
}

enum class AltitudeUnit(override val label: String) : HasLabel {
    FEET("Feet (ft)"),
    METERS("Meters (m)")
}

enum class SpeedUnit(override val label: String) : HasLabel {
    KNOTS("Knots (kt)"),
    KMH("Kilometers per hour (km/h)"),
    MPH("Miles per hour (mph)")
}

enum class ThemeMode(override val label: String) : HasLabel {
    SYSTEM("Follow system"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class MapStyle(override val label: String) : HasLabel {
    STREET("Street map"),
    SATELLITE("Satellite")
}

enum class AircraftIcon(override val label: String) : HasLabel {
    ARROW("Arrow"),
    AIRCRAFT("Aircraft")
}

enum class AppColor(override val label: String) : HasLabel {
    BLUE("Blue"),
    GREEN("Green"),
    TEAL("Teal"),
    PURPLE("Purple"),
    ORANGE("Orange"),
    RED("Red"),
    CUSTOM("Custom")
}

enum class TextColorMode(override val label: String) : HasLabel {
    AUTO("Automatic"),
    CUSTOM("Custom")
}

enum class CardElement(override val label: String) : HasLabel {
    INFO("Aircraft info"),
    ALT("Altitude"),
    SPD("Speed"),
    HDG("Heading"),
    VS("Vertical speed"),
    STATUS("On ground / Airborne");

    companion object {
        val defaultOrder: List<CardElement> = entries.toList()
    }
}

enum class CardPosition(override val label: String) : HasLabel {
    BOTTOM_LEFT("Bottom left"),
    BOTTOM_RIGHT("Bottom right")
}

/** Stat tiles (ALT/SPD/HDG/VS) are shown side by side in one row on the flight card. */
val CardElement.isStat: Boolean
    get() = this == CardElement.ALT || this == CardElement.SPD ||
        this == CardElement.HDG || this == CardElement.VS
