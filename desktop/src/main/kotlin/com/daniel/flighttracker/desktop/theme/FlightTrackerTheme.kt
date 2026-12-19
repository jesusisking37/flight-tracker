package com.daniel.flighttracker.desktop.theme

import androidx.compose.foundation.background
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.daniel.flighttracker.data.AppColor
import com.daniel.flighttracker.data.Settings
import com.daniel.flighttracker.data.TextColorMode

/** The neutral (non-accent) colors of the light or dark look. */
internal class Neutrals(
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color
)

internal val DarkNeutrals = Neutrals(
    background = Color(0xFF0B1026), onBackground = Color(0xFFE2E7F5),
    surface = Color(0xFF141B33), onSurface = Color(0xFFE2E7F5),
    surfaceVariant = Color(0xFF232B45), onSurfaceVariant = Color(0xFFB7C2DD),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6)
)

internal val LightNeutrals = Neutrals(
    background = Color(0xFFF7F9FE), onBackground = Color(0xFF171A20),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF171A20),
    surfaceVariant = Color(0xFFE0E4EC), onSurfaceVariant = Color(0xFF44474E),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)

private fun baseScheme(t: AppTones, n: Neutrals, dark: Boolean): ColorScheme =
    if (dark) {
        darkColorScheme(
            primary = t.primary, onPrimary = t.onPrimary,
            primaryContainer = t.primaryContainer, onPrimaryContainer = t.onPrimaryContainer,
            secondary = t.secondary, secondaryContainer = t.secondaryContainer,
            onSecondaryContainer = t.onSecondaryContainer, tertiary = t.tertiary,
            background = n.background, onBackground = n.onBackground,
            surface = n.surface, onSurface = n.onSurface,
            surfaceVariant = n.surfaceVariant, onSurfaceVariant = n.onSurfaceVariant,
            error = n.error, errorContainer = n.errorContainer, onErrorContainer = n.onErrorContainer
        )
    } else {
        lightColorScheme(
            primary = t.primary, onPrimary = t.onPrimary,
            primaryContainer = t.primaryContainer, onPrimaryContainer = t.onPrimaryContainer,
            secondary = t.secondary, secondaryContainer = t.secondaryContainer,
            onSecondaryContainer = t.onSecondaryContainer, tertiary = t.tertiary,
            background = n.background, onBackground = n.onBackground,
            surface = n.surface, onSurface = n.onSurface,
            surfaceVariant = n.surfaceVariant, onSurfaceVariant = n.onSurfaceVariant,
            error = n.error, errorContainer = n.errorContainer, onErrorContainer = n.onErrorContainer
        )
    }

private fun buildScheme(
    dark: Boolean,
    appColor: AppColor,
    customAppColor: Int,
    textColorMode: TextColorMode,
    customTextColor: Int,
    surfaceTint: Float
): ColorScheme {
    val tones = tonesFor(appColor, dark, Color(customAppColor))
    var scheme = baseScheme(tones, if (dark) DarkNeutrals else LightNeutrals, dark)
    if (textColorMode == TextColorMode.CUSTOM) {
        scheme = scheme.copy(onSurface = Color(customTextColor), onBackground = Color(customTextColor))
    }
    if (surfaceTint > 0f) {
        val t = surfaceTint.coerceIn(0f, 1f)
        scheme = scheme.copy(
            background = lerp(scheme.background, tones.primary, t),
            surface = lerp(scheme.surface, tones.primary, t),
            surfaceVariant = lerp(scheme.surfaceVariant, tones.primary, t * 1.4f)
        )
    }
    return scheme
}

@Composable
fun FlightTrackerTheme(
    darkTheme: Boolean,
    settings: Settings,
    content: @Composable () -> Unit
) {
    val scheme = remember(
        darkTheme, settings.appColor, settings.customAppColor,
        settings.textColorMode, settings.customTextColor, settings.surfaceTint
    ) {
        buildScheme(
            darkTheme, settings.appColor, settings.customAppColor,
            settings.textColorMode, settings.customTextColor, settings.surfaceTint
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
