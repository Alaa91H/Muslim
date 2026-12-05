package org.muslim.app.feature.prayertimes.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import org.muslim.app.core.common.prayer.Prayer
import kotlin.math.cos
import kotlin.math.sin

/** Exact 200% size contract shared by the hero and the daily rows. */
object PrayerGlyphSizes {
    val Hero = 96.dp
    val Row = 48.dp
    val RowMinHeight = 72.dp
}

/**
 * One drawing family for the five prayers plus sunrise.
 *
 * Everything is constructed on the same 48x48 grid: a geometrically cut
 * crescent (difference of two circles, not guessed cubic curves), four-point
 * stars, an eight-ray sun, a single horizon weight and a fixed body/light
 * stroke pair. The glyph scales cleanly from the 48dp row to the 96dp hero.
 */
@Composable
@Suppress("CyclomaticComplexMethod") // One deliberate branch per prayer silhouette.
fun PrayerGlyph(
    prayer: Prayer,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f) return@Canvas
        val line = s * 0.072f
        val light = s * 0.050f
        val bodyColor = tint
        val lightColor = tint.copy(alpha = 0.68f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val horizonY = cy + s * 0.30f

        fun ray(
            center: Offset,
            angleDegrees: Float,
            inner: Float,
            outer: Float,
            width: Float = light,
        ) {
            val radians = Math.toRadians(angleDegrees.toDouble())
            val dx = cos(radians).toFloat()
            val dy = sin(radians).toFloat()
            drawLine(
                color = lightColor,
                start = Offset(center.x + dx * inner, center.y + dy * inner),
                end = Offset(center.x + dx * outer, center.y + dy * outer),
                strokeWidth = width,
                cap = StrokeCap.Round,
            )
        }

        fun crescent(center: Offset, radius: Float) {
            val outer = Path().apply { addOval(Rect(center, radius)) }
            val cut = Path().apply {
                addOval(
                    Rect(
                        center = Offset(center.x + radius * 0.42f, center.y - radius * 0.10f),
                        radius = radius * 0.84f,
                    ),
                )
            }
            val moon = Path().apply { op(outer, cut, PathOperation.Difference) }
            drawPath(path = moon, color = bodyColor)
        }

        fun star(center: Offset, radius: Float) {
            val inner = radius * 0.24f
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + inner, center.y - inner)
                lineTo(center.x + radius, center.y)
                lineTo(center.x + inner, center.y + inner)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - inner, center.y + inner)
                lineTo(center.x - radius, center.y)
                lineTo(center.x - inner, center.y - inner)
                close()
            }
            drawPath(path = path, color = bodyColor)
        }

        fun horizon(y: Float = horizonY) {
            drawLine(
                color = lightColor,
                start = Offset(cx - s * 0.33f, y),
                end = Offset(cx + s * 0.33f, y),
                strokeWidth = light,
                cap = StrokeCap.Round,
            )
        }

        fun sun(center: Offset, radius: Float, rays: Boolean = true, lowerOnly: Boolean = false) {
            drawCircle(color = bodyColor, radius = radius, center = center)
            if (!rays) return
            val angles = if (lowerOnly) {
                listOf(200f, 225f, 250f, 290f, 315f, 340f)
            } else {
                listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f)
            }
            angles.forEach { angle ->
                ray(center, angle, radius + s * 0.075f, radius + s * 0.155f)
            }
        }

        fun risingSun(center: Offset, radius: Float, rays: Boolean) {
            drawArc(
                color = bodyColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = line, cap = StrokeCap.Round),
            )
            if (rays) {
                listOf(205f, 230f, 255f, 285f, 310f, 335f).forEach { angle ->
                    ray(center, angle, radius + s * 0.07f, radius + s * 0.15f)
                }
            }
        }

        when (prayer) {
            Prayer.Fajr -> {
                crescent(Offset(cx - s * 0.03f, cy - s * 0.08f), s * 0.20f)
                star(Offset(cx + s * 0.25f, cy - s * 0.27f), s * 0.042f)
                star(Offset(cx + s * 0.34f, cy - s * 0.06f), s * 0.026f)
                horizon()
            }

            Prayer.Sunrise -> {
                val center = Offset(cx, horizonY)
                risingSun(center, s * 0.18f, rays = true)
                horizon()
            }

            Prayer.Dhuhr -> {
                sun(Offset(cx, cy - s * 0.02f), s * 0.16f)
            }

            Prayer.Asr -> {
                val center = Offset(cx, cy + s * 0.10f)
                sun(center, s * 0.15f, lowerOnly = true)
                horizon(cy + s * 0.34f)
            }

            Prayer.Maghrib -> {
                val center = Offset(cx, horizonY)
                drawArc(
                    color = bodyColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(center.x - s * 0.18f, center.y - s * 0.18f),
                    size = Size(s * 0.36f, s * 0.36f),
                )
                listOf(205f, 230f, 255f, 285f, 310f, 335f).forEach { angle ->
                    ray(center, angle, s * 0.25f, s * 0.33f)
                }
                horizon()
                star(Offset(cx + s * 0.29f, cy - s * 0.29f), s * 0.040f)
            }

            Prayer.Isha -> {
                crescent(Offset(cx - s * 0.02f, cy - s * 0.02f), s * 0.21f)
                star(Offset(cx + s * 0.26f, cy - s * 0.25f), s * 0.040f)
                star(Offset(cx + s * 0.35f, cy + s * 0.02f), s * 0.024f)
            }
        }
    }
}