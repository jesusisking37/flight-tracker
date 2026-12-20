package com.daniel.flighttracker.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.daniel.flighttracker.data.AircraftMetadata
import com.daniel.flighttracker.data.CardElement
import com.daniel.flighttracker.data.Flight
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.data.formatAltitude
import com.daniel.flighttracker.data.formatSpeed
import com.daniel.flighttracker.data.groupedForCard
import kotlin.math.roundToInt

/** The card with details of the selected aircraft. What it shows is controlled by the settings. */
@Composable
fun FlightDetailsCard(
    flight: Flight,
    metadata: AircraftMetadata?,
    settings: Settings,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = flight.callsign?.trim()?.ifBlank { null } ?: "Unknown flight",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            settings.visibleCardElements.groupedForCard().forEachIndexed { index, block ->
                if (index > 0) Spacer(Modifier.height(10.dp))
                when (block.first()) {
                    CardElement.INFO -> AircraftInfoBlock(flight, metadata)
                    CardElement.STATUS -> StatusBlock(flight.onGround)
                    else -> StatRow(block, flight, settings)
                }
            }
        }
    }
}

@Composable
private fun AircraftInfoBlock(flight: Flight, metadata: AircraftMetadata?) {
    val model = metadata?.modelLabel
    Text(
        text = model ?: "Loading aircraft model…",
        style = MaterialTheme.typography.titleSmall,
        color = if (model == null) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 2.dp)
    )
    val registration = metadata?.registration?.trim()?.takeIf { it.isNotBlank() }
    Text(
        text = listOfNotNull(registration, flight.originCountry ?: "Unknown origin").joinToString("  •  "),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    metadata?.operator?.let { operator ->
        Text(
            text = "Operated by $operator",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun StatusBlock(onGround: Boolean) {
    val color = if (onGround) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (onGround) "On the ground" else "Airborne",
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

@Composable
private fun StatRow(stats: List<CardElement>, flight: Flight, settings: Settings) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stats.forEach { stat ->
            val (label, value) = when (stat) {
                CardElement.ALT -> "ALT" to formatAltitude(flight.baroAltitude ?: flight.geoAltitude, settings.altitudeUnit)
                CardElement.SPD -> "SPD" to formatSpeed(flight.velocity, settings.speedUnit)
                CardElement.HDG -> "HDG" to (flight.heading?.let { "${it.roundToInt()}°" } ?: "—")
                CardElement.VS -> "VS" to (flight.verticalRate?.let { "${it.roundToInt()} m/s" } ?: "—")
                else -> return@forEach
            }
            DetailStat(label, value, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DetailStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
