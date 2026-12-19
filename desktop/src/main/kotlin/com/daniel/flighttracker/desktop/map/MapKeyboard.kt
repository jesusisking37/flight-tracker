package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

private const val PAN_FRACTION = 0.2

/** Arrow keys / WASD move the map, + and - zoom, Home returns to the start view. */
fun Modifier.mapKeyboard(mapState: MapState, onHome: () -> Unit): Modifier = onKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
    val vp = mapState.viewport
    when (event.key) {
        Key.DirectionUp, Key.W -> mapState.pan(0.0, -vp.height * PAN_FRACTION)
        Key.DirectionDown, Key.S -> mapState.pan(0.0, vp.height * PAN_FRACTION)
        Key.DirectionLeft, Key.A -> mapState.pan(-vp.width * PAN_FRACTION, 0.0)
        Key.DirectionRight, Key.D -> mapState.pan(vp.width * PAN_FRACTION, 0.0)
        Key.Equals, Key.Plus, Key.NumPadAdd -> mapState.zoomAtCenter(1)
        Key.Minus, Key.NumPadSubtract -> mapState.zoomAtCenter(-1)
        Key.Home -> onHome()
        else -> return@onKeyEvent false
    }
    true
}
