package org.muslim.app.core.common.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class MuslimThemePaletteTest {

    private val modes = MuslimThemeMode.entries
    private val tints = GlassTintOption.entries
    private val accents = MuslimAccentOption.entries

    @Test
    fun `every mode tint and accent combination keeps readable contrast`() {
        var combinations = 0
        for (highContrast in listOf(false, true)) {
            for (mode in modes) {
                for (tint in tints) {
                    for (accent in accents) {
                        val palette = resolveThemePalette(
                            MuslimThemeConfig(mode, tint, accent),
                            highContrast = highContrast,
                        )
                        val label = "$mode/$tint/$accent/highContrast=$highContrast"
                        assertPaletteContrast(palette, label, highContrast)
                        combinations++
                    }
                }
            }
        }
        assertEquals(modes.size * tints.size * accents.size * 2, combinations)
    }

    @Test
    fun `vivid family covers the spectrum with distinct glass seeds`() {
        val vivid = tints.filter { it.vivid }
        assertEquals(16, vivid.size)
        for (mode in modes) {
            val fills = vivid.map { tint ->
                resolveThemePalette(MuslimThemeConfig(mode, tint, accents.first())).surfaceFillArgb
            }
            assertEquals("$mode vivid fill variants", vivid.size, fills.toSet().size)
        }
    }

    @Test
    fun `default palette keeps the dark glass alpha buckets and accent`() {
        val palette = resolveThemePalette()

        assertEquals(MuslimThemeMode.Dark, palette.mode)
        assertEquals(0xFF14122F.toInt(), palette.backgroundArgb)
        assertEquals(0xFFFFFFFF.toInt(), palette.onBackgroundArgb)
        assertEquals(0xFF28CD96.toInt(), palette.accentArgb)
        assertEquals(alphaOf(0.16f), alphaOf(palette.surfaceFillArgb))
        assertEquals(alphaOf(0.28f), alphaOf(palette.surfaceBorderArgb))
        assertEquals(alphaOf(0.20f), alphaOf(palette.dividerArgb))
        assertEquals(alphaOf(0.34f), alphaOf(palette.selectedFillArgb))
        assertEquals(0xFF2D2B5E.toInt(), palette.fallbackSurfaceArgb)
        assertEquals(0xF22F2D60.toInt(), palette.popupFillArgb)
        assertEquals(0xFF1B1935.toInt(), palette.settingsFieldArgb)
        assertTrue(palette.ambientPrimaryArgb != palette.backgroundArgb)
        assertTrue(palette.ambientSecondaryArgb != palette.backgroundArgb)
        assertEquals(0x22, alphaOf(palette.surfaceHighlightArgb))
        assertEquals(false, palette.highContrast)
    }

    @Test
    fun `each tint and accent pair resolves to a visibly distinct glass colour`() {
        for (mode in modes) {
            for (tint in tints) {
                val fills = accents.map { accent ->
                    resolveThemePalette(MuslimThemeConfig(mode, tint, accent)).surfaceFillArgb
                }
                val borders = accents.map { accent ->
                    resolveThemePalette(MuslimThemeConfig(mode, tint, accent)).surfaceBorderArgb
                }
                assertEquals("$mode/$tint fill variants", accents.size, fills.toSet().size)
                assertEquals("$mode/$tint border variants", accents.size, borders.toSet().size)
            }
        }
    }

    @Test
    fun `high contrast makes every glass surface opaque while preserving choices`() {
        for (mode in modes) {
            for (tint in tints) {
                for (accent in accents) {
                    val palette = resolveThemePalette(
                        MuslimThemeConfig(mode, tint, accent),
                        highContrast = true,
                    )
                    assertEquals(255, alphaOf(palette.surfaceFillArgb))
                    assertEquals(255, alphaOf(palette.popupFillArgb))
                    assertEquals(255, alphaOf(palette.settingsFieldArgb))
                    assertEquals(palette.backgroundArgb, palette.ambientPrimaryArgb)
                    assertEquals(palette.backgroundArgb, palette.ambientSecondaryArgb)
                    assertEquals(palette.backgroundArgb, palette.surfaceHighlightArgb)
                    assertEquals(mode, palette.mode)
                    assertEquals(tint, palette.glassTint)
                    assertEquals(accent, palette.accent)
                }
            }
        }
    }

    @Test
    fun `light mode dark ink and amoled true black are distinct`() {
        val light = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Light))
        val amoled = resolveThemePalette(MuslimThemeConfig(mode = MuslimThemeMode.Amoled))
        val dark = resolveThemePalette()

        assertEquals(0xFFF7F4FB.toInt(), light.backgroundArgb)
        assertEquals(0xFF17142A.toInt(), light.onBackgroundArgb)
        assertEquals(0xFF000000.toInt(), amoled.backgroundArgb)
        assertEquals(0xFF14122F.toInt(), dark.backgroundArgb)
        assertTrue(light.ambientPrimaryArgb != light.backgroundArgb)
        assertTrue(amoled.ambientPrimaryArgb != amoled.backgroundArgb)
        assertTrue(dark.ambientPrimaryArgb != dark.backgroundArgb)
        assertTrue(light.isLight)
        assertTrue(amoled.isOled)
        assertTrue(!dark.isLight)
    }

    @Test
    fun `stored appearance values are validated and old values fall back`() {
        assertEquals(MuslimThemeMode.Amoled, MuslimThemeMode.fromStorage(" amoled "))
        assertEquals(MuslimThemeMode.Dark, MuslimThemeMode.fromStorage("legacy-night"))
        assertEquals(MuslimThemeMode.Dark, MuslimThemeMode.fromStorage(null))
        assertEquals(GlassTintOption.SeaGlass, GlassTintOption.fromStorage("sea_glass"))
        assertEquals(GlassTintOption.Neutral, GlassTintOption.fromStorage("unknown"))
        assertEquals(MuslimAccentOption.Coral, MuslimAccentOption.fromStorage("coral"))
        assertEquals(MuslimAccentOption.Mint, MuslimAccentOption.fromStorage(null))
        assertEquals(MuslimThemeMode.Light, MuslimThemeMode.fromName("Light"))
        assertEquals(GlassTintOption.Graphite, GlassTintOption.fromName("Graphite"))
        assertEquals(MuslimAccentOption.Rose, MuslimAccentOption.fromName("Rose"))
        assertEquals(MuslimThemeConfig.Default, MuslimThemeConfig())
    }

    private fun assertPaletteContrast(
        palette: MuslimThemePalette,
        label: String,
        highContrast: Boolean,
    ) {
        val background = palette.backgroundArgb
        val textFloor = if (highContrast) 7.0 else 4.5
        assertContrast("$label primary text", palette.onBackgroundArgb, background, textFloor)
        assertContrast("$label muted text", palette.mutedContentArgb, background, textFloor)
        // Worst-case ambient glow: text can sit directly over either radial.
        assertContrast("$label primary text on ambient A", palette.onBackgroundArgb, palette.ambientPrimaryArgb, textFloor)
        assertContrast("$label primary text on ambient B", palette.onBackgroundArgb, palette.ambientSecondaryArgb, textFloor)
        assertContrast("$label muted text on ambient A", palette.mutedContentArgb, palette.ambientPrimaryArgb, textFloor)
        assertContrast("$label muted text on ambient B", palette.mutedContentArgb, palette.ambientSecondaryArgb, textFloor)

        val surface = compositeArgb(palette.surfaceFillArgb, background)
        assertContrast("$label text on glass", palette.onBackgroundArgb, surface, textFloor)
        assertContrast("$label muted on glass", palette.mutedContentArgb, surface, textFloor)

        val popup = compositeArgb(palette.popupFillArgb, background)
        assertContrast("$label popup text", palette.onBackgroundArgb, popup, textFloor)
        assertContrast("$label accent on popup", palette.accentArgb, popup, 4.5)

        val field = compositeArgb(palette.settingsFieldArgb, background)
        assertContrast("$label settings field text", palette.onBackgroundArgb, field, textFloor)

        val fallback = compositeArgb(palette.fallbackSurfaceArgb, background)
        assertContrast("$label fallback text", palette.onBackgroundArgb, fallback, textFloor)

        assertContrast("$label accent", palette.accentArgb, background, 3.0)
        assertContrast("$label accent on glass", palette.accentArgb, surface, 4.5)
        assertContrast("$label on-accent", palette.onAccentArgb, palette.accentArgb, 4.5)

        val selected = compositeArgb(palette.selectedFillArgb, surface)
        assertContrast("$label selected content", palette.selectedContentArgb, selected, textFloor)
        val fallbackSelected = compositeArgb(palette.selectedFillArgb, fallback)
        assertContrast(
            "$label fallback selected content",
            palette.selectedFallbackContentArgb,
            fallbackSelected,
            textFloor,
        )

        assertContrast("$label control border", palette.controlBorderArgb, background, 3.0)
        // Interactive controls are drawn on glass, fallback, popup and settings
        // surfaces, so the same boundary must clear 3:1 on each of them.
        assertContrast("$label control border on glass", palette.controlBorderArgb, surface, 3.0)
        assertContrast("$label control border on fallback", palette.controlBorderArgb, fallback, 3.0)
        assertContrast("$label control border on field", palette.controlBorderArgb, field, 3.0)
        assertContrast("$label control border on popup", palette.controlBorderArgb, popup, 3.0)
        if (!highContrast) {
            assertEquals("$label selected fill alpha", alphaOf(0.34f), alphaOf(palette.selectedFillArgb))
        }

        // The 28% glass edge stays a visible decorative hairline; interactive
        // boundaries use controlBorderArgb, which is tested at 3:1 above.
        val border = compositeArgb(palette.surfaceBorderArgb, background)
        assertContrast("$label glass edge", border, background, 1.2)

        assertContrast("$label error", palette.onErrorArgb, palette.errorArgb, 4.5)
        assertContrast("$label error container", palette.onErrorContainerArgb, palette.errorContainerArgb, textFloor)
    }

    private fun assertContrast(what: String, foreground: Int, background: Int, minimum: Double) {
        val ratio = themeContrastRatio(foreground, background)
        assertTrue(
            "$what contrast %.2f is below %.1f".format(ratio, minimum),
            ratio >= minimum,
        )
    }

    private fun alphaOf(alpha: Float): Int = (alpha * 255f).roundToInt()

    private fun alphaOf(color: Int): Int = (color ushr 24) and 0xFF
}
