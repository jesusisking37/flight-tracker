package com.daniel.flighttracker.desktop.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.daniel.flighttracker.data.AircraftIcon
import com.daniel.flighttracker.data.Settings

private val AirborneFill = Color(Settings.DEFAULT_ACCENT)
private val PreviewOutline = Color.Black.copy(alpha = 0.7f)
private const val OUTLINE_PX = 1.5f

/** Corner points (x, y pairs) of the aircraft silhouette: nose up, centered on 0,0, about 1 unit big. */
private val SilhouettePoints = floatArrayOf(
        0.1602f, 0.4990f, 0.1445f, 0.4951f, 0.1348f, 0.4951f, 0.1328f, 0.4932f,
        0.1230f, 0.4932f, 0.1113f, 0.4893f, 0.0781f, 0.4854f, 0.0664f, 0.4814f,
        0.0449f, 0.4795f, 0.0332f, 0.4756f, 0.0117f, 0.4736f, 0.0098f, 0.4717f,
        -0.0117f, 0.4717f, -0.0234f, 0.4756f, -0.1016f, 0.4873f, -0.1035f, 0.4893f,
        -0.1348f, 0.4932f, -0.1465f, 0.4971f, -0.1631f, 0.4980f, -0.1631f, 0.4453f,
        -0.0537f, 0.3848f, -0.0576f, 0.2676f, -0.0596f, 0.2656f, -0.0596f, 0.2227f,
        -0.0615f, 0.2207f, -0.0615f, 0.1777f, -0.0635f, 0.1758f, -0.0635f, 0.1328f,
        -0.0654f, 0.1309f, -0.0654f, 0.0879f, -0.0674f, 0.0859f, -0.0684f, 0.0557f,
        -0.2148f, 0.1143f, -0.2246f, 0.1201f, -0.2480f, 0.1279f, -0.2578f, 0.1338f,
        -0.2812f, 0.1416f, -0.2910f, 0.1475f, -0.3145f, 0.1553f, -0.3242f, 0.1611f,
        -0.4043f, 0.1924f, -0.4141f, 0.1982f, -0.4238f, 0.2021f, -0.4268f, 0.2012f,
        -0.4268f, 0.1211f, -0.2705f, 0.0059f, -0.2686f, 0.0020f, -0.2676f, -0.0869f,
        -0.2051f, -0.0869f, -0.2041f, -0.0469f, -0.2012f, -0.0459f, -0.0732f, -0.1406f,
        -0.0732f, -0.3496f, -0.0713f, -0.3516f, -0.0713f, -0.3730f, -0.0693f, -0.3750f,
        -0.0674f, -0.3984f, -0.0576f, -0.4355f, -0.0439f, -0.4668f, -0.0361f, -0.4785f,
        -0.0195f, -0.4951f, -0.0078f, -0.5010f, 0.0059f, -0.5010f, 0.0176f, -0.4951f,
        0.0342f, -0.4785f, 0.0479f, -0.4551f, 0.0635f, -0.4082f, 0.0674f, -0.3750f,
        0.0693f, -0.3730f, 0.0693f, -0.3516f, 0.0713f, -0.3496f, 0.0713f, -0.1406f,
        0.1992f, -0.0459f, 0.2021f, -0.0469f, 0.2031f, -0.0869f, 0.2656f, -0.0869f,
        0.2666f, 0.0020f, 0.2686f, 0.0059f, 0.4248f, 0.1211f, 0.4238f, 0.2021f,
        0.3652f, 0.1787f, 0.3555f, 0.1729f, 0.3320f, 0.1650f, 0.3223f, 0.1592f,
        0.2988f, 0.1514f, 0.2891f, 0.1455f, 0.2656f, 0.1377f, 0.2559f, 0.1318f,
        0.2324f, 0.1240f, 0.2227f, 0.1182f, 0.1992f, 0.1104f, 0.1895f, 0.1045f,
        0.1660f, 0.0967f, 0.1562f, 0.0908f, 0.1328f, 0.0830f, 0.1230f, 0.0771f,
        0.0996f, 0.0693f, 0.0898f, 0.0635f, 0.0703f, 0.0557f, 0.0654f, 0.0566f,
        0.0518f, 0.3848f, 0.1611f, 0.4453f, 0.1602f, 0.4990f
)

private fun pathOf(points: FloatArray): Path = Path().apply {
    moveTo(points[0], points[1])
    for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
    close()
}

/**
 * The marker outlines, built once at unit size and scaled when drawn.
 * (Rebuilding a 100-point path for every aircraft on every frame was the slowest part of drawing.)
 */
object MarkerShapes {
    private val arrow: Path = pathOf(floatArrayOf(0f, -0.36f, -0.38f, 0.36f, 0f, 0.24f, 0.38f, 0.36f))
    private val aircraft: Path = pathOf(SilhouettePoints)

    fun pathFor(icon: AircraftIcon): Path = when (icon) {
        AircraftIcon.ARROW -> arrow
        AircraftIcon.AIRCRAFT -> aircraft
    }
}

/** Draws one aircraft marker centered on [at], [sizePx] pixels big, pointing along [headingDeg]. */
fun DrawScope.drawMarker(
    icon: AircraftIcon,
    at: Offset,
    sizePx: Float,
    headingDeg: Float,
    fill: Color,
    outline: Color
) {
    withTransform({
        translate(at.x, at.y)
        rotate(headingDeg, pivot = Offset.Zero)
        scale(sizePx, sizePx, pivot = Offset.Zero)
    }) {
        val path = MarkerShapes.pathFor(icon)
        drawPath(path, fill)
        drawPath(path, outline, style = Stroke(OUTLINE_PX / sizePx))
    }
}

/** A small standalone preview of a marker (used in Settings). */
@Composable
fun PlaneIcon(icon: AircraftIcon, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawMarker(icon, center, size.minDimension, 0f, AirborneFill, PreviewOutline)
    }
}
