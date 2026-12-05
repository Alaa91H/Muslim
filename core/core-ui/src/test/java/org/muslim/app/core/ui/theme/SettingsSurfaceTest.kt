package org.muslim.app.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.muslim.app.core.common.design.compositeArgb
import org.muslim.app.core.common.design.resolveThemePalette

class SettingsSurfaceTest {

    @Test
    fun `settings field is fully opaque`() {
        val palette = resolveThemePalette()
        assertEquals(255, (palette.settingsFieldArgb ushr 24) and 0xFF)
    }

    @Test
    fun `settings field is clearly darker than the glass card`() {
        val palette = resolveThemePalette()
        val field = Color(palette.settingsFieldArgb)
        val card = Color(compositeArgb(palette.fallbackSurfaceArgb, palette.backgroundArgb))

        assertTrue(field.luminance() < card.luminance())
    }
}
