package com.daniel.flighttracker.desktop

import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Flight Tracker",
        state = rememberWindowState(
            placement = WindowPlacement.Maximized,
            size = DpSize(1280.dp, 800.dp)
        )
    ) {
        window.minimumSize = Dimension(720, 480)
        FlightTrackerRoot()
    }
}
