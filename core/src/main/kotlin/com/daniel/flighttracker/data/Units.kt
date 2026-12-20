package com.daniel.flighttracker.data

import kotlin.math.roundToInt

private const val METERS_TO_FEET = 3.28084
private const val MS_TO_KNOTS = 1.94384
private const val MS_TO_KMH = 3.6
private const val MS_TO_MPH = 2.23694

private const val NO_VALUE = "—"

fun formatAltitude(meters: Double?, unit: AltitudeUnit): String {
    if (meters == null || meters.isNaN()) return NO_VALUE
    return when (unit) {
        AltitudeUnit.FEET -> "${(meters * METERS_TO_FEET).roundToInt()} ft"
        AltitudeUnit.METERS -> "${meters.roundToInt()} m"
    }
}

fun formatSpeed(metersPerSecond: Double?, unit: SpeedUnit): String {
    if (metersPerSecond == null || metersPerSecond.isNaN()) return NO_VALUE
    return when (unit) {
        SpeedUnit.KNOTS -> "${(metersPerSecond * MS_TO_KNOTS).roundToInt()} kt"
        SpeedUnit.KMH -> "${(metersPerSecond * MS_TO_KMH).roundToInt()} km/h"
        SpeedUnit.MPH -> "${(metersPerSecond * MS_TO_MPH).roundToInt()} mph"
    }
}
