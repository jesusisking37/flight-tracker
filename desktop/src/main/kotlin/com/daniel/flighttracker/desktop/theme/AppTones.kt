package com.daniel.flighttracker.desktop.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.daniel.flighttracker.data.AppColor
import com.daniel.flighttracker.data.Settings

data class AppTones(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color
)

/** Accent colors for one of the built-in palettes (or [custom] for [AppColor.CUSTOM]). */
fun tonesFor(color: AppColor, dark: Boolean, custom: Color = Color(Settings.DEFAULT_ACCENT)): AppTones = when (color) {
    AppColor.BLUE -> if (dark) {
        AppTones(
            Color(0xFF4FA3FF), Color(0xFF00264D), Color(0xFF123C6E), Color(0xFFCFE5FF),
            Color(0xFF8FB7E8), Color(0xFF234061), Color(0xFFCFE5FF), Color(0xFFB6E0C0)
        )
    } else {
        AppTones(
            Color(0xFF0A66C2), Color.White, Color(0xFFD3E4FF), Color(0xFF001C3D),
            Color(0xFF00658A), Color(0xFFC9E6FF), Color(0xFF001E2D), Color(0xFF1E6B47)
        )
    }

    AppColor.GREEN -> if (dark) {
        AppTones(
            Color(0xFF4CD17D), Color(0xFF00391D), Color(0xFF0B5B30), Color(0xFFA9F0C3),
            Color(0xFF8FD6A5), Color(0xFF24532F), Color(0xFFCFE9D1), Color(0xFFC9E88F)
        )
    } else {
        AppTones(
            Color(0xFF0E7A3D), Color.White, Color(0xFFA9F0C3), Color(0xFF00230F),
            Color(0xFF006B46), Color(0xFF9EE8BF), Color(0xFF002017), Color(0xFF557C00)
        )
    }

    AppColor.TEAL -> if (dark) {
        AppTones(
            Color(0xFF5EC8C0), Color(0xFF003C38), Color(0xFF155A55), Color(0xFFA9EEE8),
            Color(0xFF8FD0C8), Color(0xFF245F5A), Color(0xFFCFEBE6), Color(0xFFA9E8D9)
        )
    } else {
        AppTones(
            Color(0xFF006B64), Color.White, Color(0xFFA9EEE8), Color(0xFF003C38),
            Color(0xFF4B6D68), Color(0xFFCFEBE6), Color(0xFF06342F), Color(0xFF3D6D5D)
        )
    }

    AppColor.PURPLE -> if (dark) {
        AppTones(
            Color(0xFFB98AFF), Color(0xFF2A005E), Color(0xFF54239B), Color(0xFFE8D7FF),
            Color(0xFFCFB2FF), Color(0xFF4B2E73), Color(0xFFE8D7FF), Color(0xFFE2B6FF)
        )
    } else {
        AppTones(
            Color(0xFF7C4DCC), Color.White, Color(0xFFE8D7FF), Color(0xFF2A005E),
            Color(0xFF6E51A8), Color(0xFFE8D7FF), Color(0xFF260E4D), Color(0xFF8A5BB8)
        )
    }

    AppColor.ORANGE -> if (dark) {
        AppTones(
            Color(0xFFFFA75C), Color(0xFF452500), Color(0xFF7A3D00), Color(0xFFFFDDBB),
            Color(0xFFFFC48D), Color(0xFF5C3A17), Color(0xFFFFE3C7), Color(0xFFFFB380)
        )
    } else {
        AppTones(
            Color(0xFF9A4A00), Color.White, Color(0xFFFFDDBB), Color(0xFF452500),
            Color(0xFF8A5400), Color(0xFFFFE2BC), Color(0xFF2B1600), Color(0xFF9A4A00)
        )
    }

    AppColor.RED -> if (dark) {
        AppTones(
            Color(0xFFFF8A80), Color(0xFF600000), Color(0xFF932323), Color(0xFFFFD9D2),
            Color(0xFFFFB0A8), Color(0xFF6D3A37), Color(0xFFFFD9D2), Color(0xFFFFC9C1)
        )
    } else {
        AppTones(
            Color(0xFFB3261E), Color.White, Color(0xFFFFDAD4), Color(0xFF3F0200),
            Color(0xFF8F4B44), Color(0xFFFFDAD4), Color(0xFF380905), Color(0xFF9C4A45)
        )
    }

    AppColor.CUSTOM -> deriveTones(custom, dark)
}

/** Builds a full set of accent tones from a single chosen color. */
fun deriveTones(primary: Color, dark: Boolean): AppTones {
    val onPrimary = if (primary.luminance() > 0.55f) Color(0xFF171A20) else Color.White
    val containerBase = if (dark) DarkNeutrals.surface else Color.White
    val container = lerp(primary, containerBase, 0.72f)
    val onContainer = if (dark) lerp(primary, Color.White, 0.6f) else lerp(primary, Color.Black, 0.45f)
    val hsv = primary.toHsv()
    val secondaryH = (hsv.h + 30f) % 360f
    val tertiaryH = (hsv.h - 30f + 360f) % 360f
    val s2 = hsv.s * 0.55f
    val v2 = if (dark) 0.92f else 0.45f
    val secondary = hsvToColor(secondaryH, s2, v2)
    val tertiary = hsvToColor(tertiaryH, s2 * 0.8f, v2)
    val secondaryContainer = lerp(secondary, containerBase, 0.78f)
    val onContainerText = if (dark) Color(0xFFE2E7F5) else Color(0xFF171A20)
    return AppTones(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onContainerText,
        tertiary = tertiary
    )
}

