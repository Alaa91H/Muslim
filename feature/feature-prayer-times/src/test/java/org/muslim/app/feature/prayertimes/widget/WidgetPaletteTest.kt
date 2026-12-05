package org.muslim.app.feature.prayertimes.widget

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.common.design.resolveThemePalette

class WidgetPaletteTest {

    @Test
    fun `widget roles follow every brightness mode and tint`() {
        for (mode in MuslimThemeMode.entries) {
            for (tint in GlassTintOption.entries) {
                val palette = resolveThemePalette(
                    MuslimThemeConfig(
                        mode = mode,
                        glassTint = tint,
                        accent = MuslimAccentOption.Coral,
                    ),
                )
                val widget = palette.widgetPalette()

                assertThat(widget.backgroundArgb).isEqualTo(palette.backgroundArgb)
                assertThat(widget.glassArgb).isEqualTo(palette.surfaceFillArgb)
                assertThat(widget.borderArgb).isEqualTo(palette.surfaceBorderArgb)
                assertThat(widget.onBackgroundArgb).isEqualTo(palette.onBackgroundArgb)
                assertThat(widget.accentArgb).isEqualTo(palette.accentArgb)
                assertThat(widget.mutedArgb).isEqualTo(palette.mutedContentArgb)
                assertThat(widget.highlightArgb).isEqualTo(palette.selectedFillArgb)
                assertThat(widget.selectedContentArgb).isEqualTo(palette.selectedContentArgb)
            }
        }
    }

    @Test
    fun `widget high contrast surfaces are opaque`() {
        for (mode in MuslimThemeMode.entries) {
            val palette = resolveThemePalette(
                MuslimThemeConfig(mode = mode),
                highContrast = true,
            )
            val widget = palette.widgetPalette()

            assertThat(widget.glassArgb ushr 24).isEqualTo(255)
            assertThat(widget.highlightArgb ushr 24).isEqualTo(255)
            assertThat(widget.selectedContentArgb).isEqualTo(palette.selectedContentArgb)
        }
    }
}
