package com.daniel.flighttracker.desktop

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.daniel.flighttracker.data.ThemeMode
import com.daniel.flighttracker.desktop.screen.FlightMapScreen
import com.daniel.flighttracker.desktop.settings.FileSettingsStore
import com.daniel.flighttracker.desktop.settings.SettingsScreen
import com.daniel.flighttracker.desktop.theme.FlightTrackerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val SAVE_DELAY_MS = 300L

/** Top of the UI: loads and saves settings, applies the theme, switches between map and settings. */
@Composable
fun FlightTrackerRoot() {
    val store = remember { FileSettingsStore() }
    var settings by remember { mutableStateOf(store.load()) }
    var showSettings by remember { mutableStateOf(false) }

    // Save shortly after the last change (sliders fire many changes while dragging).
    LaunchedEffect(settings) {
        delay(SAVE_DELAY_MS)
        withContext(Dispatchers.IO) { store.save(settings) }
    }
    // ...and make sure nothing is lost if the window closes during that short delay.
    val latestSettings by rememberUpdatedState(settings)
    DisposableEffect(Unit) {
        onDispose { store.save(latestSettings) }
    }

    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    FlightTrackerTheme(darkTheme = darkTheme, settings = settings) {
        Box {
            FlightMapScreen(
                settings = settings,
                onOpenSettings = { showSettings = true }
            )
            if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    onSettingsChange = { settings = it },
                    onBack = { showSettings = false }
                )
            }
        }
    }
}
