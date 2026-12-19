package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.desktop.theme.hsvToColor
import com.daniel.flighttracker.desktop.theme.toHsv

@Composable
internal fun HsvColorPicker(
    color: Color,
    label: String,
    onColorChange: (Color) -> Unit
) {
    val initial = remember { color.toHsv() }
    var hue by remember { mutableStateOf(initial.h) }
    var sat by remember { mutableStateOf(initial.s) }
    var value by remember { mutableStateOf(initial.v) }

    val current = hsvToColor(hue, sat, value)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = current,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(48.dp)
                ) {}
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "#%06X".format(0xFFFFFF and current.toArgb()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HueBar(
                hue = hue,
                onHueChange = { hue = it },
                onCommit = { onColorChange(hsvToColor(hue, sat, value)) }
            )

            Spacer(Modifier.height(12.dp))

            SvSquare(
                hue = hue,
                saturation = sat,
                value = value,
                onSvChange = { s, v ->
                    sat = s
                    value = v
                },
                onCommit = { onColorChange(hsvToColor(hue, sat, value)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Text(
                text = "Tap or drag in the square to pick your color",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun HueBar(
    hue: Float,
    onHueChange: (Float) -> Unit,
    onCommit: () -> Unit
) {
    val brush = remember {
        Brush.horizontalGradient(
            listOf(
                Color(0xFFFF0000), Color(0xFFFFFF00), Color(0xFF00FF00),
                Color(0xFF00FFFF), Color(0xFF0000FF), Color(0xFFFF00FF), Color(0xFFFF0000)
            )
        )
    }
    var barWidth by remember { mutableStateOf(0f) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(brush)
            .onSizeChanged { barWidth = it.width.toFloat() }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onHueChange((offset.x / barWidth).coerceIn(0f, 1f) * 360f)
                    onCommit()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { onCommit() },
                    onDragCancel = { onCommit() },
                    onDrag = { change, _ ->
                        change.consume()
                        onHueChange((change.position.x / barWidth).coerceIn(0f, 1f) * 360f)
                    }
                )
            }
    ) {
        Canvas(Modifier.matchParentSize()) {
            val x = (hue / 360f).coerceIn(0f, 1f) * size.width
            val center = Offset(x, size.height / 2f)
            drawCircle(
                color = Color.Black.copy(alpha = 0.4f),
                radius = size.height * 0.52f,
                center = center,
                style = Stroke(size.height * 0.20f)
            )
            drawCircle(
                color = Color.White,
                radius = size.height * 0.52f,
                center = center,
                style = Stroke(size.height * 0.14f)
            )
        }
    }
}

@Composable
private fun SvSquare(
    hue: Float,
    saturation: Float,
    value: Float,
    onSvChange: (Float, Float) -> Unit,
    onCommit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColor = remember(hue) { hsvToColor(hue, 1f, 1f) }
    var w by remember { mutableStateOf(0f) }
    var h by remember { mutableStateOf(0f) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color.White, hueColor)))
            .onSizeChanged {
                w = it.width.toFloat()
                h = it.height.toFloat()
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSvChange(
                        (offset.x / w).coerceIn(0f, 1f),
                        1f - (offset.y / h).coerceIn(0f, 1f)
                    )
                    onCommit()
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { onCommit() },
                    onDragCancel = { onCommit() },
                    onDrag = { change, _ ->
                        change.consume()
                        onSvChange(
                            (change.position.x / w).coerceIn(0f, 1f),
                            1f - (change.position.y / h).coerceIn(0f, 1f)
                        )
                    }
                )
            }
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        }
        Canvas(Modifier.matchParentSize()) {
            val x = saturation * size.width
            val y = (1f - value) * size.height
            val radius = size.height * 0.08f
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = radius,
                center = Offset(x, y),
                style = Stroke(3.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = radius,
                center = Offset(x, y),
                style = Stroke(2.dp.toPx())
            )
        }
    }
}

@Composable
internal fun ColorSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = color,
            border = BorderStroke(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.size(36.dp)
        ) {
            if (selected) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
