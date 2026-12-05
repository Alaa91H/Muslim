package org.muslim.app.feature.prayertimes.ui.home

import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PrayerGlyphSizesTest {
    @Test
    fun `hero and row glyphs are exactly 200 percent of the previous sizes`() {
        assertThat(PrayerGlyphSizes.Hero).isEqualTo(96.dp)
        assertThat(PrayerGlyphSizes.Row).isEqualTo(48.dp)
        assertThat(PrayerGlyphSizes.Row / 2).isEqualTo(24.dp)
        assertThat(PrayerGlyphSizes.Hero / 2).isEqualTo(48.dp)
        assertThat(PrayerGlyphSizes.RowMinHeight).isAtLeast(72.dp)
    }
}