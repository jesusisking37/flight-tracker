package com.daniel.flighttracker.desktop.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.AircraftIcon
import com.daniel.flighttracker.desktop.map.PlaneIcon

@Composable
private fun MiniMapBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFFEAE5D8))

        drawRoundRect(
            color = Color(0xFFC6DDAE),
            topLeft = Offset(w * 0.08f, h * 0.56f),
            size = Size(w * 0.32f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawCircle(
            color = Color(0xFFAFD7E8),
            radius = w * 0.11f,
            center = Offset(w * 0.80f, h * 0.18f)
        )

        val main = w * 0.05f
        val minor = w * 0.03f
        drawLine(Color(0xFFC9C1AF), Offset(0f, h * 0.40f), Offset(w, h * 0.46f), strokeWidth = main + w * 0.02f)
        drawLine(Color(0xFFFFFFFF), Offset(0f, h * 0.40f), Offset(w, h * 0.46f), strokeWidth = main)
        drawLine(Color(0xFFC9C1AF), Offset(0f, h * 0.82f), Offset(w, h * 0.74f), strokeWidth = main + w * 0.02f)
        drawLine(Color(0xFFFFFFFF), Offset(0f, h * 0.82f), Offset(w, h * 0.74f), strokeWidth = main)
        drawLine(Color(0xFFC9C1AF), Offset(w * 0.24f, 0f), Offset(w * 0.20f, h), strokeWidth = main + w * 0.02f)
        drawLine(Color(0xFFFFFFFF), Offset(w * 0.24f, 0f), Offset(w * 0.20f, h), strokeWidth = main)
        drawLine(Color(0xFFC9C1AF), Offset(w * 0.66f, 0f), Offset(w * 0.70f, h), strokeWidth = main + w * 0.02f)
        drawLine(Color(0xFFFFFFFF), Offset(w * 0.66f, 0f), Offset(w * 0.70f, h), strokeWidth = main)
        drawLine(Color(0xFFFFFFFF), Offset(0f, h * 0.10f), Offset(w * 0.55f, h * 0.06f), strokeWidth = minor)
        drawLine(Color(0xFFFFFFFF), Offset(w * 0.92f, h * 0.60f), Offset(w, h * 0.68f), strokeWidth = minor)
    }
}

@Composable
internal fun IconOptionCard(
    icon: AircraftIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            ) {
                MiniMapBackground(Modifier.fillMaxSize())
                PlaneIcon(
                    icon = icon,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
            }
            Text(
                text = icon.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
