package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.daniel.flighttracker.data.Settings
import kotlin.math.roundToInt

private val RowHeight = 56.dp
private val RowGap = 6.dp

/** Switch each flight-card element on/off and drag the handle (long press) to reorder. */
@Composable
internal fun CardOrderEditor(settings: Settings, onChange: (Settings) -> Unit) {
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableStateOf(0f) }
    val rowPitch = with(LocalDensity.current) { (RowHeight + RowGap).toPx() }
    val latest by rememberUpdatedState(settings)

    fun targetFor(from: Int): Int =
        (from + (dragOffsetY / rowPitch).roundToInt()).coerceIn(0, latest.cardOrder.lastIndex)

    val dropTarget = draggingIndex?.let { targetFor(it) }

    settings.cardOrder.forEachIndexed { index, element ->
        val enabled = element !in settings.hiddenCardElements
        val currentIndex by rememberUpdatedState(index)
        val isDragging = draggingIndex == index

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = RowGap / 2)
                .then(
                    if (isDragging) Modifier.zIndex(10f).graphicsLayer { translationY = dragOffsetY }
                    else Modifier
                ),
            shape = MaterialTheme.shapes.medium,
            color = if (isDragging) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDragging) 8.dp else 0.dp
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RowHeight)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(
                        checked = enabled,
                        onCheckedChange = { on ->
                            val hidden = latest.hiddenCardElements
                            onChange(
                                latest.copy(hiddenCardElements = if (on) hidden - element else hidden + element)
                            )
                        },
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = element.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp, end = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .then(
                                if (enabled) Modifier.pointerInput(Unit) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            draggingIndex = currentIndex
                                            dragOffsetY = 0f
                                        },
                                        onDragEnd = {
                                            draggingIndex?.let { from ->
                                                val to = targetFor(from)
                                                if (to != from) {
                                                    val order = latest.cardOrder.toMutableList()
                                                    order.add(to, order.removeAt(from))
                                                    onChange(latest.copy(cardOrder = order))
                                                }
                                            }
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggingIndex = null
                                            dragOffsetY = 0f
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragOffsetY += amount.y
                                        }
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        DragHandleDots(
                            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
                if (!isDragging && index == dropTarget) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .height(3.dp)
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun DragHandleDots(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val dotRadius = size.minDimension * 0.09f
        val spacing = size.width / 3f
        for (i in 0..2) {
            drawCircle(
                color = tint,
                radius = dotRadius,
                center = Offset(spacing * (i + 0.5f), size.height / 2f)
            )
        }
    }
}
