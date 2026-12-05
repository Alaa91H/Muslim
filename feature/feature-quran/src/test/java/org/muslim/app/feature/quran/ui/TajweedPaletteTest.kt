package org.muslim.app.feature.quran.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.common.design.compositeArgb
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.feature.quran.domain.TajweedRule

class TajweedPaletteTest {
    @Test
    fun `every rule has a distinct colour on each reader surface`() {
        val light = TajweedRule.entries.map { rule -> TajweedPalette.color(rule, darkBackground = false) }
        val dark = TajweedRule.entries.map { rule -> TajweedPalette.color(rule, darkBackground = true) }

        assertThat(light).containsNoDuplicates()
        assertThat(dark).containsNoDuplicates()
    }

    @Test
    fun `every colour keeps at least 3 to 1 contrast on its reader surface`() {
        // The reader now paints tajweed text over the Liquid Glass reader
        // surface (opaque fallback composite / true black), not the retired
        // cream and green reader themes.
        val lightPalette = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Light))
        val darkPalette = resolveThemePalette()
        val lightSurface = Color(
            compositeArgb(lightPalette.fallbackSurfaceArgb, lightPalette.backgroundArgb),
        )
        val darkSurface = Color(
            compositeArgb(darkPalette.fallbackSurfaceArgb, darkPalette.backgroundArgb),
        )

        TajweedRule.entries.forEach { rule ->
            assertThat(contrast(TajweedPalette.color(rule, darkBackground = false), lightSurface))
                .isAtLeast(3f)
            assertThat(contrast(TajweedPalette.color(rule, darkBackground = true), darkSurface))
                .isAtLeast(3f)
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
