package com.daniel.flighttracker.data

import android.content.Context

/**
 * Saves [Settings] in SharedPreferences. The format and defaults come from the shared
 * [SettingsCodec], so Android and desktop always agree on them (and every setting is saved).
 */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("flight_tracker_settings", Context.MODE_PRIVATE)

    fun load(): Settings {
        // Older versions stored numbers and booleans natively; reading everything as text handles both.
        val raw = prefs.all.mapNotNull { (key, value) -> value?.let { key to it.toString() } }.toMap()
        return SettingsCodec.decode(raw)
    }

    fun save(settings: Settings) {
        val editor = prefs.edit()
        SettingsCodec.encode(settings).forEach { (key, value) -> editor.putString(key, value) }
        editor.apply()
    }
}
