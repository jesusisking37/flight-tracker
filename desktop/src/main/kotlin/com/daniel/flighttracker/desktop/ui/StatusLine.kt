package com.daniel.flighttracker.desktop.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

private val LiveGreen = Color(0xFF22C55E)
private val UtcClock: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** The pill at the bottom: aircraft count, clock, remaining credits, or the current error. */
@Composable
fun StatusLine(
    count: Int,
    error: String?,
    remainingCredits: Int?,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val time = Instant.ofEpochMilli(now).atZone(ZoneOffset.UTC).format(UtcClock)
    val credits = remainingCredits?.let { " • $it credits" } ?: ""
    val live = error == null && count > 0

    val pulse = rememberInfiniteTransition(label = "live")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot"
    )
    val colors = MaterialTheme.colorScheme
    val dotColor = when {
        error != null -> colors.error
        live -> LiveGreen
        else -> colors.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (error != null) colors.errorContainer.copy(alpha = 0.95f)
        else colors.surface.copy(alpha = 0.92f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = if (live || error != null) dotAlpha else 0.6f))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    error != null -> error
                    count == 0 -> "No aircraft in view • $time UTC"
                    else -> "$count aircraft tracked • $time UTC$credits"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (error != null) colors.onErrorContainer else colors.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
