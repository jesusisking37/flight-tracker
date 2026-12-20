package com.daniel.flighttracker.data

import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsCodecTest {

    @Test
    fun defaultsSurviveARoundTrip() {
        val defaults = Settings()
        assertEquals(defaults, SettingsCodec.decode(SettingsCodec.encode(defaults)))
    }

    @Test
    fun customizedSettingsSurviveARoundTrip() {
        val custom = Settings(
            altitudeUnit = AltitudeUnit.METERS,
            speedUnit = SpeedUnit.MPH,
            themeMode = ThemeMode.DARK,
            mapStyle = MapStyle.SATELLITE,
            clientId = "id", clientSecret = "secret",
            maxFlights = 250,
            appColor = AppColor.CUSTOM,
            customAppColor = 0xFF112233.toInt(),
            customMarkerColors = true,
            airborneColor = 0xFFAA0000.toInt(),
            groundColor = 0x80FFFFFF.toInt(),
            markerScale = 1.5f,
            surfaceTint = 0.3f,
            pollIntervalSec = 12,
            startLat = -33.5, startLon = 151.2, startZoom = 9.0,
            cardPosition = CardPosition.BOTTOM_RIGHT,
            cardWidth = 400,
            cardOrder = listOf(
                CardElement.STATUS, CardElement.INFO, CardElement.ALT,
                CardElement.SPD, CardElement.HDG, CardElement.VS
            ),
            hiddenCardElements = setOf(CardElement.VS, CardElement.HDG),
            invertScrollZoom = true
        )
        assertEquals(custom, SettingsCodec.decode(SettingsCodec.encode(custom)))
    }

    @Test
    fun emptyInputGivesDefaults() {
        assertEquals(Settings(), SettingsCodec.decode(emptyMap()))
    }

    @Test
    fun corruptValuesFallBackInsteadOfCrashing() {
        val s = SettingsCodec.decode(
            mapOf(
                "altitude_unit" to "FURLONGS",
                "max_flights" to "banana",
                "show_grid" to "maybe",
                "custom_app_color" to "not-a-color",
                "start_lat" to "NaN"
            )
        )
        assertEquals(Settings(), s)
    }

    @Test
    fun outOfRangeValuesAreClamped() {
        val s = SettingsCodec.decode(
            mapOf(
                "max_flights" to "99999",
                "poll_interval_sec" to "0",
                "start_lat" to "123",
                "start_zoom" to "1",
                "card_width" to "10",
                "marker_scale" to "9",
                "surface_tint" to "-4"
            )
        )
        assertEquals(300, s.maxFlights)
        assertEquals(2, s.pollIntervalSec)
        assertEquals(85.0, s.startLat)
        assertEquals(3.0, s.startZoom)
        assertEquals(280, s.cardWidth)
        assertEquals(2f, s.markerScale)
        assertEquals(0f, s.surfaceTint)
    }

    @Test
    fun readsColorsWrittenByOlderVersions() {
        // Old desktop builds wrote lowercase hex and signed decimals; Android wrote signed ints.
        assertEquals(0xFF4FA3FF.toInt(), SettingsCodec.parseColor("0xff4fa3ff"))
        assertEquals(0xFF4FA3FF.toInt(), SettingsCodec.parseColor("-11557889"))
        assertEquals(0xFF4FA3FF.toInt(), SettingsCodec.parseColor("4283409407"))
        assertEquals(0xFF336699.toInt(), SettingsCodec.parseColor("#336699"))
        assertEquals(null, SettingsCodec.parseColor("zzz"))
        assertEquals("0xFF4FA3FF", SettingsCodec.colorToText(0xFF4FA3FF.toInt()))
    }

    @Test
    fun cardOrderIsRepairedNotReset() {
        val partial = SettingsCodec.decode(mapOf("card_order" to "STATUS,BOGUS,ALT,STATUS"))
        assertEquals(
            listOf(
                CardElement.STATUS, CardElement.ALT,
                CardElement.INFO, CardElement.SPD, CardElement.HDG, CardElement.VS
            ),
            partial.cardOrder
        )
    }

    @Test
    fun visibleCardElementsFollowOrderAndHiding() {
        val s = Settings(
            cardOrder = listOf(
                CardElement.VS, CardElement.INFO, CardElement.ALT,
                CardElement.SPD, CardElement.HDG, CardElement.STATUS
            ),
            hiddenCardElements = setOf(CardElement.INFO)
        )
        assertEquals(
            listOf(CardElement.VS, CardElement.ALT, CardElement.SPD, CardElement.HDG, CardElement.STATUS),
            s.visibleCardElements
        )
    }

    @Test
    fun unitFormatting() {
        assertEquals("32808 ft", formatAltitude(10_000.0, AltitudeUnit.FEET))
        assertEquals("10000 m", formatAltitude(10_000.0, AltitudeUnit.METERS))
        assertEquals("—", formatAltitude(null, AltitudeUnit.FEET))
        assertEquals("194 kt", formatSpeed(100.0, SpeedUnit.KNOTS))
        assertEquals("360 km/h", formatSpeed(100.0, SpeedUnit.KMH))
        assertEquals("—", formatSpeed(Double.NaN, SpeedUnit.MPH))
    }
}

class CardLayoutTest {
    @Test
    fun neighbouringStatsShareARow() {
        val order = listOf(
            CardElement.INFO, CardElement.ALT, CardElement.SPD,
            CardElement.STATUS, CardElement.HDG, CardElement.VS
        )
        assertEquals(
            listOf(
                listOf(CardElement.INFO),
                listOf(CardElement.ALT, CardElement.SPD),
                listOf(CardElement.STATUS),
                listOf(CardElement.HDG, CardElement.VS)
            ),
            order.groupedForCard()
        )
        assertEquals(emptyList(), emptyList<CardElement>().groupedForCard())
    }
}
