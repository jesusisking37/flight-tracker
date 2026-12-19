package com.daniel.flighttracker.desktop.map

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.hypot

private const val TAP_SLOP_PX = 10f
private const val DOUBLE_CLICK_MS = 400L
private const val DOUBLE_CLICK_SLOP_PX = 16f

/** What the user did on the map. Pixel positions are relative to the map's top-left corner. */
interface MapGestureListener {
    fun onPress()
    /** The map was dragged: the content moves with the mouse, so these are the *view* movement. */
    fun onPan(dx: Double, dy: Double)
    fun onTap(x: Double, y: Double, isDoubleClick: Boolean)
    fun onScroll(deltaX: Float, deltaY: Float, x: Float, y: Float)
}

/** Turns raw mouse events into drags, clicks, double clicks and wheel scrolling. */
fun Modifier.mapGestures(listener: MapGestureListener): Modifier = pointerInput(listener) {
    awaitPointerEventScope {
        var pressX = 0f
        var pressY = 0f
        var lastX = 0f
        var lastY = 0f
        var pressed = false
        var lastTapAt = 0L
        var lastTapX = 0f
        var lastTapY = 0f

        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            when (event.type) {
                PointerEventType.Press -> {
                    listener.onPress()
                    pressed = true
                    pressX = change.position.x
                    pressY = change.position.y
                    lastX = pressX
                    lastY = pressY
                }
                PointerEventType.Move -> if (pressed) {
                    listener.onPan(
                        -(change.position.x - lastX).toDouble(),
                        -(change.position.y - lastY).toDouble()
                    )
                    lastX = change.position.x
                    lastY = change.position.y
                }
                PointerEventType.Release -> if (pressed) {
                    pressed = false
                    val moved = hypot(change.position.x - pressX, change.position.y - pressY)
                    if (moved < TAP_SLOP_PX) {
                        val now = System.currentTimeMillis()
                        val isDouble = now - lastTapAt in 1..DOUBLE_CLICK_MS &&
                            hypot(pressX - lastTapX, pressY - lastTapY) < DOUBLE_CLICK_SLOP_PX
                        listener.onTap(pressX.toDouble(), pressY.toDouble(), isDouble)
                        lastTapAt = if (isDouble) 0L else now
                        lastTapX = pressX
                        lastTapY = pressY
                    }
                }
                PointerEventType.Scroll -> listener.onScroll(
                    change.scrollDelta.x, change.scrollDelta.y,
                    change.position.x, change.position.y
                )
            }
            event.changes.forEach { it.consume() }
        }
    }
}
