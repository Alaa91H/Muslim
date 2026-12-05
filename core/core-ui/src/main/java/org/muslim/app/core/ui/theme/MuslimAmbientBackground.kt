package org.muslim.app.core.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The shell may compose a screen scaffold inside another scaffold. The first
 * backdrop owns the moving layer; inner scaffolds must not paint another
 * opaque field over it or restart its animation phase.
 */
private val LocalMuslimAmbientActive = staticCompositionLocalOf { false }

/**
 * Automatic ambient backdrop: the mode's page colour plus two slow, low-alpha
 * accent glows. It derives everything from the active palette, so light, dark
 * and AMOLED change without a user setting. Motion is purely decorative and is
 * frozen for reduce-motion and high-contrast users.
 */
@Composable
fun MuslimAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (LocalMuslimAmbientActive.current) {
        Box(modifier = modifier.fillMaxSize(), content = content)
        return
    }

    val palette = glassPalette()
    val reduceMotion = LocalMuslimMotionPreferences.current.reduceMotion
    val animated = !reduceMotion && !palette.highContrast
    val progress = if (animated) ambientProgress() else 0.25f
    val primary = glassAmbientPrimary()
    val secondary = glassAmbientSecondary()
    val primaryAlpha = when {
        palette.isOled -> 0.20f
        palette.isLight -> 0.52f
        else -> 0.60f
    }
    val secondaryAlpha = when {
        palette.isOled -> 0.14f
        palette.isLight -> 0.38f
        else -> 0.44f
    }
    val start = glassBackground()

    CompositionLocalProvider(LocalMuslimAmbientActive provides true) {
        Box(modifier = modifier.fillMaxSize().background(start)) {
            if (!palette.highContrast) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val phase = progress * 2f * PI.toFloat()
                    val first = Offset(
                        x = size.width * (0.22f + 0.10f * sin(phase)),
                        y = size.height * (0.18f + 0.07f * cos(phase)),
                    )
                    val second = Offset(
                        x = size.width * (0.80f - 0.09f * cos(phase)),
                        y = size.height * (0.78f + 0.06f * sin(phase)),
                    )
                    // Slow pulse: depth without changing the mode's contrast.
                    val pulse = 1f + 0.05f * sin(phase * 2f)
                    val radius = size.maxDimension * 0.66f * pulse
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primary.copy(alpha = primaryAlpha),
                                primary.copy(alpha = 0f),
                            ),
                            center = first,
                            radius = radius,
                        ),
                        radius = radius,
                        center = first,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                secondary.copy(alpha = secondaryAlpha),
                                secondary.copy(alpha = 0f),
                            ),
                            center = second,
                            radius = radius * 0.84f,
                        ),
                        radius = radius * 0.84f,
                        center = second,
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun ambientProgress(): Float {
    val transition = rememberInfiniteTransition(label = "muslim-ambient")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "muslim-ambient-progress",
    )
    return value
}
