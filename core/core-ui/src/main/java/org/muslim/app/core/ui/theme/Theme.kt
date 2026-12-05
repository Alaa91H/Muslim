package org.muslim.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.designsystem.MuslimTypography
import org.muslim.app.core.ui.accessibility.AccessibilityVisuals
import org.muslim.app.core.ui.accessibility.LocalAccessibilityVisuals

/** Resolved colour roles for the current Liquid Glass appearance. */
val LocalMuslimThemePalette = staticCompositionLocalOf { resolveThemePalette() }

/**
 * The app's single Liquid Glass theme.
 *
 * [config] selects one of the three brightness modes and the curated glass and
 * accent palettes. [highContrast] is an accessibility fallback, not a separate
 * product theme. There is no ornament, aurora, dynamic-colour or reader-theme
 * switch.
 */
@Composable
fun MuslimGlassTheme(
    config: MuslimThemeConfig = MuslimThemeConfig.Default,
    highContrast: Boolean = false,
    accessibilityReadingMode: Boolean = false,
    reduceAnimations: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = resolveThemePalette(config, highContrast)
    CompositionLocalProvider(
        LocalMuslimThemePalette provides palette,
        LocalAccessibilityVisuals provides AccessibilityVisuals(accessibilityReadingMode),
        LocalMuslimMotionPreferences provides MuslimMotionPreferences(reduceAnimations),
    ) {
        MaterialTheme(
            colorScheme = liquidGlassColors(palette),
            typography = MuslimTypography,
            shapes = liquidGlassShapes(),
            content = content,
        )
    }
}
