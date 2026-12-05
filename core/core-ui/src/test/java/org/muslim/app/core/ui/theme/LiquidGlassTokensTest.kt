package org.muslim.app.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.LiquidGlassSpec
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.common.design.compositeArgb
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.common.design.themeContrastRatio

class LiquidGlassTokensTest {

    @Test
    fun `default palette keeps the fixed glass specification`() {
        val palette = resolveThemePalette()

        assertEquals(Color(0xFF14122F), Color(palette.backgroundArgb))
        assertEquals(0.16f, LiquidGlassTokens.SurfaceAlpha, 0.0001f)
        assertEquals(0.28f, LiquidGlassTokens.BorderAlpha, 0.0001f)
        assertEquals(0.20f, LiquidGlassTokens.DividerAlpha, 0.0001f)
        assertEquals(0.34f, LiquidGlassSpec.SelectedAlpha, 0.0001f)
        assertEquals(255, (palette.fallbackSurfaceArgb ushr 24) and 0xFF)
        assertEquals(Color(0xFF28CD96), Color(palette.accentArgb))
    }

    @Test
    fun `glass geometry stays at the approved dp values`() {
        assertEquals(26f, LiquidGlassTokens.LargeRadius.value, 0.001f)
        assertEquals(22f, LiquidGlassTokens.SmallRadius.value, 0.001f)
        assertEquals(44f, LiquidGlassTokens.TouchTarget.value, 0.001f)
        assertEquals(54f, LiquidGlassTokens.SwitchWidth.value, 0.001f)
        assertEquals(32f, LiquidGlassTokens.SwitchHeight.value, 0.001f)
        assertEquals(26f, LiquidGlassTokens.SwitchThumbSize.value, 0.001f)
        assertEquals(3f, LiquidGlassTokens.SwitchThumbInset.value, 0.001f)
        assertEquals(22f, LiquidGlassTokens.SwitchTravel.value, 0.001f)
        assertEquals(250, LiquidGlassTokens.SwitchAnimationMillis)
    }

    @Test
    fun `default scheme keeps the dark reference palette`() {
        val palette = resolveThemePalette()
        val colors = liquidGlassColors(palette, sdkInt = 34)

        assertEquals(Color(palette.backgroundArgb), colors.background)
        assertEquals(Color(palette.accentArgb), colors.primary)
        assertEquals(Color(palette.surfaceFillArgb), colors.surface)
        assertEquals(Color(palette.surfaceFillArgb), colors.primaryContainer)
        assertTrue(colors.surface.luminance() > colors.background.luminance())
    }

    @Test
    fun `light scheme resolves light surfaces and dark content`() {
        val palette = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Light))
        val colors = liquidGlassColors(palette, sdkInt = 34)

        assertEquals(Color(palette.backgroundArgb), colors.background)
        assertEquals(Color(palette.onBackgroundArgb), colors.onBackground)
        assertTrue(colors.background.luminance() > colors.onBackground.luminance())
        assertTrue(colors.surface.luminance() > colors.onSurface.luminance())
    }

    @Test
    fun `high contrast keeps choices but makes the material surfaces opaque`() {
        val palette = resolveThemePalette(
            MuslimThemeConfig(mode = MuslimThemeMode.Amoled),
            highContrast = true,
        )
        val colors = liquidGlassColors(palette, sdkInt = 34)

        assertEquals(Color(palette.backgroundArgb), colors.background)
        assertEquals(1f, colors.surface.alpha, 0.0001f)
        assertEquals(1f, colors.surfaceContainerHigh.alpha, 0.0001f)
        assertEquals(1f, colors.surfaceContainer.alpha, 0.0001f)
        assertEquals(0f, colors.background.red + colors.background.green + colors.background.blue, 0f)
    }

    @Test
    fun `pre android 12 uses the opaque fallback surface`() {
        val palette = resolveThemePalette()
        val legacy = liquidGlassColors(palette, sdkInt = 30)
        val modern = liquidGlassColors(palette, sdkInt = 34)

        assertEquals(Color(palette.fallbackSurfaceArgb), legacy.surface)
        assertEquals(Color(palette.surfaceFillArgb), modern.surface)
        assertTrue(modern.surface.alpha < legacy.surface.alpha)
    }

    @Test
    fun `selected content stays readable on the composited selected surface`() {
        for (mode in MuslimThemeMode.entries) {
            for (tint in GlassTintOption.entries) {
                for (accent in MuslimAccentOption.entries) {
                    val palette = resolveThemePalette(MuslimThemeConfig(mode, tint, accent))
                    val modernBase = compositeArgb(palette.surfaceFillArgb, palette.backgroundArgb)
                    val modern = glassSelectedSurfaceArgb(palette, sdkInt = 34)
                    assertEquals(compositeArgb(palette.selectedFillArgb, modernBase), modern)
                    assertTrue(
                        "$mode/$tint/$accent selected content on glass",
                        themeContrastRatio(palette.selectedContentArgb, modern) >= 4.5,
                    )

                    val legacyBase = compositeArgb(palette.fallbackSurfaceArgb, palette.backgroundArgb)
                    val legacy = glassSelectedSurfaceArgb(palette, sdkInt = 30)
                    assertEquals(compositeArgb(palette.selectedFillArgb, legacyBase), legacy)
                    assertTrue(
                        "$mode/$tint/$accent fallback selected content",
                        themeContrastRatio(palette.selectedFallbackContentArgb, legacy) >= 4.5,
                    )
                }
            }
        }
    }

    @Test
    fun `surface fill helper falls back below android 12 in every mode`() {
        val light = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Light))
        val dark = resolveThemePalette()
        val amoled = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Amoled))

        listOf(light, dark, amoled).forEach { palette ->
            assertEquals(palette.surfaceFillArgb, glassSurfaceFillArgb(palette, sdkInt = 34))
            assertEquals(palette.fallbackSurfaceArgb, glassSurfaceFillArgb(palette, sdkInt = 30))
        }
        assertEquals(
            resolveThemePalette(highContrast = true).surfaceFillArgb,
            glassSurfaceFillArgb(resolveThemePalette(highContrast = true), sdkInt = 30),
        )
    }
}
